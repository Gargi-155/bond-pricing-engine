
package com.yubi.bondpricing.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CouponFrequencyTest {

    @Test
    void shouldReturnCorrectPaymentsPerYear() {
        assertEquals(1, CouponFrequency.ANNUAL.getPaymentsPerYear());
        assertEquals(2, CouponFrequency.SEMIANNUAL.getPaymentsPerYear());
        assertEquals(4, CouponFrequency.QUARTERLY.getPaymentsPerYear());
    }
}
