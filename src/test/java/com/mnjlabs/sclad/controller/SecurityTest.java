package com.mnjlabs.sclad.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityTest {

    private static final String LOGIN = "/api/auth/login";

    @Autowired
    private MockMvc mvc;

    @Test
    void apiNeedsSignInAndAnswersJsonInTheRequestLanguage() throws Exception {
        mvc.perform(get("/api/v1/tally-reports").header("Accept-Language", "en"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("error.auth.required"))
                .andExpect(jsonPath("$.detail").value("Please sign in"));
    }

    @Test
    void appShellIsPublicSoThePwaCanShowTheLoginScreen() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk());
        mvc.perform(get("/sw.js")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void meIsEmptyWhenSignedOut() throws Exception {
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isNoContent());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post(LOGIN).with(csrf()).header("Accept-Language", "ru").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"nope-nope\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Неверное имя пользователя или пароль"));
    }

    @Test
    void loginWithoutCsrfTokenIsRefused() throws Exception {
        mvc.perform(post(LOGIN).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"test-admin-pass\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void bootstrapAdminCanSignInUseTheApiAndSignOut() throws Exception {
        MockHttpSession session = (MockHttpSession) mvc.perform(post(LOGIN).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ADMIN\",\"password\":\"test-admin-pass\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn().getRequest().getSession(false);

        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/tally-reports").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/users").session(session)).andExpect(status().isOk());

        mvc.perform(post("/api/auth/logout").with(csrf()).session(session)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/tally-reports").session(session)).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "clerk1", roles = "CLERK")
    void clerkCannotManageUsers() throws Exception {
        mvc.perform(get("/api/v1/users").header("Accept-Language", "he"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("אין לך הרשאה לפעולה זו"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCreatesAClerkWhoCanThenSignIn() throws Exception {
        mvc.perform(post("/api/v1/users").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"Moshe\",\"fullName\":\"משה כהן\",\"role\":\"CLERK\",\"password\":\"warehouse-1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("moshe"));

        mvc.perform(post("/api/v1/users").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"moshe\",\"fullName\":\"x\",\"role\":\"CLERK\",\"password\":\"warehouse-1\"}"))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/v1/users").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"short\",\"fullName\":\"x\",\"role\":\"CLERK\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());

        mvc.perform(post(LOGIN).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"moshe\",\"password\":\"warehouse-1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("CLERK"));
    }
}
