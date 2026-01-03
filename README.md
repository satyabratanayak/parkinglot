# Parking Lot System (LLD + CLI)

A **menu-driven, terminal-based Parking Lot System** built using **Low-Level Design (LLD)** principles.  
The project focuses on clean domain modeling, parking spot allocation, ticket lifecycle management, fee calculation, and concurrency safety.

This project is intended for **LLD interviews, backend design practice, and assignments**.

---

## 📌 Problem Statement

Design a backend system for a smart parking lot that can:
- Allocate parking spots based on vehicle type
- Track vehicle entry and exit
- Calculate parking fees based on duration
- Maintain real-time availability
- Handle concurrent vehicle entries safely

---

## 🚀 Features

### Core Features
- Supports **Motorcycle, Car, and Bus**
- Automatic parking spot allocation
- Ticket generation on vehicle check-in
- Fee calculation on check-out (hourly, rounded up)
- Parking spot released after check-out
- Real-time availability tracking
- Thread-safe allocation (prevents double booking)

### CLI Features
- Menu-driven terminal interface
- Check-in a vehicle
- Check-out a vehicle
- View parking lot status
- View ticket details
- Exit application

---

## 🖥️ CLI Menu

```

==== Parking Lot Menu ====

1. Check-in Vehicle
2. Check-out Vehicle
3. View Parking Status
4. View Ticket Details
5. Exit

````

---

## ▶️ How to Run

### Prerequisites
- Java 17+
- Gradle

### Run Tests
```bash
./gradlew clean test
````

### Run Application (Terminal)

```bash
./gradlew run
```

---

## 🧱 Architecture Overview

### High-Level Architecture

```mermaid
flowchart LR
    CLI[Terminal CLI<br/>ParkingLotApplication]
    SERVICE[ParkingLotService]
    DOMAIN[Domain Layer]
    
    CLI --> SERVICE
    SERVICE --> DOMAIN
```

**Explanation**

* **CLI Layer**: Handles user input/output (menu-based)
* **Service Layer**: Orchestrates business logic (check-in, check-out, fee calculation)
* **Domain Layer**: Pure business models and rules

---

### Layered Architecture

```mermaid
flowchart TB
    subgraph CLI Layer
        A[ParkingLotApplication<br/>Menu Loop]
    end

    subgraph Service Layer
        B[ParkingLotService]
    end

    subgraph Domain Layer
        C[ParkingLot]
        D[ParkingFloor]
        E[ParkingSpot]
        F[Ticket]
        G[Vehicle]
        H[RateCard]
    end

    A --> B
    B --> C
    B --> F
    F --> G
    B --> H
    C --> D
    D --> E
```

---

### Domain Class Diagram (LLD)

```mermaid
classDiagram
    class ParkingLot {
        id
        availableCount()
        availableCountBySpotType()
    }

    class ParkingFloor {
        level
        availableCount()
    }

    class ParkingSpot {
        id
        spotType
        status
        hold()
        occupy()
        release()
    }

    class Ticket {
        id
        entryTime
        exitTime
        status
        close()
    }

    class Vehicle {
        registrationNumber
        type
    }

    class RateCard {
        hourlyRateFor()
    }

    ParkingLot "1" --> "many" ParkingFloor
    ParkingFloor "1" --> "many" ParkingSpot
    Ticket "1" --> "1" Vehicle
```

---

### Check-In Flow

```mermaid
sequenceDiagram
    participant User
    participant CLI
    participant Service
    participant Spot
    participant Ticket

    User ->> CLI: Select Check-in
    CLI ->> Service: checkIn(vehicle)
    Service ->> Spot: findAvailableSpot()
    Service ->> Spot: hold()
    Service ->> Spot: occupy()
    Service ->> Ticket: create()
    Service -->> CLI: return Ticket
```

---

### Check-Out Flow

```mermaid
sequenceDiagram
    participant User
    participant CLI
    participant Service
    participant Ticket
    participant Spot
    participant RateCard

    User ->> CLI: Select Check-out
    CLI ->> Service: checkOut(ticketId)
    Service ->> Ticket: validate ACTIVE
    Service ->> RateCard: get hourly rate
    Service ->> Ticket: close(exitTime)
    Service ->> Spot: release()
    Service -->> CLI: return receipt
```

---

### Concurrency Design

```mermaid
flowchart LR
    T1[Thread 1] --> LOCK[Reentrant Lock]
    T2[Thread 2] --> LOCK
    LOCK --> SERVICE[ParkingLotService]
```

**Guarantee**

* Only one thread can allocate or release a spot at a time
* Prevents double allocation during concurrent check-ins

---

## 🧪 Testing

* Unit tests cover:

    * Domain rules
    * Spot state transitions
    * Ticket lifecycle
    * Allocation and checkout flows
    * Concurrency safety
* Written using **JUnit 5**
* All commits are **runnable and cherry-pickable**

---

## 🧠 Design Decisions

* **Strict spot-to-vehicle type mapping** (simplified for clarity)
* **Hourly billing rounded up** (minimum 1 hour)
* **Single service entry point** for parking operations
* **CLI used only as a driver**, not for business logic
* In-memory storage for simplicity and clarity

---

## 🔮 Possible Enhancements

* Allow smaller vehicles to park in larger spots
* Add multiple floors with priority-based allocation
* Persist data using a database
* Add payment modes (UPI / Card / Cash)
* Expose REST APIs
* Admin commands to manage spots dynamically
* Reservation / pre-booking support
* Revenue and usage reports

---

## 📄 Summary

This project demonstrates:

* Strong **Low-Level Design**
* Clean separation of concerns
* Correct handling of concurrency
* Practical, usable terminal interface

Ideal for **LLD interviews, backend design practice, and system design discussions**.
