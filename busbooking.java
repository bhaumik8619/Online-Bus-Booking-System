import java.time.LocalDateTime;
import java.util.*;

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
}

enum BusType {
    AC_SLEEPER, NONAC_SLEEPER, AC_SEATER, NONAC_SEATER
}

// ---------------- Bus Class ----------------
class Bus {
    private static int idCounter = 100;
    private int busId;
    private String busType;
    private String route;
    private double fare;
    private int totalSeats;
    private double distance;
    ArrayList<Seat> seats;  // it stores the seat number, window status, booking status

    public Bus(String busType, String route, double fare, int totalSeats, double distance) {
        this.busId = ++idCounter;
        this.busType = busType;
        this.route = route;
        this.fare = fare;
        this.totalSeats = totalSeats;
        this.distance = distance;
        this.seats = new ArrayList<>();
        for (int i = 1; i <= totalSeats; i++) {
            boolean isWindow = (i % 4 == 1 || i % 4 == 0);  //it means remaining 1 or 0 when divided by 4,it is window seat
            seats.add(new Seat(i, isWindow));
        }
    }

    public int getBusId() { 
        return busId; 
    }
    public String getRoute() { 
        return route; 
    }
    public void setRoute(String newRoute) { 
        this.route = newRoute; 
    }
    public double getFare() { 
        return fare; 
    }
    public double getDistance() { 
        return distance; 
    }

    public int getAvailableSeats() {
        int count = 0;
        for (Seat s : seats) if (!s.isBooked) 
        count++;
        return count;
    }

    // Automatic seat assignment
    public ArrayList<Seat> assignSeats(int numPassengers) {
        ArrayList<Seat> assigned = new ArrayList<>();
        for (Seat s : seats) {
            if (!s.isBooked) {
                s.isBooked = true;
                assigned.add(s);
            }
            if (assigned.size() == numPassengers) {
                break;
            }
        }
        return assigned;
    }

    public void cancelSeats(ArrayList<Seat> cancelList) {
        for (Seat c : cancelList) {
            for (Seat s : seats) {
                if (s.seatNo == c.seatNo) s.isBooked = false;
            }
        }
    }

    @Override
    public String toString() {
        return busId + " | " + busType + " | Route: " + route + " | Distance: " + distance + " km" + " | Fare: ₹" + fare + " | Seats: " + totalSeats + " | Available: " + getAvailableSeats();
    }
}

// ---------------- Passenger Class ----------------
class Passenger {
    private static int idCounter = 500;
    private int passengerId;
    String name;
    int age;
    String gender;
    private Seat seat;  // it stores the seat assigned to the passenger

    public Passenger(String name, int age, String gender) {  //it is constructor
        this.passengerId = ++idCounter;
        this.name = name;
        this.age = age;
        this.gender = gender;
    }

    public void setSeat(Seat s) {  //connects this passenger to a specific seat.
        this.seat = s;
    }
    public Seat getSeat() {
        return seat; 
    }
    public int getPassengerId() {
        return passengerId;
    }

    @Override
    public String toString() {
        return passengerId + " | " + name + " | " + age + " | " + gender + " | Seat: " + seat.seatNo + " | Window: " + seat.isWindow + " | Booked: " + seat.isBooked;
    }
}

// ---------------- Ticket Class ----------------
class Ticket {
    private static int idCounter = 2000;
    private int ticketId;
    private ArrayList<Passenger> passengers;
    private Bus bus;  // the bus for which the ticket is issued
    private LocalDateTime issuedDate;

    public Ticket(ArrayList<Passenger> passengers, Bus bus) {
        this.ticketId = ++idCounter;
        this.passengers = passengers;
        this.bus = bus;
        this.issuedDate = LocalDateTime.now();
    }

    public void printTicket() {
        System.out.println("\n================= Online Bus Booking =================");
        System.out.println("Ticket ID: " + ticketId);
        System.out.println("Issued Date: " + issuedDate);
        System.out.println("Bus: " + bus.getRoute() + " (" + bus.getDistance() + " km)");
        System.out.println("Fare per passenger: ₹" + bus.getFare());
        System.out.println("------------------------------------------------------");
        System.out.printf("%-5s %-12s %-5s %-8s %-5s %-7s %-8s\n", "ID", "Name", "Age", "Gender", "Seat", "Window", "Booked");

        for (Passenger p : passengers) {
            System.out.printf("%-5d %-12s %-5d %-8s %-5d %-7b %-8b\n", p.getPassengerId(), p.name, p.age, p.gender, p.getSeat().seatNo, p.getSeat().isWindow, p.getSeat().isBooked);
        }

        System.out.println("------------------------------------------------------");
        System.out.println("Total Fare: ₹" + (bus.getFare() * passengers.size()));
        System.out.println("Remaining Seats: " + bus.getAvailableSeats());
        System.out.println("======================================================");
    }

    public Bus getBus() {  //getter method
        return bus;
    }
    public ArrayList<Passenger> getPassengers() {
        return passengers;
    }

    public void cancelPassenger(int passengerId) {
        Passenger toRemove = null;
        for (Passenger p : passengers) {
            if (p.getPassengerId() == passengerId) {
                toRemove = p;
                break;
            }
        }
        if (toRemove != null) {
            ArrayList<Seat> cancelSeats = new ArrayList<>();
            cancelSeats.add(toRemove.getSeat());
            bus.cancelSeats(cancelSeats);
            passengers.remove(toRemove);
            System.out.println("Passenger " + passengerId + " booking cancelled.");
        } else {
            System.out.println("Passenger ID not found.");
        }
    }
}

// ---------------- Admin Menu ----------------
class AdminMenu {
    public static void start(Scanner sc, ArrayList<Bus> buses) {  //start()- static method,run admin panel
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
                    System.out.print("Enter Bus Type (1-AC Sleeper, 2-NonAC Sleeper, 3-AC Seater, 4-NonAC Seater): ");
                    int type = sc.nextInt(); sc.nextLine();
                    String busType = "NonAC Seater";
                    double fare = 400; int seats = 40;

                    if(type == 1){ 
                        busType = "AC Sleeper"; fare=1000; seats=30; 
                    }
                    else if(type==2){ 
                        busType="NonAC Sleeper"; fare=500; seats=30; 
                    }
                    else if(type==3){ 
                        busType="AC Seater"; fare=800; seats=40; 
                    }

                    System.out.print("Enter Route: ");
                    String route = sc.nextLine();
                    System.out.print("Enter Distance (km): ");
                    double distance = sc.nextDouble();

                    buses.add(new Bus(busType, route, fare, seats, distance));
                    System.out.println("Bus Added Successfully!");
                    break;

                case 2:
                    System.out.println("\n--- All Buses ---");
                    for (Bus b : buses) {
                        System.out.println(b);
                    }
                    break;

                case 3:
                    System.out.print("Enter Bus ID to update route: ");
                    int id = sc.nextInt(); sc.nextLine();
                    for (Bus b : buses) {
                        if (b.getBusId() == id) {
                            System.out.print("Enter new Route: ");
                            String newRoute = sc.nextLine();
                            b.setRoute(newRoute);  // update the route using this method
                            System.out.println("Route updated!");
                        }
                    }
                    break;

                case 4: exit = true; 
                break;

                default: System.out.println("Invalid choice.");
            }
        }
    }
}

// ---------------- User Menu ----------------
class UserMenu {
    public static void start(Scanner sc, ArrayList<Bus> buses) {
        ArrayList<Passenger> passengers = new ArrayList<>();
        Ticket ticket = null;

        boolean exit = false;
        while (!exit) {
            System.out.println("\n--- User Panel ---");
            System.out.println("1. Add Passenger");
            System.out.println("2. Select Bus & Assign Seats");
            System.out.println("3. Preview Ticket");
            System.out.println("4. Make Payment & Confirm");
            System.out.println("5. Cancel Booking");
            System.out.println("6. Exit User");
            int choice = sc.nextInt(); sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Enter Name: "); 
                        String name = sc.nextLine();
                    System.out.print("Enter Age: "); 
                        int age = sc.nextInt(); sc.nextLine();
                    System.out.print("Enter Gender: "); 
                        String gender = sc.nextLine();
                    passengers.add(new Passenger(name, age, gender));
                    System.out.println("Passenger Added!");
                    break;

                case 2:
                    if (passengers.isEmpty()) { 
                        System.out.println("Add passengers first!"); 
                        break; 
                    }

                    System.out.println("--- Available Buses ---");
                    for (Bus b : buses) 
                        System.out.println(b.getBusId() + ". " + b.getRoute() + " | Available Seats: " + b.getAvailableSeats());

                    System.out.print("Enter Bus ID to book: ");
                    int id = sc.nextInt();
                    Bus selectedBus = null;
                    for (Bus b : buses) {
                        if (b.getBusId() == id) selectedBus = b;
                    }

                    if (selectedBus != null) {
                        System.out.print("How many passengers want to travel? ");
                        int numPassengers = sc.nextInt(); sc.nextLine();

                        if (numPassengers > selectedBus.getAvailableSeats()) {
                            System.out.println("Not enough seats! Available: " + selectedBus.getAvailableSeats());
                            break;
                        }

                        ArrayList<Seat> assignedSeats = selectedBus.assignSeats(numPassengers);
                        for (int i = 0; i < numPassengers; i++) passengers.get(i).setSeat(assignedSeats.get(i));

                        //create ticket
                        ticket = new Ticket(passengers, selectedBus);
                        System.out.println("Booking successful! Remaining seats: " + selectedBus.getAvailableSeats());

                    } else {
                        System.out.println("Invalid Bus ID.");
                    }
                    break;

                case 3:
                    if (ticket != null) ticket.printTicket();
                    else {
                        System.out.println("No ticket booked yet.");
                    }
                    break;

                case 4:
                    if (ticket == null) { 
                        System.out.println("No ticket booked."); 
                    } else {
                        System.out.print("Do you want to confirm booking? (yes/no): ");
                        String ans = sc.nextLine();
                        if (ans.equalsIgnoreCase("yes")) {
                            System.out.println("Payment Successful ");
                            ticket.printTicket();
                        } else System.out.println("Payment Cancelled");
                    }
                    break;

                case 5:
                    if (ticket != null && !ticket.getPassengers().isEmpty()) {
                        System.out.println("Current Passengers:");

                        for (Passenger p : ticket.getPassengers()) System.out.println(p.getPassengerId() + ". " + p.name);
                        System.out.print("Enter Passenger ID to cancel: ");

                        int pid = sc.nextInt(); sc.nextLine();
                        ticket.cancelPassenger(pid);

                    } else {
                        System.out.println("No booking found.");
                    }
                    break;

                case 6: 
                    exit = true; 
                    break;
                default: 
                    System.out.println("Invalid choice.");
            }
        }
    }
}

// ---------------- Main Project ----------------
public class busbooking {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Bus> buses = new ArrayList<>();
        boolean exit = false;   //loop control variable

        while (!exit) {
            System.out.println("\nLogin as: ");
            System.out.println("1. Admin");
            System.out.println("2. User");
            System.out.println("3. Exit");
            int role = sc.nextInt();

            switch (role) {
                case 1:
                    System.out.print("Enter Admin Password: ");
                    String pass = sc.next();
                    if (pass.equals("admin123")) {
                        AdminMenu.start(sc, buses);
                    } else {
                        System.out.println("Wrong password!");
                    }
                    break;
                case 2:
                    UserMenu.start(sc, buses);
                    break;
                case 3: 
                    exit = true; 
                    break;
                default: 
                    System.out.println("Invalid option.");
            }
        }
        sc.close();
    }
}