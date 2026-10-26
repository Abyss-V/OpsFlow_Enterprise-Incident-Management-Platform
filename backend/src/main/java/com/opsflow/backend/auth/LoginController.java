package com.opsflow.backend.auth;


import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/auth")
public class LoginController {
    private final AuthenticationService authenticationService;

    public LoginController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    private String login(@Valid @RequestBody LoginRequest loginRequest)
    {
        return authenticationService.login(loginRequest);

    }
}
