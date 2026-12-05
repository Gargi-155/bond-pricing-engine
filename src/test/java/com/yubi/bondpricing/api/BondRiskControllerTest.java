package com.yubi.bondpricing.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BondRiskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void calculatesRiskMetricsForValidRequest() throws Exception {
        String request = """
                {
                    "faceValue": 1000,
                    "couponRate": 0.06,
                    "issueDate": "2026-01-01",
                    "maturityDate": "2028-01-01",
                    "couponFrequency": "SEMIANNUAL",
                    "dayCountConvention": "THIRTY_360_US",
                    "couponConvention": "FIXED_PERIODIC",
                    "settlementDate": "2026-01-01",
                    "marketYield": 0.05
                }
                """;

        mockMvc.perform(
                        post("/api/v1/bonds/risk")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.settlementDate")
                        .value("2026-01-01"))
                .andExpect(jsonPath("$.dirtyPrice").exists())
                .andExpect(jsonPath("$.macaulayDurationYears").exists())
                .andExpect(jsonPath("$.modifiedDurationYears").exists())
                .andExpect(jsonPath("$.dv01").exists())
                .andExpect(jsonPath("$.convexity").exists());
    }

    @Test
    void rejectsMarketYieldOfNegativeOneHundredPercent() throws Exception {
        String request = """
                {
                    "faceValue": 1000,
                    "couponRate": 0.06,
                    "issueDate": "2026-01-01",
                    "maturityDate": "2028-01-01",
                    "couponFrequency": "SEMIANNUAL",
                    "dayCountConvention": "THIRTY_360_US",
                    "couponConvention": "FIXED_PERIODIC",
                    "settlementDate": "2026-01-01",
                    "marketYield": -1
                }
                """;

        mockMvc.perform(
                        post("/api/v1/bonds/risk")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    void rejectsSettlementDateOnMaturity() throws Exception {
        String request = """
                {
                    "faceValue": 1000,
                    "couponRate": 0.06,
                    "issueDate": "2026-01-01",
                    "maturityDate": "2028-01-01",
                    "couponFrequency": "SEMIANNUAL",
                    "dayCountConvention": "THIRTY_360_US",
                    "couponConvention": "FIXED_PERIODIC",
                    "settlementDate": "2028-01-01",
                    "marketYield": 0.05
                }
                """;

        mockMvc.perform(
                        post("/api/v1/bonds/risk")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}