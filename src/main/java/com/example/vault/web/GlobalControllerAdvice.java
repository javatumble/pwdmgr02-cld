package com.example.vault.web;

import com.example.vault.model.Category;
import com.example.vault.service.NotFoundException;
import com.example.vault.service.VaultService;
import java.util.Collections;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/** Things every page needs (the sidebar) and one place that turns exceptions into error pages. */
@ControllerAdvice
public class GlobalControllerAdvice {
    private final VaultService vault;

    public GlobalControllerAdvice(VaultService vault) {
        this.vault = vault;
    }

    /** Added to the model of every controller method, so sidebar.jsp can list the categories. */
    @ModelAttribute("sidebarCategories")
    public List<Category> sidebarCategories(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(SessionKeys.USER) == null) {
            return Collections.emptyList(); // not logged in: no database call, nothing to show
        }
        return vault.listCategories();
    }

    @ExceptionHandler(NotFoundException.class)
    public String notFound(NotFoundException ex, Model model, javax.servlet.http.HttpServletResponse response) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        model.addAttribute("errorTitle", "Not found");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error/error";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tooBig(Model model, javax.servlet.http.HttpServletResponse response) {
        response.setStatus(HttpStatus.PAYLOAD_TOO_LARGE.value());
        model.addAttribute("errorTitle", "File too large");
        model.addAttribute("errorMessage", "The file is larger than 2 MB. Split it into smaller files.");
        return "error/error";
    }

    @ExceptionHandler(Exception.class)
    public String unexpected(Exception ex, Model model, javax.servlet.http.HttpServletResponse response)
            throws Exception {
        // Spring's own web errors (405 wrong method, 400 bad parameter...) keep their normal status codes.
        if (ex instanceof ServletException || ex instanceof TypeMismatchException || ex instanceof BindException) {
            throw ex;
        }
        ex.printStackTrace(); // goes to the server log; the user only sees a generic message
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("errorTitle", "Something went wrong");
        model.addAttribute("errorMessage", "An unexpected error happened. Check the server log for details.");
        return "error/error";
    }
}
