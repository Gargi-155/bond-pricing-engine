# Submission Header: Problem 1 – High-Precision Bond Pricing Engine

**Candidate Name:** Gargi
**Institution & Roll Identifier:** Vellore Institute Of Technology, Bhopal | 23BCE11333
**GitHub Repository Link:** https://github.com/Gargi-155/bond-pricing-engine
**Target Commit Hash:** a1aed11d6156239505d4028dc49b61941b037b42

## 1. Problem Definition

The objective is to develop a deterministic, high-precision bond pricing engine that supports bond valuation, coupon schedules, day-count conventions, yield-to-maturity calculations, risk metrics, and demand elasticity estimation. Financial calculations must preserve numerical accuracy and enforce pricing invariants across different bond configurations and settlement dates.

## 2. Solution Approach with Use Case

The application exposes REST APIs through which a client can:

1. Submit bond and settlement information to calculate its price.
2. Calculate yield-to-maturity for a target bond price.
3. Request bond risk metrics.
4. Estimate demand elasticity.

The implementation separates API handling, business services, financial calculations, domain models, cash-flow generation, and coupon scheduling.

**Decision trade-offs:** Java `BigDecimal` was selected over binary floating-point arithmetic for financial calculations. A modular Spring Boot architecture was chosen to improve testability and maintainability. Numerical precision and deterministic behaviour were prioritized over speculative performance optimizations.

## 3. User Interface Design

The current implementation is a backend REST API without a graphical user interface. Clients interact through JSON requests and responses. Jakarta Bean Validation and centralized exception handling support API input validation and error reporting.

## 4. System Architecture & Technical Approach

**Technology:** Java 21, Spring Boot 4.2.0, Maven, JUnit, and JMH 1.37.

The application is organized into API, service, domain, pricing, calculator, cash-flow, schedule, and demand modules.

Bond pricing uses discounted future cash flows:

\[
P_{\text{dirty}}=\sum_i CF_i(1+y/m)^{-mt_i}
\]

where cash flows are discounted using the applicable yield, coupon frequency, and year fractions. Accrued interest is calculated separately, and clean price is derived by subtracting accrued interest from dirty price.

`BigDecimal` and a custom decimal power implementation support high-precision calculations. Coupon schedules are generated using issue-date-anchored payment dates. Day-count calculations support ACT/ACT ISDA, ACT/360, ACT/365 Fixed, and 30/360 US.

## 5. Invariants, Concurrency & Edge Conditions

The primary pricing invariant is:

`Clean Price = Dirty Price - Accrued Interest`

The `BondPrice` model enforces this relationship using exact decimal comparison.

The automated suite contains 144 tests covering pricing, cash flows, coupon schedules, day-count conventions, yield calculations, risk calculations, API behaviour, and demand elasticity. Edge cases include leap years, year boundaries, end-of-month schedules, reversed dates, zero-length periods, negative yields, and short final coupon periods.

The application does not currently implement a dedicated parallel pricing engine or a market-calendar subsystem.

## 6. Empirical Benchmarks & Performance Metrics

JMH 1.37 benchmarks were executed on Windows 11 AMD64 using JDK 21.0.13.1, with average-time mode, three warmup iterations, five measurement iterations, and two forks.

Initial baseline results:

- 2-year semiannual bond: 86.620 µs/op
- 10-year semiannual bond: 693.299 µs/op
- 30-year semiannual bond: 4,203.123 µs/op
- 10-year quarterly bond: 2,236.377 µs/op
- Integer exponent: 0.675 µs/op
- Fractional exponent: 36.843 µs/op

These are synthetic benchmark workloads, not production guarantees. Subsequent measurements showed variability; no statistically established performance improvement is claimed.

The latest clean test run completed with 144 tests, zero failures, zero errors, and zero skipped tests.

## 7. Trade-Off Analysis & Scalability Limits

The use of arbitrary-precision decimal arithmetic improves numerical control but increases computational cost compared with primitive floating-point operations. Fractional exponentiation and repeated day-count calculations are potential computational bottlenecks.

At 10× throughput, proposed improvements include profiling representative workloads, reducing repeated schedule and intermediate calculations, introducing carefully bounded parallel request processing, and evaluating caching only where correctness and cache invalidation can be guaranteed.

The current implementation does not claim production-scale throughput validation.

## 8. AI Assistance Audit Log

ChatGPT (GPT-6) was used as an AI development assistant for code review, test design, debugging, benchmarking guidance, and documentation.

One AI-generated flaw involved suggesting rounded subtraction for clean-price calculation. Applying a `MathContext` during subtraction could violate the exact invariant enforced by `BondPrice`. The issue was identified through invariant analysis and corrected by using exact `BigDecimal.subtract()` without a rounding context. The full test suite subsequently passed.