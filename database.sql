-- Выполнить один раз (в pgAdmin / DataGrip / psql), пока подключены к базе postgres:
CREATE DATABASE grooming_db;

-- Таблицы создавать вручную НЕ нужно: Hibernate создаст их сам при первом запуске
-- (spring.jpa.hibernate.ddl-auto=update), а DataInitializer добавит роли, админа и примеры.
