package org.example.grooming.controller;

import org.example.grooming.client.RoleApiClient;
import org.example.grooming.client.UserApiClient;
import org.example.grooming.model.RoleModel;
import org.example.grooming.model.UserModel;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserApiClient userClient;
    private final RoleApiClient roleClient;

    public AdminController(UserApiClient userClient, RoleApiClient roleClient) {
        this.userClient = userClient;
        this.roleClient = roleClient;
    }

    // главная страница админ-панели
    @GetMapping
    public String panel() {
        return "admin";
    }

    // пользователи и их роли (только ADMIN, см. SecurityConfig)
    @GetMapping("/users")
    public String users(@RequestParam(required = false) String searchText, Model model) {
        Map<Integer, String> roleNames = new HashMap<>();
        for (RoleModel r : roleClient.getAll()) {
            roleNames.put(r.getRoleId(), r.getRoleName());
        }
        model.addAttribute("users", userClient.search(null, searchText));
        model.addAttribute("roles", roleClient.getAll());
        model.addAttribute("roleNames", roleNames);
        model.addAttribute("searchText", searchText);
        return "adminUsers";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Integer id, @RequestParam Integer roleId, RedirectAttributes ra) {
        UserModel user = userClient.getById(id);
        if (user == null) {
            ra.addFlashAttribute("error", "Пользователь не найден");
            return "redirect:/admin/users";
        }
        user.setRoleId(roleId);
        userClient.update(id, user);
        ra.addFlashAttribute("success", "Роль пользователя " + user.getUsername() + " обновлена");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String delete(@PathVariable Integer id, Authentication auth, RedirectAttributes ra) {
        UserModel user = userClient.getById(id);
        if (user != null && user.getUsername().equals(auth.getName())) {
            ra.addFlashAttribute("error", "Нельзя удалить самого себя");
            return "redirect:/admin/users";
        }
        userClient.delete(id);
        ra.addFlashAttribute("success", "Пользователь удалён");
        return "redirect:/admin/users";
    }
}
