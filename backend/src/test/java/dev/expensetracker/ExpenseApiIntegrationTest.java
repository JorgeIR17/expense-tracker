package dev.expensetracker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Prueba de extremo a extremo de la API REST.
 *
 * Usa H2 en modo PostgreSQL y aplica las mismas migraciones Flyway que producción.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ExpenseApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper mapper;

    /** Sin token, o con un token inválido, los endpoints protegidos responden 401. */
    @Test
    void protectedEndpointsRequireAuthentication() throws Exception {
        mvc.perform(get("/api/expenses")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/expenses").header("Authorization", "Bearer basura"))
                .andExpect(status().isUnauthorized());
    }

    /** El registro rechaza emails duplicados (409) y datos no válidos (400). */
    @Test
    void registerRejectsDuplicatedEmailAndInvalidData() throws Exception {
        String email = uniqueEmail();
        register(email);

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Ana", email, "password123")))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json("", "no-es-un-email", "corta")))
                .andExpect(status().isBadRequest());
    }

    /** El login con contraseña incorrecta responde 401. */
    @Test
    void loginWithWrongPasswordFails() throws Exception {
        String email = uniqueEmail();
        register(email);

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized());
    }

    /**
     * Recorre el ciclo completo: categorías por defecto, crear, listar con filtros, estadísticas,
     * protección de categorías con gastos y borrado.
     */
    @Test
    void expenseLifecycleAndStats() throws Exception {
        String token = register(uniqueEmail());

        JsonNode categories = read(mvc.perform(get("/api/categories").header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(categories).hasSize(5); // categorías por defecto
        long categoryId = categories.get(0).get("id").asLong();

        String body = "{\"description\":\"Compra semanal\",\"amount\":45.50,\"date\":\"2024-03-15\",\"categoryId\":"
                + categoryId + "}";
        JsonNode created = read(mvc.perform(post("/api/expenses").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        long expenseId = created.get("id").asLong();

        JsonNode page = read(mvc.perform(get("/api/expenses").param("from", "2024-03-01").param("to", "2024-03-31")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(page.get("content")).hasSize(1);
        assertThat(page.get("content").get(0).get("amount").decimalValue()).isEqualByComparingTo("45.50");

        JsonNode byCategory = read(mvc.perform(get("/api/stats/by-category").param("from", "2024-03-01")
                        .param("to", "2024-03-31").header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(byCategory).hasSize(1);
        assertThat(byCategory.get(0).get("total").decimalValue()).isEqualByComparingTo("45.50");

        JsonNode monthly = read(mvc.perform(get("/api/stats/monthly").param("year", "2024")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(monthly).hasSize(12);
        assertThat(monthly.get(2).get("total").decimalValue()).isEqualByComparingTo("45.50"); // marzo

        // No se puede borrar una categoría con gastos
        mvc.perform(delete("/api/categories/" + categoryId).header("Authorization", bearer(token)))
                .andExpect(status().isConflict());

        mvc.perform(delete("/api/expenses/" + expenseId).header("Authorization", bearer(token)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/expenses/" + expenseId).header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
    }

    /** Un usuario no puede ver gastos de otro ni usar sus categorías. */
    @Test
    void usersCannotAccessEachOthersData() throws Exception {
        String tokenA = register(uniqueEmail());
        String tokenB = register(uniqueEmail());

        JsonNode categoriesA = read(mvc.perform(get("/api/categories").header("Authorization", bearer(tokenA)))
                .andReturn().getResponse().getContentAsString());
        long categoryOfA = categoriesA.get(0).get("id").asLong();

        String body = "{\"description\":\"Privado\",\"amount\":10,\"date\":\"2024-03-15\",\"categoryId\":"
                + categoryOfA + "}";
        JsonNode created = read(mvc.perform(post("/api/expenses").header("Authorization", bearer(tokenA))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());

        // B no puede ver el gasto de A ni crear gastos en categorías de A
        mvc.perform(get("/api/expenses/" + created.get("id").asLong()).header("Authorization", bearer(tokenB)))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/expenses").header("Authorization", bearer(tokenB))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // ---- helpers ----

    /**
     * Registra un usuario y devuelve su token.
     *
     * @param email email del nuevo usuario
     * @return el token JWT
     * @throws Exception si falla la petición
     */
    private String register(String email) throws Exception {
        String response = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Ana", email, "password123")))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return read(response).get("token").asText();
    }

    /**
     * Construye el JSON de una petición de registro.
     *
     * @param name nombre
     * @param email email
     * @param password contraseña
     * @return el cuerpo JSON
     */
    private static String json(String name, String email, String password) {
        return "{\"name\":\"" + name + "\",\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    /** @return un email aleatorio para que los tests no interfieran entre sí */
    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    /**
     * @param token token JWT
     * @return el valor de la cabecera {@code Authorization}
     */
    private static String bearer(String token) {
        return "Bearer " + token;
    }

    /**
     * Interpreta una cadena como JSON.
     *
     * @param json texto JSON
     * @return el árbol JSON
     * @throws Exception si el texto no es JSON válido
     */
    private JsonNode read(String json) throws Exception {
        return mapper.readTree(json);
    }
}
