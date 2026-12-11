package org.example.grooming.controller;

import org.example.grooming.client.GroomerApiClient;
import org.example.grooming.model.GroomerModel;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/** CRUD-страница "Грумеры" для админа и менеджера. Данные берём через API-клиент. */
@Controller
@RequestMapping("/admin/groomers")
public class GroomerController {

    private final GroomerApiClient apiClient;

    public GroomerController(GroomerApiClient apiClient) {
        this.apiClient = apiClient;
    }

    // справочники для выпадающих списков
    private void addLookups(Model model) {
        // справочники не нужны
    }

    @GetMapping
    public String list(@RequestParam(required = false) Integer searchId,
                       @RequestParam(required = false) String searchText,
                       Model model) {
        model.addAttribute("items", apiClient.search(searchId, searchText));
        model.addAttribute("item", new GroomerModel());
        model.addAttribute("searchId", searchId);
        model.addAttribute("searchText", searchText);
        addLookups(model);
        return "adminGroomers";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("item") GroomerModel item,
                      BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("items", apiClient.getAll());
            addLookups(model);
            return "adminGroomers";
        }
        apiClient.create(item);
        return "redirect:/admin/groomers";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        GroomerModel item = apiClient.getById(id);
        if (item == null) return "redirect:/admin/groomers";
        model.addAttribute("item", item);
        model.addAttribute("items", apiClient.getAll());
        addLookups(model);
        return "adminGroomers";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("item") GroomerModel item,
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("items", apiClient.getAll());
            addLookups(model);
            return "adminGroomers";
        }
        apiClient.update(item.getGroomerId(), item);
        return "redirect:/admin/groomers";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        apiClient.delete(id);
        return "redirect:/admin/groomers";
    }
}
