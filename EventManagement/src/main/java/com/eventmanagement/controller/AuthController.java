package com.eventmanagement.controller;

import com.eventmanagement.model.Role;
import com.eventmanagement.model.User;
import com.eventmanagement.service.EmailService;
import com.eventmanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.ResponseEntity;

import com.eventmanagement.security.JwtUtil;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private EmailService emailService;

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {

        model.addAttribute("user", new User());

        long adminCount = userService.countAdmins();

        model.addAttribute("adminLimitReached", adminCount >= 4);
        model.addAttribute("roles", Role.values());

        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model) {

        if (user.getRole() == Role.ADMIN && userService.countAdmins() >= 4) {
            model.addAttribute("error", "Admin limit reached (Max 4 admins allowed)");
            return "auth/register";
        }

        if (user.getRole() == Role.ADMIN) {
            user.setDepartment(null);
        }

        userService.registerUser(user);

        emailService.sendEmail(
                user.getEmail(),
                "Registration Successful - EventHub",
                "Hello " + user.getName() + ",\n\n" +
                "You have successfully registered in EventHub.\n\n" +
                "Role: " + user.getRole() + "\n\n" +
                "Thank you!"
        );

        model.addAttribute("success", "Registration successful! Please login.");
        return "auth/login";
    }    
    @PostMapping("/api/auth/login")
    @ResponseBody
    public ResponseEntity<?> jwtLogin(@RequestParam String email,
                                      @RequestParam String password) {

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );

            String token = jwtUtil.generateToken(email);

            return ResponseEntity.ok().body(token);

        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }
}
