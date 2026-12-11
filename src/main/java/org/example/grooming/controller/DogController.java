package org.example.grooming.controller;

import org.example.grooming.client.DogApiClient;
import org.example.grooming.client.UserApiClient;
import org.example.grooming.model.DogModel;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/** CRUD-страница "Собаки" для админа и менеджера. Данные берём через API-клиент. */
@Controller
@RequestMapping("/admin/dogs")
public class DogController {

    private final DogApiClient apiClient;
    private final UserApiClient usersClient;

    public DogController(DogApiClient apiClient, UserApiClient usersClient) {
        this.apiClient = apiClient;
        this.usersClient = usersClient;
    }

    // справочники для выпадающих списков
    private void addLookups(Model model) {
        model.addAttribute("users", usersClient.getAll());
    }

    @GetMapping
    public String list(@RequestParam(required = false) Integer searchId,
                       @RequestParam(required = false) String searchText,
                       Model model) {
        model.addAttribute("items", apiClient.search(searchId, searchText));
        model.addAttribute("item", new DogModel());
        model.addAttribute("searchId", searchId);
        model.addAttribute("searchText", searchText);
        addLookups(model);
        return "adminDogs";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("item") DogModel item,
                      BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("items", apiClient.getAll());
            addLookups(model);
            return "adminDogs";
        }
        apiClient.create(item);
        return "redirect:/admin/dogs";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        DogModel item = apiClient.getById(id);
        if (item == null) return "redirect:/admin/dogs";
        model.addAttribute("item", item);
        model.addAttribute("items", apiClient.getAll());
        addLookups(model);
        return "adminDogs";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("item") DogModel item,
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("items", apiClient.getAll());
            addLookups(model);
            return "adminDogs";
        }
        apiClient.update(item.getDogId(), item);
        return "redirect:/admin/dogs";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        apiClient.delete(id);
        return "redirect:/admin/dogs";
    }
}
