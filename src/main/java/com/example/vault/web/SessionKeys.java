package com.example.vault.web;

/** Names of the values we keep in the HTTP session. */
public final class SessionKeys {
    public static final String USER = "loggedInUser";
    public static final String CSRF = "csrfToken";
    public static final String FLASH_OK = "flashOk";
    public static final String FLASH_ERROR = "flashError";

    private SessionKeys() { }
}
