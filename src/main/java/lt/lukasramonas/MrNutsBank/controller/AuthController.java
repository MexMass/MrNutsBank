package lt.lukasramonas.MrNutsBank.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lt.lukasramonas.MrNutsBank.dto.RefreshTokenDto;
import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    AuthService authService;

    /**
     *
     * @param userDto UserDto in request body
     * @return 200 OK with jwtToken & refreshToken in response body
     */
    @PostMapping("/login")
    public ResponseEntity<ResponseDto> login(@RequestBody UserDto userDto){
        return ResponseEntity.ok(authService.login(userDto));
    }

    /**
     *
     * @param userDto UserDto in request body
     * @param response HttpServletResponse
     * @return 200 OK with jwtToken & refreshToken httpOnly cookies
     */
    @PostMapping("/login/browser")
    public ResponseEntity<Void> loginBrowser(@RequestBody UserDto userDto, HttpServletResponse response){
        authService.loginBrowser(userDto, response);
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
}