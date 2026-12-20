package com.example.student;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Интеграционные тесты: поднимается всё приложение (безопасность, контроллеры,
 * сервисы, JPA и миграции Flyway) на встроенной базе H2, запросы отправляются через MockMvc.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    /** Выполняет вход и возвращает заголовок "Bearer <токен>". */
    private String login(String email, String password) throws Exception {
        String json = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.split("\"token\":\"")[1].split("\"")[0];
    }

    @Test
    void loginReturnsTokenAndRoles() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@example.com\",\"password\":\"admin\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyString())))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_ADMIN"));
    }

    @Test
    void wrongPasswordDoesNotGiveToken() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@example.com\",\"password\":\"wrong\"}"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void emptyEmailGivesValidationMessage() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"\",\"password\":\"admin\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Email обязателен")));
    }

    @Test
    void requestWithoutTokenIsRejected() throws Exception {
        mvc.perform(get("/api/v1/student")).andExpect(status().isForbidden());
    }

    @Test
    void teacherSeesStudentsFromMigration() throws Exception {
        mvc.perform(get("/api/v1/student").header("Authorization", login("teacher@example.com", "teacher")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount", greaterThanOrEqualTo(5)))
                .andExpect(jsonPath("$.response[*].surname", hasItem("Ivanov")));
    }

    @Test
    void teacherCannotAddStudent() throws Exception {
        mvc.perform(post("/api/v1/student/save").header("Authorization", login("teacher@example.com", "teacher"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\",\"surname\":\"Y\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminAddsUpdatesAndDeletesStudent() throws Exception {
        String admin = login("admin@example.com", "admin");
        String json = mvc.perform(post("/api/v1/student/save").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Анна\",\"surname\":\"Петрова\",\"phone_number\":\"123\",\"email\":\"a@mail.ru\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String id = json.split("\"id\":")[1].split(",")[0];

        mvc.perform(put("/api/v1/student/" + id).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@mail.ru\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/student/" + id).header("Authorization", admin))
                .andExpect(jsonPath("$.email").value("new@mail.ru"))
                .andExpect(jsonPath("$.phoneNumber").value("123"));

        mvc.perform(delete("/api/v1/student/" + id).header("Authorization", admin)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/student/" + id).header("Authorization", admin))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404));
    }

    @Test
    void onlySuperAdminManagesUsers() throws Exception {
        mvc.perform(get("/api/v1/users").header("Authorization", login("admin@example.com", "admin")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/users").header("Authorization", login("superadmin@example.com", "superAdmin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount", greaterThanOrEqualTo(3)));
    }

    @Test
    void duplicateUserEmailGivesReadableError() throws Exception {
        mvc.perform(post("/api/v1/users/save").header("Authorization", login("superadmin@example.com", "superAdmin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@example.com\",\"password\":\"x\",\"roles\":[\"ADMIN\"]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Пользователь с таким email уже существует"));
    }

    @Test
    void swaggerDescriptionIsAvailableWithoutLogin() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Fun Student - REST API"))
                .andExpect(jsonPath("$.paths['/api/v1/student']").exists());
    }
}
