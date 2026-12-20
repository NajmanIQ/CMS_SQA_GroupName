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

/** Tests for US-03 (create conference) and US-04 (update conference). Names refer to TEST_CASES.md. */
@SpringBootTest
@AutoConfigureMockMvc
class ConferenceApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private DataSource dataSource;

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private static String updateJson(String venue, String description) {
        return "{\"title\":\"Test Conference\",\"description\":\"" + description + "\",\"venue\":\"" + venue
                + "\",\"startDate\":\"" + ApiTestSupport.FUTURE_DATE + "\"}";
    }

    // ---------- TC-03 ----------

    @Test
    void tc03_organiserCreatesConferenceAndCodeIsStoredInUpperCase() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        String code = ApiTestSupport.uniqueCode().toLowerCase();

        mvc.perform(post("/api/conferences").header("Authorization", bearer(organiser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ApiTestSupport.conferenceJson(code, "Annual Research Conference", "Main Hall")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Conference created successfully"))
                .andExpect(jsonPath("$.conference.code").value(code.toUpperCase()))
                .andExpect(jsonPath("$.conference.registrationOpen").value(true));
    }

    @Test
    void tc03_missingVenueAndTitleAreRejectedWithFieldErrors() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        String body = "{\"code\":\"" + ApiTestSupport.uniqueCode() + "\",\"title\":\"\",\"venue\":\"\","
                + "\"startDate\":\"" + ApiTestSupport.FUTURE_DATE + "\"}";

        mvc.perform(post("/api/conferences").header("Authorization", bearer(organiser))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.venue").exists());
    }

    @Test
    void tc03_startDateInThePastIsRejected() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        String body = "{\"code\":\"" + ApiTestSupport.uniqueCode() + "\",\"title\":\"Old\",\"venue\":\"Hall\","
                + "\"startDate\":\"2000-01-01\"}";

        mvc.perform(post("/api/conferences").header("Authorization", bearer(organiser))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.startDate").exists());
    }

    // ---------- TC-08 ----------

    @Test
    void tc08_duplicateConferenceCodeReturns409EvenWithDifferentCase() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        String code = ApiTestSupport.uniqueCode();

        mvc.perform(post("/api/conferences").header("Authorization", bearer(organiser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ApiTestSupport.conferenceJson(code, "First", "Hall A")))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/conferences").header("Authorization", bearer(organiser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ApiTestSupport.conferenceJson(code.toLowerCase(), "Second", "Hall B")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("DUPLICATE_CONFERENCE_CODE"));
    }

    // ---------- TC-09 ----------

    @Test
    void tc09_participantCannotCreateAConference() throws Exception {
        String participant = ApiTestSupport.participantToken(mvc);
        mvc.perform(post("/api/conferences").header("Authorization", bearer(participant))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ApiTestSupport.conferenceJson(ApiTestSupport.uniqueCode(), "Nope", "Hall")))
                .andExpect(status().isForbidden());
    }

    @Test
    void tc09_requestWithoutTokenReturns401() throws Exception {
        mvc.perform(post("/api/conferences").contentType(MediaType.APPLICATION_JSON)
                        .content(ApiTestSupport.conferenceJson(ApiTestSupport.uniqueCode(), "Nope", "Hall")))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/conferences")).andExpect(status().isUnauthorized());
    }

    @Test
    void tc09_participantCannotUpdateAConferenceAndItStaysUnchanged() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        String id = ApiTestSupport.createConference(mvc, organiser);
        String participant = ApiTestSupport.participantToken(mvc);

        mvc.perform(put("/api/conferences/" + id).header("Authorization", bearer(participant))
                        .contentType(MediaType.APPLICATION_JSON).content(updateJson("Hacked Hall", "Hacked")))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/conferences/" + id).header("Authorization", bearer(participant)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.venue").value("Main Hall"));
    }

    // ---------- TC-04 ----------

    @Test
    void tc04_organiserUpdatesDescriptionAndVenueAndTheChangeIsSaved() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        String id = ApiTestSupport.createConference(mvc, organiser);

        mvc.perform(put("/api/conferences/" + id).header("Authorization", bearer(organiser))
                        .contentType(MediaType.APPLICATION_JSON).content(updateJson("Hall B", "Updated description")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Conference updated successfully"));

        mvc.perform(get("/api/conferences/" + id).header("Authorization", bearer(organiser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.venue").value("Hall B"))
                .andExpect(jsonPath("$.description").value("Updated description"));
    }

    @Test
    void tc04_updateWithMissingVenueIsRejected() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        String id = ApiTestSupport.createConference(mvc, organiser);

        mvc.perform(put("/api/conferences/" + id).header("Authorization", bearer(organiser))
                        .contentType(MediaType.APPLICATION_JSON).content(updateJson("", "Something")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.venue").exists());
    }

    // BUG-03: updating a conference must not move its start date into the past.
    @Test
    void tc04_updateToAPastStartDateIsRejected() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        String id = ApiTestSupport.createConference(mvc, organiser);
        String body = "{\"title\":\"Moved\",\"venue\":\"Hall\",\"startDate\":\"2000-01-01\"}";

        mvc.perform(put("/api/conferences/" + id).header("Authorization", bearer(organiser))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.startDate").value("Start date cannot be in the past"));

        mvc.perform(get("/api/conferences/" + id).header("Authorization", bearer(organiser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startDate").value(ApiTestSupport.FUTURE_DATE));
    }

    @Test
    void tc04_updateKeepingTheSameStartDateStillWorks() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        String id = ApiTestSupport.createConference(mvc, organiser);
        String body = "{\"title\":\"Same date\",\"venue\":\"Hall\",\"startDate\":\""
                + ApiTestSupport.FUTURE_DATE + "\"}";

        mvc.perform(put("/api/conferences/" + id).header("Authorization", bearer(organiser))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
    }

    @Test
    void updatingAnUnknownConferenceReturns404() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        mvc.perform(put("/api/conferences/00000000-0000-0000-0000-000000000000")
                        .header("Authorization", bearer(organiser))
                        .contentType(MediaType.APPLICATION_JSON).content(updateJson("Hall", "x")))
                .andExpect(status().isNotFound());
    }

    @Test
    void anyLoggedInUserCanBrowseConferences() throws Exception {
        String organiser = ApiTestSupport.organiserToken(mvc, dataSource);
        ApiTestSupport.createConference(mvc, organiser);
        String participant = ApiTestSupport.participantToken(mvc);

        mvc.perform(get("/api/conferences").header("Authorization", bearer(participant)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
