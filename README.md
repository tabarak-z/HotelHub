# HotelHub – Hotel Management System

## Project Overview
HotelHub is a hotel management system developed for the Advanced Software Engineering course at An-Najah National University.

The system redesigns a legacy hotel booking application using Object-Oriented Programming (OOP), SOLID principles, and design patterns to improve maintainability, flexibility, and extensibility.

## Features
- Room and guest management.
- Booking management and lifecycle control.
- Flexible pricing and discount policies.
- Payment and refund processing.
- Email and SMS notifications.
- Housekeeping and maintenance management.
- Occupancy and revenue reports.
- Undo and redo operations.
- Audit logging.

## Design Patterns
- **Factory Method:** Room creation.
- **Builder:** Booking creation.
- **Strategy:** Pricing and refund policies.
- **Decorator:** Booking extras.
- **Adapter:** Payment provider integration.
- **State:** Booking lifecycle management.
- **Observer:** Notifications and event handling.
- **Command:** Receptionist actions with undo and redo.

## Technologies and Tools
- Java 17+
- Eclipse IDE
- IntelliJ IDEA
- Git and GitHub
- UML

## How to Run

Java 17 or newer is required. Open the repository root in IntelliJ IDEA, select a locally installed JDK, and mark `HotelHub/src` as Sources Root if necessary. Use main class `ui.Main`, module `HotelHub`, and working directory `$PROJECT_DIR$/HotelHub`. Run the shared HotelHub Main configuration. If IntelliJ cannot find the saved SDK name, select your own JDK in Project Structure (Project and Modules > Dependencies).

Alternatively, from Git Bash in the repository root:

```bash
cd HotelHub
mkdir -p ../bin
find src -name '*.java' -print0 | xargs -0 javac --release 17 -d ../bin
java -cp ../bin ui.Main
java -cp ../bin ui.Main --acceptance
```

The menu opens by default; option 4 runs all 24 acceptance scenarios using isolated in-memory repositories and fixed dates. The default provider is PayFast; a manager can switch providers in the menu. For a different startup provider use `java -Dhotelhub.paymentProvider=GLOBALPAY -cp ../bin ui.Main`.

Reports attribute revenue to the check-in month, and occupancy counts the overlapping nights of confirmed, checked-in and checked-out bookings. Notifications and payment providers are console simulations supplied by the project or SDK, not live network services.

## Team Members
- Tabarak Zitawi
- Hala Madini

## Development Workflow
- Feature branches
- Meaningful commits
- Pull requests
- Code reviews

## Project Versions
- **v1.0:** System implementation before the change request.
- **v1.1:** Updated system after implementing the change request.

## Academic Information
- **University:** An-Najah National University
- **Course:** Advanced Software Engineering
- **Instructors:** Dr. Moamin Abughazala and Yanal Sweseh

