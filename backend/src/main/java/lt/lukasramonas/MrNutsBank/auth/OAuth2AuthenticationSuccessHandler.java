package lt.lukasramonas.MrNutsBank.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lt.lukasramonas.MrNutsBank.service.TokenService;
import lt.lukasramonas.MrNutsBank.util.WebUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;

@Service
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final TokenService tokenService;
    private final String targetUrl;
    private final int jwtExpiryMinutes;
    private final int refreshTokenExpiryMinutes;
    private final boolean cookiesSecure;

    public OAuth2AuthenticationSuccessHandler(TokenService tokenService,
                                              @Value("${custom.frontend.url}") String targetUrl,
                                              @Value("${custom.jwt.expiryMinutes}") int jwtExpiryMinutes,
                                              @Value("${custom.refreshToken.expiryMinutes}") int refreshTokenExpiryMinutes,
                                              @Value("${custom.cookies.secure}") boolean cookiesSecure) {
        this.tokenService = tokenService;
        this.targetUrl = targetUrl;
        this.jwtExpiryMinutes = jwtExpiryMinutes;
        this.refreshTokenExpiryMinutes = refreshTokenExpiryMinutes;
        this.cookiesSecure = cookiesSecure;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        Map<String, Object> tokens = tokenService.generateTokensForLogin(authentication);

        WebUtils.deleteCookie(response, "JSESSIONID");
        WebUtils.addCookie(response, "jwtToken", (String) tokens.get("jwtToken"), jwtExpiryMinutes, cookiesSecure);
        WebUtils.addCookie(response, "refreshToken", (String) tokens.get("refreshToken"), refreshTokenExpiryMinutes, cookiesSecure);

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}