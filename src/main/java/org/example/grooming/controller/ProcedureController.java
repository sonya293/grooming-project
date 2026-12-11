package org.example.grooming.controller;

import org.example.grooming.client.ProcedureApiClient;
import org.example.grooming.model.ProcedureModel;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/** CRUD-страница "Процедуры" для админа и менеджера. Данные берём через API-клиент. */
@Controller
@RequestMapping("/admin/procedures")
public class ProcedureController {

    private final ProcedureApiClient apiClient;

    public ProcedureController(ProcedureApiClient apiClient) {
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
        model.addAttribute("item", new ProcedureModel());
        model.addAttribute("searchId", searchId);
        model.addAttribute("searchText", searchText);
        addLookups(model);
        return "adminProcedures";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("item") ProcedureModel item,
                      BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("items", apiClient.getAll());
            addLookups(model);
            return "adminProcedures";
        }
        apiClient.create(item);
        return "redirect:/admin/procedures";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        ProcedureModel item = apiClient.getById(id);
        if (item == null) return "redirect:/admin/procedures";
        model.addAttribute("item", item);
        model.addAttribute("items", apiClient.getAll());
        addLookups(model);
        return "adminProcedures";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("item") ProcedureModel item,
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("items", apiClient.getAll());
            addLookups(model);
            return "adminProcedures";
        }
        apiClient.update(item.getProcedureId(), item);
        return "redirect:/admin/procedures";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        apiClient.delete(id);
        return "redirect:/admin/procedures";
    }
}
