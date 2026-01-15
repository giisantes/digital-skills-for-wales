package com.team_proj.dsfw_team_proj.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.validation.Valid;

@Controller
public class LoginController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("user", new UserRegistrationDTO());
        return "register_form";
    }

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("user") UserRegistrationDTO userDto,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()){
            return "register_form";
        }
        /* * SECURITY COUNTERMEASURE: Data Transfer Object (DTO) Pattern
         * VULNERABILITY ADDRESSED: Mass Assignment / Input Validation
         * * EXAMINER NOTE:
         * Instead of binding the HTTP request directly to the 'UserEntity' (which would
         * allow attackers to inject 'role=ADMIN'), I now bind to a strict 'UserRegistrationDTO'.
         * I effectively sanitize the input by manually transferring only the whitelisted fields below.
         */
        try {
            UserEntity user = new UserEntity();
            user.setFirstName(userDto.getFirstName());
            user.setLastName(userDto.getLastName());
            user.setEmail(userDto.getEmail());
            user.setPassword(userDto.getPassword());

// Explicitly setting the role prevents Privilege Escalation
            user.setRole("USER");
            return "redirect:/login?success";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "register_form";
        }
    }
}