
package com.yubi.bondpricing.calculator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.MathContext;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DecimalMathReferenceTest {

    private static final MathContext CONTEXT =
            MathContext.DECIMAL128;

    private static final BigDecimal TOLERANCE =
            new BigDecimal("0.000000000001");

    @Test
    void matchesIndependentPowerReferences() {
        assertMatchesMathPow("1.05", "-0.25");
        assertMatchesMathPow("2", "0.5");
        assertMatchesMathPow("0.99", "-2.5");
        assertMatchesMathPow("1.125", "3.75");
        assertMatchesMathPow("0.75", "1.5");
        assertMatchesMathPow("1.25", "-1.75");
    }

    private void assertMatchesMathPow(
            String baseValue,
            String exponentValue
    ) {
        BigDecimal base = new BigDecimal(baseValue);
        BigDecimal exponent = new BigDecimal(exponentValue);

        BigDecimal actual = DecimalMath.pow(
                base,
                exponent,
                CONTEXT
        );

        double referenceValue = Math.pow(
                base.doubleValue(),
                exponent.doubleValue()
        );

        BigDecimal reference = BigDecimal.valueOf(referenceValue);

        BigDecimal difference = actual.subtract(reference).abs();

        assertTrue(
                difference.compareTo(TOLERANCE) < 0,
                () -> "DecimalMath.pow differs from Math.pow. "
                        + "Base: " + base
                        + ", exponent: " + exponent
                        + ", expected: " + reference
                        + ", actual: " + actual
                        + ", difference: " + difference
        );
    }
}
