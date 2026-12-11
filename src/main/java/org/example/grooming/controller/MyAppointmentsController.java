package org.example.grooming.controller;

import org.example.grooming.client.AppointmentApiClient;
import org.example.grooming.client.UserApiClient;
import org.example.grooming.model.AppointmentModel;
import org.example.grooming.model.UserModel;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

/** Личный кабинет: мои записи и отмена записи. */
@Controller
public class MyAppointmentsController {

    private final AppointmentApiClient appointmentClient;
    private final UserApiClient userClient;

    public MyAppointmentsController(AppointmentApiClient appointmentClient, UserApiClient userClient) {
        this.appointmentClient = appointmentClient;
        this.userClient = userClient;
    }

    @GetMapping("/my/appointments")
    public String list(Authentication auth, Model model) {
        UserModel user = userClient.getByUsername(auth.getName());
        List<AppointmentModel> mine = appointmentClient.getAll().stream()
                .filter(a -> a.getUser().getUserId().equals(user.getUserId()))
                .sorted(Comparator.comparing(AppointmentModel::getStartDatetime).reversed())
                .toList();
        model.addAttribute("appointments", mine);
        return "myAppointments";
    }

    @PostMapping("/my/appointments/{id}/cancel")
    public String cancel(@PathVariable Integer id, Authentication auth, RedirectAttributes ra) {
        UserModel user = userClient.getByUsername(auth.getName());
        AppointmentModel appointment = appointmentClient.getById(id);

        if (appointment == null || !appointment.getUser().getUserId().equals(user.getUserId())) {
            ra.addFlashAttribute("error", "Это не ваша запись");
            return "redirect:/my/appointments";
        }
        String status = appointment.getStatus();
        if ("cancelled".equals(status) || "completed".equals(status)) {
            ra.addFlashAttribute("error", "Эту запись нельзя отменить");
            return "redirect:/my/appointments";
        }

        appointment.setStatus("cancelled");
        appointmentClient.update(id, appointment);
        ra.addFlashAttribute("success", "Запись #" + id + " отменена");
        return "redirect:/my/appointments";
    }
}
