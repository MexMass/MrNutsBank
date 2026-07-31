package lt.lukasramonas.MrNutsBank.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lt.lukasramonas.MrNutsBank.dto.LoginDto;
import lt.lukasramonas.MrNutsBank.dto.RefreshTokenDto;
import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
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
     * @return 200 OK with jwtToken & refreshToken in response body
     */
    @PostMapping("/login")
    public ResponseEntity<ResponseDto> login(@Valid @RequestBody LoginDto loginDto){
        return ResponseEntity.ok(authService.login(loginDto));
    }

    /**
     *
     * @param loginDto LoginDto in request body
     * @param response HttpServletResponse
     * @return 200 OK with jwtToken & refreshToken httpOnly cookies
     */
    @PostMapping("/login/browser")
    public ResponseEntity<Void> loginBrowser(@Valid @RequestBody LoginDto loginDto, HttpServletResponse response){
        authService.loginBrowser(loginDto, response);
        return ResponseEntity.ok().build();
    }

    /**
     *
     * @param refreshTokenDto RefreshTokenDto in request body
     * @return 200 OK with jwtToken & refreshToken in response body
     */
    @PostMapping("/refresh")
    public ResponseEntity<ResponseDto> refresh(@Valid @RequestBody RefreshTokenDto refreshTokenDto){
        return ResponseEntity.ok(authService.refresh(refreshTokenDto));
    }

    /**
     *
     * @param request HttpServletRequest with refreshToken as cookie
     * @param response HttpServletResponse
     * @return 200 OK with jwtToken & refreshToken httpOnly cookies
     */
    @PostMapping("/refresh/browser")
    public ResponseEntity<Void> refreshBrowser(HttpServletRequest request, HttpServletResponse response){
        authService.refreshBrowser(request, response);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout/browser")
    public ResponseEntity<Void> logoutBrowser(HttpServletResponse response, Authentication authentication){
        if (authentication == null)
            return ResponseEntity.badRequest().build();
        else {
            authService.logoutBrowser(response, (String) authentication.getPrincipal());
            return ResponseEntity.ok().build();
        }
    }
}