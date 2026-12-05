# High-Precision Bond Pricing Engine

A Java 21 and Spring Boot service built for fixed-income pricing, yield-to-maturity solving, risk metrics, and demand elasticity estimation. Instead of standard floating-point math, it relies on `BigDecimal` throughout to prevent precision drift in financial calculations.

## Tech Stack

* **Java 21** (`BigDecimal` for core arithmetic)
* **Spring Boot 4.2.0**
* **Maven 3.10.2** (via Maven Wrapper)
* **JUnit 5 & Spring Boot Test**
* **JMH 1.37** (Java Microbenchmark Harness)

## What It Does

* **Pricing & Yield:** Calculates clean and dirty bond prices as well as yield-to-maturity (YTM).
* **Risk & Demand:** Computes standard bond risk metrics and estimates demand elasticity.
* **Schedules & Conventions:** Generates coupon schedules and cash flows across multiple coupon frequencies and day-count conventions.
* **Math & Validation:** Includes custom high-precision power functions, Jakarta Bean Validation for incoming requests, and structured error responses.

## Project Structure

The codebase is split into modular packages by domain responsibility:

| Package | Responsibility |
| --- | --- |
| `api` | REST controllers and global exception handling |
| `api.dto` | Request and response payloads |
| `calculator` | Day-count logic and `BigDecimal` math utilities |
| `cashflow` | Cash-flow generation |
| `config` | Application configuration |
| `demand` | Demand elasticity models |
| `domain` | Core bond entities and convention definitions |
| `pricing` | Pricing, yield, and risk calculation engines |
| `schedule` | Coupon schedule generation |
| `service` | Application service orchestration |

## Getting Started

### Prerequisites

* **JDK 21** installed and configured on your `PATH`.
* **Windows PowerShell** or a Unix-compatible shell.
* Internet access on your first run so Maven can pull dependencies.

### Running Tests

Use the included Maven Wrapper scripts—no local Maven installation is needed:

```bash
# Windows (PowerShell)
.\mvnw.cmd clean test

# Linux / macOS
./mvnw clean test

```

### Starting the Server

The server runs on Spring Boot's default port (`8080`) unless overridden in your configuration:

```bash
# Windows (PowerShell)
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run

```

## REST API

All endpoints accept and return JSON under the `/api/v1/bonds` base path. Invalid payloads are caught by Jakarta Bean Validation and return structured error responses.

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/v1/bonds/price` | Calculate bond price |
| `POST` | `/api/v1/bonds/yield` | Calculate yield-to-maturity |
| `POST` | `/api/v1/bonds/risk` | Calculate bond risk metrics |
| `POST` | `/api/v1/bonds/demand-elasticity` | Estimate demand elasticity |

## Numerical Design & Testing

Core pricing avoids binary floating-point types (`double`/`float`) in favor of `BigDecimal`, supported by custom power calculations with configurable precision and rounding modes. The test suite verifies financial invariants—such as ensuring $\text{Clean Price} = \text{Dirty Price} - \text{Accrued Interest}$ holds across edge cases—alongside day-count rules, schedule generation, and API validation.

**Latest verified test run:**

* **Tests:** 144 | **Failures:** 0 | **Errors:** 0 | **Skipped:** 0 (`BUILD SUCCESS`)

## Benchmarking

JMH benchmarks live separately under `src/jmh/java` and are excluded from regular builds unless you explicitly activate the `benchmark` profile.

**1. Build the benchmark JAR:**

```powershell
.\mvnw.cmd -Pbenchmark -DskipTests clean package

```

**2. Run benchmarks:**

```powershell
# List all available benchmarks
java -jar target\bond-pricing-engine-0.0.1-SNAPSHOT-benchmarks.jar -l

# Run the full suite
java -jar target\bond-pricing-engine-0.0.1-SNAPSHOT-benchmarks.jar

# Run only the 10-year semiannual bond benchmark
java -jar target\bond-pricing-engine-0.0.1-SNAPSHOT-benchmarks.jar ".*BondPricingBenchmark.priceTenYearSemiannualBond"

```

### Baseline Notes

* **Environment:** JDK 21.0.13.1, JMH 1.37, Windows 11 (AMD64)
* **Configuration:** Average-time mode, 3 warmup iterations, 5 measurement iterations, 2 forks
* **Initial Baseline (`priceTenYearSemiannualBond`):** `693.299 ± 76.524 µs/op` (99.9% confidence interval)

*Note: Subsequent benchmark runs showed notable variance, so no statistically significant speedup is claimed from later day-count denominator caching changes. Treat these numbers as environment-specific baselines rather than production latency guarantees.*

## Known Limitations & Reproducibility

* **Scope:** This is a core calculation engine, not a complete market-pricing platform. Market-specific holiday calendars, business-day roll adjustments, and irregular coupon structures are not yet implemented.
* **Workloads:** Current benchmarks use synthetic instruments and don't reflect full production portfolios.
* **Reproducibility:** Stick to the bundled Maven Wrapper and JDK 21 to reproduce builds, tests, and benchmark artifacts cleanly.
