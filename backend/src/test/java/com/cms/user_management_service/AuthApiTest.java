package com.cms.user_management_service;

import static com.cms.user_management_service.ApiTestSupport.PASSWORD;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Tests for US-01 (register) and US-02 (login). Names refer to the cases in TEST_CASES.md. */
@SpringBootTest
@AutoConfigureMockMvc
class AuthApiTest {

    @Autowired
    private MockMvc mvc;

    private static String registerJson(String name, String email, String password) {
        return "{\"fullName\":\"" + name + "\",\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    private static String loginJson(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    // ---------- TC-01 ----------

    @Test
    void tc01_validRegistrationReturns201AndConfirmation() throws Exception {
        String email = "Mixed.Case-" + System.nanoTime() + "@Example.com";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("Aisha Rahman", email, PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Registration successful"))
                .andExpect(jsonPath("$.email").value(email.toLowerCase()));
    }

    @Test
    void tc01_registrationResponseNeverContainsThePassword() throws Exception {
        String body = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("Aisha", ApiTestSupport.uniqueEmail(), PASSWORD)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertFalse(body.contains(PASSWORD));
        org.junit.jupiter.api.Assertions.assertFalse(body.toLowerCase().contains("hash"));
    }

    // ---------- TC-07 ----------

    @Test
    void tc07_invalidDataReturns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("", "user@", "abc")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void tc07_duplicateEmailReturns409EvenWithDifferentCase() throws Exception {
        String email = ApiTestSupport.uniqueEmail();
        ApiTestSupport.register(mvc, email);
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("Other", email.toUpperCase(), PASSWORD)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("DUPLICATE_EMAIL"));
    }

    @Test
    void registerIgnoresARoleSentByTheClient() throws Exception {
        String email = ApiTestSupport.uniqueEmail();
        String body = "{\"fullName\":\"Eve\",\"email\":\"" + email + "\",\"password\":\"" + PASSWORD
                + "\",\"role\":\"ORGANISER\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        String token = ApiTestSupport.login(mvc, email);
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("PARTICIPANT"));
    }

    // ---------- TC-02 ----------

    @Test
    void tc02_validLoginGivesATokenThatOpensTheProfile() throws Exception {
        String email = ApiTestSupport.uniqueEmail();
        ApiTestSupport.register(mvc, email);
        String token = ApiTestSupport.login(mvc, email);

        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("PARTICIPANT"));
    }

    @Test
    void tc02_wrongPasswordAndUnknownEmailGiveTheSameMessage() throws Exception {
        String email = ApiTestSupport.uniqueEmail();
        ApiTestSupport.register(mvc, email);

        String wrongPassword = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(email, "WrongPass1")))
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();
        String unknownEmail = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("nobody-" + System.nanoTime() + "@example.com", "WrongPass1")))
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        org.junit.jupiter.api.Assertions.assertEquals(wrongPassword, unknownEmail);
        org.junit.jupiter.api.Assertions.assertFalse(wrongPassword.contains("WrongPass1"));
    }

    @Test
    void tc02_protectedEndpointWithoutValidTokenReturns401() throws Exception {
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    // BUG-01: logging out must end the session on the server.
    @Test
    void tc02_logoutEndsTheSessionOnTheServer() throws Exception {
        String token = ApiTestSupport.participantToken(mvc);

        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tc02_logoutWithoutAValidTokenStillReturns204() throws Exception {
        mvc.perform(post("/api/auth/logout")).andExpect(status().isNoContent());
        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isNoContent());
    }

    // BUG-02: repeated wrong passwords must lock the email for a while.
    @Test
    void tc02_fiveWrongPasswordsLockTheAccountEvenForTheCorrectPassword() throws Exception {
        String email = ApiTestSupport.uniqueEmail();
        ApiTestSupport.register(mvc, email);

        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson(email, "WrongPass" + i)))
                    .andExpect(status().isUnauthorized());
        }

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(email, PASSWORD)))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value("TOO_MANY_ATTEMPTS"));
    }

    @Test
    void tc02_aLockedAccountDoesNotAffectOtherUsers() throws Exception {
        String lockedEmail = ApiTestSupport.uniqueEmail();
        ApiTestSupport.register(mvc, lockedEmail);
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                    .content(loginJson(lockedEmail, "WrongPass" + i)));
        }

        String otherEmail = ApiTestSupport.uniqueEmail();
        ApiTestSupport.register(mvc, otherEmail);
        ApiTestSupport.login(mvc, otherEmail);   // fails the test if this returns anything but 200
    }

    @Test
    void tc02_fourWrongPasswordsThenTheCorrectOneStillWorks() throws Exception {
        String email = ApiTestSupport.uniqueEmail();
        ApiTestSupport.register(mvc, email);
        for (int i = 0; i < 4; i++) {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson(email, "WrongPass" + i)))
                    .andExpect(status().isUnauthorized());
        }
        ApiTestSupport.login(mvc, email);
    }
}
