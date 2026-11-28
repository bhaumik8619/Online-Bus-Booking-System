# Online Bus Ticket Booking System (Java)

A console-based bus ticket booking application written in core Java for the **OOPJ (Object Oriented Programming with Java)** course project. It is modelled on platforms like redBus: an admin manages buses and routes, and passengers add their details, pick a bus and seats, pay, and receive a ticket.

The repository contains two versions of the program:

| Version | File | Description |
| ------- | ---- | ----------- |
| **Final (v2)** | `project.java` | Full OOP design: interface, abstract class, inheritance, polymorphism, custom exception, multithreading, route-distance lookup, per-km fare and discounts |
| **Initial (v1)** | `busbooking.java` | Earlier, simpler version: `ArrayList`-based, flat fare per bus type, automatic seat assignment and passenger-level cancellation |

---

## Features

### Admin panel (password protected)
- Add a bus (bus number, type, pickup and drop point)
- View all buses
- Update a bus route (the distance and fare are recalculated)

### User panel
- Add passengers (name, age, gender, contact)
- Choose a bus from the available list and select seats (window seats are marked `W`)
- Enter journey date and time
- Preview the ticket
- Make payment (UPI or Cash) with a **10% discount for 4 or more passengers**
- Printed ticket with ticket ID, booking time, journey time, per-passenger fare, total fare and remaining seats

### Fare calculation (final version)

`Fare = distance (km) × rate per km`

| Bus type | Rate per km | Seats |
| -------- | ----------- | ----- |
| AC Sleeper | ₹3.0 | 30 |
| NonAC Sleeper | ₹1.5 | 30 |
| AC Seater | ₹2.5 | 40 |
| NonAC Seater | ₹2.0 | 40 |

Distances come from a built-in route table (Valsad, Surat, Vadodara, Ahmedabad, Rajkot, Jamnagar, Junagadh, Mumbai). Routes work in both directions, and unknown routes default to 100 km.

---

## OOP Concepts Demonstrated

| Concept | Where it is used |
| ------- | ---------------- |
| Abstraction (abstract class) | `Vehicle` with abstract `getFare()` |
| Interface | `Bookable` (`bookSeat`, `isSeatAvailable`, `showSeats`) |
| Inheritance | `Bus extends Vehicle implements Bookable` |
| Method overriding | `Bus.getFare()` overrides `Vehicle.getFare()` |
| Method overloading (polymorphism) | `getFare()` and `getFare(int passengerCount)` |
| Encapsulation | Private fields with getters/setters in `Bus` |
| Static members | ID counters, `Bus.getDistanceBetween()` |
| Custom exception | `BhaumikException` thrown when a seat is already booked |
| Multithreading | `BookingThread` with `synchronized` to stop two users booking the same seat |
| Arrays and collections | Arrays in v2, `ArrayList` in v1 |

---

## Project Structure

```
.
├── project.java          # Final version (main class: project)
├── busbooking.java       # Initial version (main class: busbooking)
├── BusTypee.java         # Empty placeholder class (unused)
├── BusTypeusType.java    # Empty placeholder class (unused)
├── docs/
│   ├── OOPJ PROJECT.pdf  # Problem statement
│   ├── WEEK-1 OOPJ.pdf   # Week 1 report: study of the existing system
│   ├── WEEK-2 OOPJ.pdf   # Week 2 report: class design
│   └── WEEK-2.drawio.png # Class diagram
└── README.md
```

---

## Prerequisites

- JDK 11 or later (JDK 17+ recommended)
- A terminal, or any Java IDE (NetBeans, IntelliJ IDEA, Eclipse, VS Code)

Check your installation:

```bash
java -version
javac -version
```

---

## How to Run

`project.java` and `busbooking.java` define classes with the same names (`Bus`, `Seat`, `Ticket`, etc.), so **compile them separately** into different output folders.

**Final version**

```bash
javac -d out/v2 project.java
java -cp out/v2 project
```

**Initial version**

```bash
javac -d out/v1 busbooking.java
java -cp out/v1 busbooking
```

---

## Usage Guide

1. Start the program and choose **1. Admin**. Enter the password `admin123`.
2. Add at least one bus, for example:
   - Bus number: `GJ01AB1234`
   - Bus type: `3` (AC Seater)
   - Pickup: `Rajkot`, Drop: `Ahmedabad`
3. Exit the admin panel and choose **2. User**.
4. Add passengers (option 1), then select the bus and seats (option 2).
5. Preview the ticket (option 3), then confirm and pay (option 4).

Sample output:

```
===== Ticket Details =====
Ticket ID: 2001
Bus: GJ01AB1234 (Rajkot -> Ahmedabad)
Booking Time: 28-Nov-2026 10:30
Journey Time: 30-Nov-2026 08:00
--------------------------
501 | Aarav | 21 | Male | Contact: 9998887771 | Seat: 3
--------------------------
Fare per Passenger: ₹537.5
Total Fare: ₹537.5
Seats Remaining: 39
==========================
```

---

## Default Values

| Item | Value |
| ---- | ----- |
| Admin password | `admin123` |
| First bus ID | `101` |
| First passenger ID | `501` |
| First ticket ID | `2001` |
| Max buses (v2) | 10 |
| Max passengers per booking (v2) | 10 |

---

## Known Limitations

- All data is held in memory and is lost when the program exits (no file or database storage).
- Invalid input (for example, text where a number is expected) is not handled and will crash the program.
- In `project.java`, seats are reserved when the ticket is created, so declining the payment does not release them.
- `BookingThread` is implemented but is not connected to the menus yet.
- Ticket cancellation exists only in the initial version (`busbooking.java`).
- The admin password is hard-coded.

## Possible Improvements

- Save buses and bookings to a file or a database (JDBC)
- Add ticket cancellation and refunds to the final version
- Add search by route and delete bus (as listed in the problem statement)
- Validate all user input
- Add a simple Swing or JavaFX interface

---

## Author
Bhaumik – B.Tech CSE, Darshan Institute of Engineering & Technology
**Bhaumik A. Vaishnani**
B.Tech CSE, Darshan Institute of Engineering & Technology
Subject: OOPJ Project
