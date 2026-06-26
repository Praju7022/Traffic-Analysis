package com.traffic.controller;

import com.traffic.dto.RegisterRequest;
import com.traffic.model.Role;
import com.traffic.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Self-registration form handler. Restricted to the USER role — ADMIN and
 * TRAFFIC_POLICE accounts are provisioned by an admin/seed.
 */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterRequest form,
                           BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Please correct the highlighted fields.");
            return "register";
        }
        if (userService.usernameExists(form.getUsername())) {
            model.addAttribute("error", "Username already taken.");
            return "register";
        }
        userService.register(form.getUsername(), form.getPassword(), form.getFullName(), Role.USER);
        return "redirect:/login?registered";
    }
}
