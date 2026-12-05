
package com.yubi.bondpricing.calculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Objects;

public final class DecimalMath {

    private static final BigDecimal TWO = BigDecimal.valueOf(2);
    private static final BigDecimal ONE = BigDecimal.ONE;
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal HALF = new BigDecimal("0.5");
    private static final BigDecimal LOG_LOWER_BOUND = new BigDecimal("0.9");
    private static final BigDecimal LOG_UPPER_BOUND = new BigDecimal("1.1");

    private static final int GUARD_DIGITS = 10;
    private static final int MAX_ITERATIONS = 10_000;
    private static final int MAX_RANGE_REDUCTIONS = 1_024;
    private static final long MAX_INTEGER_EXPONENT = 999_999_999L;

    private DecimalMath() {
    }

    public static BigDecimal pow(
            BigDecimal base,
            BigDecimal exponent,
            MathContext context
    ) {
        Objects.requireNonNull(base, "Base cannot be null");
        Objects.requireNonNull(exponent, "Exponent cannot be null");
        Objects.requireNonNull(context, "Math context cannot be null");

        if (base.compareTo(ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Base must be greater than zero"
            );
        }

        if (context.getPrecision() == 0) {
            throw new IllegalArgumentException(
                    "A finite precision MathContext is required"
            );
        }

        if (exponent.compareTo(ZERO) == 0) {
            return ONE.round(context);
        }

        MathContext workingContext = new MathContext(
                Math.addExact(context.getPrecision(), GUARD_DIGITS),
                RoundingMode.HALF_EVEN
        );

        BigDecimal integerResult = calculateIntegerPower(
                base,
                exponent,
                workingContext
        );

        if (integerResult != null) {
            return integerResult.round(context);
        }

        BigDecimal tolerance = BigDecimal.ONE.scaleByPowerOfTen(
                -(workingContext.getPrecision() - 5)
        );

        BigDecimal logarithm = log(base, workingContext, tolerance);

        BigDecimal product = logarithm.multiply(
                exponent,
                workingContext
        );

        return exp(product, workingContext, tolerance).round(context);
    }

    private static BigDecimal calculateIntegerPower(
            BigDecimal base,
            BigDecimal exponent,
            MathContext context
    ) {
        int integerExponent;

        try {
            integerExponent = exponent.intValueExact();
        } catch (ArithmeticException exception) {
            return null;
        }

        long absoluteExponent = Math.abs((long) integerExponent);

        if (absoluteExponent > MAX_INTEGER_EXPONENT) {
            return null;
        }

        BigDecimal result = base.pow(
                (int) absoluteExponent,
                context
        );

        if (integerExponent < 0) {
            return ONE.divide(result, context);
        }

        return result;
    }

    private static BigDecimal log(
            BigDecimal value,
            MathContext context,
            BigDecimal tolerance
    ) {
        BigDecimal normalized = value;
        int squareRootCount = 0;

        while (normalized.compareTo(LOG_UPPER_BOUND) > 0
                || normalized.compareTo(LOG_LOWER_BOUND) < 0) {

            if (squareRootCount >= MAX_RANGE_REDUCTIONS) {
                throw new ArithmeticException(
                        "Logarithm normalization limit exceeded"
                );
            }

            normalized = sqrt(normalized, context, tolerance);
            squareRootCount++;
        }

        BigDecimal z = normalized.subtract(ONE)
                .divide(normalized.add(ONE), context);

        BigDecimal zSquared = z.multiply(z, context);
        BigDecimal term = z;
        BigDecimal sum = ZERO;

        boolean converged = false;

        for (int index = 1; index <= MAX_ITERATIONS; index += 2) {
            BigDecimal contribution = term.divide(
                    BigDecimal.valueOf(index),
                    context
            );

            sum = sum.add(contribution, context);

            if (contribution.abs().compareTo(tolerance) < 0) {
                converged = true;
                break;
            }

            term = term.multiply(zSquared, context);
        }

        if (!converged) {
            throw new ArithmeticException(
                    "Logarithm calculation did not converge"
            );
        }

        BigDecimal result = sum.multiply(TWO, context);

        if (squareRootCount > 0) {
            BigDecimal scaleFactor = TWO.pow(
                    squareRootCount,
                    context
            );

            result = result.multiply(scaleFactor, context);
        }

        return result;
    }

    private static BigDecimal sqrt(
            BigDecimal value,
            MathContext context,
            BigDecimal tolerance
    ) {
        if (value.compareTo(ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Square root input must be positive"
            );
        }

        BigDecimal estimate = value.compareTo(ONE) > 0
                ? value.divide(TWO, context)
                : ONE;

        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            BigDecimal next = estimate.add(
                    value.divide(estimate, context),
                    context
            ).divide(TWO, context);

            BigDecimal difference = next.subtract(estimate).abs();
            BigDecimal relativeTolerance = next.abs()
                    .multiply(tolerance, context);

            if (difference.compareTo(relativeTolerance) < 0) {
                return next;
            }

            estimate = next;
        }

        throw new ArithmeticException(
                "Square root calculation did not converge"
        );
    }

    private static BigDecimal exp(
            BigDecimal value,
            MathContext context,
            BigDecimal tolerance
    ) {
        BigDecimal reduced = value;
        int reductionCount = 0;

        while (reduced.abs().compareTo(HALF) > 0) {
            if (reductionCount >= MAX_RANGE_REDUCTIONS) {
                throw new ArithmeticException(
                        "Exponential range reduction limit exceeded"
                );
            }

            reduced = reduced.divide(TWO, context);
            reductionCount++;
        }

        BigDecimal sum = ONE;
        BigDecimal term = ONE;
        boolean converged = false;

        for (int index = 1; index <= MAX_ITERATIONS; index++) {
            term = term.multiply(reduced, context)
                    .divide(BigDecimal.valueOf(index), context);

            sum = sum.add(term, context);

            if (term.abs().compareTo(tolerance) < 0) {
                converged = true;
                break;
            }
        }

        if (!converged) {
            throw new ArithmeticException(
                    "Exponential calculation did not converge"
            );
        }

        for (int index = 0; index < reductionCount; index++) {
            sum = sum.multiply(sum, context);
        }

        return sum;
    }
}
