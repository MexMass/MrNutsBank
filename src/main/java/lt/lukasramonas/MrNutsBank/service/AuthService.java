package lt.lukasramonas.MrNutsBank.service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lt.lukasramonas.MrNutsBank.dto.LoginDto;
import lt.lukasramonas.MrNutsBank.dto.RefreshTokenDto;
import lt.lukasramonas.MrNutsBank.dto.ResponseDto;
import lt.lukasramonas.MrNutsBank.util.WebUtils;
import lt.lukasramonas.MrNutsBank.util.exceptions.RefreshTokenNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    TokenService tokenService;

    @Value("${custom.jwt.expiryMinutes}")
    private int jwtExpiryMinutes;

    @Value("${custom.refreshToken.expiryMinutes}")
    private int refreshTokenExpiryMinutes;

    public ResponseDto login(LoginDto loginDto){
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(loginDto.getEmailOrUsername(), loginDto.getPassword()));
        return new ResponseDto(200, tokenService.generateTokensForLogin(authentication));
    }

    public void loginBrowser(LoginDto loginDto, HttpServletResponse response){
         Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginDto.getEmailOrUsername(), loginDto.getPassword()));
        doResponseCookies(response, tokenService.generateTokensForLogin(authentication));
    }

    public ResponseDto refresh(RefreshTokenDto refreshTokenDto){
        return new ResponseDto(200, tokenService.refreshToken(refreshTokenDto.getRefreshToken()));
    }

    public void refreshBrowser(HttpServletRequest request, HttpServletResponse response){
        Cookie refreshToken = WebUtils.getCookie(request, "refreshToken").orElseThrow(RefreshTokenNotFoundException::new);
        doResponseCookies(response, tokenService.refreshToken(refreshToken.getValue()));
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
        WebUtils.addCookie(response, "jwtToken", (String) tokens.get("jwtToken"), jwtExpiryMinutes);
        WebUtils.addCookie(response, "refreshToken", (String) tokens.get("refreshToken"), refreshTokenExpiryMinutes);
    }
}