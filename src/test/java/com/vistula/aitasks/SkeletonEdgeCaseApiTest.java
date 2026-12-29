package com.vistula.aitasks;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SkeletonEdgeCaseApiTest extends ApiTestSupport {

    @Test
    void protectedEndpointsRejectMissingOrMalformedBearerHeader() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/me").header("Authorization", "Token abc"))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/categories")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/categories").header("Authorization", "Bearer "))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        String auth = registerAndGetAuth();

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-valid-json"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/tasks")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anotherUserCannotMutateTaskOrSubtasks() throws Exception {
        String ownerAuth = registerAndGetAuth();
        String otherAuth = registerAndGetAuth();

        long taskId = createTask(ownerAuth, "{\"title\":\"Original\",\"subtasks\":[\"Step 1\"]}");
        MvcResult getResult = mvc.perform(get("/api/tasks/" + taskId).header("Authorization", ownerAuth))
                .andExpect(status().isOk())
                .andReturn();
        Number subtaskId = JsonPath.read(getResult.getResponse().getContentAsString(), "$.subtasks[0].id");

        mvc.perform(put("/api/tasks/" + taskId)
                        .header("Authorization", otherAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hijacked\",\"priority\":\"HIGH\"}"))
                .andExpect(status().isNotFound());

        mvc.perform(patch("/api/tasks/" + taskId + "/status")
                        .header("Authorization", otherAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isNotFound());

        mvc.perform(post("/api/tasks/" + taskId + "/subtasks")
                        .header("Authorization", otherAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Injected\"}"))
                .andExpect(status().isNotFound());

        mvc.perform(patch("/api/tasks/" + taskId + "/subtasks/" + subtaskId)
                        .header("Authorization", otherAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"done\":true}"))
                .andExpect(status().isNotFound());

        mvc.perform(delete("/api/tasks/" + taskId + "/subtasks/" + subtaskId)
                        .header("Authorization", otherAuth))
                .andExpect(status().isNotFound());

        // Owner's task and subtask remain untouched
        mvc.perform(get("/api/tasks/" + taskId).header("Authorization", ownerAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Original"))
                .andExpect(jsonPath("$.subtasks", hasSize(1)))
                .andExpect(jsonPath("$.subtasks[0].done").value(false));
    }

    @Test
    void invalidStatusAndMissingTaskIdsReturnExpectedErrors() throws Exception {
        String auth = registerAndGetAuth();
        long taskId = createTask(auth, "{\"title\":\"Check status\"}");

        mvc.perform(patch("/api/tasks/" + taskId + "/status")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INVALID_STATUS\"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(delete("/api/tasks/999999").header("Authorization", auth))
                .andExpect(status().isNotFound());

        mvc.perform(post("/api/tasks/999999/subtasks")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Orphan\"}"))
                .andExpect(status().isNotFound());
    }
}
