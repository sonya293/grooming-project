package org.example.grooming.controller;

import org.example.grooming.client.GroomerApiClient;
import org.example.grooming.client.ProcedureApiClient;
import org.example.grooming.model.ProcedureModel;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Публичный каталог: услуги (с поиском и фильтром по категории) и грумеры. */
@Controller
public class CatalogController {

    private final ProcedureApiClient procedureClient;
    private final GroomerApiClient groomerClient;

    public CatalogController(ProcedureApiClient procedureClient, GroomerApiClient groomerClient) {
        this.procedureClient = procedureClient;
        this.groomerClient = groomerClient;
    }

    @GetMapping("/catalog")
    public String catalog(@RequestParam(required = false) String category,
                          @RequestParam(required = false) String searchText,
                          Model model) {

        List<ProcedureModel> procedures = procedureClient.search(null, searchText);
        if (category != null && !category.isBlank()) {
            procedures = procedures.stream()
                    .filter(p -> p.getCategory().equals(category))
                    .toList();
        }

        List<String> categories = procedureClient.getAll().stream()
                .map(ProcedureModel::getCategory)
                .distinct()
                .sorted()
                .toList();

        model.addAttribute("procedures", procedures);
        model.addAttribute("categories", categories);
        model.addAttribute("groomers", groomerClient.getAll());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("searchText", searchText);
        return "catalog";
    }
}
