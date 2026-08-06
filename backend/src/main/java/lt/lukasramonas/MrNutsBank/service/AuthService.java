package lt.lukasramonas.MrNutsBank.service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lt.lukasramonas.MrNutsBank.dto.LoginDto;
import lt.lukasramonas.MrNutsBank.dto.RefreshTokenDto;
import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import lt.lukasramonas.MrNutsBank.util.WebUtils;
import lt.lukasramonas.MrNutsBank.util.exceptions.RefreshTokenNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Transactional
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final int jwtExpiryMinutes;
    private final int refreshTokenExpiryMinutes;
    private final boolean cookiesSecure;

    public AuthService(AuthenticationManager authenticationManager,
                       TokenService tokenService,
                       @Value("${custom.jwt.expiryMinutes}") int jwtExpiryMinutes,
                       @Value("${custom.refreshToken.expiryMinutes}") int refreshTokenExpiryMinutes,
                       @Value("${custom.cookies.secure}") boolean cookiesSecure) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.jwtExpiryMinutes = jwtExpiryMinutes;
        this.refreshTokenExpiryMinutes = refreshTokenExpiryMinutes;
        this.cookiesSecure = cookiesSecure;
    }

    public ResponseDto login(LoginDto loginDto){
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword()));
        return new ResponseDto(200, tokenService.generateTokensForLogin(authentication));
    }

    public void loginBrowser(LoginDto loginDto, HttpServletResponse response){
         Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword()));
        doResponseCookies(response, tokenService.generateTokensForLogin(authentication));
    }

    public ResponseDto refresh(RefreshTokenDto refreshTokenDto){
        return new ResponseDto(200, tokenService.refreshToken(refreshTokenDto.getRefreshToken()));
    }

    public void refreshBrowser(HttpServletRequest request, HttpServletResponse response){
        Cookie refreshToken = WebUtils.getCookie(request, "refreshToken").orElseThrow(RefreshTokenNotFoundException::new);
        doResponseCookies(response, tokenService.refreshToken(refreshToken.getValue()));
    }

    public void logoutBrowser(HttpServletResponse response, Authentication authentication) {
        if(authentication != null)
            tokenService.deleteRefreshTokenByEmail((String) authentication.getPrincipal());
        removeAuthCookies(response);
    }

    private void removeAuthCookies(HttpServletResponse response){
        WebUtils.deleteCookie(response, "jwtToken");
        WebUtils.deleteCookie(response, "refreshToken");
    }

    /**
     * Remove SessionID & previous jwtToken.
     * Add jwtToken & refreshToken as cookies to response
     * @param response HttpServletResponse
     * @param tokens Map with jwtToken & refreshToken
     */
    private void doResponseCookies(HttpServletResponse response, Map<String, Object> tokens){
        WebUtils.deleteCookie(response, "JSESSIONID");
        WebUtils.deleteCookie(response, "jwtToken");
        WebUtils.addCookie(response, "jwtToken", (String) tokens.get("jwtToken"), jwtExpiryMinutes, cookiesSecure);
        WebUtils.addCookie(response, "refreshToken", (String) tokens.get("refreshToken"), refreshTokenExpiryMinutes, cookiesSecure);
    }
}