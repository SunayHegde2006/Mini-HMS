# Mini Hospital Management System (HMS)

> A full-featured Java desktop application demonstrating Object-Oriented Programming concepts with a premium dark-themed GUI.

**Course**: OOPJ (Object-Oriented Programming in Java)  
**Java Version**: 21+ (tested on Java 25)  
**GUI Framework**: Java Swing + FlatLaf Dark Theme

---

## Table of Contents

- [Dependencies](#dependencies)
- [How to Run](#how-to-run)
- [How the Program Works](#how-the-program-works)
- [Project Structure](#project-structure)
- [Code Documentation & Review](#code-documentation--review)
  - [Model Layer](#1-model-layer)
  - [Service Layer](#2-service-layer)
  - [Exception Layer](#3-exception-layer)
  - [GUI Layer](#4-gui-layer)
  - [Utility Layer](#5-utility-layer)
- [OOP Concepts Demonstrated](#oop-concepts-demonstrated)

---

## Dependencies

| Dependency | Version | Purpose |
|:---|:---|:---|
| **Java JDK** | 21 or higher | Compilation and runtime |
| **FlatLaf** | 3.5.4 | Modern flat look-and-feel for Swing (dark theme) |

FlatLaf is included as a JAR file in the `lib/` directory — **no internet or build tools required**.

---

## How to Run

### Option 1: One-Click (Windows)
```
.\run.bat
```

### Option 2: Manual (Any OS)

**Compile:**
```bash
javac -cp "lib/flatlaf-3.5.4.jar" -d out src/main/java/com/hms/model/*.java src/main/java/com/hms/exception/*.java src/main/java/com/hms/util/*.java src/main/java/com/hms/service/*.java src/main/java/com/hms/gui/*.java src/main/java/com/hms/Main.java
```

**Run:**
```bash
java --enable-native-access=ALL-UNNAMED -cp "out;lib/flatlaf-3.5.4.jar" com.hms.Main
```

> **Note**: On macOS/Linux, replace `;` with `:` in the classpath separator.

---

## How the Program Works

The application launches a dark-themed window with **5 tabs** on the left sidebar:

### 1. Patients Tab
- Fill in the form (Name, Age, Phone, Gender, Emergency Level) and click **"+ Add Patient"**
- Click any row in the table to load its data into the form for editing
- Use **"Edit"** to save changes or **"Delete"** to remove a patient

### 2. Doctors Tab
- Add doctors with their specialization (8 presets like Cardiology, Neurology, etc.)
- The specialization dropdown is editable — you can type custom specializations
- Same Edit/Delete workflow as the Patients tab

### 3. Appointments Tab
- Select a Patient and Doctor from the dropdowns (auto-populated from their tabs)
- Enter a date/time in `dd-MM-yyyy HH:mm` format and a duration in minutes
- Click **"+ Book"** to schedule
- **Clash Detection**: If you try to book an overlapping time for the same doctor, the app shows an error dialog
- Use **"Complete"** or **"Cancel"** to manage appointment lifecycle

### 4. Billing Tab
- Select a **completed** appointment and click **"Generate Bill"**
- A consultation fee is auto-calculated based on the doctor's specialization
- Add extra line items (Lab Tests, Medications, Room Charges)
- Click a bill row to see a **live invoice preview** on the right
- Use **"Mark Paid"** to finalize

### 5. Emergency Tab (Bonus)
- Select a patient and click **"Enqueue"** to add them to the emergency queue
- The `PriorityQueue` automatically orders patients by severity:
  - Level 1 `[!!!] CRITICAL` is seen **first**
  - Level 5 `[-] ROUTINE` is seen **last**
- Click **"Dequeue Next"** to serve the most critical patient
- The dashboard shows queue size, next patient, and a priority-ordered table

---

## Project Structure

```
OOPJ Project/
├── run.bat                              # One-click build & launch (Windows)
├── lib/
│   └── flatlaf-3.5.4.jar               # Dark theme library (no install needed)
├── out/                                 # Compiled .class files (auto-generated)
├── src/main/java/com/hms/
│   ├── Main.java                        # Entry point
│   ├── model/                           # Data models
│   │   ├── Person.java                  # Abstract base class
│   │   ├── Patient.java                 # Extends Person
│   │   ├── Doctor.java                  # Extends Person
│   │   ├── Appointment.java             # Links Patient <-> Doctor
│   │   ├── Bill.java                    # Invoice with line items
│   │   └── Billable.java               # Sealed interface for billing types
│   ├── service/                         # Business logic layer
│   │   ├── HospitalService.java         # Generic CRUD interface
│   │   ├── PatientService.java          # Patient management
│   │   ├── DoctorService.java           # Doctor management
│   │   ├── AppointmentService.java      # Scheduling + clash detection
│   │   ├── BillingService.java          # Invoice generation
│   │   └── EmergencyQueueService.java   # Priority queue
│   ├── exception/                       # Custom exceptions
│   │   ├── InvalidPatientDataException.java
│   │   ├── AppointmentClashException.java
│   │   └── RecordNotFoundException.java
│   ├── util/
│   │   └── IdGenerator.java             # Thread-safe ID generation
│   └── gui/                             # Swing GUI components
│       ├── StyledComponents.java        # Reusable dark-themed UI kit
│       ├── MainFrame.java               # 5-tab window shell
│       ├── PatientPanel.java            # Patient CRUD panel
│       ├── DoctorPanel.java             # Doctor CRUD panel
│       ├── AppointmentPanel.java        # Appointment scheduling panel
│       ├── BillingPanel.java            # Invoice panel
│       └── EmergencyPanel.java          # Emergency queue dashboard
└── README.md                            # This file
```

---

## Code Documentation & Review

### 1. Model Layer

#### `Person.java` — Abstract Base Class
```java
public abstract class Person {
    private String id, name, phone;
    private Gender gender;
    public abstract String getRoleSummary(); // Polymorphic method
}
```
- **Design**: Abstract class enforcing that all subclasses implement `getRoleSummary()`
- **Encapsulation**: All fields are `private` with getters/setters
- **Equality**: `equals()` and `hashCode()` based on `id` field
- **Pattern**: Uses `instanceof` pattern matching in `equals()`

#### `Patient.java` — Extends Person
- Adds `age`, `emergencyLevel` (1–5), and `medicalHistory` (ArrayList)
- `getTriageLabel()` uses **switch expression** (Java 14+) for severity mapping
- `getMedicalHistory()` returns a **defensive copy** to prevent external mutation
- `setEmergencyLevel()` validates range (1–5) with `IllegalArgumentException`

#### `Doctor.java` — Extends Person
- Contains nested **Record class** `TimeSlot(day, startTime, endTime)` (Java 16+)
- `TimeSlot.overlapsWith()` implements interval overlap logic
- `getAvailableSlots()` returns a defensive copy

#### `Appointment.java` — Scheduling Entity
- Links a `Patient` and `Doctor` with a `LocalDateTime` and duration
- `clashesWith(Appointment)` detects time overlap for the **same doctor**
- Uses `DateTimeFormatter` for display formatting
- `Status` enum tracks lifecycle: `SCHEDULED → IN_PROGRESS → COMPLETED / CANCELLED`

#### `Billable.java` — Sealed Interface
```java
public sealed interface Billable
    permits Consultation, LabTest, Medication, RoomCharge { ... }
```
- **Sealed interface** (Java 17+): Only 4 permitted implementations
- Each implementation is a **Record** with `description()` and `cost()` methods
- `Medication` and `RoomCharge` override `cost()` with quantity-based calculation
- Enables **exhaustive pattern matching** in `switch` expressions

#### `Bill.java` — Invoice Model
- Contains `List<Billable>` line items, uses `Stream.mapToDouble().sum()` for totals
- `getItemizedBreakdown()` uses **pattern matching on sealed types** in switch:
  ```java
  String category = switch (item) {
      case Billable.Consultation c -> "CONSULT";
      case Billable.LabTest l      -> "LAB";
      case Billable.Medication m   -> "PHARMA";
      case Billable.RoomCharge r   -> "ROOM";
  };
  ```

---

### 2. Service Layer

#### `HospitalService<T>` — Generic CRUD Interface
```java
public interface HospitalService<T> {
    void add(T entity);
    void update(String id, T entity);
    boolean remove(String id);
    Optional<T> findById(String id);
    List<T> getAll();
}
```
- **Generics**: Type parameter `<T>` allows reuse for Patient, Doctor, Appointment
- **Optional**: `findById()` returns `Optional<T>` for null-safe lookups

#### `PatientService.java`
- Implements `HospitalService<Patient>` with `ArrayList<Patient>` storage
- `addWithValidation()` throws **checked** `InvalidPatientDataException` if:
  - Name is blank, age is out of range (1–150), phone is missing, gender is null
- `searchByName()` uses **Stream API** with case-insensitive partial matching

#### `DoctorService.java`
- Implements `HospitalService<Doctor>` with `ArrayList<Doctor>` storage
- `findBySpecialization()` filters by specialization using Stream API

#### `AppointmentService.java`
- `add()` iterates all existing appointments and calls `clashesWith()` on each
- Throws **unchecked** `AppointmentClashException` if overlap detected (skips cancelled ones)
- `cancel()` and `complete()` use `Optional.orElseThrow()` for safe ID lookup

#### `BillingService.java`
- `createBill()` auto-generates a consultation charge with fee by specialization:
  ```java
  private double getConsultationFee(String specialization) {
      return switch (specialization.toLowerCase()) {
          case "cardiology", "neurology", "oncology" -> 1500.0;
          case "orthopedics", "dermatology"          -> 1000.0;
          case "pediatrics", "ent"                   -> 700.0;
          case "general medicine"                    -> 500.0;
          default                                    -> 600.0;
      };
  }
  ```
- `getTotalRevenue()` chains `.filter(Bill::isPaid).mapToDouble(Bill::getTotal).sum()`

#### `EmergencyQueueService.java`
- Uses `PriorityQueue<Patient>` with `Comparator.comparingInt(Patient::getEmergencyLevel)`
- Level 1 (CRITICAL) is dequeued **before** Level 5 (ROUTINE)
- `getOrderedSnapshot()` drains a copy of the queue to produce an ordered list (since `PriorityQueue.iterator()` does NOT guarantee order)

---

### 3. Exception Layer

| Exception | Type | Thrown When |
|:---|:---|:---|
| `InvalidPatientDataException` | **Checked** (`extends Exception`) | Patient validation fails (blank name, bad age, missing phone) |
| `AppointmentClashException` | **Unchecked** (`extends RuntimeException`) | New appointment overlaps existing one for same doctor |
| `RecordNotFoundException` | **Unchecked** (`extends RuntimeException`) | ID lookup returns no result |

- `InvalidPatientDataException` carries the `field` name that failed validation
- `AppointmentClashException` carries the `existingAppointment` that caused the clash
- `RecordNotFoundException` carries `entityType` and `entityId`

---

### 4. GUI Layer

#### `StyledComponents.java` — Design System
- **Color Palette**: Deep navy-black primary (`#181820`), indigo accent (`#6366F1`)
- Factory methods: `primaryButton()`, `dangerButton()`, `successButton()`, `textField()` with placeholder, `comboBox()`, `styledTable()` with dark header
- `formRow()` creates consistent label + input layouts
- Hover effects on buttons (color transitions)

#### `MainFrame.java` — Application Shell
- Left-sided `JTabbedPane` with 5 tabs
- Tab change listener refreshes dependent combos (Appointments refreshes patient/doctor lists)
- Header with title + subtitle, footer with version info

#### Panel Architecture
Each panel follows the same pattern:
1. **Left side**: Form card with inputs + action buttons
2. **Right side**: Data table with selection-to-form binding
3. **JSplitPane**: Divides form and table

---

### 5. Utility Layer

#### `IdGenerator.java`
- Uses `AtomicInteger` for thread-safe sequential ID generation
- Produces formatted IDs: `PAT-001`, `DOC-001`, `APT-001`, `BIL-001`
- Private constructor prevents instantiation (utility class pattern)

---

## OOP Concepts Demonstrated

| # | Concept | File(s) | Implementation |
|---|:---|:---|:---|
| 1 | **Abstraction** | `Person.java` | Abstract class with abstract `getRoleSummary()` |
| 2 | **Encapsulation** | All models | Private fields, public getters/setters, defensive copies |
| 3 | **Inheritance** | `Patient.java`, `Doctor.java` | Both extend `Person`, override methods |
| 4 | **Polymorphism** | `Billable.java` | Sealed interface, 4 implementations with different `cost()` |
| 5 | **Interface** | `HospitalService.java` | Generic CRUD contract implemented by 3 services |
| 6 | **Generics** | `HospitalService<T>` | Type-safe service operations |
| 7 | **Collections (ArrayList)** | All services | In-memory data storage |
| 8 | **Collections (PriorityQueue)** | `EmergencyQueueService.java` | Emergency triage ordering |
| 9 | **Exception Handling** | `AppointmentService`, `PatientService` | Checked + unchecked custom exceptions |
| 10 | **Records** | `Doctor.TimeSlot`, `Billable.*` | Immutable value objects (Java 16+) |
| 11 | **Sealed Interface** | `Billable.java` | Controlled implementation with exhaustive matching |
| 12 | **Switch Expressions** | `Patient`, `Bill`, `BillingService` | Enhanced switch with arrow syntax |
| 13 | **Stream API** | `Bill`, services | Filtering, mapping, reducing |
| 14 | **Optional** | `HospitalService.findById()` | Null-safe return type |
| 15 | **GUI (Swing)** | `gui/` package | Dark-themed tabbed interface with FlatLaf |

---

## License

This project was built as an academic assignment for the OOPJ course (2026).
Built by Sunay Hegde (C022) and Om Gawali (C019).
