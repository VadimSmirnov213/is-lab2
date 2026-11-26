package ru.itmo.citysystem;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CitySystemTest {
    private static final String SCHEMA = "test_" + UUID.randomUUID().toString().replace("-", "");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private JdbcTemplate jdbc;

    private String userToken;
    private String adminToken;

    @DynamicPropertySource
    static void databaseSchema(DynamicPropertyRegistry registry) {
        registry.add("DB_SCHEMA", () -> SCHEMA);
    }

    @BeforeAll
    void signIn() throws Exception {
        userToken = signIn("user");
        adminToken = signIn("admin");
    }

    @AfterAll
    void removeTestSchema() {
        jdbc.execute("DROP SCHEMA " + SCHEMA + " CASCADE");
    }

    @Test
    void rollsBackTheWholeBatchAndKeepsHistory() throws Exception {
        String existing = """
                {"name":"Existing city","coordinates":{"x":30,"y":10},"area":5,"population":10}
                """;
        upload("[" + existing + "]", userToken)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.addedCount").value(1));

        String first = """
                {"name":"Rolled back","coordinates":{"x":31,"y":11},"area":5,"population":10,
                 "governor":{"name":"Rolled back governor","age":25}}
                """;
        upload("[" + first + "," + existing + "]", adminToken)
                .andExpect(status().isConflict());

        mvc.perform(get("/api/imports").header("Authorization", adminToken))
                .andExpect(jsonPath("$.content[?(@.username == 'admin')].status").value("FAILED"));

        mvc.perform(get("/api/cities").param("name", "Rolled back").header("Authorization", userToken))
                .andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(get("/api/references/coordinates").header("Authorization", userToken))
                .andExpect(jsonPath("$[?(@.x == 31)]").isEmpty());
        mvc.perform(get("/api/references/humans").header("Authorization", userToken))
                .andExpect(jsonPath("$[?(@.name == 'Rolled back governor')]").isEmpty());
    }

    @Test
    void rejectsInvalidImportAndRestrictsItsHistory() throws Exception {
        upload("""
                [{"name":"Invalid coordinates","coordinates":{"x":50},"area":5,"population":10}]
                """, userToken)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Row 1: coordinates.y Coordinate Y is required"));

        upload("""
                [{"name":"Invalid area","coordinates":{"x":50,"y":5},"area":1.9,"population":10}]
                """, userToken)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Row 1: invalid value for area."));

        String history = "$.content[?(@.errorMessage == 'Row 1: coordinates.y Coordinate Y is required')]";
        mvc.perform(get("/api/imports").header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath(history).isNotEmpty());
        mvc.perform(get("/api/imports").header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath(history).isNotEmpty());
        String newUser = authenticate("/api/auth/register", "second-user", "test-password");
        mvc.perform(get("/api/imports").header("Authorization", newUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void editsCityWithGovernorAndRejectsStaleForm() throws Exception {
        String create = """
                {"name":"Editable city","coordinates":{"x":60,"y":5},"area":10,"population":10,
                 "governor":{"name":"Current governor","age":40}}
                """;
        JsonNode city = json.readTree(mvc.perform(post("/api/cities").header("Authorization", userToken)
                        .contentType("application/json").content(create))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());

        String update = """
                {"name":"Editable city","coordinateId":%d,"area":20,"population":10,"version":%d,
                 "governor":{"name":"Current governor","age":41}}
                """.formatted(city.at("/coordinates/id").asInt(), city.get("version").asLong());
        mvc.perform(put("/api/cities/{id}", city.get("id").asInt()).header("Authorization", userToken)
                        .contentType("application/json").content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.governor.age").value(41));
        mvc.perform(put("/api/cities/{id}", city.get("id").asInt()).header("Authorization", adminToken)
                        .contentType("application/json").content(update))
                .andExpect(status().isConflict());
    }

    private ResultActions upload(String payload, String token) throws Exception {
        var file = new MockMultipartFile("file", "cities.json", "application/json",
                payload.getBytes(StandardCharsets.UTF_8));
        return mvc.perform(multipart("/api/imports").file(file).header("Authorization", token));
    }

    private String signIn(String account) throws Exception {
        return authenticate("/api/auth/login", account, account);
    }

    private String authenticate(String path, String username, String password) throws Exception {
        String payload = """
                {"username":"%s","password":"%s"}
                """.formatted(username, password);
        String response = mvc.perform(post(path).contentType("application/json").content(payload))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(response).get("token").asText();
    }
}
