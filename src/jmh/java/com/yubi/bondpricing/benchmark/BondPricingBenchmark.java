
package com.yubi.bondpricing.benchmark;

import com.yubi.bondpricing.calculator.DayCountCalculator;
import com.yubi.bondpricing.cashflow.CashFlowGenerator;
import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.domain.CouponConvention;
import com.yubi.bondpricing.domain.CouponFrequency;
import com.yubi.bondpricing.domain.DayCountConvention;
import com.yubi.bondpricing.pricing.BondPricingCalculator;
import com.yubi.bondpricing.pricing.BondPricingRequest;
import com.yubi.bondpricing.schedule.CouponScheduleGenerator;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
public class BondPricingBenchmark {

    private BondPricingCalculator calculator;

    private BondPricingRequest request;

    private Bond twoYearSemiannual;
    private Bond tenYearSemiannual;
    private Bond thirtyYearSemiannual;
    private Bond tenYearQuarterly;

    @Setup(Level.Trial)
    public void setUp() {
        CouponScheduleGenerator scheduleGenerator =
                new CouponScheduleGenerator();

        DayCountCalculator dayCountCalculator =
                new DayCountCalculator();

        CashFlowGenerator cashFlowGenerator =
                new CashFlowGenerator(
                        scheduleGenerator,
                        dayCountCalculator
                );

        calculator = new BondPricingCalculator(
                cashFlowGenerator,
                scheduleGenerator,
                dayCountCalculator
        );

        request = new BondPricingRequest(
                LocalDate.of(2026, 1, 1),
                new BigDecimal("0.05")
        );

        twoYearSemiannual = createBond(
                LocalDate.of(2028, 1, 1),
                CouponFrequency.SEMIANNUAL
        );

        tenYearSemiannual = createBond(
                LocalDate.of(2036, 1, 1),
                CouponFrequency.SEMIANNUAL
        );

        thirtyYearSemiannual = createBond(
                LocalDate.of(2056, 1, 1),
                CouponFrequency.SEMIANNUAL
        );

        tenYearQuarterly = createBond(
                LocalDate.of(2036, 1, 1),
                CouponFrequency.QUARTERLY
        );
    }

    private Bond createBond(
            LocalDate maturityDate,
            CouponFrequency frequency
    ) {
        return new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                maturityDate,
                frequency,
                DayCountConvention.ACT_ACT_ISDA,
                CouponConvention.FIXED_PERIODIC
        );
    }

    @Benchmark
    public Object priceTwoYearSemiannualBond() {
        return calculator.price(twoYearSemiannual, request);
    }

    @Benchmark
    public Object priceTenYearSemiannualBond() {
        return calculator.price(tenYearSemiannual, request);
    }

    @Benchmark
    public Object priceThirtyYearSemiannualBond() {
        return calculator.price(thirtyYearSemiannual, request);
    }

    @Benchmark
    public Object priceTenYearQuarterlyBond() {
        return calculator.price(tenYearQuarterly, request);
    }
}
