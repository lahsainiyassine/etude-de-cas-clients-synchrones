package ma.sync.voiture;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.cloud.consul.enabled=false"})
@AutoConfigureMockMvc
class ServiceVoitureApplicationTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnCarForClient() throws Exception {
        mockMvc.perform(get("/api/cars/byClient/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marque").value("Toyota"));
    }
}
