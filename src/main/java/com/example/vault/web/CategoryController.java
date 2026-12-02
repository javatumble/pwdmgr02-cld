package com.example.vault.web;

import com.example.vault.service.VaultException;
import com.example.vault.service.VaultService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Manage categories. A VaultException (duplicate name...) becomes a message on the redirect target. */
@Controller
public class CategoryController {
    private final VaultService vault;

    public CategoryController(VaultService vault) {
        this.vault = vault;
    }

    @GetMapping("/categories")
    public String list(Model model) {
        model.addAttribute("categories", vault.listCategories());
        return "categories/list";
    }

    @PostMapping("/categories")
    public String add(@RequestParam String name, RedirectAttributes flash) {
        try {
            vault.addCategory(name);
            flash.addFlashAttribute(SessionKeys.FLASH_OK, "Category added.");
        } catch (VaultException ex) {
            flash.addFlashAttribute(SessionKeys.FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/categories";
    }

    @PostMapping("/categories/{id}/rename")
    public String rename(@PathVariable int id, @RequestParam String name, RedirectAttributes flash) {
        try {
            vault.renameCategory(id, name);
            flash.addFlashAttribute(SessionKeys.FLASH_OK, "Category renamed.");
        } catch (VaultException ex) {
            flash.addFlashAttribute(SessionKeys.FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String delete(@PathVariable int id, RedirectAttributes flash) {
        vault.deleteCategory(id);
        flash.addFlashAttribute(SessionKeys.FLASH_OK, "Category deleted. Its entries are now uncategorized.");
        return "redirect:/categories";
    }
}
