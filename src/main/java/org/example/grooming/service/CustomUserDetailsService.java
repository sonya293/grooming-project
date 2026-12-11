package org.example.grooming.service;

import org.example.grooming.model.RoleModel;
import org.example.grooming.model.UserModel;
import org.example.grooming.repository.RoleRepository;
import org.example.grooming.repository.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Spring Security берёт пользователя и его роль отсюда (из нашей БД). */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public CustomUserDetailsService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserModel user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + username));

        RoleModel role = roleRepository.findById(user.getRoleId()).orElse(null);
        String roleName = (role != null) ? role.getRoleName().toUpperCase() : "USER";

        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(roleName)          // ADMIN -> ROLE_ADMIN
                .build();
    }
}
