package com.mnjlabs.sclad.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The e-mail address book ("אנשי קשר למייל") through the REST API. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "admin", roles = "ADMIN")
class MailContactControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    @Test
    void addressCanBeAddedChangedAndDeleted() throws Exception {
        String created = mvc.perform(post("/api/v1/mail-contacts").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("name", "מזכירה", "email", " Office@Example.COM ",
                                "note", "משרד", "defaultSelected", true))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("office@example.com"))      // trimmed + lower case
                .andExpect(jsonPath("$.defaultSelected").value(true))
                .andExpect(jsonPath("$.active").value(true))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("id").asLong();

        // same address again (any case) → 409
        mvc.perform(post("/api/v1/mail-contacts").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("name", "Other", "email", "OFFICE@example.com"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("error.mailContact.exists"));

        mvc.perform(put("/api/v1/mail-contacts/{id}", id).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("name", "רינה - מזכירות", "email", "office@example.com",
                                "defaultSelected", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("רינה - מזכירות"))
                .andExpect(jsonPath("$.defaultSelected").value(false));

        mvc.perform(delete("/api/v1/mail-contacts/{id}", id).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/mail-contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", not(hasItem((int) id))));
        mvc.perform(delete("/api/v1/mail-contacts/{id}", id).with(csrf())).andExpect(status().isNotFound());
    }

    @Test
    void invalidAddressIsRejected() throws Exception {
        mvc.perform(post("/api/v1/mail-contacts").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("name", "X", "email", "not-an-address"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void clerksCanReadButNotChangeTheAddressBook() throws Exception {
        var clerk = user("clerk1").roles("CLERK");
        mvc.perform(get("/api/v1/mail-contacts").with(clerk)).andExpect(status().isOk());
        mvc.perform(post("/api/v1/mail-contacts").with(clerk).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("name", "X", "email", "x@example.com"))))
                .andExpect(status().isForbidden());
    }
}
