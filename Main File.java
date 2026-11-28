import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// ---------------- Custom Exception ----------------
class BhaumikException extends Exception {
    public BhaumikException(String s) {
        super(s);
    }
}


// ---------------- Interface ----------------
interface Bookable {
    boolean bookSeat(int seatNo);
    boolean isSeatAvailable(int seatNo);
    void showSeats();
}

// ---------------- Abstract Class ----------------
abstract class Vehicle {
    protected final int vehicleId;
    protected String vehicleType;

    public Vehicle(int id, String type) {
        this.vehicleId = id;
        this.vehicleType = type;
    }

    public abstract double getFare();
    public String getVehicleType() {
        return vehicleType;
    }
}

// ---------------- Seat Class ----------------
class Seat {
    int seatNo;
    boolean isWindow;
    boolean isBooked;

    public Seat(int seatNo, boolean isWindow) {
        this.seatNo = seatNo;
        this.isWindow = isWindow;
        this.isBooked = false;
    }

    public String toString() {
        return seatNo + (isWindow ? "W" : "") + (isBooked ? "(Booked)" : "");
    }
}

// ---------------- Bus Class (extends Vehicle, implements Bookable) ----------------
class Bus extends Vehicle implements Bookable {
    private static int idCounter = 100;
    private String busNo;
    private String pickupPoint;
    private String dropPoint;
    private double farePerKm;
    private int totalSeats;
    private double distance;
    Seat[] seats;

    public Bus(String busNo, String busType, String pickup, String drop, double distance, int totalSeats, double farePerKm) {
        super(++idCounter, busType); // calling parent class constructor
        this.busNo = busNo;
        this.pickupPoint = pickup;
        this.dropPoint = drop;
        this.distance = distance;
        this.totalSeats = totalSeats;
        this.farePerKm = farePerKm;

        seats = new Seat[totalSeats];
        for (int i = 0; i < totalSeats; i++) {
            boolean isWindow = ((i + 1) % 4 == 1 || (i + 1) % 4 == 0);
            seats[i] = new Seat(i + 1, isWindow);
        }
    }

    // ---------- Overridden method from Vehicle ----------
    @Override
    public double getFare() {
        return farePerKm * distance;
    }

    // ---------- Overloaded getFare method (Polymorphism) ----------
    public double getFare(int passengerCount) {
        return getFare() * passengerCount;
    }

    public int getBusId() { 
        return vehicleId; 
    }
    public String getBusNo() { 
        return busNo; 
    }
    public String getPickupPoint() { 
        return pickupPoint; 
    }
    public String getDropPoint() { 
        return dropPoint; 
    }

    public void setRoute(String pickup, String drop) {
        this.pickupPoint = pickup;
        this.dropPoint = drop;
        this.distance = getDistanceBetween(pickup, drop);
    }

    public int getAvailableSeats() {
        int count = 0;
        for (Seat s : seats) {
            if (!s.isBooked) {
                count++;
            }
        }
        return count;
    }

    @Override
    public boolean isSeatAvailable(int seatNo) {
        return seatNo > 0 && seatNo <= totalSeats && !seats[seatNo - 1].isBooked;
    }

    @Override
    public boolean bookSeat(int seatNo) {
        if (isSeatAvailable(seatNo)) {
            seats[seatNo - 1].isBooked = true;
            return true;
        }
        return false;
    }

    @Override
    public void showSeats() {
        System.out.print("Available seats: ");
        for (Seat s : seats)
            if (!s.isBooked) System.out.print(s.seatNo + (s.isWindow ? "W " : " "));
        System.out.println();
    }

    public static double getDistanceBetween(String pickup, String drop) {
        pickup = pickup.trim().toLowerCase();
        drop = drop.trim().toLowerCase();

        String[] routes = {
            "valsad-surat", "valsad-vadodara", "valsad-ahmedabad", "valsad-rajkot",
            "surat-vadodara", "surat-ahmedabad", "surat-rajkot",
            "vadodara-ahmedabad", "ahmedabad-rajkot", "rajkot-jamnagar",
            "ahmedabad-vadodara", "ahmedabad-surat", "ahmedabad-valsad",
            "rajkot-valsad", "rajkot-surat", "rajkot-junagadh","rajkot-mumbai"
        };

        double[] distances = {
            90.0, 240.0, 330.0, 602.0,
            140.0, 265.0, 535.0,
            110.0, 215.0, 90.0,
            110.0, 265.0, 330.0,
            602.0, 535.0, 110.0, 825.0
        };

        // --- Check both directions ---
        String key1 = pickup + "-" + drop;
        String key2 = drop + "-" + pickup;

        for (int i = 0; i < routes.length; i++) {
            if (routes[i].equals(key1) || routes[i].equals(key2)) {
                return distances[i];
            }
        }

        // --- Default distance if not found ---
        System.out.println("Distance not found for route " + pickup + " -> " + drop + ". Using default 100 km.");
        return 100.0;
    }

    public String toString() {
        return vehicleId + " | " + busNo + " | " + vehicleType + " | " + pickupPoint + " -> " + dropPoint + " | Fare: ₹" + getFare() + " | Seats Available: " + getAvailableSeats();
    }
}

// ---------------- Passenger Class ----------------
class Passenger {
    static int idCounter = 500;
    int passengerId;
    String name;
    int age;
    String gender;
    String contact;
    int seatNo;
    public Passenger(String name, int age, String gender, String contact, int seatNo) {
        this.passengerId = ++idCounter;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contact = contact;
        this.seatNo = seatNo;
    }
    public String toString() {
        return passengerId + " | " + name + " | " + age + " | " + gender + " | Contact: " + contact + " | Seat: " + seatNo;
    }
}

// ---------------- Ticket Class ----------------
class Ticket {
    static int idCounter = 2000;
    int ticketId;
    Bus bus;
    Passenger[] passengers;
    int passengerCount;
    LocalDateTime bookingTime;
    LocalDateTime journeyDateTime;

    public Ticket(Bus bus, Passenger[] passengers, int count, int[] seatNumbers, LocalDateTime journeyDateTime) throws BhaumikException {
    for (int seatNo : seatNumbers) {
        if (!bus.isSeatAvailable(seatNo)) {
            throw new BhaumikException("Booking failed! Seat " + seatNo + " is already booked or invalid.");
        }
    }
        for (int seatNo : seatNumbers) bus.bookSeat(seatNo);
        this.ticketId = ++idCounter;
        this.bus = bus;
        this.passengers = passengers;
        this.passengerCount = count;
        this.bookingTime = LocalDateTime.now();
        this.journeyDateTime = journeyDateTime;
    }

    public void printTicket() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
        System.out.println("\n===== Ticket Details =====");
        System.out.println("Ticket ID: " + ticketId);
        System.out.println("Bus: " + bus.getBusNo() + " (" + bus.getPickupPoint() + " -> " + bus.getDropPoint() + ")");
        System.out.println("Booking Time: " + bookingTime.format(f));
        System.out.println("Journey Time: " + journeyDateTime.format(f));
        System.out.println("--------------------------");
        for (int i = 0; i < passengerCount; i++)
            System.out.println(passengers[i]);
        System.out.println("--------------------------");
        System.out.println("Fare per Passenger: ₹" + bus.getFare());
        System.out.println("Total Fare: ₹" + bus.getFare(passengerCount)); 
        System.out.println("Seats Remaining: " + bus.getAvailableSeats());
        System.out.println("==========================");
    }
}

// ---------------- Thread Class to Simulate Multiple Users Booking Same Seat ----------------
class BookingThread extends Thread {
    private Bus bus;
    private int seatNo;
    private String passengerName;
    BookingThread(Bus bus, int seatNo, String passengerName) {
        this.bus = bus;
        this.seatNo = seatNo;
        this.passengerName = passengerName;
    }
    @Override
    public void run() {
        synchronized (bus) { // prevent two users from booking same seat at same time
            if (bus.isSeatAvailable(seatNo)) {
                bus.bookSeat(seatNo);
                System.out.println(passengerName + " successfully booked seat " + seatNo);
            } else {
                System.out.println(" " + passengerName + " failed! Seat " + seatNo + " already booked!");
            }
        }
    }
}

// ---------------- Admin Menu ----------------
class AdminMenu {
    public static void start(Scanner sc, Bus[] buses, int[] busCountRef) {
        boolean exit = false;
        while (!exit) {
            System.out.println("\n--- Admin Panel ---");
            System.out.println("1. Add Bus");
            System.out.println("2. Show All Buses");
            System.out.println("3. Update Route");
            System.out.println("4. Exit Admin");
            int choice = sc.nextInt(); sc.nextLine();

            switch (choice) {
                case 1:
                    if (busCountRef[0] >= buses.length) { 
                        System.out.println("Bus list full!"); 
                        break; 
                    }
                    System.out.print("Enter Bus Number: ");
                    String busNo = sc.nextLine();
                    System.out.print("Enter Bus Type (1-AC Sleeper, 2-NonAC Sleeper, 3-AC Seater, 4-NonAC Seater): ");
                    int type = sc.nextInt(); sc.nextLine();
                    String busType = "NonAC Seater";
                    int seats = 40;
                    double farePerKm = 2.0;
                    if (type == 1) { 
                        busType = "AC Sleeper"; farePerKm = 3.0; seats = 30;
                    } else if (type == 2) { 
                        busType = "NonAC Sleeper"; farePerKm = 1.5; seats = 30; 
                    } else if (type == 3) { 
                        busType = "AC Seater"; farePerKm = 2.5; seats = 40; 
                    }
                    System.out.print("Enter Pickup Point: ");
                    String pickup = sc.nextLine();
                    System.out.print("Enter Drop Point: ");
                    String drop = sc.nextLine();
                    double distance = Bus.getDistanceBetween(pickup, drop);
                    System.out.println("distance between " + pickup + " and " + drop + " is " + distance + " km.");
                    buses[busCountRef[0]++] = new Bus(busNo, busType, pickup, drop, distance, seats, farePerKm);
                    System.out.println("Bus added successfully!");
                    break;

                case 2:
                    if (busCountRef[0] == 0) System.out.println("No buses available.");
                    else {
                    for (int i = 0; i < busCountRef[0]; i++) {
                        System.out.println(buses[i]);
                    }}
                    break;

                case 3:
                    System.out.print("Enter Bus ID to update route: ");
                    int id = sc.nextInt(); sc.nextLine();
                    boolean found = false;
                    for (int i = 0; i < busCountRef[0]; i++) {
                        if (buses[i].getBusId() == id) {
                            System.out.print("Enter new Pickup Point: ");
                            String newPickup = sc.nextLine();
                            System.out.print("Enter new Drop Point: ");
                            String newDrop = sc.nextLine();
                            buses[i].setRoute(newPickup, newDrop);
                            found = true;
                            System.out.println("Route updated!");
                        }
                    }
                    if (!found) {
                        System.out.println("Bus not found.");
                    }
                    break;

                case 4: exit = true; 
                        break;
                default: 
                    System.out.println("Invalid choice.");
            }
        }
    }
}

// ---------------- User Menu ----------------
class UserMenu {
    public static void start(Scanner sc, Bus[] buses, int busCount) {
        Passenger[] passengers = new Passenger[10];
        int passengerCount = 0;
        Ticket ticket = null;
        boolean exit = false;
        while (!exit) {
            System.out.println("\n--- User Panel ---");
            System.out.println("1. Add Passenger");
            System.out.println("2. Select Bus & Assign Seats");
            System.out.println("3. Preview Ticket");
            System.out.println("4. Confirm Booking");
            System.out.println("5. Exit User");
            int choice = sc.nextInt(); sc.nextLine();
            switch (choice) {
                case 1:
                    if (passengerCount >= passengers.length) { 
                        System.out.println("Passenger list full!"); 
                        break; 
                    }
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Age: ");
                    int age = sc.nextInt(); sc.nextLine();
                    System.out.print("Enter Gender: ");
                    String gender = sc.nextLine();
                    System.out.print("Enter Contact Number: ");
                    String contact = sc.nextLine();
                    passengers[passengerCount++] = new Passenger(name, age, gender, contact, -1);
                    System.out.println("Passenger added!");
                    break;

                case 2:
                    if (busCount == 0) { 
                        System.out.println("No buses available!"); 
                        break; 
                    }
                    System.out.println("--- Available Buses ---");
                    for (int i = 0; i < busCount; i++) {
                        System.out.println(buses[i]);
                    }
                    System.out.print("Enter Bus ID to book: ");
                    int id = sc.nextInt(); sc.nextLine();
                    Bus selectedBus = null;
                    for (int i = 0; i < busCount; i++) {
                        if (buses[i].getBusId() == id) {
                            selectedBus = buses[i];
                        }
                    }
                    if (selectedBus == null) { 
                        System.out.println("Invalid Bus ID."); 
                        break; 
                    }
                    selectedBus.showSeats();
                    int[] seatNumbers = new int[passengerCount];
                    for (int i = 0; i < passengerCount; i++) {
                        boolean booked = false;
                        while (!booked) {
                            System.out.print("Enter seat number for " + passengers[i].name + ": ");
                            int seatNo = sc.nextInt(); sc.nextLine();
                            if (selectedBus.isSeatAvailable(seatNo)) {
                                seatNumbers[i] = seatNo;
                                passengers[i].seatNo = seatNo;
                                booked = true;
                            } else {
                                System.out.println("Seat not available! Choose another seat.");
                            }
                        }
                    }
                    System.out.print("Enter Journey Date & Time (yyyy-MM-dd HH:mm): ");
                    String journeyStr = sc.nextLine();
                    LocalDateTime journeyDateTime = LocalDateTime.parse(journeyStr.replace(" ", "T"));
                    try {
                        ticket = new Ticket(selectedBus, passengers, passengerCount, seatNumbers, journeyDateTime);
                        System.out.println("Booking successful!");
                    } catch (BhaumikException e) {
                        System.out.println(e.getMessage());
                        ticket = null;
                    }
                    break;

                case 3:
                    if (ticket != null) {
                        ticket.printTicket();
                    } else {
                        System.out.println("No ticket booked.");
                    }   
                    break;

                case 4:
                    if (ticket != null) {
                        System.out.print("Choose Payment Method (1-UPI, 2-Cash): ");
                        int payOpt = sc.nextInt(); sc.nextLine();
                        int persons = ticket.passengerCount;
                        double totalFare = ticket.bus.getFare() * persons;
                        int discount = (persons >= 4) ? 10 : 0;
                        System.out.println("Applying discount of " + discount + "% for " + persons + " passengers.");
                        double finalAmount = totalFare * (1 - discount / 100.0);
                        System.out.println("Base Fare: ₹" + totalFare);
                        System.out.println("Payable Amount: ₹" + finalAmount);
                        System.out.print("Confirm Payment? (yes/no): ");
                        String confirm = sc.nextLine();
                        if (confirm.equalsIgnoreCase("yes")) {
                            System.out.println("Payment Successful via " + 
                                (payOpt == 1 ? "UPI" : payOpt == 2 ? "Cash" : "Unknown") + "!");
                            ticket.printTicket();
                        } else {
                            System.out.println("Booking cancelled by user.");
                        }
                    } else {
                        System.out.println("No booking found.");
                    }
                    break;

                case 5: exit = true; 
                    break;
                default: {
                    System.out.println("Invalid choice.");
                }
            }
        }
    }
}

// ---------------- Main Class ----------------
public class project {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Bus[] buses = new Bus[10];
        int[] busCountRef = {0};
        boolean exit = false;
        while (!exit) {
            System.out.println("\nLogin as:");
            System.out.println("1. Admin");
            System.out.println("2. User");
            System.out.println("3. Exit");
            int role = sc.nextInt();
            switch (role) {
                case 1:
                    System.out.print("Enter Admin Password: ");
                    String pass = sc.next();
                    if (pass.equals("admin123")) AdminMenu.start(sc, buses, busCountRef);
                    else System.out.println("Wrong password!");
                    break;
                case 2:
                    UserMenu.start(sc, buses, busCountRef[0]);
                    break;
                case 3: exit = true; 
                    break;
                default: {
                    System.out.println("Invalid option.");
                }
            }
        }
        sc.close();
    }
}
