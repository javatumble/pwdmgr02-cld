package com.example.vault.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.vault.config.RootConfig;
import com.example.vault.model.Entry;
import com.example.vault.service.AuthService;
import com.example.vault.service.VaultService;
import com.example.vault.support.TestWebConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/** Drives the whole web layer (interceptors, controllers, services, H2 database) without a server. */
@SpringJUnitWebConfig(classes = {RootConfig.class, TestWebConfig.class})
@TestPropertySource(properties = {
    "db.driver=org.h2.Driver",
    "db.url=jdbc:h2:mem:vaultweb;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "db.username=sa",
    "db.password=",
    "app.password.min-length=8",
    "app.login.max-attempts=3"
})
@Transactional
class WebFlowTest {
    private static final String TOKEN = "test-token";

    @Autowired private WebApplicationContext wac;
    @Autowired private AuthService auth;
    @Autowired private VaultService vault;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(wac).build();
    }

    /** A session that is already logged in and already has a CSRF token. */
    private MockHttpSession loggedIn() {
        MockHttpSession s = new MockHttpSession();
        s.setAttribute(SessionKeys.USER, "admin");
        s.setAttribute(SessionKeys.CSRF, TOKEN);
        return s;
    }

    private static RequestPostProcessor client(String ip) {
        return (MockHttpServletRequest r) -> {
            r.setRemoteAddr(ip);
            return r;
        };
    }

    @Test
    @DisplayName("without a session every page redirects to /login")
    void protectedPages() throws Exception {
        mvc.perform(get("/entries")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/export")).andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("a POST without the CSRF token is refused with 403")
    void csrfRequired() throws Exception {
        mvc.perform(post("/entries").session(loggedIn()).param("title", "x")).andExpect(status().isForbidden());
        mvc.perform(post("/entries").session(loggedIn()).param("title", "x").param("_csrf", "wrong"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("first run: /login sends you to /setup, setup logs you in")
    void firstRunSetup() throws Exception {
        mvc.perform(get("/login")).andExpect(redirectedUrl("/setup"));
        MockHttpSession s = new MockHttpSession();
        s.setAttribute(SessionKeys.CSRF, TOKEN);
        mvc.perform(post("/setup").session(s).param("_csrf", TOKEN)
                .param("username", "admin").param("password", "longenough1").param("confirm", "different"))
                .andExpect(view().name("setup"))
                .andExpect(model().attributeExists("error"));
        mvc.perform(post("/setup").session(s).param("_csrf", TOKEN)
                .param("username", "admin").param("password", "longenough1").param("confirm", "longenough1"))
                .andExpect(redirectedUrl("/entries"));
        assertEquals(true, auth.isSetUp());
    }

    @Test
    @DisplayName("login: wrong password shows an error, right password redirects, repeated failures lock out")
    void loginAndLockout() throws Exception {
        auth.setUp("admin", "longenough1");
        MockHttpSession s = new MockHttpSession();
        s.setAttribute(SessionKeys.CSRF, TOKEN);

        mvc.perform(post("/login").session(s).with(client("10.0.0.1")).param("_csrf", TOKEN)
                .param("username", "admin").param("password", "nope"))
                .andExpect(view().name("login"))
                .andExpect(model().attribute("error", "Wrong username or password."));

        mvc.perform(post("/login").session(s).with(client("10.0.0.2")).param("_csrf", TOKEN)
                .param("username", "admin").param("password", "longenough1"))
                .andExpect(redirectedUrl("/entries"));

        for (int i = 0; i < 3; i++) {
            mvc.perform(post("/login").session(s).with(client("10.0.0.3")).param("_csrf", TOKEN)
                    .param("username", "admin").param("password", "bad"));
        }
        mvc.perform(post("/login").session(s).with(client("10.0.0.3")).param("_csrf", TOKEN)
                .param("username", "admin").param("password", "longenough1"))
                .andExpect(view().name("login"))
                .andExpect(model().attribute("error", containsString("Too many attempts")));
    }

    @Test
    @DisplayName("adding an entry: empty title shows the form again with an error, valid input is saved")
    void addEntry() throws Exception {
        mvc.perform(post("/entries").session(loggedIn()).param("_csrf", TOKEN).param("title", " "))
                .andExpect(status().isOk())
                .andExpect(view().name("entries/form"))
                .andExpect(model().attributeHasFieldErrors("entry", "title"));

        mvc.perform(post("/entries").session(loggedIn()).param("_csrf", TOKEN)
                .param("title", "My Bank").param("username", "me").param("password", "s3cret"))
                .andExpect(redirectedUrl("/entries"));

        Entry saved = vault.searchEntries("my bank", null).get(0);
        assertEquals("s3cret", saved.getPassword());
    }

    @Test
    @DisplayName("the list page shows saved entries and supports search")
    void listAndSearch() throws Exception {
        Entry e = new Entry();
        e.setTitle("Findable");
        vault.addEntry(e);
        mvc.perform(get("/entries").session(loggedIn()).param("q", "findable"))
                .andExpect(view().name("entries/list"))
                .andExpect(model().attribute("entries", org.hamcrest.Matchers.hasSize(1)));
    }

    @Test
    @DisplayName("edit and delete work, and an unknown id gives the 404 error page")
    void editDeleteAndNotFound() throws Exception {
        Entry e = new Entry();
        e.setTitle("Old");
        vault.addEntry(e);
        int id = vault.searchEntries("old", null).get(0).getId();

        mvc.perform(post("/entries/" + id).session(loggedIn()).param("_csrf", TOKEN).param("title", "New"))
                .andExpect(redirectedUrl("/entries/" + id));
        assertEquals("New", vault.getEntry(id).getTitle());

        mvc.perform(post("/entries/" + id + "/delete").session(loggedIn()).param("_csrf", TOKEN))
                .andExpect(redirectedUrl("/entries"));
        mvc.perform(get("/entries/" + id).session(loggedIn()))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/error"));
    }

    @Test
    @DisplayName("category names are checked and duplicates are reported")
    void categories() throws Exception {
        mvc.perform(post("/categories").session(loggedIn()).param("_csrf", TOKEN).param("name", "Banks"))
                .andExpect(redirectedUrl("/categories"));
        mvc.perform(post("/categories").session(loggedIn()).param("_csrf", TOKEN).param("name", "banks"))
                .andExpect(redirectedUrl("/categories"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .flash().attributeExists(SessionKeys.FLASH_ERROR));
        assertEquals(1, vault.listCategories().size());
    }

    @Test
    @DisplayName("import a CSV upload, then download it again as CSV and text")
    void importAndExport() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "in.csv", "text/csv",
                "Category,Title,URL,Username,Password\nBanks,Bank,https://b.example,me,pw\n".getBytes("UTF-8"));
        mvc.perform(multipart("/import").file(file).session(loggedIn()).param("_csrf", TOKEN))
                .andExpect(redirectedUrl("/transfer"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .flash().attributeExists("importResult"));
        assertEquals(1, vault.searchEntries(null, null).size());

        mvc.perform(get("/export").session(loggedIn()).param("format", "csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment; filename=\"vault-")))
                .andExpect(content().string(containsString("Banks,Bank,https://b.example,me,pw")));

        mvc.perform(get("/export").session(loggedIn()).param("format", "txt"))
                .andExpect(content().string(containsString("=== Banks ===")));
    }

    @Test
    @DisplayName("logout ends the session")
    void logout() throws Exception {
        MockHttpSession s = loggedIn();
        mvc.perform(post("/logout").session(s).param("_csrf", TOKEN)).andExpect(redirectedUrl("/login"));
        assertEquals(true, s.isInvalid());
    }
}
