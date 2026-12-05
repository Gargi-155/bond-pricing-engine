
package com.yubi.bondpricing.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.closeTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DemandElasticityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void estimatesDemandForValidRequest() throws Exception {
        String request = """
                {
                    "referencePrice": 100,
                    "proposedPrice": 110,
                    "referenceDemand": 1000,
                    "elasticity": -1
                }
                """;

        mockMvc.perform(
                        post("/api/v1/bonds/demand-elasticity")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.referenceDemand").value(1000))
                .andExpect(jsonPath("$.estimatedDemand")
                        .value(closeTo(909.0909090909, 0.000001), Double.class))
                .andExpect(jsonPath("$.percentageChange")
                        .value(closeTo(-0.0909090909, 0.000001), Double.class));
    }

    @Test
    void returnsUnchangedDemandWhenPriceDoesNotChange() throws Exception {
        String request = """
                {
                    "referencePrice": 100,
                    "proposedPrice": 100,
                    "referenceDemand": 1000,
                    "elasticity": -1
                }
                """;

        mockMvc.perform(
                        post("/api/v1/bonds/demand-elasticity")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimatedDemand").value(1000))
                .andExpect(jsonPath("$.percentageChange").value(0));
    }

    @Test
    void rejectsZeroReferencePrice() throws Exception {
        String request = """
                {
                    "referencePrice": 0,
                    "proposedPrice": 110,
                    "referenceDemand": 1000,
                    "elasticity": -1
                }
                """;

        mockMvc.perform(
                        post("/api/v1/bonds/demand-elasticity")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    void rejectsPositiveElasticity() throws Exception {
        String request = """
                {
                    "referencePrice": 100,
                    "proposedPrice": 110,
                    "referenceDemand": 1000,
                    "elasticity": 1
                }
                """;

        mockMvc.perform(
                        post("/api/v1/bonds/demand-elasticity")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }
}
