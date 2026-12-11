# DogGroom — сайт груминга собак (Spring Boot + PostgreSQL) + HTTPS

Сайт работает ТОЛЬКО по HTTPS. Обычный HTTP автоматически перенаправляется на HTTPS.

| Что            | Локально (проверка)          | На сервере (боевой запуск)   |
|----------------|------------------------------|------------------------------|
| HTTPS (сайт)   | https://localhost:8443       | https://ВАШ_ДОМЕН (порт 443) |
| HTTP (редирект)| http://localhost:8081        | http://ВАШ_ДОМЕН (порт 80)   |
| Swagger        | https://localhost:8443/swagger-ui/index.html | https://ВАШ_ДОМЕН/swagger-ui/index.html |

Учётные записи: admin / admin123 (ADMIN), manager / manager123 (MANAGER). USER — через «Регистрация».

---------------------------------------------------------------------
## ЧАСТЬ 1. Запуск у себя на компьютере (самоподписанный сертификат)
1. JDK 17+ и PostgreSQL установлены. В PostgreSQL выполнить `database.sql` (создаст базу grooming_db).
2. Пароль от PostgreSQL: либо поменять `DB_PASSWORD` по умолчанию в application.properties (сейчас 123),
   либо в IntelliJ: Run → Edit Configurations → Environment variables → `DB_PASSWORD=ваш_пароль`.
3. Открыть папку проекта в IntelliJ IDEA (Maven), дождаться загрузки зависимостей.
4. Запустить `GroomingApplication`. Рабочая папка (Working directory) должна быть корнем проекта —
   там лежит `keystore.p12` (самоподписанный сертификат для localhost, пароль changeit).
5. Открыть https://localhost:8443 . Браузер скажет «Подключение не защищено / сертификат не доверенный» —
   это нормально для самоподписанного сертификата: «Дополнительно» → «Перейти на localhost».
6. Проверить редирект: открыть http://localhost:8081 — должно перекинуть на https://localhost:8443.

Новый самоподписанный ключ (если нужно):
    keytool -genkeypair -alias server -keyalg RSA -keysize 2048 -validity 365 -storetype PKCS12 \
      -keystore keystore.p12 -storepass changeit -dname "CN=localhost" -ext "SAN=dns:localhost,ip:127.0.0.1"

---------------------------------------------------------------------
## ЧАСТЬ 2. Хостинг в интернете с настоящим сертификатом (Let's Encrypt)
Нужен сервер, на котором можно запускать Java: VPS (Ubuntu 22.04/24.04). Обычный «хостинг для сайтов»
(InfinityFree и т.п.) Spring Boot не запускает. Нужен также домен. Бесплатный вариант — поддомен DuckDNS
(https://www.duckdns.org): регистрируетесь, создаёте имя вида `mygroom.duckdns.org`, в поле IP указываете
IP вашего VPS.

Все команды ниже — на сервере по SSH (ssh root@IP_СЕРВЕРА). ВАШ_ДОМЕН = mygroom.duckdns.org.

### Шаг 1. Установка Java, PostgreSQL, certbot
    apt update && apt install -y openjdk-17-jre-headless postgresql certbot ufw
    ufw allow 22 && ufw allow 80 && ufw allow 443 && ufw --force enable

### Шаг 2. База данных
    sudo -u postgres psql -c "CREATE DATABASE grooming_db;"
    sudo -u postgres psql -c "ALTER USER postgres PASSWORD 'ПРИДУМАЙТЕ_ПАРОЛЬ_БД';"

### Шаг 3. Сборка jar (на своём компьютере, в папке проекта)
    mvn clean package -DskipTests
Получится `target/grooming-0.0.1-SNAPSHOT.jar`. Загрузить на сервер (с вашего компьютера):
    scp target/grooming-0.0.1-SNAPSHOT.jar root@IP_СЕРВЕРА:/opt/grooming/grooming.jar
(папку на сервере создать заранее: `mkdir -p /opt/grooming`).
В IntelliJ вместо mvn можно: вкладка Maven → Lifecycle → package.

### Шаг 4. Получение SSL-сертификата (СКРИНШОТ для отчёта!)
Порт 80 должен быть свободен, сайт пока не запущен:
    certbot certonly --standalone -d ВАШ_ДОМЕН
Ввести e-mail, согласиться с условиями. В конце будет «Congratulations! Your certificate and chain have
been saved at: /etc/letsencrypt/live/ВАШ_ДОМЕН/fullchain.pem».
Проверить сертификат:
    certbot certificates

### Шаг 5. Преобразовать сертификат в формат Java (PKCS12)
    openssl pkcs12 -export \
      -in /etc/letsencrypt/live/ВАШ_ДОМЕН/fullchain.pem \
      -inkey /etc/letsencrypt/live/ВАШ_ДОМЕН/privkey.pem \
      -out /opt/grooming/keystore.p12 -name server -passout pass:ПАРОЛЬ_КЛЮЧА

### Шаг 6. Служба systemd (сайт сам стартует и перезапускается)
Создать файл `/etc/systemd/system/grooming.service`:

    [Unit]
    Description=Grooming site
    After=network.target postgresql.service

    [Service]
    WorkingDirectory=/opt/grooming
    Environment=DOMAIN=ВАШ_ДОМЕН
    Environment=HTTPS_PORT=443
    Environment=HTTP_PORT=80
    Environment=KEYSTORE=file:/opt/grooming/keystore.p12
    Environment=KEYSTORE_PASSWORD=ПАРОЛЬ_КЛЮЧА
    Environment=DB_PASSWORD=ПАРОЛЬ_БД
    ExecStart=/usr/bin/java -jar /opt/grooming/grooming.jar
    Restart=always
    User=root

    [Install]
    WantedBy=multi-user.target

Запуск:
    systemctl daemon-reload
    systemctl enable --now grooming
    systemctl status grooming        # должно быть active (running)
    journalctl -u grooming -f        # логи; ждать строку "Started GroomingApplication"

### Шаг 7. Проверка
- Открыть https://ВАШ_ДОМЕН — замок в адресной строке (СКРИНШОТ).
- Клик по замку → «Подключение защищено» → «Сертификат» (кому выдан, кем, срок) (СКРИНШОТ).
- Открыть http://ВАШ_ДОМЕН — должно перекинуть на https:// (СКРИНШОТ).
- Войти admin/admin123, открыть каталог, записи, питомцев — сайт работает как раньше (СКРИНШОТЫ).
- https://www.ssllabs.com/ssltest/ → ввести домен → оценка (A / A+) (СКРИНШОТ).
- В командной строке: `curl -I http://ВАШ_ДОМЕН` → `301 ... Location: https://ВАШ_ДОМЕН/` (СКРИНШОТ).

### Шаг 8. Продление сертификата (действует 90 дней)
    certbot renew --pre-hook "systemctl stop grooming" --post-hook "systemctl start grooming"
(после обновления повторить openssl из шага 5). Для отчёта достаточно написать, что продление делается этой командой.

---------------------------------------------------------------------
## Что изменено в проекте для HTTPS
- `application.properties` — включён SSL (`server.ssl.*`), только TLS 1.2/1.3, secure-cookie сессии, настройки через переменные окружения.
- `config/HttpsConfig.java` — HTTP-порт с редиректом 301 на HTTPS и внутренний порт 127.0.0.1 для обращений RestClient к собственному REST API
  (иначе самоподписанный/внутренний вызов по HTTPS не прошёл бы проверку сертификата).
- `keystore.p12` — тестовый самоподписанный сертификат для localhost.
- Spring Security сам добавляет заголовок HSTS на HTTPS-ответах.
