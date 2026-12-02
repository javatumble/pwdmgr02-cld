package com.example.vault.web;

import com.example.vault.service.AuthService;
import com.example.vault.service.VaultException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Change the login password. */
@Controller
public class AccountController {
    private final AuthService auth;

    public AccountController(AuthService auth) {
        this.auth = auth;
    }

    @GetMapping("/account")
    public String page(Model model) {
        model.addAttribute("minLength", auth.getMinLength());
        return "account/index";
    }

    @PostMapping("/account/password")
    public String change(@RequestParam String current, @RequestParam String next,
                         @RequestParam String confirm, RedirectAttributes flash) {
        try {
            if (!next.equals(confirm)) {
                throw new VaultException("The two new passwords do not match.");
            }
            auth.changePassword(current, next);
            flash.addFlashAttribute(SessionKeys.FLASH_OK, "Password changed.");
        } catch (VaultException ex) {
            flash.addFlashAttribute(SessionKeys.FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/account";
    }
}
