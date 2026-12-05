
package com.yubi.bondpricing.schedule;

import com.yubi.bondpricing.domain.Bond;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CouponScheduleGenerator {

    public List<LocalDate> generate(Bond bond) {
        Objects.requireNonNull(bond, "Bond cannot be null");

        LocalDate issueDate = bond.issueDate();
        LocalDate maturityDate = bond.maturityDate();

        int monthsBetweenPayments =
                12 / bond.couponFrequency().getPaymentsPerYear();

        boolean preserveMonthEnd = issueDate.equals(
                issueDate.with(TemporalAdjusters.lastDayOfMonth())
        );

        int originalDayOfMonth = issueDate.getDayOfMonth();

        List<LocalDate> paymentDates = new ArrayList<>();

        long period = 1;

        while (true) {
            long monthsToAdd = Math.multiplyExact(
                    period, monthsBetweenPayments
            );

            YearMonth targetMonth = YearMonth.from(issueDate)
                    .plusMonths(monthsToAdd);

            int paymentDay = preserveMonthEnd
                    ? targetMonth.lengthOfMonth()
                    : Math.min(originalDayOfMonth, targetMonth.lengthOfMonth());

            LocalDate paymentDate = targetMonth.atDay(paymentDay);

            if (!paymentDate.isBefore(maturityDate)) {
                break;
            }

            paymentDates.add(paymentDate);
            period++;
        }

        paymentDates.add(maturityDate);

        return List.copyOf(paymentDates);
    }


public List<CouponPeriod> generatePeriods(Bond bond) {
    List<LocalDate> paymentDates = generate(bond);
    List<CouponPeriod> periods = new ArrayList<>();

    LocalDate periodStart = bond.issueDate();

    for (LocalDate paymentDate : paymentDates) {
        periods.add(new CouponPeriod(
                periodStart,
                paymentDate,
                paymentDate
        ));

        periodStart = paymentDate;
    }

    return List.copyOf(periods);
}

}
