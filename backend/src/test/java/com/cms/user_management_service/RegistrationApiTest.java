package com.cms.user_management_service;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Tests for US-05 (register for a conference) and US-06 (no duplicates). Names refer to TEST_CASES.md. */
@SpringBootTest
@AutoConfigureMockMvc
class RegistrationApiTest {

    private static final String NO_SUCH_CONFERENCE = "00000000-0000-0000-0000-000000000000";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private DataSource dataSource;

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private String newOpenConference() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        return ApiTestSupport.createConference(mvc, organiser);
    }

    // ---------- TC-05 ----------

    @Test
    void tc05_participantRegistersForAnOpenConference() throws Exception {
        String conferenceId = newOpenConference();
        String participant = ApiTestSupport.participantToken(mvc);

        mvc.perform(post("/api/conferences/" + conferenceId + "/registrations")
                        .header("Authorization", bearer(participant)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Registration successful"))
                .andExpect(jsonPath("$.registration.conferenceId").value(conferenceId));

        mvc.perform(get("/api/registrations/me").header("Authorization", bearer(participant)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].conferenceId").value(conferenceId));
    }

    @Test
    void tc05_registeringWithoutLoginReturns401() throws Exception {
        String conferenceId = newOpenConference();
        mvc.perform(post("/api/conferences/" + conferenceId + "/registrations"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/registrations/me")).andExpect(status().isUnauthorized());
    }

    // ---------- TC-06 ----------

    @Test
    void tc06_registeringTwiceIsRejectedAndOnlyOneRecordExists() throws Exception {
        String conferenceId = newOpenConference();
        String participant = ApiTestSupport.participantToken(mvc);

        mvc.perform(post("/api/conferences/" + conferenceId + "/registrations")
                        .header("Authorization", bearer(participant)))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/conferences/" + conferenceId + "/registrations")
                        .header("Authorization", bearer(participant)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("DUPLICATE_REGISTRATION"))
                .andExpect(jsonPath("$.message").value("You are already registered for this conference"));

        mvc.perform(get("/api/registrations/me").header("Authorization", bearer(participant)))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void tc06_twoDifferentParticipantsCanRegisterForTheSameConference() throws Exception {
        String conferenceId = newOpenConference();
        String first = ApiTestSupport.participantToken(mvc);
        String second = ApiTestSupport.participantToken(mvc);

        mvc.perform(post("/api/conferences/" + conferenceId + "/registrations")
                        .header("Authorization", bearer(first)))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/conferences/" + conferenceId + "/registrations")
                        .header("Authorization", bearer(second)))
                .andExpect(status().isCreated());
    }

    // ---------- TC-10 ----------

    @Test
    void tc10_registrationForAClosedConferenceIsRejectedAndNothingIsSaved() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        String conferenceId = ApiTestSupport.createConference(mvc, organiser);
        String closeBody = "{\"title\":\"Test Conference\",\"description\":\"x\",\"venue\":\"Main Hall\","
                + "\"startDate\":\"" + ApiTestSupport.FUTURE_DATE + "\",\"registrationOpen\":false}";
        mvc.perform(put("/api/conferences/" + conferenceId).header("Authorization", bearer(organiser))
                        .contentType(MediaType.APPLICATION_JSON).content(closeBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conference.registrationOpen").value(false));

        String participant = ApiTestSupport.participantToken(mvc);
        mvc.perform(post("/api/conferences/" + conferenceId + "/registrations")
                        .header("Authorization", bearer(participant)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("REGISTRATION_CLOSED"));

        mvc.perform(get("/api/registrations/me").header("Authorization", bearer(participant)))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void tc10_registrationForANonExistentConferenceReturns404() throws Exception {
        String participant = ApiTestSupport.participantToken(mvc);
        mvc.perform(post("/api/conferences/" + NO_SUCH_CONFERENCE + "/registrations")
                        .header("Authorization", bearer(participant)))
                .andExpect(status().isNotFound());
    }
}
