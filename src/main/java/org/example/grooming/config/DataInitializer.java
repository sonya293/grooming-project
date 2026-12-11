package org.example.grooming.config;

import org.example.grooming.model.*;
import org.example.grooming.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Запускается при старте: если таблицы пустые - добавляет роли, админа и примеры. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final ProcedureRepository procedureRepository;
    private final GroomerRepository groomerRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository, UserRepository userRepository,
                           ProcedureRepository procedureRepository, GroomerRepository groomerRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.procedureRepository = procedureRepository;
        this.groomerRepository = groomerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (roleRepository.count() == 0) {
            for (String name : new String[]{"ADMIN", "MANAGER", "USER"}) {
                RoleModel r = new RoleModel();
                r.setRoleName(name);
                roleRepository.save(r);
            }
        }

        if (userRepository.count() == 0) {
            createUser("admin", "admin123", "ADMIN", "admin@grooming.ru", "+79990000001", "Администратор Сайта");
            createUser("manager", "manager123", "MANAGER", "manager@grooming.ru", "+79990000002", "Менеджер Салона");
        }

        if (procedureRepository.count() == 0) {
            createProcedure("Гигиеническая стрижка", "Стрижка", "Аккуратная стрижка лап, морды и гигиенических зон.", "1500", 60);
            createProcedure("Модельная стрижка", "Стрижка", "Полная стрижка по стандарту породы или по вашему желанию.", "3000", 120);
            createProcedure("Комплексное мытьё", "Уход", "Мытьё профессиональной косметикой, сушка и расчёсывание.", "2000", 90);
            createProcedure("Тримминг", "Уход", "Удаление отмершей шерсти у жёсткошёрстных пород.", "3500", 150);
            createProcedure("Чистка ушей и глаз", "Гигиена", "Бережная чистка ушей и глаз, удаление слёзных дорожек.", "500", 30);
            createProcedure("Стрижка когтей", "Гигиена", "Подрезание и шлифовка когтей.", "400", 20);
        }

        if (groomerRepository.count() == 0) {
            createGroomer("Анна Петрова", 8, "+79991112233", "Специалист по модельным стрижкам мелких пород.");
            createGroomer("Игорь Смирнов", 5, "+79994445566", "Работает с крупными собаками, мастер тримминга.");
            createGroomer("Мария Орлова", 3, "+79997778899", "Мягкий подход к пугливым и нервным питомцам.");
        }
    }

    private void createUser(String username, String password, String roleName, String email, String phone, String fullName) {
        RoleModel role = roleRepository.findAll().stream()
                .filter(r -> r.getRoleName().equals(roleName)).findFirst().orElseThrow();
        UserModel u = new UserModel();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(password));
        u.setRoleId(role.getRoleId());
        u.setEmail(email);
        u.setPhone(phone);
        u.setFullName(fullName);
        userRepository.save(u);
    }

    private void createProcedure(String name, String category, String description, String price, int minutes) {
        ProcedureModel p = new ProcedureModel();
        p.setProcedureName(name);
        p.setCategory(category);
        p.setDescription(description);
        p.setPrice(new BigDecimal(price));
        p.setDurationMinutes(minutes);
        procedureRepository.save(p);
    }

    private void createGroomer(String fullName, int years, String phone, String description) {
        GroomerModel g = new GroomerModel();
        g.setFullName(fullName);
        g.setExperienceYears(years);
        g.setPhone(phone);
        g.setDescription(description);
        groomerRepository.save(g);
    }
}
