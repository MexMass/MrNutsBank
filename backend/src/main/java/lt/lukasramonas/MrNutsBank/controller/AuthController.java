package lt.lukasramonas.MrNutsBank.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lt.lukasramonas.MrNutsBank.dto.LoginDto;
import lt.lukasramonas.MrNutsBank.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     *
     * @param loginDto LoginDto in request body
     * @param response HttpServletResponse
     * @return 200 OK with jwtToken & refreshToken httpOnly cookies
     */
    @PostMapping("/login")
    public ResponseEntity<Void> login(@Valid @RequestBody LoginDto loginDto, HttpServletResponse response){
        authService.login(loginDto, response);
        return ResponseEntity.ok().build();
    }

    /**
     *
     * @param request HttpServletRequest with refreshToken as cookie
     * @param response HttpServletResponse
     * @return 200 OK with jwtToken & refreshToken httpOnly cookies
     */
    @PostMapping("/refresh")
    public ResponseEntity<Void> refresh(HttpServletRequest request, HttpServletResponse response){
        authService.refresh(request, response);
        return ResponseEntity.ok().build();
    }

    /**
     *
     * @param response HttpServletResponse
     * @param authentication Authentication
     * @return 200 OK after removing jwtToken & refreshToken httpOnly cookies
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response, Authentication authentication){
        authService.logout(response, authentication);
        return ResponseEntity.ok().build();
    }
}