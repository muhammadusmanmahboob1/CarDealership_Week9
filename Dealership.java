import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeSet;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Defines the operations supported by a vehicle in the dealership.
 */
interface VehicleInterface {
    /** Applies a percentage discount to the vehicle's base price. */
    void applyDiscount(int percentage);

    /** Returns the calculated final price. */
    int getFinalPrice();

    /** Returns the average kilometres driven per year. */
    double averageKmPerYear();
}

/**
 * Defines additional operations supported by electric vehicles.
 */
interface ElectricInterface {
    /** Checks whether two electric vehicles belong to the same battery range category. */
    boolean hasSameRangeCategory(Vehicle other);

    /** Returns the estimated battery cost share. */
    int batteryCostShare();
}

/**
 * Represents a vehicle available in the dealership.
 */
class Vehicle implements VehicleInterface, Comparable<Vehicle> {
    /** Supported fuel types. */
    public enum FuelType {
        PETROL, DIESEL, HYBRID
    }

    private static final Logger LOGGER = Dealership.LOGGER;

    private String brand;
    private double basePrice;
    private int age;
    private double km;
    private FuelType fuelType;

    /**
     * Creates a vehicle.
     * @param brand vehicle brand/model
     * @param basePrice original price
     * @param age vehicle age in years
     * @param km mileage in kilometres
     * @param fuelType vehicle fuel type
     */
    public Vehicle(String brand, double basePrice, int age, double km, FuelType fuelType) {
        LOGGER.info("Vehicle constructor called for " + brand);
        this.brand = brand;
        this.basePrice = basePrice;
        this.age = age;
        this.km = km;
        this.fuelType = fuelType;
    }

    /** @return vehicle brand/model */
    public String getBrand() {
        LOGGER.info("getBrand called");
        return brand;
    }

    /** @return original vehicle price */
    public double getBasePrice() {
        LOGGER.info("getBasePrice called for " + brand);
        return basePrice;
    }

    /**
     * Updates the original vehicle price.
     * @param basePrice new base price
     */
    public void setBasePrice(double basePrice) {
        LOGGER.info("setBasePrice called for " + brand);
        this.basePrice = basePrice;
    }

    /** @return vehicle age in years */
    public int getAge() {
        LOGGER.info("getAge called for " + brand);
        return age;
    }

    /** @return mileage in kilometres */
    public double getKm() {
        LOGGER.info("getKm called for " + brand);
        return km;
    }

    /** @return vehicle fuel type */
    public FuelType getFuelType() {
        LOGGER.info("getFuelType called for " + brand);
        return fuelType;
    }

    /**
     * Applies a valid discount to the base price.
     * @param percentage discount from 0 to 100
     */
    @Override
    public void applyDiscount(int percentage) {
        LOGGER.info("applyDiscount called for " + brand + ", percentage=" + percentage);
        if (percentage >= 0 && percentage <= 100) {
            basePrice -= basePrice * percentage / 100.0;
        } else {
            LOGGER.warning("Invalid discount percentage for " + brand + ": " + percentage);
        }
    }

    /**
     * Calculates the price before electric-vehicle extras.
     * @return calculated price
     */
    protected double calculatePriceBeforeElectricExtras() {
        LOGGER.info("calculatePriceBeforeElectricExtras called for " + brand);
        double price = basePrice - age * 150000.0;
        if (price < 200000) {
            price = 200000;
        }
        if (fuelType == FuelType.HYBRID) {
            price *= 1.15;
        } else if (fuelType == FuelType.DIESEL) {
            price *= 1.05;
        }
        return price;
    }

    /** @return rounded final vehicle price */
    @Override
    public int getFinalPrice() {
        LOGGER.info("getFinalPrice called for " + brand);
        return (int) Math.round(calculatePriceBeforeElectricExtras());
    }

    /** @return average kilometres driven per year */
    @Override
    public double averageKmPerYear() {
        LOGGER.info("averageKmPerYear called for " + brand);
        return age == 0 ? km : km / age;
    }

    /**
     * Compares vehicles by final price and then by their other attributes.
     * @param other vehicle to compare
     * @return negative, zero or positive comparison result
     */
    @Override
    public int compareTo(Vehicle other) {
        LOGGER.info("compareTo called");
        int result = Integer.compare(getFinalPrice(), other.getFinalPrice());
        if (result == 0) result = brand.compareTo(other.brand);
        if (result == 0) result = Double.compare(basePrice, other.basePrice);
        if (result == 0) result = Integer.compare(age, other.age);
        if (result == 0) result = Double.compare(km, other.km);
        if (result == 0) result = fuelType.compareTo(other.fuelType);
        return result;
    }

    /** @return readable description of the vehicle */
    @Override
    public String toString() {
        LOGGER.info("toString called for " + brand);
        return "Brand: " + brand
                + ", base price: " + String.format("%.2f", basePrice)
                + ", age: " + age
                + ", km: " + String.format("%.0f", km)
                + ", fuel type: " + fuelType
                + ", final price: " + getFinalPrice()
                + ", average km per year: " + String.format("%.2f", averageKmPerYear());
    }
}

/**
 * Represents an electric vehicle with battery and heat-pump properties.
 */
class ElectricVehicle extends Vehicle implements ElectricInterface {
    private static final Logger LOGGER = Dealership.LOGGER;

    private int batteryCapacity;
    private boolean hasHeatPump;

    /**
     * Creates an electric vehicle.
     * @param brand vehicle brand/model
     * @param basePrice original price
     * @param age vehicle age in years
     * @param km mileage in kilometres
     * @param batteryCapacity battery capacity in kWh
     * @param hasHeatPump whether the vehicle has a heat pump
     */
    public ElectricVehicle(String brand, double basePrice, int age, double km,
                           int batteryCapacity, boolean hasHeatPump) {
        super(brand, basePrice, age, km, FuelType.HYBRID);
        LOGGER.info("ElectricVehicle constructor called for " + brand);
        this.batteryCapacity = batteryCapacity;
        this.hasHeatPump = hasHeatPump;
    }

    /** @return battery capacity in kWh */
    public int getBatteryCapacity() {
        LOGGER.info("getBatteryCapacity called");
        return batteryCapacity;
    }

    /** @return true if the vehicle has a heat pump */
    public boolean hasHeatPump() {
        LOGGER.info("hasHeatPump called");
        return hasHeatPump;
    }

    /** @return final price including electric-vehicle extras */
    @Override
    public int getFinalPrice() {
        LOGGER.info("ElectricVehicle getFinalPrice called");
        double price = calculatePriceBeforeElectricExtras();
        if (batteryCapacity >= 60) price *= 1.10;
        if (hasHeatPump) price *= 1.05;
        return (int) Math.round(price);
    }

    /**
     * Checks whether another electric vehicle's battery capacity is within 5 kWh.
     * @param other vehicle to compare
     * @return true if both are electric and their capacities differ by at most 5 kWh
     */
    @Override
    public boolean hasSameRangeCategory(Vehicle other) {
        LOGGER.info("hasSameRangeCategory called");
        if (other instanceof ElectricVehicle) {
            ElectricVehicle electric = (ElectricVehicle) other;
            return Math.abs(batteryCapacity - electric.batteryCapacity) <= 5;
        }
        return false;
    }

    /** @return estimated battery cost share */
    @Override
    public int batteryCostShare() {
        LOGGER.info("batteryCostShare called");
        return batteryCapacity * 25000;
    }

    /** @return vehicle description including electric properties */
    @Override
    public String toString() {
        LOGGER.info("ElectricVehicle toString called");
        return super.toString() + ", battery capacity: " + batteryCapacity
                + " kWh, heat pump: " + hasHeatPump;
    }
}

/**
 * Runs the car dealership application, loads inventory and generates reports.
 */
public class Dealership {
    /** Shared application logger used by all classes in this source file. */
    static final Logger LOGGER = Logger.getLogger("CarDealership");

    private static final TreeSet<Vehicle> vehicles = new TreeSet<>();

    static {
        configureLogging();
    }

    /**
     * Configures console and file logging.
     * The log file is created in the application's working directory.
     */
    private static void configureLogging() {
        LOGGER.setLevel(Level.ALL);
        LOGGER.setUseParentHandlers(true);
        try {
            FileHandler fileHandler = new FileHandler("cardealerApp.log", true);
            fileHandler.setLevel(Level.ALL);
            fileHandler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(fileHandler);
            LOGGER.info("Logging initialized. Log file: cardealerApp.log");
        } catch (IOException | SecurityException e) {
            LOGGER.log(Level.SEVERE, "Unable to initialize the log file handler.", e);
        }
    }

    /**
     * Loads vehicle records from a text file.
     * @param fileName input file path
     * @throws IOException if the file cannot be read
     * @throws IllegalArgumentException if a record is malformed
     */
    private static void loadVehicles(String fileName) throws IOException {
        LOGGER.info("loadVehicles called with file: " + fileName);
        List<String> lines = Files.readAllLines(Path.of(fileName), StandardCharsets.UTF_8);

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;

            String[] data = line.replace("\uFEFF", "").split("#");
            try {
                if (data.length < 6) {
                    throw new IllegalArgumentException("Vehicle record has fewer than 6 fields: " + line);
                }

                String type = data[0].trim();
                String brand = data[1].trim();
                double basePrice = Double.parseDouble(data[2].trim());
                int age = Integer.parseInt(data[3].trim());
                double km = Double.parseDouble(data[4].trim());
                Vehicle.FuelType fuelType =
                        Vehicle.FuelType.valueOf(data[5].trim().toUpperCase());

                if (type.equalsIgnoreCase("ELECTRIC")) {
                    if (data.length < 8) {
                        throw new IllegalArgumentException("Electric vehicle record has fewer than 8 fields: " + line);
                    }
                    int batteryCapacity = Integer.parseInt(data[6].trim());
                    boolean hasHeatPump = data[7].trim().equalsIgnoreCase("yes");
                    vehicles.add(new ElectricVehicle(brand, basePrice, age, km,
                            batteryCapacity, hasHeatPump));
                } else {
                    vehicles.add(new Vehicle(brand, basePrice, age, km, fuelType));
                }
                LOGGER.info("Loaded vehicle: " + brand);
            } catch (RuntimeException e) {
                LOGGER.log(Level.SEVERE, "Invalid vehicle record skipped: " + line, e);
                throw new IllegalArgumentException("Could not parse vehicle record: " + line, e);
            }
        }
        LOGGER.info("Finished loading vehicles. Count: " + vehicles.size());
    }

    /**
     * Adds demonstration vehicles when the input file is unavailable.
     */
    private static void addSampleVehicles() {
        LOGGER.info("addSampleVehicles called");
        vehicles.add(new Vehicle("Toyota Corolla", 5500000, 4, 75000, Vehicle.FuelType.HYBRID));
        vehicles.add(new Vehicle("Volkswagen Golf", 4200000, 6, 120000, Vehicle.FuelType.DIESEL));
        vehicles.add(new Vehicle("Ford Focus", 3100000, 8, 145000, Vehicle.FuelType.PETROL));
        vehicles.add(new Vehicle("BMW 320d", 7800000, 3, 60000, Vehicle.FuelType.DIESEL));
        vehicles.add(new Vehicle("Opel Astra", 2200000, 11, 190000, Vehicle.FuelType.PETROL));
        vehicles.add(new ElectricVehicle("Nissan Leaf", 4800000, 5, 65000, 40, false));
        vehicles.add(new ElectricVehicle("Tesla Model 3", 11500000, 2, 38000, 75, true));
        vehicles.add(new ElectricVehicle("Renault Zoe", 3900000, 6, 82000, 52, true));
        vehicles.add(new ElectricVehicle("Kia EV6", 13200000, 1, 15000, 77, true));
        vehicles.add(new ElectricVehicle("VW ID.3", 7100000, 4, 54000, 58, false));
    }

    /**
     * Creates the dealership summary report.
     * @return formatted report text
     */
    private static String createReport() {
        LOGGER.info("createReport called");
        StringBuilder output = new StringBuilder();

        if (vehicles.isEmpty()) {
            LOGGER.warning("No vehicles available to include in the report.");
            return "No vehicles found.";
        }

        double totalKm = 0;
        long totalValue = 0;
        Vehicle cheapest = vehicles.first();
        ElectricVehicle topElectric = null;
        int youngCount = 0;

        for (Vehicle vehicle : vehicles) {
            totalKm += vehicle.getKm();
            totalValue += vehicle.getFinalPrice();
            if (vehicle.getAge() < 5) youngCount++;

            if (vehicle instanceof ElectricVehicle) {
                ElectricVehicle electric = (ElectricVehicle) vehicle;
                if (topElectric == null || electric.getFinalPrice() > topElectric.getFinalPrice()) {
                    topElectric = electric;
                }
            }
        }

        double averageKm = totalKm / vehicles.size();
        double averagePrice = (double) totalValue / vehicles.size();

        output.append("1. Fleet Average Mileage: ")
                .append(String.format("%.2f", averageKm)).append(" km\n");
        output.append("2. Cheapest Vehicle: ").append(cheapest).append("\n");

        output.append("3. Top Electric Vehicle: ");
        if (topElectric != null) {
            output.append(topElectric.getBrand())
                    .append(", battery capacity: ").append(topElectric.getBatteryCapacity())
                    .append(" kWh, average annual km: ")
                    .append(String.format("%.2f", topElectric.averageKmPerYear())).append("\n");
        } else {
            output.append("No electric vehicles found.\n");
        }

        output.append("4. Total Fleet Inventory Value: ").append(totalValue).append("\n");
        output.append("5. Filtered Hybrid Inventory:\n");
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getFuelType() == Vehicle.FuelType.HYBRID
                    && vehicle.getFinalPrice() <= averagePrice) {
                output.append(vehicle).append("\n");
            }
        }

        output.append("6. Young Inventory Count: ").append(youngCount).append("\n");
        Vehicle selectedVehicle = vehicles.first();
        selectedVehicle.applyDiscount(10);
        output.append("7. Discount Simulation: ").append(selectedVehicle.getBrand())
                .append(" after 10% discount: ").append(selectedVehicle.getFinalPrice()).append("\n");

        LOGGER.info("Dealership report created successfully");
        return output.toString();
    }

    /**
     * Starts the dealership application, generates the report and writes it to disk.
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        LOGGER.info("Dealership application started");
        try {
            loadVehicles("vehicle.txt");
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not read vehicle.txt; using sample vehicles.", e);
            addSampleVehicles();
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.SEVERE, "Vehicle input contains invalid data; using sample vehicles.", e);
            vehicles.clear();
            addSampleVehicles();
        }

        String report = createReport();
        System.out.print(report);

        try {
            Files.writeString(Path.of("outputDealership.txt"), report, StandardCharsets.UTF_8);
            LOGGER.info("Report saved to outputDealership.txt");
            System.out.println("Report saved to outputDealership.txt");
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not write outputDealership.txt.", e);
            System.out.println("Could not write outputDealership.txt");
        }

        LOGGER.info("Dealership application finished");
    }
}
