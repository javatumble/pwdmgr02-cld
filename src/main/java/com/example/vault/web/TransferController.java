package com.example.vault.web;

import com.example.vault.model.ImportResult;
import com.example.vault.service.TransferService;
import com.example.vault.service.VaultException;
import com.example.vault.service.VaultService;
import com.example.vault.transfer.TransferFormat;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** The Import / Export page, the download link and the upload form. */
@Controller
public class TransferController {
    private final TransferService transfer;
    private final VaultService vault;

    public TransferController(TransferService transfer, VaultService vault) {
        this.transfer = transfer;
        this.vault = vault;
    }

    @GetMapping("/transfer")
    public String page(Model model) {
        model.addAttribute("categories", vault.listCategories());
        return "transfer/index";
    }

    /** Sends the file straight to the browser as a download (no JSP involved). */
    @GetMapping("/export")
    public void export(@RequestParam(defaultValue = "csv") String format,
                       @RequestParam(required = false) Integer category,
                       HttpServletResponse response) throws IOException {
        TransferFormat f = TransferFormat.of(format, "");
        String body = transfer.export(f, category);
        response.setContentType(f.getContentType() + ";charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"vault-" + LocalDate.now() + "." + f.getExtension() + "\"");
        response.setHeader("Cache-Control", "no-store");
        response.getOutputStream().write(("﻿" + body).getBytes(StandardCharsets.UTF_8));
    }

    @PostMapping("/import")
    public String importFile(@RequestParam(required = false) MultipartFile file,
                             @RequestParam(required = false) String pasted,
                             @RequestParam(defaultValue = "auto") String format,
                             @RequestParam(defaultValue = "false") boolean skipDuplicates,
                             RedirectAttributes flash) throws IOException {
        try {
            String text;
            if (file != null && !file.isEmpty()) {
                text = new String(file.getBytes(), StandardCharsets.UTF_8);
            } else if (pasted != null && !pasted.trim().isEmpty()) {
                text = pasted;
            } else {
                throw new VaultException("Choose a file or paste some text first.");
            }
            ImportResult result = transfer.importText(text, TransferFormat.of(format, text), skipDuplicates);
            flash.addFlashAttribute("importResult", result);
        } catch (VaultException ex) {
            flash.addFlashAttribute(SessionKeys.FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/transfer";
    }
}
