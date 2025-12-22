package lt.lukasramonas.MrNutsBank.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;

import java.util.Optional;

public class WebUtils {

    public static Optional<Cookie> getCookie(HttpServletRequest request, String cookieKey) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(cookieKey)) {
                    return Optional.of(cookie);
                }
            }
        }
        return Optional.empty();
    }

    public static void addCookie(HttpServletResponse response, String cookieKey, String cookieValue, int expiryMinutes) {
        Cookie cookie = new Cookie(cookieKey, cookieValue);
        if (cookieKey.equals("refreshToken")) {
            cookie.setPath("/api/v1/auth");
        } else {
            cookie.setPath("/");
        }
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setMaxAge(expiryMinutes * 60);
        response.addCookie(cookie);
    }

    public static void deleteCookie(HttpServletRequest request, HttpServletResponse response, String cookieKey) {
        Cookie cookie = new Cookie(cookieKey, "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}