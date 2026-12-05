
# High-Precision Bond Pricing Engine

A Java 21 and Spring Boot application for high-precision bond pricing, yield calculation, risk analysis, and demand elasticity estimation.

## 1. Technology Stack

- Java 21
- Spring Boot 4.2.0
- Maven 3.10.2 (Maven Wrapper)
- JUnit 5 / Spring Boot Test
- Java BigDecimal for high-precision decimal arithmetic
- Java Microbenchmark Harness (JMH) 1.37

## 2. Features

- Bond price calculation
- Yield-to-maturity calculation
- Bond risk metric calculation
- Demand elasticity estimation
- Multiple coupon frequencies
- Multiple day-count conventions
- Coupon schedule and cash-flow generation
- High-precision power calculations
- Input validation and structured API error responses

## 3. Architecture

The application follows a modular package structure.

| Package | Responsibility |
|---|---|
| `api` | REST controllers and exception handling |
| `api.dto` | API request and response objects |
| `calculator` | Day-count and decimal mathematics |
| `cashflow` | Cash-flow generation |
| `config` | Application configuration |
| `demand` | Demand elasticity calculations |
| `domain` | Bond and convention models |
| `pricing` | Bond pricing, yield and risk calculations |
| `schedule` | Coupon schedule generation |
| `service` | Application service layer |

## 4. Requirements

- JDK 21
- Windows PowerShell, or a compatible terminal
- Internet access on the first Maven dependency resolution

The project includes Maven Wrapper scripts.

## 5. Build and Run

### Run tests

Windows:

```powershell
.\mvnw.cmd clean test
```

Linux/macOS:

```bash
./mvnw clean test
```

### Start the application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

The application uses Spring Boot's default HTTP port unless configured otherwise.

## 6. REST API

Base path:

`/api/v1/bonds`

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/bonds/price` | Calculate bond price |
| POST | `/api/v1/bonds/yield` | Calculate yield |
| POST | `/api/v1/bonds/risk` | Calculate bond risk metrics |
| POST | `/api/v1/bonds/demand-elasticity` | Estimate demand elasticity |

Requests are JSON and validated using Jakarta Bean Validation.

## 7. Testing

The test suite covers:

- Day-count convention calculations
- Decimal mathematics
- Coupon schedules and edge cases
- Cash-flow generation and invariants
- Bond pricing reference cases
- Yield-to-maturity calculations
- Risk calculations
- API controllers and validation
- Demand elasticity calculations

Latest verified test run:

| Metric | Result |
|---|---:|
| Tests | 144 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build | SUCCESS |

## 8. Benchmarking

JMH benchmarks are maintained separately under:

`src/jmh/java`

The benchmark profile is activated explicitly.

Build the benchmark executable:

```powershell
.\mvnw.cmd -Pbenchmark -DskipTests clean package
```

List available benchmarks:

```powershell
java -jar target\bond-pricing-engine-0.0.1-SNAPSHOT-benchmarks.jar -l
```

Run the complete benchmark suite:

```powershell
java -jar target\bond-pricing-engine-0.0.1-SNAPSHOT-benchmarks.jar
```

Run the 10-year semiannual bond benchmark:

```powershell
java -jar target\bond-pricing-engine-0.0.1-SNAPSHOT-benchmarks.jar ".*BondPricingBenchmark.priceTenYearSemiannualBond"
```

### Benchmark environment

- JDK 21.0.13.1
- JMH 1.37
- Windows 11, AMD64
- Average-time benchmark mode
- 3 warmup iterations
- 5 measurement iterations
- 2 forks

### Initial baseline

The initial 10-year semiannual bond benchmark recorded:

- Average: 693.299 µs/op
- Reported 99.9% error: ±76.524 µs/op

Subsequent runs showed considerable variability. No statistically established performance improvement is claimed from the later day-count denominator caching change.

Benchmark figures are environment-dependent and should not be interpreted as production latency guarantees.

## 9. Numerical Design

The pricing engine uses `BigDecimal` to avoid relying on binary floating-point arithmetic for core financial calculations.

The decimal mathematics implementation supports power calculations with configurable precision and rounding.

Pricing invariants are tested, including:

`Clean Price = Dirty Price - Accrued Interest`

## 10. Limitations

The implementation should not be interpreted as a complete market-pricing platform.

Market-specific calendars, business-day adjustments, configurable holiday schedules, and advanced irregular coupon conventions require additional implementation and validation.

Benchmark workloads are synthetic and do not represent every real-world bond portfolio.

## 11. Reproducibility

Use the supplied Maven Wrapper and JDK 21 to build and test the project.

The benchmark profile is separate from the normal application build and is enabled only when requested.
