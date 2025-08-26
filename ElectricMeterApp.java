import java.util.*;

class Tariff {
    // Example slab: 0-100 @3, next 100 @5, next 300 @7, above 500 @9 (INR/kWh)
    // + fixed charge & meter rent, then 5% tax. Tweak as needed.
    static double calcAmount(int units) {
        int u = units;
        double amt = 0;
        int take;

        take = Math.min(u, 100);      amt += take * 3.0;  u -= take;
        if (u > 0) { take = Math.min(u, 100);  amt += take * 5.0;  u -= take; }
        if (u > 0) { take = Math.min(u, 300);  amt += take * 7.0;  u -= take; }
        if (u > 0) { amt += u * 9.0; }

        double fixedCharge = 80;      // monthly fixed charge
        double meterRent   = 20;      // meter rent
        double subTotal = amt + fixedCharge + meterRent;
        double tax = subTotal * 0.05; // 5% tax
        return Math.round((subTotal + tax) * 100.0) / 100.0;
    }
}

class ElectricMeter {
    private final String meterNo;
    private int prevReading;  // in kWh
    private int currReading;  // in kWh
    private final List<String> history = new ArrayList<>();

    ElectricMeter(String meterNo, int initialReading) {
        this.meterNo = meterNo;
        this.prevReading = initialReading;
        this.currReading = initialReading;
    }

    // Add a new reading (like a digital meter snapshot)
    public void addReading(int newReading, String note) {
        if (newReading < currReading) throw new IllegalArgumentException("Reading can't go backwards.");
        prevReading = currReading;
        currReading = newReading;
        int units = getUnitsUsed();
        double amount = Tariff.calcAmount(units);
        history.add(String.format(Locale.US,
            "%s | prev=%d, curr=%d, units=%d, bill=₹%.2f%s",
            new Date(), prevReading, currReading, units, amount, (note==null?"":" | "+note)));
    }

    public int getUnitsUsed() {
        return currReading - prevReading;
    }

    public double getBillAmount() {
        return Tariff.calcAmount(getUnitsUsed());
    }

    public void printBill(String consumerName) {
        int units = getUnitsUsed();
        double amount = getBillAmount();
        System.out.println("========================================");
        System.out.println("            ELECTRICITY BILL            ");
        System.out.println("========================================");
        System.out.println("Consumer   : " + consumerName);
        System.out.println("Meter No   : " + meterNo);
        System.out.println("Prev Read  : " + prevReading + " kWh");
        System.out.println("Curr Read  : " + currReading + " kWh");
        System.out.println("Units Used : " + units + " kWh");
        System.out.println("----------------------------------------");
        System.out.printf ("Payable    : ₹%.2f%n", amount);
        System.out.println("Due Date   : " + new Date());
        System.out.println("========================================");
    }

    public void printHistory() {
        if (history.isEmpty()) { System.out.println("No history yet."); return; }
        System.out.println("---- Mini Statement ----");
        for (String h : history) System.out.println(h);
    }
}

public class ElectricMeterApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            System.out.print("Enter consumer name: ");
            String name = sc.nextLine().trim();

            System.out.print("Enter meter number: ");
            String meterNo = sc.nextLine().trim();

            System.out.print("Enter initial (installed) reading in kWh: ");
            int init = Integer.parseInt(sc.nextLine().trim());

            ElectricMeter meter = new ElectricMeter(meterNo, init);

            while (true) {
                System.out.println("\n1) Add reading  2) Show bill  3) Mini statement  4) Exit");
                System.out.print("Choose: ");
                String ch = sc.nextLine().trim();

                if ("1".equals(ch)) {
                    System.out.print("Enter new reading in kWh: ");
                    int r = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Optional note (press Enter to skip): ");
                    String note = sc.nextLine().trim();
                    if (note.isEmpty()) note = null;
                    meter.addReading(r, note);
                    System.out.println("Reading saved.");
                } else if ("2".equals(ch)) {
                    meter.printBill(name);
                } else if ("3".equals(ch)) {
                    meter.printHistory();
                } else if ("4".equals(ch)) {
                    break;
                } else {
                    System.out.println("Invalid choice.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}