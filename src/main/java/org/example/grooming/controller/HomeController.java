package org.example.grooming.controller;

import org.example.grooming.client.ProcedureApiClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ProcedureApiClient procedureClient;

    public HomeController(ProcedureApiClient procedureClient) {
        this.procedureClient = procedureClient;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("popular", procedureClient.getAll().stream().limit(3).toList());
        return "index";
    }
}
