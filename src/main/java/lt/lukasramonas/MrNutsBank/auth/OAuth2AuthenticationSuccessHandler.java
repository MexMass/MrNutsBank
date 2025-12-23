package lt.lukasramonas.MrNutsBank.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lt.lukasramonas.MrNutsBank.service.TokenService;
import lt.lukasramonas.MrNutsBank.util.WebUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;

@Service
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Autowired
    TokenService tokenService;

    @Value("${custom.frontend.url}")
    String targetUrl;

    @Value("${custom.jwt.expiryMinutes}")
    private int jwtExpiryMinutes;

    @Value("${custom.refreshToken.expiryMinutes}")
    private int refreshTokenExpiryMinutes;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        Map<String, Object> tokens = tokenService.generateTokensForLogin(authentication);

        WebUtils.deleteCookie(request, response, "JSESSIONID");
        WebUtils.addCookie(response, "jwtToken", (String) tokens.get("jwtToken"), jwtExpiryMinutes);
        WebUtils.addCookie(response, "refreshToken", (String) tokens.get("refreshToken"), refreshTokenExpiryMinutes);

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}