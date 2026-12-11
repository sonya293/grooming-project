package org.example.grooming.controller;

import org.example.grooming.client.DogApiClient;
import org.example.grooming.client.UserApiClient;
import org.example.grooming.model.DogModel;
import org.example.grooming.model.UserModel;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Set;

/** Личный кабинет: мои собаки. */
@Controller
@RequestMapping("/my/dogs")
public class MyDogsController {

    private final DogApiClient dogClient;
    private final UserApiClient userClient;
    private final Validator validator;

    public MyDogsController(DogApiClient dogClient, UserApiClient userClient, Validator validator) {
        this.dogClient = dogClient;
        this.userClient = userClient;
        this.validator = validator;
    }

    @GetMapping
    public String list(Authentication auth, Model model) {
        UserModel user = userClient.getByUsername(auth.getName());
        List<DogModel> dogs = dogClient.getAll().stream()
                .filter(d -> d.getOwner().getUserId().equals(user.getUserId()))
                .toList();
        model.addAttribute("dogs", dogs);
        return "myDogs";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute DogModel dog, BindingResult bindingResult,
                      Authentication auth, RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("error", "Проверьте вес и возраст: нужны числа");
            return "redirect:/my/dogs";
        }
        dog.setDogId(null);
        dog.setOwner(userClient.getByUsername(auth.getName()));   // владелец - тот, кто вошёл

        Set<ConstraintViolation<DogModel>> errors = validator.validate(dog);
        if (!errors.isEmpty()) {
            ra.addFlashAttribute("error", errors.iterator().next().getMessage());
            return "redirect:/my/dogs";
        }

        dogClient.create(dog);
        ra.addFlashAttribute("success", "Собака добавлена");
        return "redirect:/my/dogs";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, Authentication auth, RedirectAttributes ra) {
        UserModel user = userClient.getByUsername(auth.getName());
        DogModel dog = dogClient.getById(id);
        if (dog == null || !dog.getOwner().getUserId().equals(user.getUserId())) {
            ra.addFlashAttribute("error", "Это не ваша собака");
            return "redirect:/my/dogs";
        }
        dogClient.delete(id);
        ra.addFlashAttribute("success", "Собака удалена");
        return "redirect:/my/dogs";
    }
}
