package com.example.vault.web;

import com.example.vault.model.Entry;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

/** Checks the add/edit form. Errors are shown next to the fields by <form:errors>. */
@Component
public class EntryValidator implements Validator {

    @Override
    public boolean supports(Class<?> clazz) {
        return Entry.class.isAssignableFrom(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        Entry e = (Entry) target;
        if (e.getTitle() == null || e.getTitle().trim().isEmpty()) {
            errors.rejectValue("title", "required", "Enter a title.");
        } else if (e.getTitle().trim().length() > 255) {
            errors.rejectValue("title", "tooLong", "The title can have at most 255 characters.");
        }
        tooLong(errors, "url", e.getUrl(), 2048);
        tooLong(errors, "username", e.getUsername(), 255);
        tooLong(errors, "password", e.getPassword(), 512);
        tooLong(errors, "notes", e.getNotes(), 4000);
    }

    private void tooLong(Errors errors, String field, String value, int max) {
        if (value != null && value.length() > max) {
            errors.rejectValue(field, "tooLong", "At most " + max + " characters.");
        }
    }
}
