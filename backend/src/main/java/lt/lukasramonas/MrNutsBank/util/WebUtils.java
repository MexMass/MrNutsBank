package lt.lukasramonas.MrNutsBank.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Optional;

public class WebUtils {

    // Fetches a cookie from the request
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
        String path;
        if (cookieKey.equals("refreshToken")) {
            path = "/v1/auth/refresh";
        } else {
            path = "/";
        }
        response.addHeader("Set-Cookie", cookieKey + "=" + cookieValue +  "; Max-Age="+ expiryMinutes * 60 + "; Path=" + path + "; HttpOnly;");
    }

    public static void deleteCookie(HttpServletResponse response, String cookieKey) {
        Cookie cookie = new Cookie(cookieKey, "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}