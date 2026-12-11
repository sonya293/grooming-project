package org.example.grooming.controller;

import org.example.grooming.client.RoleApiClient;
import org.example.grooming.client.UserApiClient;
import org.example.grooming.model.RoleModel;
import org.example.grooming.model.UserModel;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class LoginController {

    private final UserApiClient userClient;
    private final RoleApiClient roleClient;
    private final PasswordEncoder passwordEncoder;

    public LoginController(UserApiClient userClient, RoleApiClient roleClient, PasswordEncoder passwordEncoder) {
        this.userClient = userClient;
        this.roleClient = roleClient;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new UserModel());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") UserModel user, BindingResult bindingResult) {

        // логин и email должны быть уникальны
        for (UserModel u : userClient.getAll()) {
            if (u.getUsername().equalsIgnoreCase(user.getUsername())) {
                bindingResult.rejectValue("username", "duplicate", "Такой логин уже занят");
            }
            if (u.getEmail().equalsIgnoreCase(user.getEmail())) {
                bindingResult.rejectValue("email", "duplicate", "Такой email уже зарегистрирован");
            }
        }
        if (bindingResult.hasErrors()) {
            return "register";
        }

        // новый пользователь ВСЕГДА получает роль USER (то, что пришло из формы, не доверяем)
        Integer userRoleId = roleClient.getAll().stream()
                .filter(r -> r.getRoleName().equals("USER"))
                .findFirst()
                .map(RoleModel::getRoleId)
                .orElse(3);
        user.setUserId(null);
        user.setRoleId(userRoleId);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userClient.create(user);

        return "redirect:/login?registered";
    }
}
