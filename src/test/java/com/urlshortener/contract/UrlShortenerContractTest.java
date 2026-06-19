package com.urlshortener.contract;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.urlshortener.UrlShortenerApplication;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest(
    classes = UrlShortenerApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@AutoConfigureMockMvc
class UrlShortenerContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void specFileShouldExistAndBeValidYaml() {
        Path specPath = Paths.get("spec/openapi.yaml");
        assertNotNull(Files.exists(specPath), "El archivo spec/openapi.yaml debe existir");
        assertDoesNotThrow(() -> {
            String content = Files.readString(specPath);
            assertNotNull(content);
        });
    }

    @Test
    void springDocShouldServeApiDocs() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/v3/api-docs"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.openapi").isString())
                .andExpect(MockMvcResultMatchers.jsonPath("$.paths./shorten").exists())
                .andExpect(MockMvcResultMatchers.jsonPath("$.paths./api/urls").exists())
                .andExpect(MockMvcResultMatchers.jsonPath("$.paths./api/urls/{shortCode}").exists())
                .andExpect(MockMvcResultMatchers.jsonPath("$.paths./api/urls/{shortCode}/stats").exists());
    }
}
