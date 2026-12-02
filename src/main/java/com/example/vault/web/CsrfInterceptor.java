package com.example.vault.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Protects every POST against cross-site request forgery. Each session gets a random token; the pages put it in a
 * hidden field named _csrf, and a POST without the matching token is rejected with HTTP 403.
 */
public class CsrfInterceptor implements HandlerInterceptor {
    public static final String PARAM = "_csrf";
    private final SecureRandom random = new SecureRandom();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute(SessionKeys.CSRF);
        if (token == null) {
            byte[] bytes = new byte[24];
            random.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(SessionKeys.CSRF, token);
        }
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            String sent = request.getParameter(PARAM);
            boolean ok = sent != null && MessageDigest.isEqual(
                    sent.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8));
            if (!ok) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Your session expired or the form was invalid. Go back, reload the page and try again.");
                return false;
            }
        }
        return true;
    }
}
