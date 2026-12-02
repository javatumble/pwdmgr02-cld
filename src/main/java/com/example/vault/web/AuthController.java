package com.example.vault.web;

import com.example.vault.service.AuthService;
import com.example.vault.service.LoginAttemptTracker;
import com.example.vault.service.VaultException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Pages for first-time setup, login and logout. */
@Controller
public class AuthController {
    private final AuthService auth;
    private final LoginAttemptTracker attempts;

    public AuthController(AuthService auth, LoginAttemptTracker attempts) {
        this.auth = auth;
        this.attempts = attempts;
    }

    @GetMapping("/login")
    public String loginForm(HttpSession session, Model model) {
        if (!auth.isSetUp()) {
            return "redirect:/setup";
        }
        if (session.getAttribute(SessionKeys.USER) != null) {
            return "redirect:/entries";
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        HttpServletRequest request, Model model) {
        if (!auth.isSetUp()) {
            return "redirect:/setup";
        }
        String client = request.getRemoteAddr();
        if (attempts.isLocked(client)) {
            model.addAttribute("error", "Too many attempts. Try again in " + attempts.minutesLeft(client) + " minute(s).");
            return "login";
        }
        if (!auth.authenticate(username, password)) {
            attempts.recordFailure(client);
            model.addAttribute("error", "Wrong username or password.");
            model.addAttribute("username", username);
            return "login";
        }
        attempts.reset(client);
        request.changeSessionId(); // new session id after login blocks "session fixation"
        request.getSession().setAttribute(SessionKeys.USER, username.trim());
        return "redirect:/entries";
    }

    @GetMapping("/setup")
    public String setupForm() {
        return auth.isSetUp() ? "redirect:/login" : "setup";
    }

    @PostMapping("/setup")
    public String setup(@RequestParam String username, @RequestParam String password,
                        @RequestParam String confirm, HttpServletRequest request, Model model) {
        if (auth.isSetUp()) {
            return "redirect:/login";
        }
        try {
            if (!password.equals(confirm)) {
                throw new VaultException("The two passwords do not match.");
            }
            auth.setUp(username, password);
        } catch (VaultException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("username", username);
            return "setup";
        }
        request.changeSessionId();
        request.getSession().setAttribute(SessionKeys.USER, username.trim());
        return "redirect:/entries";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
