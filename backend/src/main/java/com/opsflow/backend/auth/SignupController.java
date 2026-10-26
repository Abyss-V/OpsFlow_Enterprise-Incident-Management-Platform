package com.opsflow.backend.auth;

import com.opsflow.backend.user.UserAccount;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/auth")
public class SignupController {
    private final AuthenticationService authenticationService;

    public SignupController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }
    @PostMapping("/signup")
    public AuthResponse signup(@Valid @RequestBody SignupRequest signupRequest)
    {
        UserAccount user = authenticationService.signup(signupRequest);
        return new AuthResponse(user.getName(),user.getEmail(),user.getWorkspace() != null ?user.getWorkspace().getId():null,user.getRole());
    }
}
