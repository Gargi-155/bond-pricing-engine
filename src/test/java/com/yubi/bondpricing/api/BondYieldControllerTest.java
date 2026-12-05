package com.yubi.bondpricing.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BondYieldControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void calculatesYieldForValidRequest() throws Exception {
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
                    "targetDirtyPrice": 1018.8098710400490345786497867
                }
                """;

        MvcResult result = mockMvc.perform(
                        post("/api/v1/bonds/yield")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.settlementDate")
                        .value("2026-01-01"))
                .andExpect(jsonPath("$.targetDirtyPrice").exists())
                .andReturn();

        String responseBody = result.getResponse()
                .getContentAsString();

        Pattern pattern = Pattern.compile(
                "\"yieldToMaturity\"\\s*:\\s*([-+]?\\d+(?:\\.\\d+)?(?:[eE][-+]?\\d+)?)"
        );

        Matcher matcher = pattern.matcher(responseBody);

        assertTrue(
                matcher.find(),
                "Response does not contain yieldToMaturity"
        );

        BigDecimal calculatedYield = new BigDecimal(matcher.group(1));
        BigDecimal expectedYield = new BigDecimal("0.05");

        BigDecimal difference = calculatedYield
                .subtract(expectedYield)
                .abs();

        assertTrue(
                difference.compareTo(new BigDecimal("0.0000000001")) <= 0,
                "Expected yield to be approximately 5%, but was "
                        + calculatedYield
        );
    }

    @Test
    void rejectsNonPositiveTargetDirtyPrice() throws Exception {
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
                    "targetDirtyPrice": 0
                }
                """;

        mockMvc.perform(
                        post("/api/v1/bonds/yield")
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
                    "targetDirtyPrice": 1000
                }
                """;

        mockMvc.perform(
                        post("/api/v1/bonds/yield")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void rejectsRequestWithoutCouponConvention() throws Exception {
        String request = """
                {
                    "faceValue": 1000,
                    "couponRate": 0.06,
                    "issueDate": "2026-01-01",
                    "maturityDate": "2028-01-01",
                    "couponFrequency": "SEMIANNUAL",
                    "dayCountConvention": "THIRTY_360_US",
                    "settlementDate": "2026-01-01",
                    "targetDirtyPrice": 1000
                }
                """;

        mockMvc.perform(
                        post("/api/v1/bonds/yield")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }
}