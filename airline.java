import java.util.Scanner;
import java.util.Locale;

enum TravelClass {
    ECONOMY(15),
    BUSINESS(30),
    FIRST(40);

    private final double allowance;

    TravelClass(double allowance) {
        this.allowance = allowance;
    }

    public double getAllowance() {
        return allowance;
    }
}

class InvalidBaggageException extends Exception {
    public InvalidBaggageException(String message) {
        super(message);
    }
}

class Passenger {

    private int passengerId;
    private String name;
    private TravelClass travelClass;
    private double baggageWeight;

    private static final double CHARGE_PER_KG = 500.0;

    public Passenger(int passengerId, String name,
                     TravelClass travelClass, double baggageWeight)
                     throws InvalidBaggageException {

        	if (!Double.isFinite(baggageWeight)) {
    		throw new InvalidBaggageException(
       		 "Invalid baggage weight."
   	 );
	}

		if (baggageWeight < 0) {
   		 throw new InvalidBaggageException(
        	"Baggage weight cannot be negative."
    	);
}

if (baggageWeight > 100) {
    throw new InvalidBaggageException(
        "Baggage weight cannot exceed 100 kg."
    );
}

        this.passengerId = passengerId;
        this.name = name;
        this.travelClass = travelClass;
        this.baggageWeight = baggageWeight;
    }

    public double calculateExcessWeight() {

        double excess = baggageWeight -
                        travelClass.getAllowance();

        return Math.max(0, excess);
    }

    public double calculateAdditionalCharge() {

        return calculateExcessWeight() * CHARGE_PER_KG;
    }

    public String getClearanceStatus() {

        if (calculateExcessWeight() == 0) {
            return "CLEARED";
        }

        return "PAYMENT_REQUIRED";
    }

    public void displayDetails() {

        System.out.println("Allowed Weight: "
            + formatWeight(travelClass.getAllowance()) + " kg");

        System.out.println("Excess Weight: "
            + formatWeight(calculateExcessWeight()) + " kg");

        System.out.printf(Locale.US,
            "Additional Charge: Rs. %.2f%n",
            calculateAdditionalCharge());

        System.out.println("Status: " + getClearanceStatus());
    }

    private String formatWeight(double weight) {
        return java.math.BigDecimal.valueOf(weight)
                .stripTrailingZeros()
                .toPlainString();
    }
}

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {

            int id = sc.nextInt();
            sc.skip("\\s+");

            // Read the passenger name, including spaces.
            StringBuilder name = new StringBuilder();

            String remaining = sc.nextLine().trim();
            String[] parts = remaining.split("\\s+");

            if (parts.length < 2) {
                throw new InvalidBaggageException(
                    "Invalid input format."
                );
            }

            String travelClassInput = parts[parts.length - 2];

            double baggageWeight;

            try {
                baggageWeight = Double.parseDouble(
                    parts[parts.length - 1]
                );
            } catch (NumberFormatException e) {
                throw new InvalidBaggageException(
                    "Invalid baggage weight."
                );
            }

            for (int i = 0; i < parts.length - 2; i++) {
                if (i > 0) {
                    name.append(" ");
                }
                name.append(parts[i]);
            }

            if (name.length() == 0) {
                throw new InvalidBaggageException(
                    "Passenger name cannot be empty."
                );
            }

            TravelClass travelClass;

            try {
                travelClass = TravelClass.valueOf(travelClassInput.toUpperCase());
                );
            } catch (IllegalArgumentException e) {
                throw new InvalidBaggageException(
                    "Invalid travel class."
                );
            }

            Passenger passenger = new Passenger(
                id,
                name.toString(),
                travelClass,
                baggageWeight
            );

            passenger.displayDetails();

        } catch (InvalidBaggageException e) {

            System.out.println(
                "InvalidBaggageException: " + e.getMessage()
            );

        } catch (Exception e) {

            System.out.println(
                "InvalidBaggageException: Invalid input format."
            );

        } finally {
            sc.close();
        }
    }
}