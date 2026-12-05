# Submission Header: Problem 1 – High-Precision Bond Pricing Engine

**Candidate Name:** Gargi

**Institution & Roll Identifier:** Vellore Institute Of Technology, Bhopal | 23BCE11333

**GitHub Repository Link:** [https://github.com/Gargi-155/bond-pricing-engine](https://github.com/Gargi-155/bond-pricing-engine)

**Target Commit Hash:** `a1aed11d6156239505d4028dc49b61941b037b42`

---

## 1. Problem Definition

The goal of this project is to build a deterministic, high-precision bond pricing engine capable of handling bond valuation, coupon schedules, day-count conventions, yield-to-maturity (YTM) solving, risk metrics, and demand elasticity estimation. Because floating-point rounding drift is unacceptable in fixed-income math, the engine must preserve exact numerical accuracy and enforce strict pricing invariants across varying bond structures and settlement dates.

## 2. Solution Approach & Use Cases

The service exposes a set of REST endpoints allowing clients to:

1. **Price a bond** given its terms and settlement date.
2. **Solve for yield-to-maturity** from a target market price.
3. **Compute risk metrics** (such as duration and convexity).
4. **Estimate demand elasticity** for fixed-income instruments.

To keep the codebase clean and easy to test, responsibilities are separated across distinct layers: REST controllers, application services, domain models, pricing engines, math calculators, cash-flow builders, and schedule generators.

**Key Design Trade-offs:**

* **`BigDecimal` over primitives:** Arbitrary-precision decimal arithmetic was chosen over `double`/`float` to eliminate binary floating-point inaccuracies.
* **Modular Spring Boot layout:** Separating financial formulas from HTTP handling makes unit testing straightforward without needing to spin up the web layer for every math check.
* **Correctness before micro-optimizations:** Deterministic behavior and exact invariants took priority over speculative performance tuning.

## 3. User Interface Design

This submission is a headless backend REST service with no frontend UI. Clients interact via standard JSON payloads over HTTP. Incoming requests are validated using Jakarta Bean Validation, and invalid inputs or domain errors are caught by a centralized exception handler that returns structured error responses.

## 4. System Architecture & Technical Approach

**Core Stack:** Java 21, Spring Boot 4.2.0, Maven, JUnit 5, and JMH 1.37.

The codebase is partitioned into focused modules: `api`, `service`, `domain`, `pricing`, `calculator`, `cashflow`, `schedule`, and `demand`.

**Valuation Model:**

Dirty price is computed by discounting all future cash flows back to the settlement date:

$$P_{\text{dirty}}=\sum_i CF_i(1+y/m)^{-mt_i}$$

Each cash flow ($CF_i$) is discounted using the yield ($y$), compounding frequency ($m$), and year fraction ($t_i$). Accrued interest is calculated separately based on the elapsed fraction of the current coupon period, and the clean price is obtained by subtracting accrued interest from the dirty price.

Because Java's standard `BigDecimal` does not natively support fractional exponents, the `calculator` module implements a custom decimal power function with configurable precision and rounding. Coupon schedules anchor on the issue date, and day-count fractions support **ACT/ACT ISDA**, **ACT/360**, **ACT/365 Fixed**, and **30/360 US**.

## 5. Invariants, Concurrency & Edge Conditions

The core invariant enforced across all pricing operations is:

`Clean Price = Dirty Price - Accrued Interest`

The `BondPrice` domain model validates this identity on construction using exact decimal comparison, rejecting any state where rounding causes the values to drift apart.

The automated test suite consists of **144 unit and integration tests** covering valuation benchmarks, cash-flow generation, schedule alignment, day-count rules, YTM convergence, risk sensitivities, API validation, and demand elasticity. Specific edge cases tested include:

* Leap-year boundaries and year-end transitions
* End-of-month (EOM) schedule roll conventions
* Reversed or invalid date ranges and zero-length periods
* Negative yield environments and short final coupon periods

*Scope Note:* The engine currently processes requests synchronously per call and does not include a multi-threaded batch pricing runner or a region-specific holiday calendar subsystem.

## 6. Empirical Benchmarks & Performance Metrics

Microbenchmarks were run using **JMH 1.37** on **Windows 11 (AMD64)** under **JDK 21.0.13.1** (average-time mode, 3 warmup iterations, 5 measurement iterations, 2 forks).

**Initial Baseline Results:**

* **2-year semiannual bond:** `86.620 µs/op`
* **10-year semiannual bond:** `693.299 µs/op`
* **30-year semiannual bond:** `4,203.123 µs/op`
* **10-year quarterly bond:** `2,236.377 µs/op`
* **Integer exponentiation:** `0.675 µs/op`
* **Fractional exponentiation:** `36.843 µs/op`

*Caveats:* These numbers reflect synthetic single-instrument workloads rather than production SLA guarantees. Subsequent benchmark runs showed noticeable run-to-run variance, so no statistically significant speedup is claimed from later day-count denominator caching adjustments.

**Verification Status:** The latest clean build executed all **144 tests** with **0 failures, 0 errors, and 0 skipped tests**.

## 7. Trade-Off Analysis & Scalability Limits

Relying on `BigDecimal` gives tight control over rounding and eliminates representation errors, but it carries higher CPU and memory allocation overhead than primitive floating-point math. As seen in the benchmarks, fractional exponentiation (`36.843 µs/op`) and repeated day-count evaluations scale linearly with the number of cash flows (e.g., a 30-year semiannual bond with 60 periods takes ~6× longer than a 10-year bond with 20 periods).

**Scaling to 10× Throughput:**

To handle an order-of-magnitude increase in request volume, the next steps would be:

1. Profiling allocation hotspots under realistic mixed-maturity workloads.
2. Reusing intermediate schedule and year-fraction calculations within single valuation passes.
3. Introducing bounded worker pools for parallel portfolio/batch valuation.
4. Adding deterministic caching for immutable schedule structures where invalidation rules are strictly guaranteed.

Production-scale load testing has not been performed on the current version.

## 8. AI Assistance Audit Log

ChatGPT (GPT-6) was used during development as a sounding board for code review, edge-case test brainstorming, debugging, JMH setup, and drafting documentation.

**Catching & Fixing an AI-Introduced Bug:**

During review, the assistant suggested applying a `MathContext` rounding mode when subtracting accrued interest from the dirty price to derive the clean price. While seemingly harmless, rounding during that final subtraction introduced minor ULP discrepancies that broke the strict `Clean Price = Dirty Price - Accrued Interest` invariant check enforced in `BondPrice`. Identifying this via invariant testing led to replacing the rounded operation with an exact, unrounded `BigDecimal.subtract()` call, restoring deterministic consistency across all 144 tests.
