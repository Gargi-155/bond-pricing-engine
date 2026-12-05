
package com.yubi.bondpricing.calculator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.MathContext;

import static org.junit.jupiter.api.Assertions.*;

class DecimalMathTest {

    private static final MathContext CONTEXT =
            MathContext.DECIMAL128;

    @Test
    void calculatesFractionalPower() {
        assertClose(
                new BigDecimal("0.9878765"),
                DecimalMath.pow(
                        new BigDecimal("1.05"),
                        new BigDecimal("-0.25"),
                        CONTEXT
                ),
                new BigDecimal("0.000001")
        );
    }

    @Test
    void calculatesIntegerPower() {
        BigDecimal result = DecimalMath.pow(
                new BigDecimal("1.05"),
                new BigDecimal("2"),
                CONTEXT
        );

        assertEquals(0, result.compareTo(new BigDecimal("1.1025")));
    }

    @Test
    void calculatesZeroExponent() {
        BigDecimal result = DecimalMath.pow(
                new BigDecimal("1.05"),
                BigDecimal.ZERO,
                CONTEXT
        );

        assertEquals(0, result.compareTo(BigDecimal.ONE));
    }

    @Test
    void calculatesPositiveFractionalPower() {
        assertClose(
                new BigDecimal("1.4142135623730950488"),
                DecimalMath.pow(
                        new BigDecimal("2"),
                        new BigDecimal("0.5"),
                        CONTEXT
                ),
                new BigDecimal("0.000000000000000001")
        );
    }

    @Test
    void calculatesNegativeFractionalPower() {
        assertClose(
                new BigDecimal("0.7071067811865475244"),
                DecimalMath.pow(
                        new BigDecimal("2"),
                        new BigDecimal("-0.5"),
                        CONTEXT
                ),
                new BigDecimal("0.000000000000000001")
        );
    }

    @Test
    void handlesVeryLargeBase() {
        BigDecimal result = DecimalMath.pow(
                new BigDecimal("1E+100"),
                new BigDecimal("0.5"),
                CONTEXT
        );

        assertEquals(0, result.compareTo(new BigDecimal("1E+50")));
    }

    @Test
    void handlesVerySmallBase() {
        BigDecimal result = DecimalMath.pow(
                new BigDecimal("1E-100"),
                new BigDecimal("0.5"),
                CONTEXT
        );

        assertEquals(0, result.compareTo(new BigDecimal("1E-50")));
    }

    @Test
    void handlesBaseCloseToOne() {
        assertMatchesDoubleReference(
                new BigDecimal("1.0001"),
                new BigDecimal("-25")
        );
    }

    @Test
    void handlesLargePositiveExponent() {
        assertMatchesDoubleReference(
                new BigDecimal("1.05"),
                new BigDecimal("30")
        );
    }

    @Test
    void handlesLargeNegativeExponent() {
        assertMatchesDoubleReference(
                new BigDecimal("1.05"),
                new BigDecimal("-30")
        );
    }

    @Test
    void handlesSmallFractionalExponent() {
        assertMatchesDoubleReference(
                new BigDecimal("1.025"),
                new BigDecimal("0.125")
        );
    }

    @Test
    void positiveAndNegativeExponentsAreApproximatelyInverse() {
        BigDecimal base = new BigDecimal("1.0375");
        BigDecimal exponent = new BigDecimal("12.5");

        BigDecimal positiveResult =
                DecimalMath.pow(base, exponent, CONTEXT);

        BigDecimal negativeResult =
                DecimalMath.pow(base, exponent.negate(), CONTEXT);

        BigDecimal product = positiveResult.multiply(
                negativeResult,
                CONTEXT
        );

        assertClose(
                BigDecimal.ONE,
                product,
                new BigDecimal("1E-30")
        );
    }

    @Test
    void repeatedCalculationsProduceConsistentResults() {
        BigDecimal base = new BigDecimal("1.04");
        BigDecimal exponent = new BigDecimal("-7.25");

        BigDecimal first = DecimalMath.pow(base, exponent, CONTEXT);
        BigDecimal second = DecimalMath.pow(base, exponent, CONTEXT);

        assertEquals(0, first.compareTo(second));
    }

    @Test
    void rejectsZeroBase() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DecimalMath.pow(
                        BigDecimal.ZERO,
                        new BigDecimal("0.5"),
                        CONTEXT
                )
        );
    }

    @Test
    void rejectsNegativeBase() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DecimalMath.pow(
                        new BigDecimal("-2"),
                        new BigDecimal("0.5"),
                        CONTEXT
                )
        );
    }

    @Test
    void rejectsNullBase() {
        assertThrows(
                NullPointerException.class,
                () -> DecimalMath.pow(null, BigDecimal.ONE, CONTEXT)
        );
    }

    @Test
    void rejectsNullExponent() {
        assertThrows(
                NullPointerException.class,
                () -> DecimalMath.pow(BigDecimal.ONE, null, CONTEXT)
        );
    }

    @Test
    void rejectsNullMathContext() {
        assertThrows(
                NullPointerException.class,
                () -> DecimalMath.pow(
                        BigDecimal.ONE,
                        BigDecimal.ONE,
                        null
                )
        );
    }

    @Test
    void supportsPrecisionGreaterThanFortyDigits() {
        MathContext highPrecisionContext = new MathContext(50);

        BigDecimal result = DecimalMath.pow(
                new BigDecimal("2"),
                new BigDecimal("0.5"),
                highPrecisionContext
        );

        BigDecimal expected = new BigDecimal(
                "1.4142135623730950488016887242096980785696718753769"
        );

        assertClose(
                expected,
                result,
                new BigDecimal("1E-48")
        );
    }

    @Test
    void rejectsUnlimitedPrecisionContext() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DecimalMath.pow(
                        new BigDecimal("2"),
                        new BigDecimal("0.5"),
                        MathContext.UNLIMITED
                )
        );
    }

    private void assertMatchesDoubleReference(
            BigDecimal base,
            BigDecimal exponent
    ) {
        double expectedValue = Math.pow(
                base.doubleValue(),
                exponent.doubleValue()
        );

        BigDecimal expected = BigDecimal.valueOf(expectedValue);
        BigDecimal actual = DecimalMath.pow(base, exponent, CONTEXT);

        assertClose(
                expected,
                actual,
                new BigDecimal("1E-13")
        );
    }

    private void assertClose(
            BigDecimal expected,
            BigDecimal actual,
            BigDecimal tolerance
    ) {
        assertTrue(
                expected.subtract(actual).abs()
                        .compareTo(tolerance) < 0,
                () -> "Expected " + expected + " but got " + actual
        );
    }
}
