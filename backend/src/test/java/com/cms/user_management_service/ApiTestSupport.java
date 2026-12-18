package com.cms.user_management_service;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.sql.DataSource;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Small helpers shared by the API tests. Each test creates its own users, so tests do not affect each other. */
final class ApiTestSupport {

    static final String PASSWORD = "Passw0rdOK";
    static final String FUTURE_DATE = "2999-01-01";

    private static final Pattern TOKEN = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"");

    private ApiTestSupport() { }

    static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    static String uniqueCode() {
        return "C" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    }

    static void register(MockMvc mvc, String email) throws Exception {
        String body = "{\"fullName\":\"Test User\",\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    static String login(MockMvc mvc, String email) throws Exception {
        String body = "{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}";
        String response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return first(TOKEN, response);
    }

    /** Registers a new user and returns a login token (the user is a PARTICIPANT). */
    static String participantToken(MockMvc mvc) throws Exception {
        String email = uniqueEmail();
        register(mvc, email);
        return login(mvc, email);
    }

    /**
     * Registers a new user, promotes it to ORGANISER directly in the test database
     * (the API deliberately has no way to do this) and returns a login token.
     */
    static String organiserToken(MockMvc mvc, DataSource dataSource) throws Exception {
        String email = uniqueEmail();
        register(mvc, email);
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement("UPDATE users SET role = 'ORGANISER' WHERE email = ?")) {
            statement.setString(1, email);
            statement.executeUpdate();
        }
        return login(mvc, email);
    }

    /** Creates a conference as the given organiser and returns its id. */
    static String createConference(MockMvc mvc, String organiserToken) throws Exception {
        String body = conferenceJson(uniqueCode(), "Test Conference", "Main Hall");
        String response = mvc.perform(post("/api/conferences")
                        .header("Authorization", "Bearer " + organiserToken)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return first(ID, response);
    }

    static String conferenceJson(String code, String title, String venue) {
        return "{\"code\":\"" + code + "\",\"title\":\"" + title + "\",\"description\":\"Open to all\","
                + "\"venue\":\"" + venue + "\",\"startDate\":\"" + FUTURE_DATE + "\"}";
    }

    private static String first(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        if (!matcher.find()) {
            throw new IllegalStateException("Pattern " + pattern + " not found in: " + text);
        }
        return matcher.group(1);
    }
}
