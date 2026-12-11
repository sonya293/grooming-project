package org.example.grooming.controller;

import org.example.grooming.client.ReviewApiClient;
import org.example.grooming.client.UserApiClient;
import org.example.grooming.model.ReviewModel;
import org.example.grooming.model.UserModel;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.Set;

/** Отзывы: читать могут все, писать - вошедшие, удалять - админ/менеджер. */
@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewApiClient reviewClient;
    private final UserApiClient userClient;
    private final Validator validator;

    public ReviewController(ReviewApiClient reviewClient, UserApiClient userClient, Validator validator) {
        this.reviewClient = reviewClient;
        this.userClient = userClient;
        this.validator = validator;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("reviews", reviewClient.getAll().stream()
                .sorted(Comparator.comparing(ReviewModel::getCreatedAt).reversed())
                .toList());
        return "reviews";
    }

    @PostMapping("/add")
    public String add(@RequestParam Integer rating,
                      @RequestParam String reviewText,
                      Authentication auth,
                      RedirectAttributes ra) {
        UserModel user = userClient.getByUsername(auth.getName());

        ReviewModel review = new ReviewModel();
        review.setUser(user);
        review.setRating(rating);
        review.setReviewText(reviewText);

        // проверяем правила валидации вручную (автора мы подставили сами)
        Set<ConstraintViolation<ReviewModel>> errors = validator.validate(review);
        if (!errors.isEmpty()) {
            ra.addFlashAttribute("error", errors.iterator().next().getMessage());
            return "redirect:/reviews";
        }

        reviewClient.create(review);
        ra.addFlashAttribute("success", "Спасибо за отзыв!");
        return "redirect:/reviews";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        reviewClient.delete(id);
        return "redirect:/reviews";
    }
}
