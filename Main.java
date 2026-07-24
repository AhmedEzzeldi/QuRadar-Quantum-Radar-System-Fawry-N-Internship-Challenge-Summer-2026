import java.util.*;
import java.time.LocalDateTime;

/**
 * QuRadar - Quantum Radar System
 *
 * A traffic radar system that processes vehicle observations and evaluates them
 * against a set of configurable traffic rules. Violations are collected per
 * observation and grouped into fines when one or more rules are broken.
 *
 * The system follows the Open/Closed Principle: new rules can be added by
 * implementing the Rule interface and registering them via addRule(),
 * with no modifications needed to QuRadar itself.(adhereing to what was demanded)
 */
public class QuantumRadar {

    public static void main(String[] args) {

        QuRadar radar = new QuRadar();
        radar.addRule(new SpeedRule());
        radar.addRule(new SeatbeltRule());

        radar.processObservation(new CarObservation(
                "ABC1234", LocalDateTime.now(), CarType.PRIVATE, 94, false));

        radar.processObservation(new CarObservation(
                "TRK5678", LocalDateTime.now(), CarType.TRUCK, 65, true));

        radar.processObservation(new CarObservation(
                "BUS9999", LocalDateTime.now(), CarType.BUS, 50, true));

        radar.processObservation(new CarObservation(
                "ABC1234", LocalDateTime.now(), CarType.PRIVATE, 75, false));

        System.out.println("------------------------------");
        System.out.println("ALL FINES SUMMARY");
        System.out.println("------------------------------");
        radar.getAllPossibleFines().forEach((plate, total) ->
                System.out.println(plate + " -> " + (int)(double) total + " EGP"));

        System.out.println("\n------------------------------");
        System.out.println("VIOLATED RULES STATISTICS");
        System.out.println("------------------------------");
        radar.getViolatedRulesWithCount().forEach((rule, count) ->
                System.out.println(rule + " : " + count + " time(s)"));
    }
}

enum CarType {
    PRIVATE, TRUCK, BUS
}

class CarObservation {
    private final String        plateNumber;
    private final LocalDateTime date;
    private final CarType       carType;
    private final double        speed;
    private final boolean       seatbeltFastened;

    public CarObservation(String plateNumber, LocalDateTime date, CarType carType,
                          double speed, boolean seatbeltFastened) {
        this.plateNumber      = plateNumber;
        this.date             = date;
        this.carType          = carType;
        this.speed            = speed;
        this.seatbeltFastened = seatbeltFastened;
    }

    public String        getPlateNumber()     { return plateNumber;      }
    public LocalDateTime getDate()            { return date;             }
    public CarType       getCarType()         { return carType;          }
    public double        getSpeed()           { return speed;            }
    public boolean       isSeatbeltFastened() { return seatbeltFastened; }
}

class Violation {
    private final String description;
    private final double fee;

    public Violation(String description, double fee) {
        this.description = description;
        this.fee         = fee;
    }

    public String getDescription() { return description; }
    public double getFee()         { return fee;         }
}

class Fine {
    private final String          plateNumber;
    private final List<Violation> violations;
    private       double          totalAmount;

    public Fine(String plateNumber) {
        this.plateNumber = plateNumber;
        this.violations  = new ArrayList<>();
        this.totalAmount = 0;
    }

    public void addViolation(Violation v) {
        violations.add(v);
        totalAmount += v.getFee();
    }

    public String          getPlateNumber() { return plateNumber; }
    public List<Violation> getViolations()  { return violations;  }
    public double          getTotalAmount() { return totalAmount;  }

    public void print() {
        System.out.println("Traffic for car " + plateNumber);
        System.out.println("Total amount: " + (int) totalAmount + " EGP");
        System.out.println("Violations:");
        for (Violation v : violations) {
            System.out.println("- " + v.getDescription() + " : " + (int) v.getFee() + " EGP");
        }
        System.out.println();
    }
}

interface Rule {
    Optional<Violation> evaluate(CarObservation observation);
    String getRuleName();
}

class SpeedRule implements Rule {

    private static final Map<CarType, Double> SPEED_LIMITS = new HashMap<>();
    private static final double SPEED_FINE = 300;

    static {
        SPEED_LIMITS.put(CarType.PRIVATE, 80.0);
        SPEED_LIMITS.put(CarType.TRUCK,   60.0);
        SPEED_LIMITS.put(CarType.BUS,     70.0);
    }

    @Override
    public Optional<Violation> evaluate(CarObservation obs) {
        double limit = SPEED_LIMITS.getOrDefault(obs.getCarType(), 80.0);
        if (obs.getSpeed() > limit) {
            String desc = "speed of " + (int) obs.getSpeed()
                    + " exceeded max allowed " + (int) limit;
            return Optional.of(new Violation(desc, SPEED_FINE));
        }
        return Optional.empty();
    }

    @Override
    public String getRuleName() { return "Speed Violation"; }
}

class SeatbeltRule implements Rule {

    private static final double SEATBELT_FINE = 100;

    @Override
    public Optional<Violation> evaluate(CarObservation obs) {
        if (!obs.isSeatbeltFastened()) {
            return Optional.of(new Violation("Seatbelt not fastened", SEATBELT_FINE));
        }
        return Optional.empty();
    }

    @Override
    public String getRuleName() { return "Seatbelt Violation"; }
}

class QuRadar {

    private final List<Rule>           rules              = new ArrayList<>();
    private final List<Fine>           fines              = new ArrayList<>();
    private final Map<String, Integer> ruleViolationCount = new LinkedHashMap<>();

    public void addRule(Rule rule) {
        rules.add(rule);
    }

    public void processObservation(CarObservation observation) {
        Fine fine = new Fine(observation.getPlateNumber());

        for (Rule rule : rules) {
            rule.evaluate(observation).ifPresent(violation -> {
                fine.addViolation(violation);
                ruleViolationCount.merge(rule.getRuleName(), 1, Integer::sum);
            });
        }

        if (!fine.getViolations().isEmpty()) {
            fines.add(fine);
            fine.print();
        }
    }

    public Map<String, Double> getAllPossibleFines() {
        Map<String, Double> result = new LinkedHashMap<>();
        for (Fine fine : fines) {
            result.merge(fine.getPlateNumber(), fine.getTotalAmount(), Double::sum);
        }
        return result;
    }

    public Map<String, Integer> getViolatedRulesWithCount() {
        return Collections.unmodifiableMap(ruleViolationCount);
    }
}