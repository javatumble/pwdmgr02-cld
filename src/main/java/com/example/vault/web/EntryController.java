package com.example.vault.web;

import com.example.vault.model.Entry;
import com.example.vault.service.VaultService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** List/search, view, add, edit and delete entries. */
@Controller
public class EntryController {
    private final VaultService vault;
    private final EntryValidator validator;

    public EntryController(VaultService vault, EntryValidator validator) {
        this.vault = vault;
        this.validator = validator;
    }

    /** Only the form object "entry" is checked by our validator. */
    @InitBinder("entry")
    void initBinder(WebDataBinder binder) {
        binder.setValidator(validator);
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/entries";
    }

    /** /entries?q=bank&category=3   (category=0 means uncategorized) */
    @GetMapping("/entries")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Integer category, Model model) {
        model.addAttribute("entries", vault.searchEntries(q, category));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("selectedCategory", category);
        return "entries/list";
    }

    @GetMapping("/entries/new")
    public String newForm(@RequestParam(required = false) Integer category, Model model) {
        Entry e = new Entry();
        e.setCategoryId(category != null && category > 0 ? category : null);
        model.addAttribute("entry", e);
        model.addAttribute("categories", vault.listCategories());
        model.addAttribute("formTitle", "Add entry");
        return "entries/form";
    }

    @PostMapping("/entries")
    public String create(@ModelAttribute("entry") @org.springframework.validation.annotation.Validated Entry entry,
                         BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("categories", vault.listCategories());
            model.addAttribute("formTitle", "Add entry");
            return "entries/form";
        }
        vault.addEntry(entry);
        flash.addFlashAttribute(SessionKeys.FLASH_OK, "Entry saved.");
        return "redirect:/entries";
    }

    @GetMapping("/entries/{id}")
    public String view(@PathVariable int id, Model model) {
        model.addAttribute("entry", vault.getEntry(id));
        return "entries/view";
    }

    @GetMapping("/entries/{id}/edit")
    public String editForm(@PathVariable int id, Model model) {
        model.addAttribute("entry", vault.getEntry(id));
        model.addAttribute("categories", vault.listCategories());
        model.addAttribute("formTitle", "Edit entry");
        return "entries/form";
    }

    @PostMapping("/entries/{id}")
    public String update(@PathVariable int id,
                         @ModelAttribute("entry") @org.springframework.validation.annotation.Validated Entry entry,
                         BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("categories", vault.listCategories());
            model.addAttribute("formTitle", "Edit entry");
            return "entries/form";
        }
        entry.setId(id); // the id comes from the URL, never from the form
        vault.updateEntry(entry);
        flash.addFlashAttribute(SessionKeys.FLASH_OK, "Entry updated.");
        return "redirect:/entries/" + id;
    }

    @PostMapping("/entries/{id}/delete")
    public String delete(@PathVariable int id, RedirectAttributes flash) {
        vault.deleteEntry(id);
        flash.addFlashAttribute(SessionKeys.FLASH_OK, "Entry deleted.");
        return "redirect:/entries";
    }
}
