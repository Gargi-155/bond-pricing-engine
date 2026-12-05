
package com.yubi.bondpricing.benchmark;

import com.yubi.bondpricing.calculator.DecimalMath;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
public class DecimalMathBenchmark {

    private static final BigDecimal BASE =
            new BigDecimal("1.025");

    private static final BigDecimal INTEGER_EXPONENT =
            new BigDecimal("20");

    private static final BigDecimal FRACTIONAL_EXPONENT =
            new BigDecimal("-20.5");

    private static final MathContext PRECISION =
            MathContext.DECIMAL128;

    @Benchmark
    public BigDecimal integerExponent() {
        return DecimalMath.pow(
                BASE,
                INTEGER_EXPONENT,
                PRECISION
        );
    }

    @Benchmark
    public BigDecimal fractionalExponent() {
        return DecimalMath.pow(
                BASE,
                FRACTIONAL_EXPONENT,
                PRECISION
        );
    }
}
