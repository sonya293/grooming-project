package org.example.grooming.controller;

import org.example.grooming.client.AppointmentApiClient;
import org.example.grooming.client.UserApiClient;
import org.example.grooming.client.DogApiClient;
import org.example.grooming.client.GroomerApiClient;
import org.example.grooming.client.ProcedureApiClient;
import org.example.grooming.model.AppointmentModel;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/** CRUD-страница "Записи на груминг" для админа и менеджера. Данные берём через API-клиент. */
@Controller
@RequestMapping("/admin/appointments")
public class AppointmentController {

    private final AppointmentApiClient apiClient;
    private final UserApiClient usersClient;
    private final DogApiClient dogsClient;
    private final GroomerApiClient groomersClient;
    private final ProcedureApiClient proceduresClient;

    public AppointmentController(AppointmentApiClient apiClient, UserApiClient usersClient, DogApiClient dogsClient, GroomerApiClient groomersClient, ProcedureApiClient proceduresClient) {
        this.apiClient = apiClient;
        this.usersClient = usersClient;
        this.dogsClient = dogsClient;
        this.groomersClient = groomersClient;
        this.proceduresClient = proceduresClient;
    }

    // справочники для выпадающих списков
    private void addLookups(Model model) {
        model.addAttribute("users", usersClient.getAll());
        model.addAttribute("dogs", dogsClient.getAll());
        model.addAttribute("groomers", groomersClient.getAll());
        model.addAttribute("procedures", proceduresClient.getAll());
    }

    @GetMapping
    public String list(@RequestParam(required = false) Integer searchId,
                       @RequestParam(required = false) String searchText,
                       Model model) {
        model.addAttribute("items", apiClient.search(searchId, searchText));
        model.addAttribute("item", new AppointmentModel());
        model.addAttribute("searchId", searchId);
        model.addAttribute("searchText", searchText);
        addLookups(model);
        return "adminAppointments";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("item") AppointmentModel item,
                      BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("items", apiClient.getAll());
            addLookups(model);
            return "adminAppointments";
        }
        apiClient.create(item);
        return "redirect:/admin/appointments";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        AppointmentModel item = apiClient.getById(id);
        if (item == null) return "redirect:/admin/appointments";
        model.addAttribute("item", item);
        model.addAttribute("items", apiClient.getAll());
        addLookups(model);
        return "adminAppointments";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("item") AppointmentModel item,
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("items", apiClient.getAll());
            addLookups(model);
            return "adminAppointments";
        }
        apiClient.update(item.getAppointmentId(), item);
        return "redirect:/admin/appointments";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        apiClient.delete(id);
        return "redirect:/admin/appointments";
    }
}
