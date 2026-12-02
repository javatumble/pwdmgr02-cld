package com.example.vault.web;

import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/** Runs before every controller (except /login, /setup and static files): no session user means go to /login. */
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SessionKeys.USER) != null) {
            return true; // logged in: carry on to the controller
        }
        response.sendRedirect(request.getContextPath() + "/login");
        return false;     // stop here, the controller is never called
    }
}
