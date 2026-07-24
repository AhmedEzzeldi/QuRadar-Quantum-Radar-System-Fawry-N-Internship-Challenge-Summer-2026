# QuRadar — Quantum Radar System
**Fawry N² Internship Challenge | Summer 2026**

---

## Overview

QuRadar is a smart traffic radar system that processes vehicle observations from physical radar hardware, evaluates each observation against a configurable set of traffic rules, and generates fines for any violations detected.

---

## Design Approach

The system is built around the **Open/Closed Principle**:

- `QuRadar` holds a list of `Rule` implementations
- New rules can be added without modifying `QuRadar`
- Each `Rule` independently evaluates an observation and returns a `Violation` or nothing

```
CarObservation → QuRadar → [Rule1, Rule2, ...RuleN] → Fine (if violations exist)
```

---

## Project Structure

```
QuantumRadar.java
├── CarType          (enum: PRIVATE, TRUCK, BUS)
├── CarObservation   (data: plate, date, type, speed, seatbelt)
├── Violation        (description + fee)
├── Fine             (plate + list of violations + total)
├── Rule             (interface — extensibility point)
├── SpeedRule        (implements Rule)
├── SeatbeltRule     (implements Rule)
├── QuRadar          (core radar engine)
└── QuantumRadar     (Main — demonstration)
```

---

## How to Run

```bash
javac QuantumRadar.java
java QuantumRadar
```

---

## Sample Output

```
Traffic for car ABC1234
Total amount: 400 EGP
Violations:
- speed of 94 exceeded max allowed 80 : 300 EGP
- Seatbelt not fastened : 100 EGP

Traffic for car TRK5678
Total amount: 300 EGP
Violations:
- speed of 65 exceeded max allowed 60 : 300 EGP

══════════════════════════════
ALL FINES SUMMARY
══════════════════════════════
ABC1234 → 500 EGP
TRK5678 → 300 EGP

══════════════════════════════
VIOLATED RULES STATISTICS
══════════════════════════════
Speed Violation : 3 time(s)
Seatbelt Violation : 2 time(s)
```

---

## Extensibility Example

To add a new rule (e.g., night driving restriction), just implement `Rule`:

```java
class NightDrivingRule implements Rule {
    @Override
    public Optional<Violation> evaluate(CarObservation obs) {
        int hour = obs.getDate().getHour();
        if (obs.getCarType() == CarType.TRUCK && (hour >= 22 || hour < 6)) {
            return Optional.of(new Violation("Truck driving in restricted hours", 200));
        }
        return Optional.empty();
    }

    @Override
    public String getRuleName() { return "Night Driving Violation"; }
}

// Then simply:
radar.addRule(new NightDrivingRule());
```

No changes to `QuRadar` needed.

---

**Author:** Ahmed Ezz Eldin ElAraby
