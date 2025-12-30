package lt.lukasramonas.MrNutsBank.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lt.lukasramonas.MrNutsBank.dto.RefreshTokenDto;
import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.service.TokenService;
import lt.lukasramonas.MrNutsBank.util.WebUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    TokenService tokenService;

    @Value("${custom.jwt.expiryMinutes}")
    private int jwtExpiryMinutes;

    @Value("${custom.refreshToken.expiryMinutes}")
    private int refreshTokenExpiryMinutes;

    /**
     *
     * @param userDto UserDto in request body
     * @return 200 OK with jwtToken & refreshToken in response body
     */
    @PostMapping("/login")
    public ResponseEntity<ResponseDto> login(@RequestBody UserDto userDto){
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(userDto.getUsername(), userDto.getPassword()));
        return ResponseEntity.ok(
                new ResponseDto(200, tokenService.generateTokensForLogin(authentication)));
    }

    /**
     *
     * @param userDto UserDto in request body
     * @param response HttpServletResponse
     * @return 200 OK with jwtToken & refreshToken httpOnly cookies
     */
    @PostMapping("/login/browser")
    public ResponseEntity<Void> login(@RequestBody UserDto userDto, HttpServletResponse response){
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(userDto.getUsername(), userDto.getPassword()));

        Map<String, Object> tokens = tokenService.generateTokensForLogin(authentication);

        WebUtils.deleteCookie(response, "JSESSIONID");
        WebUtils.addCookie(response, "jwtToken", (String) tokens.get("jwtToken"), jwtExpiryMinutes);
        WebUtils.addCookie(response, "refreshToken", (String) tokens.get("refreshToken"), refreshTokenExpiryMinutes);

        return ResponseEntity.ok().build();
    }

    /**
     *
     * @param refreshTokenDto RefreshTokenDto in request body
     * @return 200 OK with jwtToken & refreshToken in response body
     */
    @PostMapping("/refresh")
    public ResponseEntity<ResponseDto> refresh(@Valid @RequestBody RefreshTokenDto refreshTokenDto){
        return ResponseEntity.ok(
                new ResponseDto(200, tokenService.refreshToken(refreshTokenDto.getRefreshToken())));
    }

    /**
     *
     * @param request HttpServletRequest with refreshToken as cookie
     * @param response HttpServletResponse
     * @return 200 OK with jwtToken & refreshToken httpOnly cookies
     */
    @PostMapping("/refresh/browser")
    public ResponseEntity<Void> refresh(HttpServletRequest request, HttpServletResponse response){

        Cookie refreshToken = WebUtils.getCookie(request, "refreshToken").get();

        Map<String, Object> tokens = tokenService.refreshToken(refreshToken.getValue());

        WebUtils.deleteCookie(response, "JSESSIONID");
        WebUtils.deleteCookie(response, "jwtToken");
        WebUtils.addCookie(response, "jwtToken", (String) tokens.get("jwtToken"), jwtExpiryMinutes);
        WebUtils.addCookie(response, "refreshToken", (String) tokens.get("refreshToken"), refreshTokenExpiryMinutes);

        return ResponseEntity.ok().build();
    }
}