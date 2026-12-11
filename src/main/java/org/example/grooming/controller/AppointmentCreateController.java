package org.example.grooming.controller;

import org.example.grooming.client.*;
import org.example.grooming.model.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * ГЛАВНАЯ ФУНКЦИЯ САЙТА: онлайн-запись на груминг.
 * Проверяет время, занятость грумера, считает цену и создаёт запись через API.
 */
@Controller
public class AppointmentCreateController {

    private static final LocalTime OPEN = LocalTime.of(9, 0);     // салон открывается
    private static final LocalTime CLOSE = LocalTime.of(20, 0);   // салон закрывается
    private static final BigDecimal BIG_DOG_KG = new BigDecimal("25");
    private static final BigDecimal BIG_DOG_RATE = new BigDecimal("1.5");

    private final AppointmentApiClient appointmentClient;
    private final UserApiClient userClient;
    private final DogApiClient dogClient;
    private final GroomerApiClient groomerClient;
    private final ProcedureApiClient procedureClient;

    public AppointmentCreateController(AppointmentApiClient appointmentClient, UserApiClient userClient,
                                       DogApiClient dogClient, GroomerApiClient groomerClient,
                                       ProcedureApiClient procedureClient) {
        this.appointmentClient = appointmentClient;
        this.userClient = userClient;
        this.dogClient = dogClient;
        this.groomerClient = groomerClient;
        this.procedureClient = procedureClient;
    }

    @GetMapping("/appointment/create")
    public String form(@RequestParam Integer procedureId, Authentication auth, Model model) {
        ProcedureModel procedure = procedureClient.getById(procedureId);
        if (procedure == null) {
            return "redirect:/catalog";
        }
        UserModel user = userClient.getByUsername(auth.getName());
        List<DogModel> myDogs = dogClient.getAll().stream()
                .filter(d -> d.getOwner().getUserId().equals(user.getUserId()))
                .toList();

        model.addAttribute("procedure", procedure);
        model.addAttribute("dogs", myDogs);
        model.addAttribute("groomers", groomerClient.getAll());
        return "appointmentCreate";
    }

    @PostMapping("/appointment/create")
    public String create(@RequestParam Integer procedureId,
                         @RequestParam Integer dogId,
                         @RequestParam Integer groomerId,
                         @RequestParam String startDatetime,
                         @RequestParam(required = false) String customerComment,
                         Authentication auth,
                         RedirectAttributes ra) {

        String back = "redirect:/appointment/create?procedureId=" + procedureId;

        // 1. находим всё, что выбрал пользователь
        UserModel user = userClient.getByUsername(auth.getName());
        ProcedureModel procedure = procedureClient.getById(procedureId);
        DogModel dog = dogClient.getById(dogId);
        GroomerModel groomer = groomerClient.getById(groomerId);

        if (procedure == null || dog == null || groomer == null) {
            ra.addFlashAttribute("error", "Не удалось найти процедуру, собаку или грумера");
            return back;
        }
        if (!dog.getOwner().getUserId().equals(user.getUserId())) {
            ra.addFlashAttribute("error", "Это не ваша собака");
            return back;
        }

        // 2. проверяем время
        LocalDateTime start = parse(startDatetime);
        if (start == null) {
            ra.addFlashAttribute("error", "Некорректная дата и время");
            return back;
        }
        LocalDateTime end = start.plusMinutes(procedure.getDurationMinutes());

        if (start.isBefore(LocalDateTime.now())) {
            ra.addFlashAttribute("error", "Нельзя записаться на прошедшее время");
            return back;
        }
        boolean sameDay = start.toLocalDate().equals(end.toLocalDate());
        if (!sameDay || start.toLocalTime().isBefore(OPEN) || end.toLocalTime().isAfter(CLOSE)) {
            ra.addFlashAttribute("error", "Салон работает с 09:00 до 20:00, процедура должна закончиться до закрытия");
            return back;
        }

        // 3. проверяем, не занят ли грумер (пересечение интервалов времени)
        boolean busy = appointmentClient.getAll().stream()
                .filter(a -> a.getGroomer().getGroomerId().equals(groomerId))
                .filter(a -> !"cancelled".equals(a.getStatus()))
                .anyMatch(a -> a.getStartDatetime().isBefore(end) && start.isBefore(a.getEndDatetime()));
        if (busy) {
            ra.addFlashAttribute("error", "Грумер занят в это время. Выберите другое время или другого грумера");
            return back;
        }

        // 4. считаем цену: для крупных собак (от 25 кг) +50%
        BigDecimal total = procedure.getPrice();
        if (dog.getWeight().compareTo(BIG_DOG_KG) >= 0) {
            total = total.multiply(BIG_DOG_RATE).setScale(2, RoundingMode.HALF_UP);
        }

        // 5. создаём запись через API
        AppointmentModel appointment = new AppointmentModel();
        appointment.setUser(user);
        appointment.setDog(dog);
        appointment.setGroomer(groomer);
        appointment.setProcedure(procedure);
        appointment.setStartDatetime(start);
        appointment.setEndDatetime(end);
        appointment.setStatus("new");
        appointment.setTotalPrice(total);
        appointment.setCustomerComment(customerComment);
        appointmentClient.create(appointment);

        ra.addFlashAttribute("success", "Вы записаны! Стоимость: " + total + " ₽");
        return "redirect:/my/appointments";
    }

    private LocalDateTime parse(String text) {
        try {
            return LocalDateTime.parse(text);
        } catch (Exception e) {
            return null;
        }
    }
}
