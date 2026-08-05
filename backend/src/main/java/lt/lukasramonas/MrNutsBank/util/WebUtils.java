package lt.lukasramonas.MrNutsBank.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Optional;

public class WebUtils {

    // Fetch a cookie from a request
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

    public static void addCookie(HttpServletResponse response, String cookieKey, String cookieValue, int expiryMinutes, boolean secured) {
        String secureFlag;

        if(secured)
            secureFlag = "Secure;";
        else
            secureFlag = "";

        response.addHeader(
                "Set-Cookie",
                cookieKey + "=" + cookieValue +  "; " +
                        "Max-Age="+ expiryMinutes * 60 + "; " +
                        "Path=" + getCorrectPath(cookieKey) + "; " +
                        "HttpOnly; " +
                        secureFlag);
    }

    public static void deleteCookie(HttpServletResponse response, String cookieKey) {
        Cookie cookie = new Cookie(cookieKey, "");
        cookie.setPath(getCorrectPath(cookieKey));
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    private static String getCorrectPath(String cookieKey){
        String path;
        if (cookieKey.equals("refreshToken")) {
            path = "/api/v1/auth/refresh/browser";
        } else {
            path = "/";
        }
        return path;
    }
}