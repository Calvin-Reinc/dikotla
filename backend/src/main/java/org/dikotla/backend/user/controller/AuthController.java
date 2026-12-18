package org.dikotla.backend.user.controller;

//import com.yourproject.dikotla.dto.AuthResponse;
//import com.yourproject.dikotla.dto.LoginRequest;
//import com.yourproject.dikotla.dto.RegisterRequest;
//import com.yourproject.dikotla.service.AuthService;


import jakarta.validation.Valid;
import org.dikotla.backend.user.dto.AuthResponse;
import org.dikotla.backend.user.dto.LoginRequest;
import org.dikotla.backend.user.dto.RegisterRequest;
import org.dikotla.backend.user.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
