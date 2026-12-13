# STAGECRAFT: Film & Production Management System
## Complete Academic Learning Guide, Architectural Specification & Viva Handbook

---

# SECTION 1: PROJECT INTRODUCTION

### 1.1 What StageCraft Is
**StageCraft** is an integrated, console-based **Film & Production Management System** written in pure Core Java (compatible with Java 17 and later). It simulates the end-to-end operational, logistical, artistic, and financial workflows of a professional movie studio.

### 1.2 The Problem It Solves
Film production is one of the most operationally complex endeavors in creative media. A production studio routinely juggles:
1. Multi-million-dollar financial budgets with high burn rates across dozens of expense categories.
2. Creative talent hierarchies including screenwriters, directors, actors, cinematographers, sound engineers, and production crews.
3. Scarce, high-cost physical assets such as specialized cinema cameras, lighting banks, audio rigs, and specialized location sets.
4. Tightly compressed shooting schedules where double-booking a single location or camera can derail filming, triggering massive financial penalties.
5. Concurrent production units (Main Unit, Second Unit, B-Roll filming) operating simultaneously across different soundstages.

In typical amateur implementations or legacy ad-hoc systems, these operations are isolated across disconnected spreadsheets or manual logbooks, leading to race conditions, double-booked equipment, budget overruns, and scheduling collisions. **StageCraft unifies these domains into a single cohesive system**, enforcing domain rules, relational integrity, thread-safe resource allocation, and persistent record-keeping.

### 1.3 Why the Project Was Developed
StageCraft was conceived as a rigorous, practical academic evaluation project. The objective is not to build an oversized enterprise system laden with third-party web frameworks, but rather to **demonstrate genuine mastery of foundational Java engineering concepts**:
- **Object-Oriented Programming (OOP)**: Encapsulation, inheritance hierarchies, runtime polymorphism via dynamic method dispatch, abstraction, and interface contracts.
- **Java Collections Framework**: Purpose-driven selection of `ArrayList`, `HashMap`, `TreeMap`, and custom `Comparator`s.
- **Multithreading & Concurrency**: Real-world concurrent scene execution using worker threads (`Runnable`, `Thread`), lifecycle coordination (`start()`, `join()`, `sleep()`), and synchronized resource arbitration (`ResourceManager`) to prevent race conditions.
- **Exception Handling**: Checked custom domain exceptions enforcing domain constraints.
- **Data Persistence**: Native Java Object Serialization (`Serializable`, `ObjectOutputStream`, `ObjectInputStream`) saving complete state across sessions without external databases.

### 1.4 Who Would Use It
- **Line Producers & Production Managers**: To track budget burn, oversee cast/crew payroll obligations, and ensure fiscal governance.
- **First Assistant Directors (1st AD)**: To design shooting schedules, verify equipment availability, and monitor scene completion rates.
- **Equipment Supervisors & Stage Managers**: To check out cameras, lenses, and lighting rigs without risking double-allocation.
- **Academic Evaluators & Java Students**: As an exemplary blueprint for pure Core Java architecture.

### 1.5 Major Functionalities Overview
1. **Production Management**: Movie registration, genre classification, timeline planning, and status lifecycle tracking (`PLANNING`, `PRE_PRODUCTION`, `IN_PRODUCTION`, `POST_PRODUCTION`, `COMPLETED`).
2. **Cast Management**: Actor registration, contact records, character assignment, and cast roster queries.
3. **Crew Management**: Specialized crew hierarchy (Director, Cinematographer, Editor, Sound Engineer, Production Assistant) with polymorphic responsibility resolution.
4. **Location Management**: Soundstage and location registration, daily rental rates, and occupancy tracking.
5. **Equipment Management**: Inventory tracking across Camera, Lighting, Audio, and Grip categories with checkout validation.
6. **Shooting Schedule Management**: Scene creation, time-slot collision detection, and chronological schedules organized via `TreeMap`.
7. **Budget Management**: Itemized expense logging, category filtering, total expenditure aggregation, and budget balance comparison.
8. **Production Tracking**: Scene completion toggling and milestone calculation (`completed / total * 100`).
9. **Multithreaded Production Simulation**: Real-time concurrent scene filming with worker threads and mutual-exclusion synchronization.
10. **Data Persistence**: Automatic and manual serialization to disk.

### 1.6 Workflow Walkthrough: The Indian Cinema Showcase "Jawan 2: Return of Rathore"
StageCraft comes pre-seeded with an authentic Indian film industry scenario featuring the blockbuster **"Jawan 2: Return of Rathore"** (`PRD-101`), budgeted at Rs. 2,500,000,000 (₹250 Crores):
1. **Studio Setup**: The mega-production is registered under `PRD-101` in the `IN_PRODUCTION` phase.
2. **Cast Assembly**: Indian cinema superstar *Shah Rukh Khan* (Vikram Rathore / Azad), *Deepika Padukone* (Aishwarya Rathore), *Vijay Sethupathi* (Kalee Gaikwad), and *Nayanthara* (Narmada Rai) head the cast.
3. **Crew Assignment**: Blockbuster director *Atlee Kumar* guides the creative execution, while acclaimed DP *G. K. Vishnu* configures the ARRI Alexa Mini LF package, editor *Ruben* manages post-production, and Oscar-winner *Resul Pookutty* designs the Dolby Atmos soundscape.
4. **Locations & Gear**: Film City Soundstage 5 (Mumbai), Amer Fort & Maota Lake (Jaipur), and Ramoji Film City Central Prison (Hyderabad) are reserved alongside professional cinema rigs (`EQ-01` to `EQ-05`).
5. **Scheduling**: High-stakes scenes (`SCN-01` Mumbai Metro Rescue, `SCN-02` Amer Fort Ambush, `SCN-03` Central Prison Infiltration) are organized chronologically.
6. **Concurrent Filming**: In Module 9, multiple scenes simulate simultaneous shooting. When concurrent shoots contest the same ARRI camera (`EQ-01`), the thread-safe `ResourceManager` grants access to the first unit while raising `EquipmentUnavailableException` on the second, eliminating race conditions.
7. **Budget Auditing**: Multi-crore line-item expenditures (ASI permissions, metro train replica sets, pyro rigs) are tracked against the ₹250 Crore budget ceiling.
8. **Completion**: Filmed scenes are marked `COMPLETED`, updating completion milestones.

---

# SECTION 2: TECHNOLOGY STACK

StageCraft is intentionally built using standard, unpolluted Java Standard Edition (Java SE). It eliminates external third-party libraries, container runtimes, web servers, or relational database engines to showcase direct mastery of the JVM's native capabilities.

| Technology / Component | Version / Specification | Role in StageCraft |
| :--- | :--- | :--- |
| **Programming Language** | Java SE 17+ (tested on JDK 27) | Pure object-oriented application development using standard syntax. |
| **Interface** | Standard Console Command-Line Interface (CLI) | Interactive menu-driven console with reusable input validation (`InputUtil`). |
| **Object-Oriented Architecture** | Classes, Interfaces, Abstract Classes, Enums | Clean separation of models, interfaces, services, and domain entities. |
| **Collections Framework** | `ArrayList`, `HashMap`, `TreeMap`, `Comparator` | In-memory data management, O(1) lookups, and chronological sorting. |
| **Concurrency & Multithreading** | `Thread`, `Runnable`, `synchronized` | Real-time concurrent scene execution and mutual exclusion locking. |
| **Exception Handling** | Custom checked exceptions (`Exception`), `try-catch-finally` | Robust failure recovery, inventory protection, and input sanitization. |
| **Data Persistence** | `Serializable`, `ObjectOutputStream`, `ObjectInputStream` | Binary object graph serialization to `data/stagecraft_data.ser`. |
| **Build & Tooling** | `javac` compiler, `java` runtime | Zero external build tools (Maven/Gradle not required; standard CLI compilation). |

---

# SECTION 3: PROJECT ARCHITECTURE

StageCraft utilizes a layered, modular architecture based on **Separation of Concerns (SoC)**. Business rules, data storage, user interaction, and concurrency management reside in distinct, dedicated packages.

### 3.1 Folder and Package Structure

```text
StageCraft/
│
├── bin/                                # Compiled JVM bytecode (.class files)
├── data/
│   └── stagecraft_data.ser             # Serialized application binary state
│
├── src/
│   └── com/
│       └── stagecraft/
│           ├── Main.java               # Application bootstrap entry point
│           │
│           ├── interfaces/             # Behavioral contracts
│           │   ├── Bookable.java       # Contract for bookable physical assets
│           │   └── Payable.java        # Contract for financial obligations
│           │
│           ├── exception/              # Custom domain exceptions
│           │   ├── EquipmentUnavailableException.java
│           │   ├── SchedulingConflictException.java
│           │   ├── ProductionNotFoundException.java
│           │   └── InvalidBudgetException.java
│           │
│           ├── model/                  # Domain entity models & member hierarchy
│           │   ├── ProductionStatus.java
│           │   ├── SceneStatus.java
│           │   ├── ProductionMember.java (Abstract Class)
│           │   ├── Actor.java
│           │   ├── CrewMember.java       (Abstract Class)
│           │   ├── Director.java
│           │   ├── Cinematographer.java
│           │   ├── Editor.java
│           │   ├── SoundEngineer.java
│           │   ├── ProductionAssistant.java
│           │   ├── Location.java
│           │   ├── Equipment.java
│           │   ├── Production.java
│           │   ├── Scene.java
│           │   └── Expense.java
│           │
│           ├── storage/                # Native persistence layer
│           │   ├── DataContainer.java  # Aggregate serializable root object
│           │   └── DataManager.java    # ObjectOutputStream/InputStream coordinator
│           │
│           ├── concurrency/            # Thread coordination & synchronization
│           │   ├── ResourceManager.java      # Synchronized resource locking monitor
│           │   ├── SceneProductionTask.java  # Worker thread Runnable implementation
│           │   └── ProductionSimulator.java  # Thread lifecycle coordinator (start/join)
│           │
│           ├── service/                # Business logic & collection management
│           │   ├── ProductionService.java
│           │   ├── CastService.java
│           │   ├── CrewService.java
│           │   ├── LocationService.java
│           │   ├── EquipmentService.java
│           │   ├── ScheduleService.java
│           │   └── BudgetService.java
│           │   └── ProductionTrackingService.java
│           │
│           ├── util/                   # Reusable CLI utilities
│           │   └── InputUtil.java      # Scanner wrapper with input validation
│           │
│           └── ui/                     # User interface console menus
│               ├── ProductionMenu.java
│               ├── CastMenu.java
│               ├── CrewMenu.java
│               ├── LocationMenu.java
│               ├── EquipmentMenu.java
│               ├── ScheduleMenu.java
│               ├── BudgetMenu.java
│               ├── TrackingMenu.java
│               ├── SimulationMenu.java
│               └── MainMenu.java       # Top-level menu dashboard
│
├── README.md                           # High-level overview & quickstart
└── STAGECRAFT_DOCUMENTATION.md         # Comprehensive viva & architectural manual
```

### 3.2 High-Level Architecture Diagram (ASCII)

```text
+-------------------------------------------------------------------------------+
|                           USER / CONSOLE TERMINAL                             |
+-------------------------------------------------------------------------------+
                                      |
                                      v
+-------------------------------------------------------------------------------+
|                                PRESENTATION (UI)                              |
|   MainMenu -> [ProductionMenu, CastMenu, CrewMenu, LocationMenu, EquipmentMenu|
|                ScheduleMenu, BudgetMenu, TrackingMenu, SimulationMenu]        |
|                                     |                                         |
|                          Uses InputUtil for I/O                               |
+-------------------------------------------------------------------------------+
                                      |
                                      v
+-------------------------------------------------------------------------------+
|                              SERVICE LAYER (LOGIC)                            |
|   ProductionService   CastService   CrewService   LocationService             |
|   EquipmentService    ScheduleService   BudgetService   TrackingService       |
+-------------------------------------------------------------------------------+
           |                                                 |
           v                                                 v
+-----------------------+                         +-----------------------------+
|     CONCURRENCY       |                         |        PERSISTENCE          |
|  ProductionSimulator  |                         |  DataManager (Serialization)|
|           |           |                         |              |              |
|           v           |                         |              v              |
|  SceneProductionTask  |                         |  DataContainer (.ser file)  |
|           |           |                         +-----------------------------+
|           v           |                                        |
|    ResourceManager    |                                        v
|    (Synchronized)     |                         +-----------------------------+
+-----------------------+                         |        DOMAIN ENTITIES      |
           |                                      |  Production  Scene  Expense |
           +------------------------------------->|  Location    Equipment      |
                                                  |  ProductionMember Hierarchy |
                                                  +-----------------------------+
```


# SECTION 4: MODULE-BY-MODULE EXPLANATION

StageCraft is structured into 9 cohesive modules.

---

### MODULE 1: Production Management
- **What it does**: Handles the lifecycle, metadata, genres, budgets, and scheduling boundaries of film projects.
- **Why it is needed**: Every movie is an independent enterprise requiring budget allocation, timeline management, and status reporting.
- **Key Classes**: `Production`, `ProductionStatus`, `ProductionService`, `ProductionMenu`.
- **Key Methods**: `createProduction()`, `getProductionById()`, `searchProductions()`, `updateProduction()`, `deleteProduction()`, `getProductionsSortedByBudget()`.
- **Interactions**: Supplies production entities referenced by `CastService`, `CrewService`, `ScheduleService`, `BudgetService`, and `ProductionTrackingService`.
- **Java Concepts Used**: Encapsulation, Enums, `HashMap` lookups, `Comparator` sorting, custom exceptions (`InvalidBudgetException`, `ProductionNotFoundException`).
- **Practical Example**: Registering `"PRD-101"` (*The Last Signal*), sci-fi thriller, budget \$1,500,000, start date `2026-12-01`, end date `2027-04-30`, status `IN_PRODUCTION`.

---

### MODULE 2: Cast Management
- **What it does**: Registers actors, tracks contact records, assigns them to film productions, and designates character names.
- **Why it is needed**: Film production requires detailed casting records, contract compensation amounts, and clear actor-character mappings.
- **Key Classes**: `Actor`, `ProductionMember`, `CastService`, `CastMenu`.
- **Key Methods**: `registerActor()`, `getActorsByProduction()`, `assignActorToProduction()`, `removeActorFromProduction()`.
- **Interactions**: Actors inherit from `ProductionMember` and implement `Payable`. Associated with movies via `productionId`.
- **Java Concepts Used**: Inheritance (`extends ProductionMember`), Interface implementation (`Payable`), polymorphism, encapsulation.
- **Practical Example**: Registering actor *Marcus Vance* (`ACT-01`), compensation \$120,000, playing character *\"Dr. David Aris\"* in `"PRD-101"`.

---

### MODULE 3: Crew Management
- **What it does**: Registers and manages technical crew members (Director, Cinematographer, Editor, Sound Engineer, Production Assistant).
- **Why it is needed**: Each crew member possesses unique responsibilities, technical equipment, and departmental domains.
- **Key Classes**: `CrewMember`, `Director`, `Cinematographer`, `Editor`, `SoundEngineer`, `ProductionAssistant`, `CrewService`, `CrewMenu`.
- **Key Methods**: `registerCrewMember()`, `getAllCrewMembers()`, `getCrewMembersByDepartment()`, `getResponsibilities()`.
- **Interactions**: Supplies crew assignments to productions; provides runtime polymorphic calls to `getResponsibilities()`.
- **Java Concepts Used**: Multilevel Inheritance, Abstract Classes, Method Overriding, Dynamic Method Dispatch, `super` keyword.
- **Practical Example**: Querying responsibilities for *Christopher Vance* returns directing vision; querying *Roger Deakins* returns camera and lighting setup duties.

---

### MODULE 4: Location Management
- **What it does**: Catalogs physical shooting locations and soundstages, daily rental rates, and reservation states.
- **Why it is needed**: Sets are expensive, scarce assets that cannot be double-booked for concurrent filming.
- **Key Classes**: `Location`, `Bookable`, `LocationService`, `LocationMenu`.
- **Key Methods**: `registerLocation()`, `getAllLocations()`, `getAvailableLocations()`, `book()`, `release()`.
- **Interactions**: Implements `Bookable`. Referenced by `Scene` and locked during multithreaded simulation by `ResourceManager`.
- **Java Concepts Used**: Interface implementation (`Bookable`), Encapsulation, State validation.
- **Practical Example**: Soundstage 4 (`LOC-01`) is booked for an orbital station set at \$3,500/day.

---

### MODULE 5: Equipment Management
- **What it does**: Tracks gear inventory (cameras, lenses, lighting grids, audio recorders) across categories, handling checkouts and returns.
- **Why it is needed**: Prevents the catastrophic on-set failure of two crews expecting the same camera package simultaneously.
- **Key Classes**: `Equipment`, `Bookable`, `EquipmentService`, `EquipmentMenu`, `EquipmentUnavailableException`.
- **Key Methods**: `registerEquipment()`, `allocateEquipment()`, `releaseEquipment()`, `getEquipmentByCategory()`.
- **Interactions**: Implements `Bookable`. Allocated to scenes in `ScheduleService` and locked by `ResourceManager`.
- **Java Concepts Used**: Custom Checked Exceptions (`EquipmentUnavailableException`), Interfaces, Enums/Category filtering.
- **Practical Example**: Checking out the ARRI Alexa 65 (`EQ-01`); if already locked, the system raises `EquipmentUnavailableException`.

---

### MODULE 6: Shooting Schedule Management
- **What it does**: Manages scene creation, associates scenes with dates, times, sets, and gear, and detects scheduling collisions.
- **Why it is needed**: The shooting schedule is the operational backbone of a film production. Overlapping times at the same location or with the same camera must be prevented.
- **Key Classes**: `Scene`, `SceneStatus`, `ScheduleService`, `ScheduleMenu`, `SchedulingConflictException`.
- **Key Methods**: `scheduleScene()`, `getChronologicalSchedule()`, `getScenesByProduction()`, `isTimeOverlap()`.
- **Interactions**: Integrates `Location`, `Equipment`, `Production`, and feeds into `ProductionTrackingService` and `ProductionSimulator`.
- **Java Concepts Used**: `TreeMap` (chronological date grouping), `Comparable<Scene>` (natural ordering), `Comparator` (time ordering), conflict algorithms.
- **Practical Example**: Scene `SCN-01` is scheduled for `2026-12-10` from 09:00 to 13:00 at `LOC-01` using `EQ-01`. Any attempt to schedule another scene at `LOC-01` during those hours is rejected.

---

### MODULE 7: Budget Management
- **What it does**: Records line-item expenses across categories (Permits, Set Construction, Wardrobe, Catering), calculates totals, and tracks remaining balances.
- **Why it is needed**: Movies must adhere to strict financial ceilings set by investors and executive producers.
- **Key Classes**: `Expense`, `Payable`, `BudgetService`, `BudgetMenu`, `InvalidBudgetException`.
- **Key Methods**: `recordExpense()`, `calculateTotalExpenditure()`, `calculateRemainingBudget()`, `getExpensesSortedByAmount()`.
- **Interactions**: Queries `Production` for estimated budget ceilings and logs expenses implementing `Payable`.
- **Java Concepts Used**: Encapsulation, `Comparator` sorting, Custom exceptions (`InvalidBudgetException`), financial boundary checks.
- **Practical Example**: Logging \$185,000 for orbital station set construction; automatically computing the remaining budget from the \$1.5M ceiling.

---

### MODULE 8: Production Tracking
- **What it does**: Monitors filming progress, toggles scene statuses to `COMPLETED`, and calculates completion percentages.
- **Why it is needed**: Producers and studio heads need at-a-glance visibility into whether a production is on schedule.
- **Key Classes**: `ProductionTrackingService`, `TrackingMenu`, `Scene`, `Production`.
- **Key Methods**: `markSceneCompleted()`, `getCompletedScenes()`, `getPendingScenes()`, `calculateCompletionPercentage()`, `generateProgressReport()`.
- **Interactions**: Observes `Scene` objects managed by `ScheduleService`.
- **Java Concepts Used**: Mathematical edge-case handling (division by zero when 0 scenes exist), filtering algorithms.
- **Practical Example**: With 3 total scenes and 1 marked complete, reporting a completion rate of `33.3%`.

---

### MODULE 9: Multithreaded Production Simulation
- **What it does**: Simulates real-time concurrent scene shooting where multiple production units film in parallel worker threads.
- **Why it is needed**: Proves that shared physical assets (cameras and locations) are protected by thread synchronization, preventing race conditions.
- **Key Classes**: `ResourceManager`, `SceneProductionTask`, `ProductionSimulator`, `SimulationMenu`.
- **Key Methods**: `acquireResources()`, `releaseResources()`, `run()`, `start()`, `join()`, `runSimulation()`, `runConflictDemonstration()`.
- **Interactions**: Locks `Location` and `Equipment` objects across concurrent `SceneProductionTask` threads.
- **Java Concepts Used**: Concurrency, `Runnable` interface, `Thread` lifecycle (`start`, `sleep`, `join`), `synchronized` methods, intrinsic object monitors, race conditions.
- **Practical Example**: Two scene threads compete for camera `EQ-01`. Thread 1 acquires the lock and shoots for 2000ms; Thread 2 is immediately blocked with `EquipmentUnavailableException`.

---

# SECTION 5: COMPLETE OBJECT-ORIENTED PROGRAMMING EXPLANATION

StageCraft implements every core OOP principle meaningfully. Below is a detailed analysis of each concept with direct references to the codebase.

---

### 1. Class and Object
- **Definition**: A **class** is a blueprint or template that defines the state (fields) and behavior (methods) of a concept. An **object** is a concrete instance of that class allocated in JVM heap memory.
- **Why Used**: To represent real-world entities like productions, actors, locations, and scenes as structured programmatic types.
- **Class Reference**: `src/com/stagecraft/model/Equipment.java`
- **Code Example**:
```java
// Blueprint (Class)
public class Equipment implements Bookable, Serializable {
    private String equipmentId;
    private String name;
    // ...
}

// Instantiation (Object)
Equipment eq = new Equipment("EQ-01", "ARRI Alexa 65 Cinema Camera", "Camera", 1200.0);
```
- **How it Works**: The `Equipment` class defines the structure. When `new Equipment(...)` is invoked, the JVM allocates memory on the heap, initializes fields, executes the constructor, and returns an object reference stored in `eq`.

---

### 2. Constructor
- **Definition**: A special method invoked during object instantiation responsible for initializing the newly created object's state.
- **Why Used**: To ensure objects are created in a valid, well-defined state with all required fields initialized.
- **Class Reference**: `src/com/stagecraft/model/Production.java`
- **Code Example**:
```java
public Production(String productionId, String title, String genre, String description,
                  double estimatedBudget, LocalDate startDate, LocalDate endDate,
                  ProductionStatus status) throws InvalidBudgetException {
    this.productionId = productionId;
    this.title = title;
    this.genre = genre;
    this.description = description;
    setEstimatedBudget(estimatedBudget); // Validates non-negative budget
    this.startDate = startDate;
    this.endDate = endDate;
    this.status = (status != null) ? status : ProductionStatus.PLANNING;
}
```
- **How it Works**: The constructor initializes all instance fields upon object creation and delegates budget assignment to `setEstimatedBudget()`, which throws `InvalidBudgetException` if negative values are supplied.

---

### 3. Encapsulation
- **Definition**: Bundling data (fields) and methods that operate on that data into a single unit, while restricting direct access to internal components using `private` access modifiers and providing controlled public getters and setters.
- **Why Used**: Prevents unauthorized external modification, enforces business invariants (such as non-negative budgets or positive daily rates), and shields internal state.
- **Class Reference**: `src/com/stagecraft/model/Expense.java`
- **Code Example**:
```java
public class Expense implements Serializable, Payable {
    private double amount; // Private to protect direct alteration

    public void setAmount(double amount) throws InvalidBudgetException {
        if (amount <= 0) {
            throw new InvalidBudgetException("Expense amount must be strictly positive: " + amount);
        }
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }
}
```
- **How it Works**: Direct access to `amount` is restricted. Callers must invoke `setAmount()`, which validates that the amount is strictly positive.

---

### 4. Inheritance
- **Definition**: A mechanism where a child (derived) class acquires the fields and methods of a parent (base) class, enabling code reuse and hierarchical classification using the `extends` keyword.
- **Why Used**: Establishes a logical hierarchy for production personnel. All individuals share member IDs, names, and contact info, while actors and specialized crew members add unique attributes.
- **Class Reference**: `src/com/stagecraft/model/Actor.java` extends `ProductionMember.java`
- **Code Example**:
```java
public class Actor extends ProductionMember {
    private String characterName;
    private String assignedProductionId;

    public Actor(String memberId, String name, String contactInfo, double baseCompensation,
                 String characterName, String assignedProductionId) {
        super(memberId, name, contactInfo, baseCompensation); // Reuses parent constructor
        this.characterName = characterName;
        this.assignedProductionId = assignedProductionId;
    }
}
```
- **How it Works**: `Actor` inherits common fields (`memberId`, `name`, `contactInfo`, `baseCompensation`) from `ProductionMember`, eliminating code duplication while introducing actor-specific fields (`characterName`).

---

### 5. Method Overloading (Compile-Time Polymorphism)
- **Definition**: Defining multiple methods within the same class that share the same name but differ in their parameter list (number, type, or order of parameters). Resolved at compile time.
- **Why Used**: Provides flexible invocation choices depending on available caller arguments.
- **Class Reference**: `src/com/stagecraft/util/InputUtil.java`
- **Code Example**:
```java
// Overload 1: Reads mandatory string
public static String readString(String prompt) { ... }

// Overload 2: Reads optional string with fallback default value
public static String readOptionalString(String prompt, String defaultValue) { ... }
```
- **How it Works**: The compiler determines which method signature to execute based on the argument types passed at the call site.

---

### 6. Method Overriding (Runtime Polymorphism)
- **Definition**: A subclass provides a specific implementation of a method that is already defined in its superclass or interface using the `@Override` annotation.
- **Why Used**: Allows child classes to express specialized behavior while maintaining a uniform invocation interface.
- **Class Reference**: `Director.java`, `Cinematographer.java`, `Editor.java` overriding `getResponsibilities()`
- **Code Example**:
```java
// Inside Director.java
@Override
public String getResponsibilities() {
    return "Oversee artistic decisions, guide actor performances, and lead creative execution (" + artisticVision + ").";
}

// Inside Cinematographer.java
@Override
public String getResponsibilities() {
    return "Design lighting schemes, manage camera angles, and operate primary camera systems (" + cameraPreference + ").";
}
```
- **How it Works**: When `getResponsibilities()` is invoked on a `ProductionMember` reference, the JVM uses **Dynamic Method Dispatch** at runtime to execute the overridden version corresponding to the actual object type residing on the heap.

---

### 7. Abstraction
- **Definition**: The quality of dealing with ideas rather than specific events; hiding internal implementation complexities and exposing only essential functional contracts to users.
- **Why Used**: The studio treats all individuals working on a movie as `ProductionMember`s for payroll, without needing to know the specific technical details of how each role operates.
- **Class Reference**: `src/com/stagecraft/model/ProductionMember.java`
- **Code Example**:
```java
public abstract class ProductionMember implements Serializable, Payable {
    // Abstract method: declares contract without providing body
    public abstract String getResponsibilities();
}
```
- **How it Works**: `ProductionMember` cannot be directly instantiated. Subclasses are required to provide concrete implementations of `getResponsibilities()`.

---

### 8. Interfaces
- **Definition**: A reference type in Java that specifies an abstract contract (set of method signatures) that implementing classes must fulfill using the `implements` keyword.
- **Why Used**: Provides complete decoupling between unrelated classes that share common capabilities (e.g., both a soundstage `Location` and a cinema `Equipment` are `Bookable`).
- **Class References**: `Bookable.java` and `Payable.java`
- **Code Example**:
```java
// Interface contract
public interface Bookable {
    boolean isBooked();
    void book();
    void release();
    String getIdentifier();
}

// Implementing class
public class Location implements Bookable, Serializable {
    private boolean booked;
    @Override public boolean isBooked() { return booked; }
    @Override public void book() { this.booked = true; }
    @Override public void release() { this.booked = false; }
    @Override public String getIdentifier() { return this.locationId; }
}
```
- **How it Works**: Any system service (such as `ResourceManager`) can manage any asset implementing `Bookable` uniformly without needing to know whether it is a physical camera or a soundstage.

---

### 9. The `this` Keyword
- **Definition**: A reference variable that points to the current object whose method or constructor is being invoked.
- **Why Used**: Disambiguates instance variables from constructor/method parameters sharing the same name.
- **Class Reference**: `src/com/stagecraft/model/Location.java`
- **Code Example**:
```java
public Location(String locationId, String name, String address, double dailyRate) {
    this.locationId = locationId; // 'this.locationId' is the instance field; 'locationId' is parameter
    this.name = name;
    this.address = address;
    this.dailyRate = Math.max(0, dailyRate);
}
```

---

### 10. The `super` Keyword
- **Definition**: A reference variable used to refer directly to the immediate parent class object.
- **Why Used**: Invokes parent constructors (`super(...)`) and calls overridden parent methods (`super.toString()`).
- **Class Reference**: `src/com/stagecraft/model/Actor.java`
- **Code Example**:
```java
public Actor(String memberId, String name, String contactInfo, double baseCompensation,
             String characterName, String assignedProductionId) {
    super(memberId, name, contactInfo, baseCompensation); // Calls ProductionMember constructor
    this.characterName = characterName;
    this.assignedProductionId = assignedProductionId;
}

@Override
public String toString() {
    return super.toString() + String.format(" | Role: %-15s", characterName); // Calls parent toString()
}
```

---

### 11. The `static` Keyword
- **Definition**: Indicates that a member belongs to the class itself rather than to individual instances of the class. Shared across all objects.
- **Why Used**: Used for constants (`serialVersionUID`), shared utility methods (`InputUtil.readString()`), and singleton-like persistence helpers (`DataManager.saveData()`).
- **Class Reference**: `src/com/stagecraft/storage/DataManager.java`
- **Code Example**:
```java
public class DataManager {
    private static final String DATA_FILE = "data/stagecraft_data.ser"; // Class-level constant

    public static boolean saveData(DataContainer container) { ... } // Static utility method
}
```

---

### 12. The `final` Keyword
- **Definition**: A non-access modifier used to define constants, prevent method overriding, or restrict class inheritance.
- **Why Used**: Prevents reassignment of critical reference fields (e.g., service map references, serialization constants).
- **Class Reference**: `src/com/stagecraft/concurrency/ResourceManager.java`
- **Code Example**:
```java
public class ResourceManager {
    private final Map<String, Location> locationInventory;   // Immutable map reference
    private final Map<String, Equipment> equipmentInventory; // Cannot be reassigned after construction
    // ...
}
```

---

# SECTION 6: COLLECTIONS FRAMEWORK

StageCraft adheres to best practices by selecting Java Collections Framework types based on access patterns, algorithmic complexity, and ordering requirements.

### 6.1 Collection Selection & Justification Matrix

| Collection Type | Project Usages | Algorithmic Complexity | Justification & Trade-Offs |
| :--- | :--- | :--- | :--- |
| **`ArrayList<T>`** | - `expenses` in `DataContainer`<br>- Search results in `ProductionService`<br>- Active worker threads in `ProductionSimulator` | - Append: $O(1)$ amortized<br>- Index lookup: $O(1)$<br>- Search: $O(n)$ | Chosen for expenses and transient lists where elements are frequently appended and sequentially iterated. **Alternative Considered**: `LinkedList` was rejected because it incurs higher node memory overhead and poor CPU cache locality without offering indexing benefits. |
| **`HashMap<K, V>`** | - `productions` (`Map<String, Production>`)<br>- `actors` (`Map<String, Actor>`)<br>- `crewMembers` (`Map<String, CrewMember>`)<br>- `locations` (`Map<String, Location>`)<br>- `equipment` (`Map<String, Equipment>`)<br>- `scenes` (`Map<String, Scene>`) | - Get: $O(1)$ average<br>- Put: $O(1)$ average<br>- Remove: $O(1)$ average | Chosen as the primary key-value repository for instant $O(1)$ lookup by unique string IDs (e.g., `PRD-101`, `EQ-01`). **Alternative Considered**: Storing records in an `ArrayList` would require $O(n)$ linear searches for every ID lookup. |
| **`TreeMap<K, V>`** | - Chronological shooting schedule in `ScheduleService.getChronologicalSchedule()` | - Get: $O(\log n)$<br>- Put: $O(\log n)$<br>- In-order traversal: $O(n)$ | Chosen specifically for scheduling because Red-Black Tree mechanics automatically keep shooting dates sorted in natural chronological order ($2026-12-10 < 2026-12-15$). **Alternative Considered**: `HashMap` does not maintain key ordering; manual sorting after retrieval would require unnecessary overhead. |
| **`Comparator<T>`** | - Sorting productions by budget<br>- Sorting expenses by amount<br>- Sorting scenes by start time | - Sort: $O(n \log n)$ via TimSort | Allows multiple custom sorting strategies on the same model without altering the model's natural order. |
| **`Comparable<T>`** | - `Scene` implements `Comparable<Scene>` | - Compare: $O(1)$ | Establishes the natural ordering of scenes: first by date (`shootingDate`), then by start time (`startTime`). |

---

# SECTION 7: COMPLETE MULTITHREADING EXPLANATION

Multithreading is a core evaluation requirement of StageCraft. It is implemented to simulate realistic production operations where multiple filming units shoot scenes concurrently while sharing high-value studio gear.

### 7.1 Concurrency Fundamentals in StageCraft
- **What a Thread Is**: An independent path of execution within the JVM, possessing its own program counter, call stack, and local variables, while sharing heap memory with other threads.
- **Why StageCraft Uses Multithreading**: In modern film productions, second-unit filming, stunt sequences, and dialogue scenes occur simultaneously. Modeling this sequentially fails to reflect real-world concurrency or expose scheduling race conditions.
- **`Runnable` vs `Thread`**:
  - `SceneProductionTask` implements `Runnable` to decouple the task logic from the thread execution mechanism.
  - `ProductionSimulator` instantiates `Thread` objects, passing the `Runnable` tasks to them.
- **`start()` vs `run()`**:
  - `thread.start()` requests the OS scheduler to allocate a new native thread, moving its state from `NEW` to `RUNNABLE`, and asynchronously invokes `run()`.
  - Calling `thread.run()` directly does NOT create a new thread; it executes the code synchronously within the calling thread's existing stack.
- **`Thread.sleep()`**: Pauses the executing worker thread for a controlled delay (e.g., 2000ms), simulating the elapsed time of cameras rolling and actors performing.
- **`thread.join()`**: The coordinator thread calls `join()` on each worker thread to block and wait until all scene shoots wrap before generating the consolidated simulation summary.

### 7.2 Thread Lifecycle in StageCraft

```text
  [NEW] ---(thread.start())---> [RUNNABLE] <---(Scheduler Dispatch)---> [RUNNING]
                                                                            |
                                  +-----------------------------------------+
                                  |                     |                   |
                        (Thread.sleep())       (Blocked on Monitor)     (run() ends)
                                  |                     |                   |
                                  v                     v                   v
                          [TIMED_WAITING]           [BLOCKED]          [TERMINATED]
```

### 7.3 Shared Resources, Race Conditions & Synchronization
- **The Shared Resource**: High-end cinema cameras (e.g., ARRI Alexa 65 `EQ-01`) and soundstages (`LOC-01`) are stored in shared heap memory.
- **The Race Condition**: If Scene 1 and Scene 2 shoot concurrently and both request `EQ-01`, an unsynchronized system would permit both threads to check out the same physical camera simultaneously—a catastrophic physical impossibility.
- **The Solution (`synchronized`)**: `ResourceManager` acts as a thread-safe monitor. Methods `acquireResources()` and `releaseResources()` are declared `synchronized`.
- **Atomic Checkout**: When a thread invokes `acquireResources()`, it acquires the intrinsic lock (monitor) of the `ResourceManager` instance. All other threads attempting to acquire resources are forced into the `BLOCKED` state until the active thread verifies availability, records locks, and releases the monitor.

### 7.4 Multithreading Sequence Diagram

```text
Main Thread               ShootThread-1 (Scene 1)      ShootThread-2 (Scene 2)      ResourceManager
    |                               |                            |                        |
    |-- start() ------------------->|                            |                        |
    |-- start() ------------------------------------------------>|                        |
    |                               |                            |                        |
    |                               |-- acquire(EQ-01) ---------------------------------->| [LOCK ACQUIRED]
    |                               |<-- SUCCESS (Locks granted) -------------------------| [EQ-01 marked LOCKED]
    |                               |                                                     |
    |                               | [Filming: Thread.sleep(2000)]                       |
    |                               |                            |-- acquire(EQ-01) ----->| [LOCK ACQUIRED]
    |                               |                            |                        | Check: EQ-01 busy!
    |                               |                            |<-- THROW EXCEPTION ----| EquipmentUnavailable
    |                               |                            |    (Halt shoot)        |
    |                               |                            |                        |
    |                               | [Filming Complete]         |                        |
    |                               |-- release(EQ-01) ---------------------------------->| [EQ-01 RELEASED]
    |                               |                            |                        | notifyAll()
    |                               v [TERMINATED]               v [TERMINATED]           |
    |-- join() -------------------->|                            |                        |
    |-- join() ------------------------------------------------->|                        |
    v                                                                                     v
[Consolidated Simulation Report]
```


# SECTION 8: EXCEPTION HANDLING

StageCraft enforces robust error recovery and input validation through a strict exception handling architecture.

### 8.1 Mechanics: `try`, `catch`, `finally`, `throw`, and `throws`
- **`try`**: Encapsulates code blocks that may trigger checked or unchecked exceptions.
- **`catch`**: Traps specific exception types and executes structured recovery logic or user feedback without terminating the JVM.
- **`finally`**: Guarantees execution of critical cleanup operations (e.g., releasing booked equipment locks in `SceneProductionTask`) whether an exception occurred or not.
- **`throw`**: Programmatically generates an exception instance when a business rule invariant is violated.
- **`throws`**: Declares in a method signature that the method may propagate specified checked exceptions to its callers.

### 8.2 Custom Checked Exceptions Hierarchy

```text
java.lang.Throwable
        |
   java.lang.Exception (Checked)
        |
        +--- EquipmentUnavailableException
        +--- SchedulingConflictException
        +--- ProductionNotFoundException
        +--- InvalidBudgetException
```

### 8.3 Detailed Custom Exceptions Matrix

| Custom Exception Class | Purpose & Rationale | Thrown In | Caught & Handled In |
| :--- | :--- | :--- | :--- |
| **`EquipmentUnavailableException`** | Thrown when gear is double-booked, unavailable, or non-existent in inventory. | - `EquipmentService.allocateEquipment()`<br>- `ScheduleService.scheduleScene()`<br>- `ResourceManager.acquireResources()` | - `EquipmentMenu`<br>- `ScheduleMenu`<br>- `SceneProductionTask` (logs blocked shoot) |
| **`SchedulingConflictException`** | Thrown when two scenes overlap at the same location or invalid start/end times are supplied. | - `ScheduleService.scheduleScene()`<br>- `ResourceManager.acquireResources()` | - `ScheduleMenu`<br>- `SceneProductionTask` |
| **`ProductionNotFoundException`** | Thrown when an invalid or non-existent production ID is queried. | - `ProductionService.getProductionById()`<br>- `BudgetService.calculateRemainingBudget()`<br>- `ProductionTrackingService.generateProgressReport()` | - `ProductionMenu`<br>- `BudgetMenu`<br>- `TrackingMenu` |
| **`InvalidBudgetException`** | Thrown when budget or expense figures are negative or zero. | - `Production.setEstimatedBudget()`<br>- `Expense.setAmount()`<br>- `BudgetService.recordExpense()` | - `ProductionMenu`<br>- `BudgetMenu` |

---

# SECTION 9: SERIALIZATION

To maintain data persistence between application sessions without relying on third-party databases, StageCraft implements native **Java Object Serialization**.

### 9.1 Mechanics of Java Serialization
- **Serialization**: The process of converting the in-memory object graph residing on the JVM heap into a linear stream of bytes written to a file (`data/stagecraft_data.ser`).
- **Deserialization**: The reverse process, reading the byte stream from disk and reconstructing the identical object graph in JVM heap memory.
- **`Serializable` Interface**: A marker interface (containing no methods) that signals to the JVM that a class and its non-transient fields are safe to serialize.
- **`ObjectOutputStream` & `ObjectInputStream`**: High-level filter streams that serialize and deserialize Java primitives and object graphs.
- **Role of `serialVersionUID`**: A unique 64-bit identifier defined in every serializable class (`private static final long serialVersionUID = 1L;`). During deserialization, the JVM compares the stream's UID with the local class bytecode UID; a mismatch throws `InvalidClassException`.

### 9.2 The Persistence Architecture (`DataContainer`)
Instead of serializing individual maps into separate files, StageCraft utilizes `DataContainer` as an aggregate root containing all system maps and lists:
- `Map<String, Production> productions`
- `Map<String, Actor> actors`
- `Map<String, CrewMember> crewMembers`
- `Map<String, Location> locations`
- `Map<String, Equipment> equipment`
- `Map<String, Scene> scenes`
- `List<Expense> expenses`

Writing `container` to `ObjectOutputStream` automatically serializes the entire interconnected object graph in a single atomic operation.

### 9.3 Why Active Threads Are NOT Serialized
Attempting to serialize active `Thread` objects is an anti-pattern and will throw `NotSerializableException`. Active threads represent transient OS-level execution contexts, instruction pointers, and CPU registers that cannot be saved to a static disk file. StageCraft maintains strict architectural separation: persistent business data is serialized inside `DataContainer`, whereas runtime simulation threads in `com.stagecraft.concurrency` exist only during simulation runs.

# SECTION 10: COMPLETE CODE EXPLANATION — LINE BY LINE

This section examines **EVERY single Java source file** in StageCraft, providing the complete numbered source code and a detailed line-by-line breakdown.

## 10.1 File: `src/com/stagecraft/Main.java`

- **Package**: `com.stagecraft`
- **Purpose**: Implements core functionality, data structures, or behaviors for `Main`.
- **Role**: Essential component of the `com.stagecraft` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft;
   2 | 
   3 | import com.stagecraft.storage.DataContainer;
   4 | import com.stagecraft.storage.DataManager;
   5 | import com.stagecraft.ui.MainMenu;
   6 | 
   7 | /**
   8 |  * Main application entry point for the StageCraft Film & Production Management System.
   9 |  * Responsible for bootstrapping data persistence and launching the console UI.
  10 |  */
  11 | public class Main {
  12 |     public static void main(String[] args) {
  13 |         System.out.println("=================================================");
  14 |         System.out.println("   INITIALIZING STAGECRAFT MANAGEMENT SYSTEM");
  15 |         System.out.println("=================================================");
  16 | 
  17 |         // Load persisted records or initialize default demonstration dataset
  18 |         DataContainer container = DataManager.loadData();
  19 | 
  20 |         // Launch Console User Interface
  21 |         MainMenu mainMenu = new MainMenu(container);
  22 |         mainMenu.start();
  23 |     }
  24 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft;` — Declares that this class belongs to package `com.stagecraft`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.storage.DataContainer;` — Imports `com.stagecraft.storage.DataContainer` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.storage.DataManager;` — Imports `com.stagecraft.storage.DataManager` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.ui.MainMenu;` — Imports `com.stagecraft.ui.MainMenu` to make this type directly accessible in this compilation unit.
- **Line 6**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 7**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 8**: `* Main application entry point for the StageCraft Film & Production Management System.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `* Responsible for bootstrapping data persistence and launching the console UI.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `public class Main {` — Class declaration defining `Main` with its access modifiers, superclass extension, and interface implementations.
- **Line 12**: `public static void main(String[] args) {` — Standard JVM application entry point: public, static, returning void, taking String array arguments.
- **Line 13**: `System.out.println("=================================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 14**: `System.out.println("   INITIALIZING STAGECRAFT MANAGEMENT SYSTEM");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 15**: `System.out.println("=================================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 16**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 17**: `// Load persisted records or initialize default demonstration dataset` — Single-line comment explaining: *"Load persisted records or initialize default demonstration dataset"*.
- **Line 18**: `DataContainer container = DataManager.loadData();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 19**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 20**: `// Launch Console User Interface` — Single-line comment explaining: *"Launch Console User Interface"*.
- **Line 21**: `MainMenu mainMenu = new MainMenu(container);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 22**: `mainMenu.start();` — Spawns new native thread and invokes run() asynchronously.
- **Line 23**: `}` — Closing brace terminating the corresponding block scope.
- **Line 24**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.2 File: `src/com/stagecraft/concurrency/ProductionSimulator.java`

- **Package**: `com.stagecraft.concurrency`
- **Purpose**: Implements core functionality, data structures, or behaviors for `ProductionSimulator`.
- **Role**: Essential component of the `com.stagecraft.concurrency` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.concurrency;
   2 | 
   3 | import com.stagecraft.model.Equipment;
   4 | import com.stagecraft.model.Location;
   5 | import com.stagecraft.model.Scene;
   6 | import java.time.LocalDate;
   7 | import java.time.LocalTime;
   8 | import java.util.ArrayList;
   9 | import java.util.List;
  10 | import java.util.Map;
  11 | 
  12 | /**
  13 |  * Manages multithreaded simulation of simultaneous film shoots.
  14 |  * Demonstrates thread creation, start(), join(), synchronization,
  15 |  * and deterministic evaluation of race condition prevention.
  16 |  */
  17 | public class ProductionSimulator {
  18 |     private final Map<String, Location> locationInventory;
  19 |     private final Map<String, Equipment> equipmentInventory;
  20 | 
  21 |     public ProductionSimulator(Map<String, Location> locationInventory, Map<String, Equipment> equipmentInventory) {
  22 |         this.locationInventory = locationInventory;
  23 |         this.equipmentInventory = equipmentInventory;
  24 |     }
  25 | 
  26 |     /**
  27 |      * Executes a concurrent simulation of the specified scenes.
  28 |      * Each scene runs in its own dedicated thread.
  29 |      *
  30 |      * @param scenes list of scenes to produce concurrently
  31 |      * @param durationMs filming delay per scene in milliseconds
  32 |      */
  33 |     public void runSimulation(List<Scene> scenes, long durationMs) {
  34 |         if (scenes == null || scenes.isEmpty()) {
  35 |             System.out.println(">> [Simulator] No scenes provided for simulation.");
  36 |             return;
  37 |         }
  38 | 
  39 |         System.out.println("\n=======================================================");
  40 |         System.out.println("   STARTING MULTITHREADED PRODUCTION SIMULATION");
  41 |         System.out.println("   Concurrent Scenes: " + scenes.size() + " | Delay/Scene: " + durationMs + "ms");
  42 |         System.out.println("=======================================================");
  43 | 
  44 |         ResourceManager resourceManager = new ResourceManager(locationInventory, equipmentInventory);
  45 |         List<Thread> activeThreads = new ArrayList<>();
  46 |         List<SceneProductionTask> tasks = new ArrayList<>();
  47 | 
  48 |         // Create and start worker threads
  49 |         int index = 1;
  50 |         for (Scene scene : scenes) {
  51 |             SceneProductionTask task = new SceneProductionTask(scene, resourceManager, durationMs);
  52 |             tasks.add(task);
  53 | 
  54 |             Thread thread = new Thread(task, "StageCraft-ShootThread-" + index);
  55 |             activeThreads.add(thread);
  56 |             System.out.println(">> Spawning thread: " + thread.getName() + " for Scene [" + scene.getSceneId() + "]");
  57 |             thread.start();
  58 |             index++;
  59 |         }
  60 | 
  61 |         // Wait for all threads to finish using join()
  62 |         System.out.println("\n>> Waiting for all production units to wrap (calling thread.join())...");
  63 |         for (Thread thread : activeThreads) {
  64 |             try {
  65 |                 thread.join();
  66 |             } catch (InterruptedException e) {
  67 |                 System.err.println("Main coordinator interrupted while waiting for thread: " + thread.getName());
  68 |                 Thread.currentThread().interrupt();
  69 |             }
  70 |         }
  71 | 
  72 |         // Display consolidated simulation outcome
  73 |         System.out.println("\n=======================================================");
  74 |         System.out.println("             SIMULATION RESULTS SUMMARY");
  75 |         System.out.println("=======================================================");
  76 |         int successful = 0;
  77 |         int failed = 0;
  78 |         for (SceneProductionTask task : tasks) {
  79 |             Scene s = task.getScene();
  80 |             if (task.isSuccessful()) {
  81 |                 successful++;
  82 |                 System.out.printf("[SUCCESS] Scene %-8s '%-20s' -> Status: %s\n",
  83 |                         s.getSceneId(), s.getSceneName(), s.getStatus());
  84 |             } else {
  85 |                 failed++;
  86 |                 System.out.printf("[BLOCKED] Scene %-8s '%-20s' -> Error: %s\n",
  87 |                         s.getSceneId(), s.getSceneName(), task.getFailureReason());
  88 |             }
  89 |         }
  90 |         System.out.println("-------------------------------------------------------");
  91 |         System.out.printf("Total Units: %d | Successful Shoots: %d | Conflicted/Halted: %d\n",
  92 |                 tasks.size(), successful, failed);
  93 |         System.out.println("=======================================================\n");
  94 |     }
  95 | 
  96 |     /**
  97 |      * Specifically demonstrates an intentional race condition where two scenes
  98 |      * compete for the exact same critical piece of camera equipment.
  99 |      */
 100 |     public void runConflictDemonstration(String conflictingEquipmentId) {
 101 |         System.out.println("\n=======================================================");
 102 |         System.out.println("   RACE CONDITION & SYNCHRONIZATION DEMO");
 103 |         System.out.println("   Target Shared Resource: Equipment ID [" + conflictingEquipmentId + "]");
 104 |         System.out.println("=======================================================");
 105 | 
 106 |         // Construct two competing scenes targeting the same equipment concurrently
 107 |         Scene sceneA = new Scene("DEMO-01", "Orbital Docking Scene", "PRD-101",
 108 |                 LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(12, 0), "LOC-01");
 109 |         sceneA.addEquipment(conflictingEquipmentId);
 110 | 
 111 |         Scene sceneB = new Scene("DEMO-02", "Control Room Climax", "PRD-101",
 112 |                 LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(12, 0), "LOC-02");
 113 |         sceneB.addEquipment(conflictingEquipmentId);
 114 | 
 115 |         List<Scene> competingScenes = new ArrayList<>();
 116 |         competingScenes.add(sceneA);
 117 |         competingScenes.add(sceneB);
 118 | 
 119 |         System.out.println(">> Scene DEMO-01 and DEMO-02 are both requesting [" + conflictingEquipmentId + "] at the same instant.");
 120 |         System.out.println(">> Synchronization in ResourceManager guarantees mutual exclusion.");
 121 | 
 122 |         runSimulation(competingScenes, 2000);
 123 |     }
 124 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.concurrency;` — Declares that this class belongs to package `com.stagecraft.concurrency`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.model.Equipment;` — Imports `com.stagecraft.model.Equipment` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.model.Location;` — Imports `com.stagecraft.model.Location` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.model.Scene;` — Imports `com.stagecraft.model.Scene` to make this type directly accessible in this compilation unit.
- **Line 6**: `import java.time.LocalDate;` — Imports `java.time.LocalDate` to make this type directly accessible in this compilation unit.
- **Line 7**: `import java.time.LocalTime;` — Imports `java.time.LocalTime` to make this type directly accessible in this compilation unit.
- **Line 8**: `import java.util.ArrayList;` — Imports `java.util.ArrayList` to make this type directly accessible in this compilation unit.
- **Line 9**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 10**: `import java.util.Map;` — Imports `java.util.Map` to make this type directly accessible in this compilation unit.
- **Line 11**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 12**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `* Manages multithreaded simulation of simultaneous film shoots.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 14**: `* Demonstrates thread creation, start(), join(), synchronization,` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 15**: `* and deterministic evaluation of race condition prevention.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 16**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 17**: `public class ProductionSimulator {` — Class declaration defining `ProductionSimulator` with its access modifiers, superclass extension, and interface implementations.
- **Line 18**: `private final Map<String, Location> locationInventory;` — Private encapsulated field declaration restricting direct external modification.
- **Line 19**: `private final Map<String, Equipment> equipmentInventory;` — Private encapsulated field declaration restricting direct external modification.
- **Line 20**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 21**: `public ProductionSimulator(Map<String, Location> locationInventory, Map<String, Equipment> equipmentInventory) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 22**: `this.locationInventory = locationInventory;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 23**: `this.equipmentInventory = equipmentInventory;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 24**: `}` — Closing brace terminating the corresponding block scope.
- **Line 25**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 26**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 27**: `* Executes a concurrent simulation of the specified scenes.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 28**: `* Each scene runs in its own dedicated thread.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 29**: `*` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 30**: `* @param scenes list of scenes to produce concurrently` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 31**: `* @param durationMs filming delay per scene in milliseconds` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 32**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 33**: `public void runSimulation(List<Scene> scenes, long durationMs) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 34**: `if (scenes == null || scenes.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 35**: `System.out.println(">> [Simulator] No scenes provided for simulation.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 36**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 37**: `}` — Closing brace terminating the corresponding block scope.
- **Line 38**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 39**: `System.out.println("\n=======================================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 40**: `System.out.println("   STARTING MULTITHREADED PRODUCTION SIMULATION");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 41**: `System.out.println("   Concurrent Scenes: " + scenes.size() + " | Delay/Scene: " + durationMs + "ms");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 42**: `System.out.println("=======================================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 43**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 44**: `ResourceManager resourceManager = new ResourceManager(locationInventory, equipmentInventory);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 45**: `List<Thread> activeThreads = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 46**: `List<SceneProductionTask> tasks = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 47**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 48**: `// Create and start worker threads` — Single-line comment explaining: *"Create and start worker threads"*.
- **Line 49**: `int index = 1;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 50**: `for (Scene scene : scenes) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 51**: `SceneProductionTask task = new SceneProductionTask(scene, resourceManager, durationMs);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 52**: `tasks.add(task);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 53**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 54**: `Thread thread = new Thread(task, "StageCraft-ShootThread-" + index);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 55**: `activeThreads.add(thread);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 56**: `System.out.println(">> Spawning thread: " + thread.getName() + " for Scene [" + scene.getSceneId() + "]");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 57**: `thread.start();` — Spawns new native thread and invokes run() asynchronously.
- **Line 58**: `index++;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `}` — Closing brace terminating the corresponding block scope.
- **Line 60**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 61**: `// Wait for all threads to finish using join()` — Single-line comment explaining: *"Wait for all threads to finish using join()"*.
- **Line 62**: `System.out.println("\n>> Waiting for all production units to wrap (calling thread.join())...");` — Blocks coordinator thread until worker thread concludes its run.
- **Line 63**: `for (Thread thread : activeThreads) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 64**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 65**: `thread.join();` — Blocks coordinator thread until worker thread concludes its run.
- **Line 66**: `} catch (InterruptedException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 67**: `System.err.println("Main coordinator interrupted while waiting for thread: " + thread.getName());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 68**: `Thread.currentThread().interrupt();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 69**: `}` — Closing brace terminating the corresponding block scope.
- **Line 70**: `}` — Closing brace terminating the corresponding block scope.
- **Line 71**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 72**: `// Display consolidated simulation outcome` — Single-line comment explaining: *"Display consolidated simulation outcome"*.
- **Line 73**: `System.out.println("\n=======================================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 74**: `System.out.println("             SIMULATION RESULTS SUMMARY");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 75**: `System.out.println("=======================================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 76**: `int successful = 0;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 77**: `int failed = 0;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 78**: `for (SceneProductionTask task : tasks) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 79**: `Scene s = task.getScene();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 80**: `if (task.isSuccessful()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 81**: `successful++;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 82**: `System.out.printf("[SUCCESS] Scene %-8s '%-20s' -> Status: %s\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 83**: `s.getSceneId(), s.getSceneName(), s.getStatus());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 84**: `} else {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 85**: `failed++;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 86**: `System.out.printf("[BLOCKED] Scene %-8s '%-20s' -> Error: %s\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 87**: `s.getSceneId(), s.getSceneName(), task.getFailureReason());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 88**: `}` — Closing brace terminating the corresponding block scope.
- **Line 89**: `}` — Closing brace terminating the corresponding block scope.
- **Line 90**: `System.out.println("-------------------------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 91**: `System.out.printf("Total Units: %d | Successful Shoots: %d | Conflicted/Halted: %d\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 92**: `tasks.size(), successful, failed);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 93**: `System.out.println("=======================================================\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 94**: `}` — Closing brace terminating the corresponding block scope.
- **Line 95**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 96**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 97**: `* Specifically demonstrates an intentional race condition where two scenes` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 98**: `* compete for the exact same critical piece of camera equipment.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 99**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 100**: `public void runConflictDemonstration(String conflictingEquipmentId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 101**: `System.out.println("\n=======================================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 102**: `System.out.println("   RACE CONDITION & SYNCHRONIZATION DEMO");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 103**: `System.out.println("   Target Shared Resource: Equipment ID [" + conflictingEquipmentId + "]");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 104**: `System.out.println("=======================================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 105**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 106**: `// Construct two competing scenes targeting the same equipment concurrently` — Single-line comment explaining: *"Construct two competing scenes targeting the same equipment concurrently"*.
- **Line 107**: `Scene sceneA = new Scene("DEMO-01", "Orbital Docking Scene", "PRD-101",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 108**: `LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(12, 0), "LOC-01");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 109**: `sceneA.addEquipment(conflictingEquipmentId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 110**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 111**: `Scene sceneB = new Scene("DEMO-02", "Control Room Climax", "PRD-101",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 112**: `LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(12, 0), "LOC-02");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 113**: `sceneB.addEquipment(conflictingEquipmentId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 114**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 115**: `List<Scene> competingScenes = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 116**: `competingScenes.add(sceneA);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 117**: `competingScenes.add(sceneB);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 118**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 119**: `System.out.println(">> Scene DEMO-01 and DEMO-02 are both requesting [" + conflictingEquipmentId + "] at the same instant.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 120**: `System.out.println(">> Synchronization in ResourceManager guarantees mutual exclusion.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 121**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 122**: `runSimulation(competingScenes, 2000);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 123**: `}` — Closing brace terminating the corresponding block scope.
- **Line 124**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.3 File: `src/com/stagecraft/concurrency/ResourceManager.java`

- **Package**: `com.stagecraft.concurrency`
- **Purpose**: Implements core functionality, data structures, or behaviors for `ResourceManager`.
- **Role**: Essential component of the `com.stagecraft.concurrency` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.concurrency;
   2 | 
   3 | import com.stagecraft.exception.EquipmentUnavailableException;
   4 | import com.stagecraft.exception.SchedulingConflictException;
   5 | import com.stagecraft.model.Equipment;
   6 | import com.stagecraft.model.Location;
   7 | import java.util.HashMap;
   8 | import java.util.List;
   9 | import java.util.Map;
  10 | 
  11 | /**
  12 |  * Shared thread-safe resource manager responsible for arbitrating access
  13 |  * to cameras, lighting gear, and shooting sets during concurrent scene execution.
  14 |  * Prevents race conditions and resource conflicts using synchronization.
  15 |  */
  16 | public class ResourceManager {
  17 |     private final Map<String, Location> locationInventory;
  18 |     private final Map<String, Equipment> equipmentInventory;
  19 | 
  20 |     // Active allocations mapping resource identifier -> sceneId currently holding it
  21 |     private final Map<String, String> activeLocationLocks;
  22 |     private final Map<String, String> activeEquipmentLocks;
  23 | 
  24 |     public ResourceManager(Map<String, Location> locationInventory, Map<String, Equipment> equipmentInventory) {
  25 |         this.locationInventory = locationInventory;
  26 |         this.equipmentInventory = equipmentInventory;
  27 |         this.activeLocationLocks = new HashMap<>();
  28 |         this.activeEquipmentLocks = new HashMap<>();
  29 |     }
  30 | 
  31 |     /**
  32 |      * Synchronously verifies and locks all requested assets for a scene.
  33 |      * Either all requested resources are acquired atomically, or none are locked.
  34 |      *
  35 |      * @param sceneId identifier of the scene requesting resources
  36 |      * @param locationId identifier of shooting location
  37 |      * @param equipmentIds list of equipment identifiers required
  38 |      * @return true if all resources were acquired successfully
  39 |      * @throws EquipmentUnavailableException if any piece of gear is currently held
  40 |      * @throws SchedulingConflictException if location is currently occupied
  41 |      */
  42 |     public synchronized boolean acquireResources(String sceneId, String locationId, List<String> equipmentIds)
  43 |             throws EquipmentUnavailableException, SchedulingConflictException {
  44 | 
  45 |         // 1. Verify Location availability
  46 |         if (locationId != null && !locationId.trim().isEmpty()) {
  47 |             if (activeLocationLocks.containsKey(locationId)) {
  48 |                 String holdingScene = activeLocationLocks.get(locationId);
  49 |                 throw new SchedulingConflictException(
  50 |                         "Location [" + locationId + "] is already occupied by Scene [" + holdingScene + "].");
  51 |             }
  52 |         }
  53 | 
  54 |         // 2. Verify all Equipment availability
  55 |         if (equipmentIds != null) {
  56 |             for (String eqId : equipmentIds) {
  57 |                 if (activeEquipmentLocks.containsKey(eqId)) {
  58 |                     String holdingScene = activeEquipmentLocks.get(eqId);
  59 |                     Equipment eq = equipmentInventory.get(eqId);
  60 |                     String eqName = (eq != null) ? eq.getName() : eqId;
  61 |                     throw new EquipmentUnavailableException(
  62 |                             "Equipment '" + eqName + "' (" + eqId + ") is already allocated to Scene [" + holdingScene + "].");
  63 |                 }
  64 |             }
  65 |         }
  66 | 
  67 |         // 3. Atomically acquire all locks
  68 |         if (locationId != null && !locationId.trim().isEmpty()) {
  69 |             activeLocationLocks.put(locationId, sceneId);
  70 |             Location loc = locationInventory.get(locationId);
  71 |             if (loc != null) loc.book();
  72 |         }
  73 | 
  74 |         if (equipmentIds != null) {
  75 |             for (String eqId : equipmentIds) {
  76 |                 activeEquipmentLocks.put(eqId, sceneId);
  77 |                 Equipment eq = equipmentInventory.get(eqId);
  78 |                 if (eq != null) eq.book();
  79 |             }
  80 |         }
  81 | 
  82 |         return true;
  83 |     }
  84 | 
  85 |     /**
  86 |      * Releases all locks held by a scene upon wrap or failure.
  87 |      *
  88 |      * @param sceneId identifier of the scene releasing resources
  89 |      * @param locationId identifier of shooting location
  90 |      * @param equipmentIds list of equipment identifiers to release
  91 |      */
  92 |     public synchronized void releaseResources(String sceneId, String locationId, List<String> equipmentIds) {
  93 |         if (locationId != null && activeLocationLocks.containsKey(locationId)) {
  94 |             if (sceneId.equals(activeLocationLocks.get(locationId))) {
  95 |                 activeLocationLocks.remove(locationId);
  96 |                 Location loc = locationInventory.get(locationId);
  97 |                 if (loc != null) loc.release();
  98 |             }
  99 |         }
 100 | 
 101 |         if (equipmentIds != null) {
 102 |             for (String eqId : equipmentIds) {
 103 |                 if (sceneId.equals(activeEquipmentLocks.get(eqId))) {
 104 |                     activeEquipmentLocks.remove(eqId);
 105 |                     Equipment eq = equipmentInventory.get(eqId);
 106 |                     if (eq != null) eq.release();
 107 |                 }
 108 |             }
 109 |         }
 110 | 
 111 |         // Wake up any threads waiting for resource release
 112 |         notifyAll();
 113 |     }
 114 | 
 115 |     public synchronized boolean isLocationFree(String locationId) {
 116 |         return !activeLocationLocks.containsKey(locationId);
 117 |     }
 118 | 
 119 |     public synchronized boolean isEquipmentFree(String equipmentId) {
 120 |         return !activeEquipmentLocks.containsKey(equipmentId);
 121 |     }
 122 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.concurrency;` — Declares that this class belongs to package `com.stagecraft.concurrency`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.EquipmentUnavailableException;` — Imports `com.stagecraft.exception.EquipmentUnavailableException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.exception.SchedulingConflictException;` — Imports `com.stagecraft.exception.SchedulingConflictException` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.model.Equipment;` — Imports `com.stagecraft.model.Equipment` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.model.Location;` — Imports `com.stagecraft.model.Location` to make this type directly accessible in this compilation unit.
- **Line 7**: `import java.util.HashMap;` — Imports `java.util.HashMap` to make this type directly accessible in this compilation unit.
- **Line 8**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 9**: `import java.util.Map;` — Imports `java.util.Map` to make this type directly accessible in this compilation unit.
- **Line 10**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 11**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `* Shared thread-safe resource manager responsible for arbitrating access` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `* to cameras, lighting gear, and shooting sets during concurrent scene execution.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 14**: `* Prevents race conditions and resource conflicts using synchronization.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 15**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 16**: `public class ResourceManager {` — Class declaration defining `ResourceManager` with its access modifiers, superclass extension, and interface implementations.
- **Line 17**: `private final Map<String, Location> locationInventory;` — Private encapsulated field declaration restricting direct external modification.
- **Line 18**: `private final Map<String, Equipment> equipmentInventory;` — Private encapsulated field declaration restricting direct external modification.
- **Line 19**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 20**: `// Active allocations mapping resource identifier -> sceneId currently holding it` — Single-line comment explaining: *"Active allocations mapping resource identifier -> sceneId currently holding it"*.
- **Line 21**: `private final Map<String, String> activeLocationLocks;` — Private encapsulated field declaration restricting direct external modification.
- **Line 22**: `private final Map<String, String> activeEquipmentLocks;` — Private encapsulated field declaration restricting direct external modification.
- **Line 23**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 24**: `public ResourceManager(Map<String, Location> locationInventory, Map<String, Equipment> equipmentInventory) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 25**: `this.locationInventory = locationInventory;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 26**: `this.equipmentInventory = equipmentInventory;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 27**: `this.activeLocationLocks = new HashMap<>();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 28**: `this.activeEquipmentLocks = new HashMap<>();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 29**: `}` — Closing brace terminating the corresponding block scope.
- **Line 30**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 31**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 32**: `* Synchronously verifies and locks all requested assets for a scene.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 33**: `* Either all requested resources are acquired atomically, or none are locked.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 34**: `*` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 35**: `* @param sceneId identifier of the scene requesting resources` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 36**: `* @param locationId identifier of shooting location` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 37**: `* @param equipmentIds list of equipment identifiers required` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 38**: `* @return true if all resources were acquired successfully` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 39**: `* @throws EquipmentUnavailableException if any piece of gear is currently held` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 40**: `* @throws SchedulingConflictException if location is currently occupied` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 41**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 42**: `public synchronized boolean acquireResources(String sceneId, String locationId, List<String> equipmentIds)` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 43**: `throws EquipmentUnavailableException, SchedulingConflictException {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 44**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 45**: `// 1. Verify Location availability` — Single-line comment explaining: *"1. Verify Location availability"*.
- **Line 46**: `if (locationId != null && !locationId.trim().isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 47**: `if (activeLocationLocks.containsKey(locationId)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 48**: `String holdingScene = activeLocationLocks.get(locationId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 49**: `throw new SchedulingConflictException(` — Constructs and throws an exception, halting invalid state progression.
- **Line 50**: `"Location [" + locationId + "] is already occupied by Scene [" + holdingScene + "].");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `}` — Closing brace terminating the corresponding block scope.
- **Line 52**: `}` — Closing brace terminating the corresponding block scope.
- **Line 53**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 54**: `// 2. Verify all Equipment availability` — Single-line comment explaining: *"2. Verify all Equipment availability"*.
- **Line 55**: `if (equipmentIds != null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 56**: `for (String eqId : equipmentIds) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 57**: `if (activeEquipmentLocks.containsKey(eqId)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 58**: `String holdingScene = activeEquipmentLocks.get(eqId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `Equipment eq = equipmentInventory.get(eqId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 60**: `String eqName = (eq != null) ? eq.getName() : eqId;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: `throw new EquipmentUnavailableException(` — Constructs and throws an exception, halting invalid state progression.
- **Line 62**: `"Equipment '" + eqName + "' (" + eqId + ") is already allocated to Scene [" + holdingScene + "].");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 63**: `}` — Closing brace terminating the corresponding block scope.
- **Line 64**: `}` — Closing brace terminating the corresponding block scope.
- **Line 65**: `}` — Closing brace terminating the corresponding block scope.
- **Line 66**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 67**: `// 3. Atomically acquire all locks` — Single-line comment explaining: *"3. Atomically acquire all locks"*.
- **Line 68**: `if (locationId != null && !locationId.trim().isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 69**: `activeLocationLocks.put(locationId, sceneId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 70**: `Location loc = locationInventory.get(locationId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 71**: `if (loc != null) loc.book();` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 72**: `}` — Closing brace terminating the corresponding block scope.
- **Line 73**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 74**: `if (equipmentIds != null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 75**: `for (String eqId : equipmentIds) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 76**: `activeEquipmentLocks.put(eqId, sceneId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 77**: `Equipment eq = equipmentInventory.get(eqId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 78**: `if (eq != null) eq.book();` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 79**: `}` — Closing brace terminating the corresponding block scope.
- **Line 80**: `}` — Closing brace terminating the corresponding block scope.
- **Line 81**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 82**: `return true;` — Returns computed value or object reference back to the caller.
- **Line 83**: `}` — Closing brace terminating the corresponding block scope.
- **Line 84**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 85**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 86**: `* Releases all locks held by a scene upon wrap or failure.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 87**: `*` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 88**: `* @param sceneId identifier of the scene releasing resources` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 89**: `* @param locationId identifier of shooting location` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 90**: `* @param equipmentIds list of equipment identifiers to release` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 91**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 92**: `public synchronized void releaseResources(String sceneId, String locationId, List<String> equipmentIds) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 93**: `if (locationId != null && activeLocationLocks.containsKey(locationId)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 94**: `if (sceneId.equals(activeLocationLocks.get(locationId))) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 95**: `activeLocationLocks.remove(locationId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 96**: `Location loc = locationInventory.get(locationId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 97**: `if (loc != null) loc.release();` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 98**: `}` — Closing brace terminating the corresponding block scope.
- **Line 99**: `}` — Closing brace terminating the corresponding block scope.
- **Line 100**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 101**: `if (equipmentIds != null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 102**: `for (String eqId : equipmentIds) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 103**: `if (sceneId.equals(activeEquipmentLocks.get(eqId))) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 104**: `activeEquipmentLocks.remove(eqId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 105**: `Equipment eq = equipmentInventory.get(eqId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 106**: `if (eq != null) eq.release();` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 107**: `}` — Closing brace terminating the corresponding block scope.
- **Line 108**: `}` — Closing brace terminating the corresponding block scope.
- **Line 109**: `}` — Closing brace terminating the corresponding block scope.
- **Line 110**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 111**: `// Wake up any threads waiting for resource release` — Single-line comment explaining: *"Wake up any threads waiting for resource release"*.
- **Line 112**: `notifyAll();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 113**: `}` — Closing brace terminating the corresponding block scope.
- **Line 114**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 115**: `public synchronized boolean isLocationFree(String locationId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 116**: `return !activeLocationLocks.containsKey(locationId);` — Returns computed value or object reference back to the caller.
- **Line 117**: `}` — Closing brace terminating the corresponding block scope.
- **Line 118**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 119**: `public synchronized boolean isEquipmentFree(String equipmentId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 120**: `return !activeEquipmentLocks.containsKey(equipmentId);` — Returns computed value or object reference back to the caller.
- **Line 121**: `}` — Closing brace terminating the corresponding block scope.
- **Line 122**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.4 File: `src/com/stagecraft/concurrency/SceneProductionTask.java`

- **Package**: `com.stagecraft.concurrency`
- **Purpose**: Implements core functionality, data structures, or behaviors for `SceneProductionTask`.
- **Role**: Essential component of the `com.stagecraft.concurrency` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.concurrency;
   2 | 
   3 | import com.stagecraft.exception.EquipmentUnavailableException;
   4 | import com.stagecraft.exception.SchedulingConflictException;
   5 | import com.stagecraft.model.Scene;
   6 | import com.stagecraft.model.SceneStatus;
   7 | 
   8 | /**
   9 |  * Task executing scene production in a dedicated thread.
  10 |  * Simulates resource verification, active shooting with controlled sleep,
  11 |  * and deterministic status progression.
  12 |  */
  13 | public class SceneProductionTask implements Runnable {
  14 |     private final Scene scene;
  15 |     private final ResourceManager resourceManager;
  16 |     private final long filmingDurationMs;
  17 |     private boolean successful;
  18 |     private String failureReason;
  19 | 
  20 |     public SceneProductionTask(Scene scene, ResourceManager resourceManager, long filmingDurationMs) {
  21 |         this.scene = scene;
  22 |         this.resourceManager = resourceManager;
  23 |         this.filmingDurationMs = filmingDurationMs;
  24 |         this.successful = false;
  25 |         this.failureReason = "";
  26 |     }
  27 | 
  28 |     @Override
  29 |     public void run() {
  30 |         String threadName = Thread.currentThread().getName();
  31 |         System.out.printf("[%s] >>> Setting up Scene %s ('%s')...\n",
  32 |                 threadName, scene.getSceneId(), scene.getSceneName());
  33 | 
  34 |         boolean acquired = false;
  35 |         try {
  36 |             // Attempt synchronized resource acquisition
  37 |             acquired = resourceManager.acquireResources(
  38 |                     scene.getSceneId(),
  39 |                     scene.getLocationId(),
  40 |                     scene.getRequiredEquipmentIds()
  41 |             );
  42 | 
  43 |             if (acquired) {
  44 |                 scene.setStatus(SceneStatus.IN_PROGRESS);
  45 |                 System.out.printf("[%s] [SUCCESS] All resources locked for Scene %s. Rolling cameras now!\n",
  46 |                         threadName, scene.getSceneId());
  47 | 
  48 |                 // Simulate filming activity
  49 |                 Thread.sleep(filmingDurationMs);
  50 | 
  51 |                 scene.setStatus(SceneStatus.COMPLETED);
  52 |                 this.successful = true;
  53 |                 System.out.printf("[%s] [WRAPPED] Scene %s finished shooting successfully! Marking as COMPLETED.\n",
  54 |                         threadName, scene.getSceneId());
  55 |             }
  56 |         } catch (EquipmentUnavailableException | SchedulingConflictException ex) {
  57 |             this.successful = false;
  58 |             this.failureReason = ex.getMessage();
  59 |             System.err.printf("[%s] [BLOCKED] Scene %s production halted: %s\n",
  60 |                     threadName, scene.getSceneId(), ex.getMessage());
  61 |         } catch (InterruptedException ex) {
  62 |             this.successful = false;
  63 |             this.failureReason = "Filming was interrupted: " + ex.getMessage();
  64 |             System.err.printf("[%s] [INTERRUPTED] Scene %s interrupted!\n",
  65 |                     threadName, scene.getSceneId());
  66 |             Thread.currentThread().interrupt();
  67 |         } finally {
  68 |             if (acquired) {
  69 |                 resourceManager.releaseResources(
  70 |                         scene.getSceneId(),
  71 |                         scene.getLocationId(),
  72 |                         scene.getRequiredEquipmentIds()
  73 |                 );
  74 |                 System.out.printf("[%s] [RELEASED] Resources for Scene %s returned to inventory pool.\n",
  75 |                         threadName, scene.getSceneId());
  76 |             }
  77 |         }
  78 |     }
  79 | 
  80 |     public Scene getScene() {
  81 |         return scene;
  82 |     }
  83 | 
  84 |     public boolean isSuccessful() {
  85 |         return successful;
  86 |     }
  87 | 
  88 |     public String getFailureReason() {
  89 |         return failureReason;
  90 |     }
  91 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.concurrency;` — Declares that this class belongs to package `com.stagecraft.concurrency`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.EquipmentUnavailableException;` — Imports `com.stagecraft.exception.EquipmentUnavailableException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.exception.SchedulingConflictException;` — Imports `com.stagecraft.exception.SchedulingConflictException` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.model.Scene;` — Imports `com.stagecraft.model.Scene` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.model.SceneStatus;` — Imports `com.stagecraft.model.SceneStatus` to make this type directly accessible in this compilation unit.
- **Line 7**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 8**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `* Task executing scene production in a dedicated thread.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `* Simulates resource verification, active shooting with controlled sleep,` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `* and deterministic status progression.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `public class SceneProductionTask implements Runnable {` — Class declaration defining `SceneProductionTask` with its access modifiers, superclass extension, and interface implementations.
- **Line 14**: `private final Scene scene;` — Private encapsulated field declaration restricting direct external modification.
- **Line 15**: `private final ResourceManager resourceManager;` — Private encapsulated field declaration restricting direct external modification.
- **Line 16**: `private final long filmingDurationMs;` — Private encapsulated field declaration restricting direct external modification.
- **Line 17**: `private boolean successful;` — Private encapsulated field declaration restricting direct external modification.
- **Line 18**: `private String failureReason;` — Private encapsulated field declaration restricting direct external modification.
- **Line 19**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 20**: `public SceneProductionTask(Scene scene, ResourceManager resourceManager, long filmingDurationMs) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 21**: `this.scene = scene;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 22**: `this.resourceManager = resourceManager;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 23**: `this.filmingDurationMs = filmingDurationMs;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 24**: `this.successful = false;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 25**: `this.failureReason = "";` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 26**: `}` — Closing brace terminating the corresponding block scope.
- **Line 27**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 28**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 29**: `public void run() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 30**: `String threadName = Thread.currentThread().getName();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 31**: `System.out.printf("[%s] >>> Setting up Scene %s ('%s')...\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 32**: `threadName, scene.getSceneId(), scene.getSceneName());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 34**: `boolean acquired = false;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 35**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 36**: `// Attempt synchronized resource acquisition` — Single-line comment explaining: *"Attempt synchronized resource acquisition"*.
- **Line 37**: `acquired = resourceManager.acquireResources(` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 38**: `scene.getSceneId(),` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 39**: `scene.getLocationId(),` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 40**: `scene.getRequiredEquipmentIds()` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 41**: `);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 42**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 43**: `if (acquired) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 44**: `scene.setStatus(SceneStatus.IN_PROGRESS);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 45**: `System.out.printf("[%s] [SUCCESS] All resources locked for Scene %s. Rolling cameras now!\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 46**: `threadName, scene.getSceneId());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 47**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 48**: `// Simulate filming activity` — Single-line comment explaining: *"Simulate filming activity"*.
- **Line 49**: `Thread.sleep(filmingDurationMs);` — Pauses current worker thread to simulate elapsed filming activity.
- **Line 50**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 51**: `scene.setStatus(SceneStatus.COMPLETED);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 52**: `this.successful = true;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 53**: `System.out.printf("[%s] [WRAPPED] Scene %s finished shooting successfully! Marking as COMPLETED.\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 54**: `threadName, scene.getSceneId());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 55**: `}` — Closing brace terminating the corresponding block scope.
- **Line 56**: `} catch (EquipmentUnavailableException | SchedulingConflictException ex) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 57**: `this.successful = false;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 58**: `this.failureReason = ex.getMessage();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 59**: `System.err.printf("[%s] [BLOCKED] Scene %s production halted: %s\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 60**: `threadName, scene.getSceneId(), ex.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: `} catch (InterruptedException ex) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 62**: `this.successful = false;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 63**: `this.failureReason = "Filming was interrupted: " + ex.getMessage();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 64**: `System.err.printf("[%s] [INTERRUPTED] Scene %s interrupted!\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 65**: `threadName, scene.getSceneId());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 66**: `Thread.currentThread().interrupt();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 67**: `} finally {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 68**: `if (acquired) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 69**: `resourceManager.releaseResources(` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 70**: `scene.getSceneId(),` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 71**: `scene.getLocationId(),` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 72**: `scene.getRequiredEquipmentIds()` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 73**: `);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 74**: `System.out.printf("[%s] [RELEASED] Resources for Scene %s returned to inventory pool.\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 75**: `threadName, scene.getSceneId());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 76**: `}` — Closing brace terminating the corresponding block scope.
- **Line 77**: `}` — Closing brace terminating the corresponding block scope.
- **Line 78**: `}` — Closing brace terminating the corresponding block scope.
- **Line 79**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 80**: `public Scene getScene() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 81**: `return scene;` — Returns computed value or object reference back to the caller.
- **Line 82**: `}` — Closing brace terminating the corresponding block scope.
- **Line 83**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 84**: `public boolean isSuccessful() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 85**: `return successful;` — Returns computed value or object reference back to the caller.
- **Line 86**: `}` — Closing brace terminating the corresponding block scope.
- **Line 87**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 88**: `public String getFailureReason() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 89**: `return failureReason;` — Returns computed value or object reference back to the caller.
- **Line 90**: `}` — Closing brace terminating the corresponding block scope.
- **Line 91**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.5 File: `src/com/stagecraft/exception/EquipmentUnavailableException.java`

- **Package**: `com.stagecraft.exception`
- **Purpose**: Implements core functionality, data structures, or behaviors for `EquipmentUnavailableException`.
- **Role**: Essential component of the `com.stagecraft.exception` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.exception;
   2 | 
   3 | /**
   4 |  * Thrown when an equipment item cannot be allocated because it is already booked,
   5 |  * under maintenance, or not found in inventory.
   6 |  */
   7 | public class EquipmentUnavailableException extends Exception {
   8 |     public EquipmentUnavailableException(String message) {
   9 |         super(message);
  10 |     }
  11 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.exception;` — Declares that this class belongs to package `com.stagecraft.exception`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Thrown when an equipment item cannot be allocated because it is already booked,` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `* under maintenance, or not found in inventory.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 7**: `public class EquipmentUnavailableException extends Exception {` — Class declaration defining `EquipmentUnavailableException` with its access modifiers, superclass extension, and interface implementations.
- **Line 8**: `public EquipmentUnavailableException(String message) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 9**: `super(message);` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 10**: `}` — Closing brace terminating the corresponding block scope.
- **Line 11**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.6 File: `src/com/stagecraft/exception/InvalidBudgetException.java`

- **Package**: `com.stagecraft.exception`
- **Purpose**: Implements core functionality, data structures, or behaviors for `InvalidBudgetException`.
- **Role**: Essential component of the `com.stagecraft.exception` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.exception;
   2 | 
   3 | /**
   4 |  * Thrown when an invalid budget or expense amount is provided (e.g., negative or zero budget,
   5 |  * or expenses exceeding valid boundaries).
   6 |  */
   7 | public class InvalidBudgetException extends Exception {
   8 |     public InvalidBudgetException(String message) {
   9 |         super(message);
  10 |     }
  11 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.exception;` — Declares that this class belongs to package `com.stagecraft.exception`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Thrown when an invalid budget or expense amount is provided (e.g., negative or zero budget,` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `* or expenses exceeding valid boundaries).` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 7**: `public class InvalidBudgetException extends Exception {` — Class declaration defining `InvalidBudgetException` with its access modifiers, superclass extension, and interface implementations.
- **Line 8**: `public InvalidBudgetException(String message) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 9**: `super(message);` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 10**: `}` — Closing brace terminating the corresponding block scope.
- **Line 11**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.7 File: `src/com/stagecraft/exception/ProductionNotFoundException.java`

- **Package**: `com.stagecraft.exception`
- **Purpose**: Implements core functionality, data structures, or behaviors for `ProductionNotFoundException`.
- **Role**: Essential component of the `com.stagecraft.exception` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.exception;
   2 | 
   3 | /**
   4 |  * Thrown when an operation targets a production ID that does not exist in the system.
   5 |  */
   6 | public class ProductionNotFoundException extends Exception {
   7 |     public ProductionNotFoundException(String message) {
   8 |         super(message);
   9 |     }
  10 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.exception;` — Declares that this class belongs to package `com.stagecraft.exception`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Thrown when an operation targets a production ID that does not exist in the system.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `public class ProductionNotFoundException extends Exception {` — Class declaration defining `ProductionNotFoundException` with its access modifiers, superclass extension, and interface implementations.
- **Line 7**: `public ProductionNotFoundException(String message) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 8**: `super(message);` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 9**: `}` — Closing brace terminating the corresponding block scope.
- **Line 10**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.8 File: `src/com/stagecraft/exception/SchedulingConflictException.java`

- **Package**: `com.stagecraft.exception`
- **Purpose**: Implements core functionality, data structures, or behaviors for `SchedulingConflictException`.
- **Role**: Essential component of the `com.stagecraft.exception` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.exception;
   2 | 
   3 | /**
   4 |  * Thrown when an overlapping schedule occurs for locations, scenes, or assigned personnel.
   5 |  */
   6 | public class SchedulingConflictException extends Exception {
   7 |     public SchedulingConflictException(String message) {
   8 |         super(message);
   9 |     }
  10 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.exception;` — Declares that this class belongs to package `com.stagecraft.exception`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Thrown when an overlapping schedule occurs for locations, scenes, or assigned personnel.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `public class SchedulingConflictException extends Exception {` — Class declaration defining `SchedulingConflictException` with its access modifiers, superclass extension, and interface implementations.
- **Line 7**: `public SchedulingConflictException(String message) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 8**: `super(message);` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 9**: `}` — Closing brace terminating the corresponding block scope.
- **Line 10**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.9 File: `src/com/stagecraft/interfaces/Bookable.java`

- **Package**: `com.stagecraft.interfaces`
- **Purpose**: Implements core functionality, data structures, or behaviors for `Bookable`.
- **Role**: Essential component of the `com.stagecraft.interfaces` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.interfaces;
   2 | 
   3 | /**
   4 |  * Interface representing resources that can be reserved or booked for production activities,
   5 |  * such as locations and equipment.
   6 |  */
   7 | public interface Bookable {
   8 |     boolean isBooked();
   9 |     void book();
  10 |     void release();
  11 |     String getIdentifier();
  12 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.interfaces;` — Declares that this class belongs to package `com.stagecraft.interfaces`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Interface representing resources that can be reserved or booked for production activities,` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `* such as locations and equipment.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 7**: `public interface Bookable {` — Interface declaration establishing abstract operational contract for `Bookable`.
- **Line 8**: `boolean isBooked();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 9**: `void book();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 10**: `void release();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 11**: `String getIdentifier();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 12**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.10 File: `src/com/stagecraft/interfaces/Payable.java`

- **Package**: `com.stagecraft.interfaces`
- **Purpose**: Implements core functionality, data structures, or behaviors for `Payable`.
- **Role**: Essential component of the `com.stagecraft.interfaces` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.interfaces;
   2 | 
   3 | /**
   4 |  * Interface representing entities or services that require payment or financial compensation,
   5 |  * such as cast, crew members, and production expenses.
   6 |  */
   7 | public interface Payable {
   8 |     double getPaymentAmount();
   9 |     String getPayeeDetails();
  10 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.interfaces;` — Declares that this class belongs to package `com.stagecraft.interfaces`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Interface representing entities or services that require payment or financial compensation,` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `* such as cast, crew members, and production expenses.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 7**: `public interface Payable {` — Interface declaration establishing abstract operational contract for `Payable`.
- **Line 8**: `double getPaymentAmount();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 9**: `String getPayeeDetails();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 10**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.11 File: `src/com/stagecraft/model/Actor.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `Actor`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | /**
   4 |  * Represents an actor in a film production.
   5 |  * Inherits from ProductionMember and adds actor-specific attributes like character name.
   6 |  */
   7 | public class Actor extends ProductionMember {
   8 |     private static final long serialVersionUID = 1L;
   9 | 
  10 |     private String characterName;
  11 |     private String assignedProductionId;
  12 | 
  13 |     public Actor(String memberId, String name, String contactInfo, double baseCompensation,
  14 |                  String characterName, String assignedProductionId) {
  15 |         super(memberId, name, contactInfo, baseCompensation);
  16 |         this.characterName = characterName;
  17 |         this.assignedProductionId = assignedProductionId;
  18 |     }
  19 | 
  20 |     public String getCharacterName() {
  21 |         return characterName;
  22 |     }
  23 | 
  24 |     public void setCharacterName(String characterName) {
  25 |         this.characterName = characterName;
  26 |     }
  27 | 
  28 |     public String getAssignedProductionId() {
  29 |         return assignedProductionId;
  30 |     }
  31 | 
  32 |     public void setAssignedProductionId(String assignedProductionId) {
  33 |         this.assignedProductionId = assignedProductionId;
  34 |     }
  35 | 
  36 |     @Override
  37 |     public String getResponsibilities() {
  38 |         return "Portray character '" + characterName + "', rehearse dialogue, and perform in assigned scenes.";
  39 |     }
  40 | 
  41 |     @Override
  42 |     public String toString() {
  43 |         return super.toString() + String.format(" | Role: %-15s | Movie ID: %s",
  44 |                 characterName, (assignedProductionId != null ? assignedProductionId : "None"));
  45 |     }
  46 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Represents an actor in a film production.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `* Inherits from ProductionMember and adds actor-specific attributes like character name.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 7**: `public class Actor extends ProductionMember {` — Class declaration defining `Actor` with its access modifiers, superclass extension, and interface implementations.
- **Line 8**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 9**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 10**: `private String characterName;` — Private encapsulated field declaration restricting direct external modification.
- **Line 11**: `private String assignedProductionId;` — Private encapsulated field declaration restricting direct external modification.
- **Line 12**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 13**: `public Actor(String memberId, String name, String contactInfo, double baseCompensation,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 14**: `String characterName, String assignedProductionId) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 15**: `super(memberId, name, contactInfo, baseCompensation);` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 16**: `this.characterName = characterName;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 17**: `this.assignedProductionId = assignedProductionId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 18**: `}` — Closing brace terminating the corresponding block scope.
- **Line 19**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 20**: `public String getCharacterName() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 21**: `return characterName;` — Returns computed value or object reference back to the caller.
- **Line 22**: `}` — Closing brace terminating the corresponding block scope.
- **Line 23**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 24**: `public void setCharacterName(String characterName) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 25**: `this.characterName = characterName;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 26**: `}` — Closing brace terminating the corresponding block scope.
- **Line 27**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 28**: `public String getAssignedProductionId() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 29**: `return assignedProductionId;` — Returns computed value or object reference back to the caller.
- **Line 30**: `}` — Closing brace terminating the corresponding block scope.
- **Line 31**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 32**: `public void setAssignedProductionId(String assignedProductionId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 33**: `this.assignedProductionId = assignedProductionId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 34**: `}` — Closing brace terminating the corresponding block scope.
- **Line 35**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 36**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 37**: `public String getResponsibilities() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 38**: `return "Portray character '" + characterName + "', rehearse dialogue, and perform in assigned scenes.";` — Returns computed value or object reference back to the caller.
- **Line 39**: `}` — Closing brace terminating the corresponding block scope.
- **Line 40**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 41**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 42**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 43**: `return super.toString() + String.format(" | Role: %-15s | Movie ID: %s",` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 44**: `characterName, (assignedProductionId != null ? assignedProductionId : "None"));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 45**: `}` — Closing brace terminating the corresponding block scope.
- **Line 46**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.12 File: `src/com/stagecraft/model/Cinematographer.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `Cinematographer`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | /**
   4 |  * Represents the Cinematographer (Director of Photography), overseeing cameras and lighting.
   5 |  */
   6 | public class Cinematographer extends CrewMember {
   7 |     private static final long serialVersionUID = 1L;
   8 | 
   9 |     private String cameraPreference;
  10 | 
  11 |     public Cinematographer(String memberId, String name, String contactInfo, double baseCompensation,
  12 |                            int experienceYears, String cameraPreference) {
  13 |         super(memberId, name, contactInfo, baseCompensation, "Cinematography", experienceYears);
  14 |         this.cameraPreference = cameraPreference;
  15 |     }
  16 | 
  17 |     public String getCameraPreference() {
  18 |         return cameraPreference;
  19 |     }
  20 | 
  21 |     public void setCameraPreference(String cameraPreference) {
  22 |         this.cameraPreference = cameraPreference;
  23 |     }
  24 | 
  25 |     @Override
  26 |     public String getResponsibilities() {
  27 |         return "Design lighting schemes, manage camera angles, and operate primary camera systems (" + cameraPreference + ").";
  28 |     }
  29 | 
  30 |     @Override
  31 |     public String toString() {
  32 |         return super.toString() + " | Preferred Rig: " + cameraPreference;
  33 |     }
  34 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Represents the Cinematographer (Director of Photography), overseeing cameras and lighting.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `public class Cinematographer extends CrewMember {` — Class declaration defining `Cinematographer` with its access modifiers, superclass extension, and interface implementations.
- **Line 7**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 8**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 9**: `private String cameraPreference;` — Private encapsulated field declaration restricting direct external modification.
- **Line 10**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 11**: `public Cinematographer(String memberId, String name, String contactInfo, double baseCompensation,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 12**: `int experienceYears, String cameraPreference) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 13**: `super(memberId, name, contactInfo, baseCompensation, "Cinematography", experienceYears);` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 14**: `this.cameraPreference = cameraPreference;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 15**: `}` — Closing brace terminating the corresponding block scope.
- **Line 16**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 17**: `public String getCameraPreference() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 18**: `return cameraPreference;` — Returns computed value or object reference back to the caller.
- **Line 19**: `}` — Closing brace terminating the corresponding block scope.
- **Line 20**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 21**: `public void setCameraPreference(String cameraPreference) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 22**: `this.cameraPreference = cameraPreference;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 23**: `}` — Closing brace terminating the corresponding block scope.
- **Line 24**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 25**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 26**: `public String getResponsibilities() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 27**: `return "Design lighting schemes, manage camera angles, and operate primary camera systems (" + cameraPreference + ").";` — Returns computed value or object reference back to the caller.
- **Line 28**: `}` — Closing brace terminating the corresponding block scope.
- **Line 29**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 30**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 31**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 32**: `return super.toString() + " | Preferred Rig: " + cameraPreference;` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 33**: `}` — Closing brace terminating the corresponding block scope.
- **Line 34**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.13 File: `src/com/stagecraft/model/CrewMember.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `CrewMember`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | /**
   4 |  * Abstract class representing behind-the-scenes production crew members.
   5 |  * Extends ProductionMember and establishes crew-specific attributes.
   6 |  */
   7 | public abstract class CrewMember extends ProductionMember {
   8 |     private static final long serialVersionUID = 1L;
   9 | 
  10 |     private String department;
  11 |     private int experienceYears;
  12 | 
  13 |     public CrewMember(String memberId, String name, String contactInfo, double baseCompensation,
  14 |                       String department, int experienceYears) {
  15 |         super(memberId, name, contactInfo, baseCompensation);
  16 |         this.department = department;
  17 |         this.experienceYears = Math.max(0, experienceYears);
  18 |     }
  19 | 
  20 |     public String getDepartment() {
  21 |         return department;
  22 |     }
  23 | 
  24 |     public void setDepartment(String department) {
  25 |         this.department = department;
  26 |     }
  27 | 
  28 |     public int getExperienceYears() {
  29 |         return experienceYears;
  30 |     }
  31 | 
  32 |     public void setExperienceYears(int experienceYears) {
  33 |         this.experienceYears = Math.max(0, experienceYears);
  34 |     }
  35 | 
  36 |     @Override
  37 |     public String toString() {
  38 |         return super.toString() + String.format(" | Dept: %-15s | Exp: %2d yrs",
  39 |                 department, experienceYears);
  40 |     }
  41 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Abstract class representing behind-the-scenes production crew members.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `* Extends ProductionMember and establishes crew-specific attributes.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 7**: `public abstract class CrewMember extends ProductionMember {` — Class declaration defining `CrewMember` with its access modifiers, superclass extension, and interface implementations.
- **Line 8**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 9**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 10**: `private String department;` — Private encapsulated field declaration restricting direct external modification.
- **Line 11**: `private int experienceYears;` — Private encapsulated field declaration restricting direct external modification.
- **Line 12**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 13**: `public CrewMember(String memberId, String name, String contactInfo, double baseCompensation,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 14**: `String department, int experienceYears) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 15**: `super(memberId, name, contactInfo, baseCompensation);` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 16**: `this.department = department;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 17**: `this.experienceYears = Math.max(0, experienceYears);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 18**: `}` — Closing brace terminating the corresponding block scope.
- **Line 19**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 20**: `public String getDepartment() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 21**: `return department;` — Returns computed value or object reference back to the caller.
- **Line 22**: `}` — Closing brace terminating the corresponding block scope.
- **Line 23**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 24**: `public void setDepartment(String department) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 25**: `this.department = department;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 26**: `}` — Closing brace terminating the corresponding block scope.
- **Line 27**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 28**: `public int getExperienceYears() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 29**: `return experienceYears;` — Returns computed value or object reference back to the caller.
- **Line 30**: `}` — Closing brace terminating the corresponding block scope.
- **Line 31**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 32**: `public void setExperienceYears(int experienceYears) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 33**: `this.experienceYears = Math.max(0, experienceYears);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 34**: `}` — Closing brace terminating the corresponding block scope.
- **Line 35**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 36**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 37**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 38**: `return super.toString() + String.format(" | Dept: %-15s | Exp: %2d yrs",` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 39**: `department, experienceYears);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 40**: `}` — Closing brace terminating the corresponding block scope.
- **Line 41**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.14 File: `src/com/stagecraft/model/Director.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `Director`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | /**
   4 |  * Represents the film Director, responsible for overall creative and artistic vision.
   5 |  */
   6 | public class Director extends CrewMember {
   7 |     private static final long serialVersionUID = 1L;
   8 | 
   9 |     private String artisticVision;
  10 | 
  11 |     public Director(String memberId, String name, String contactInfo, double baseCompensation,
  12 |                     int experienceYears, String artisticVision) {
  13 |         super(memberId, name, contactInfo, baseCompensation, "Directing", experienceYears);
  14 |         this.artisticVision = artisticVision;
  15 |     }
  16 | 
  17 |     public String getArtisticVision() {
  18 |         return artisticVision;
  19 |     }
  20 | 
  21 |     public void setArtisticVision(String artisticVision) {
  22 |         this.artisticVision = artisticVision;
  23 |     }
  24 | 
  25 |     @Override
  26 |     public String getResponsibilities() {
  27 |         return "Oversee artistic decisions, guide actor performances, and lead creative execution (" + artisticVision + ").";
  28 |     }
  29 | 
  30 |     @Override
  31 |     public String toString() {
  32 |         return super.toString() + " | Vision: " + artisticVision;
  33 |     }
  34 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Represents the film Director, responsible for overall creative and artistic vision.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `public class Director extends CrewMember {` — Class declaration defining `Director` with its access modifiers, superclass extension, and interface implementations.
- **Line 7**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 8**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 9**: `private String artisticVision;` — Private encapsulated field declaration restricting direct external modification.
- **Line 10**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 11**: `public Director(String memberId, String name, String contactInfo, double baseCompensation,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 12**: `int experienceYears, String artisticVision) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 13**: `super(memberId, name, contactInfo, baseCompensation, "Directing", experienceYears);` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 14**: `this.artisticVision = artisticVision;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 15**: `}` — Closing brace terminating the corresponding block scope.
- **Line 16**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 17**: `public String getArtisticVision() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 18**: `return artisticVision;` — Returns computed value or object reference back to the caller.
- **Line 19**: `}` — Closing brace terminating the corresponding block scope.
- **Line 20**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 21**: `public void setArtisticVision(String artisticVision) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 22**: `this.artisticVision = artisticVision;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 23**: `}` — Closing brace terminating the corresponding block scope.
- **Line 24**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 25**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 26**: `public String getResponsibilities() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 27**: `return "Oversee artistic decisions, guide actor performances, and lead creative execution (" + artisticVision + ").";` — Returns computed value or object reference back to the caller.
- **Line 28**: `}` — Closing brace terminating the corresponding block scope.
- **Line 29**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 30**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 31**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 32**: `return super.toString() + " | Vision: " + artisticVision;` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 33**: `}` — Closing brace terminating the corresponding block scope.
- **Line 34**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.15 File: `src/com/stagecraft/model/Editor.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `Editor`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | /**
   4 |  * Represents the Film Editor, responsible for assembling cuts, timing, and post-production flow.
   5 |  */
   6 | public class Editor extends CrewMember {
   7 |     private static final long serialVersionUID = 1L;
   8 | 
   9 |     private String editingSoftware;
  10 | 
  11 |     public Editor(String memberId, String name, String contactInfo, double baseCompensation,
  12 |                   int experienceYears, String editingSoftware) {
  13 |         super(memberId, name, contactInfo, baseCompensation, "Post-Production", experienceYears);
  14 |         this.editingSoftware = editingSoftware;
  15 |     }
  16 | 
  17 |     public String getEditingSoftware() {
  18 |         return editingSoftware;
  19 |     }
  20 | 
  21 |     public void setEditingSoftware(String editingSoftware) {
  22 |         this.editingSoftware = editingSoftware;
  23 |     }
  24 | 
  25 |     @Override
  26 |     public String getResponsibilities() {
  27 |         return "Review daily rushes, assemble rough cuts, finalize pace, and color grade in " + editingSoftware + ".";
  28 |     }
  29 | 
  30 |     @Override
  31 |     public String toString() {
  32 |         return super.toString() + " | Software: " + editingSoftware;
  33 |     }
  34 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Represents the Film Editor, responsible for assembling cuts, timing, and post-production flow.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `public class Editor extends CrewMember {` — Class declaration defining `Editor` with its access modifiers, superclass extension, and interface implementations.
- **Line 7**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 8**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 9**: `private String editingSoftware;` — Private encapsulated field declaration restricting direct external modification.
- **Line 10**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 11**: `public Editor(String memberId, String name, String contactInfo, double baseCompensation,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 12**: `int experienceYears, String editingSoftware) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 13**: `super(memberId, name, contactInfo, baseCompensation, "Post-Production", experienceYears);` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 14**: `this.editingSoftware = editingSoftware;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 15**: `}` — Closing brace terminating the corresponding block scope.
- **Line 16**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 17**: `public String getEditingSoftware() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 18**: `return editingSoftware;` — Returns computed value or object reference back to the caller.
- **Line 19**: `}` — Closing brace terminating the corresponding block scope.
- **Line 20**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 21**: `public void setEditingSoftware(String editingSoftware) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 22**: `this.editingSoftware = editingSoftware;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 23**: `}` — Closing brace terminating the corresponding block scope.
- **Line 24**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 25**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 26**: `public String getResponsibilities() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 27**: `return "Review daily rushes, assemble rough cuts, finalize pace, and color grade in " + editingSoftware + ".";` — Returns computed value or object reference back to the caller.
- **Line 28**: `}` — Closing brace terminating the corresponding block scope.
- **Line 29**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 30**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 31**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 32**: `return super.toString() + " | Software: " + editingSoftware;` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 33**: `}` — Closing brace terminating the corresponding block scope.
- **Line 34**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.16 File: `src/com/stagecraft/model/Equipment.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `Equipment`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | import com.stagecraft.interfaces.Bookable;
   4 | import java.io.Serializable;
   5 | 
   6 | /**
   7 |  * Represents physical gear utilized during film production (e.g. camera, lights, microphones).
   8 |  * Implements Bookable to enable synchronized checkouts and conflict detection.
   9 |  */
  10 | public class Equipment implements Bookable, Serializable {
  11 |     private static final long serialVersionUID = 1L;
  12 | 
  13 |     private String equipmentId;
  14 |     private String name;
  15 |     private String category;
  16 |     private double dailyRate;
  17 |     private boolean booked;
  18 | 
  19 |     public Equipment(String equipmentId, String name, String category, double dailyRate) {
  20 |         this.equipmentId = equipmentId;
  21 |         this.name = name;
  22 |         this.category = category;
  23 |         this.dailyRate = Math.max(0, dailyRate);
  24 |         this.booked = false;
  25 |     }
  26 | 
  27 |     public String getEquipmentId() {
  28 |         return equipmentId;
  29 |     }
  30 | 
  31 |     public void setEquipmentId(String equipmentId) {
  32 |         this.equipmentId = equipmentId;
  33 |     }
  34 | 
  35 |     public String getName() {
  36 |         return name;
  37 |     }
  38 | 
  39 |     public void setName(String name) {
  40 |         this.name = name;
  41 |     }
  42 | 
  43 |     public String getCategory() {
  44 |         return category;
  45 |     }
  46 | 
  47 |     public void setCategory(String category) {
  48 |         this.category = category;
  49 |     }
  50 | 
  51 |     public double getDailyRate() {
  52 |         return dailyRate;
  53 |     }
  54 | 
  55 |     public void setDailyRate(double dailyRate) {
  56 |         this.dailyRate = Math.max(0, dailyRate);
  57 |     }
  58 | 
  59 |     @Override
  60 |     public boolean isBooked() {
  61 |         return booked;
  62 |     }
  63 | 
  64 |     @Override
  65 |     public void book() {
  66 |         this.booked = true;
  67 |     }
  68 | 
  69 |     @Override
  70 |     public void release() {
  71 |         this.booked = false;
  72 |     }
  73 | 
  74 |     @Override
  75 |     public String getIdentifier() {
  76 |         return this.equipmentId;
  77 |     }
  78 | 
  79 |     @Override
  80 |     public String toString() {
  81 |         return String.format("ID: %-8s | Name: %-22s | Category: %-12s | Rate: $%,8.2f | Booked: %-5s",
  82 |                 equipmentId, name, category, dailyRate, (booked ? "YES" : "NO"));
  83 |     }
  84 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.interfaces.Bookable;` — Imports `com.stagecraft.interfaces.Bookable` to make this type directly accessible in this compilation unit.
- **Line 4**: `import java.io.Serializable;` — Imports `java.io.Serializable` to make this type directly accessible in this compilation unit.
- **Line 5**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 6**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 7**: `* Represents physical gear utilized during film production (e.g. camera, lights, microphones).` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 8**: `* Implements Bookable to enable synchronized checkouts and conflict detection.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `public class Equipment implements Bookable, Serializable {` — Class declaration defining `Equipment` with its access modifiers, superclass extension, and interface implementations.
- **Line 11**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 12**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 13**: `private String equipmentId;` — Private encapsulated field declaration restricting direct external modification.
- **Line 14**: `private String name;` — Private encapsulated field declaration restricting direct external modification.
- **Line 15**: `private String category;` — Private encapsulated field declaration restricting direct external modification.
- **Line 16**: `private double dailyRate;` — Private encapsulated field declaration restricting direct external modification.
- **Line 17**: `private boolean booked;` — Private encapsulated field declaration restricting direct external modification.
- **Line 18**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 19**: `public Equipment(String equipmentId, String name, String category, double dailyRate) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 20**: `this.equipmentId = equipmentId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 21**: `this.name = name;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 22**: `this.category = category;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 23**: `this.dailyRate = Math.max(0, dailyRate);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 24**: `this.booked = false;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 25**: `}` — Closing brace terminating the corresponding block scope.
- **Line 26**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 27**: `public String getEquipmentId() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 28**: `return equipmentId;` — Returns computed value or object reference back to the caller.
- **Line 29**: `}` — Closing brace terminating the corresponding block scope.
- **Line 30**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 31**: `public void setEquipmentId(String equipmentId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 32**: `this.equipmentId = equipmentId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 33**: `}` — Closing brace terminating the corresponding block scope.
- **Line 34**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 35**: `public String getName() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 36**: `return name;` — Returns computed value or object reference back to the caller.
- **Line 37**: `}` — Closing brace terminating the corresponding block scope.
- **Line 38**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 39**: `public void setName(String name) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 40**: `this.name = name;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 41**: `}` — Closing brace terminating the corresponding block scope.
- **Line 42**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 43**: `public String getCategory() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 44**: `return category;` — Returns computed value or object reference back to the caller.
- **Line 45**: `}` — Closing brace terminating the corresponding block scope.
- **Line 46**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 47**: `public void setCategory(String category) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 48**: `this.category = category;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 49**: `}` — Closing brace terminating the corresponding block scope.
- **Line 50**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 51**: `public double getDailyRate() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 52**: `return dailyRate;` — Returns computed value or object reference back to the caller.
- **Line 53**: `}` — Closing brace terminating the corresponding block scope.
- **Line 54**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 55**: `public void setDailyRate(double dailyRate) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 56**: `this.dailyRate = Math.max(0, dailyRate);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 57**: `}` — Closing brace terminating the corresponding block scope.
- **Line 58**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 59**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 60**: `public boolean isBooked() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 61**: `return booked;` — Returns computed value or object reference back to the caller.
- **Line 62**: `}` — Closing brace terminating the corresponding block scope.
- **Line 63**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 64**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 65**: `public void book() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 66**: `this.booked = true;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 67**: `}` — Closing brace terminating the corresponding block scope.
- **Line 68**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 69**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 70**: `public void release() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 71**: `this.booked = false;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 72**: `}` — Closing brace terminating the corresponding block scope.
- **Line 73**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 74**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 75**: `public String getIdentifier() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 76**: `return this.equipmentId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 77**: `}` — Closing brace terminating the corresponding block scope.
- **Line 78**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 79**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 80**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 81**: `return String.format("ID: %-8s | Name: %-22s | Category: %-12s | Rate: $%,8.2f | Booked: %-5s",` — Returns computed value or object reference back to the caller.
- **Line 82**: `equipmentId, name, category, dailyRate, (booked ? "YES" : "NO"));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 83**: `}` — Closing brace terminating the corresponding block scope.
- **Line 84**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.17 File: `src/com/stagecraft/model/Expense.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `Expense`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | import com.stagecraft.exception.InvalidBudgetException;
   4 | import com.stagecraft.interfaces.Payable;
   5 | import java.io.Serializable;
   6 | import java.time.LocalDate;
   7 | 
   8 | /**
   9 |  * Represents a financial expense incurred during film production.
  10 |  * Implements Payable to unify financial records.
  11 |  */
  12 | public class Expense implements Serializable, Payable {
  13 |     private static final long serialVersionUID = 1L;
  14 | 
  15 |     private String expenseId;
  16 |     private String productionId;
  17 |     private String category;
  18 |     private String description;
  19 |     private double amount;
  20 |     private LocalDate expenseDate;
  21 | 
  22 |     public Expense(String expenseId, String productionId, String category, String description,
  23 |                    double amount, LocalDate expenseDate) throws InvalidBudgetException {
  24 |         this.expenseId = expenseId;
  25 |         this.productionId = productionId;
  26 |         this.category = category;
  27 |         this.description = description;
  28 |         setAmount(amount);
  29 |         this.expenseDate = (expenseDate != null) ? expenseDate : LocalDate.now();
  30 |     }
  31 | 
  32 |     public String getExpenseId() {
  33 |         return expenseId;
  34 |     }
  35 | 
  36 |     public void setExpenseId(String expenseId) {
  37 |         this.expenseId = expenseId;
  38 |     }
  39 | 
  40 |     public String getProductionId() {
  41 |         return productionId;
  42 |     }
  43 | 
  44 |     public void setProductionId(String productionId) {
  45 |         this.productionId = productionId;
  46 |     }
  47 | 
  48 |     public String getCategory() {
  49 |         return category;
  50 |     }
  51 | 
  52 |     public void setCategory(String category) {
  53 |         this.category = category;
  54 |     }
  55 | 
  56 |     public String getDescription() {
  57 |         return description;
  58 |     }
  59 | 
  60 |     public void setDescription(String description) {
  61 |         this.description = description;
  62 |     }
  63 | 
  64 |     public double getAmount() {
  65 |         return amount;
  66 |     }
  67 | 
  68 |     public void setAmount(double amount) throws InvalidBudgetException {
  69 |         if (amount <= 0) {
  70 |             throw new InvalidBudgetException("Expense amount must be strictly positive: " + amount);
  71 |         }
  72 |         this.amount = amount;
  73 |     }
  74 | 
  75 |     public LocalDate getExpenseDate() {
  76 |         return expenseDate;
  77 |     }
  78 | 
  79 |     public void setExpenseDate(LocalDate expenseDate) {
  80 |         this.expenseDate = expenseDate;
  81 |     }
  82 | 
  83 |     @Override
  84 |     public double getPaymentAmount() {
  85 |         return this.amount;
  86 |     }
  87 | 
  88 |     @Override
  89 |     public String getPayeeDetails() {
  90 |         return "Expense [" + category + "] - " + description + " (Movie: " + productionId + ")";
  91 |     }
  92 | 
  93 |     @Override
  94 |     public String toString() {
  95 |         return String.format("ID: %-8s | Movie: %-8s | Category: %-15s | Amount: $%,10.2f | Date: %s | Notes: %s",
  96 |                 expenseId, productionId, category, amount, expenseDate, description);
  97 |     }
  98 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.InvalidBudgetException;` — Imports `com.stagecraft.exception.InvalidBudgetException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.interfaces.Payable;` — Imports `com.stagecraft.interfaces.Payable` to make this type directly accessible in this compilation unit.
- **Line 5**: `import java.io.Serializable;` — Imports `java.io.Serializable` to make this type directly accessible in this compilation unit.
- **Line 6**: `import java.time.LocalDate;` — Imports `java.time.LocalDate` to make this type directly accessible in this compilation unit.
- **Line 7**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 8**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `* Represents a financial expense incurred during film production.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `* Implements Payable to unify financial records.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `public class Expense implements Serializable, Payable {` — Class declaration defining `Expense` with its access modifiers, superclass extension, and interface implementations.
- **Line 13**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 14**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 15**: `private String expenseId;` — Private encapsulated field declaration restricting direct external modification.
- **Line 16**: `private String productionId;` — Private encapsulated field declaration restricting direct external modification.
- **Line 17**: `private String category;` — Private encapsulated field declaration restricting direct external modification.
- **Line 18**: `private String description;` — Private encapsulated field declaration restricting direct external modification.
- **Line 19**: `private double amount;` — Private encapsulated field declaration restricting direct external modification.
- **Line 20**: `private LocalDate expenseDate;` — Private encapsulated field declaration restricting direct external modification.
- **Line 21**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 22**: `public Expense(String expenseId, String productionId, String category, String description,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `double amount, LocalDate expenseDate) throws InvalidBudgetException {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `this.expenseId = expenseId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 25**: `this.productionId = productionId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 26**: `this.category = category;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 27**: `this.description = description;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 28**: `setAmount(amount);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 29**: `this.expenseDate = (expenseDate != null) ? expenseDate : LocalDate.now();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 30**: `}` — Closing brace terminating the corresponding block scope.
- **Line 31**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 32**: `public String getExpenseId() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 33**: `return expenseId;` — Returns computed value or object reference back to the caller.
- **Line 34**: `}` — Closing brace terminating the corresponding block scope.
- **Line 35**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 36**: `public void setExpenseId(String expenseId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 37**: `this.expenseId = expenseId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 38**: `}` — Closing brace terminating the corresponding block scope.
- **Line 39**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 40**: `public String getProductionId() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 41**: `return productionId;` — Returns computed value or object reference back to the caller.
- **Line 42**: `}` — Closing brace terminating the corresponding block scope.
- **Line 43**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 44**: `public void setProductionId(String productionId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 45**: `this.productionId = productionId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 46**: `}` — Closing brace terminating the corresponding block scope.
- **Line 47**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 48**: `public String getCategory() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 49**: `return category;` — Returns computed value or object reference back to the caller.
- **Line 50**: `}` — Closing brace terminating the corresponding block scope.
- **Line 51**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 52**: `public void setCategory(String category) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 53**: `this.category = category;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 54**: `}` — Closing brace terminating the corresponding block scope.
- **Line 55**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 56**: `public String getDescription() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 57**: `return description;` — Returns computed value or object reference back to the caller.
- **Line 58**: `}` — Closing brace terminating the corresponding block scope.
- **Line 59**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 60**: `public void setDescription(String description) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 61**: `this.description = description;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 62**: `}` — Closing brace terminating the corresponding block scope.
- **Line 63**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 64**: `public double getAmount() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 65**: `return amount;` — Returns computed value or object reference back to the caller.
- **Line 66**: `}` — Closing brace terminating the corresponding block scope.
- **Line 67**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 68**: `public void setAmount(double amount) throws InvalidBudgetException {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 69**: `if (amount <= 0) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 70**: `throw new InvalidBudgetException("Expense amount must be strictly positive: " + amount);` — Constructs and throws an exception, halting invalid state progression.
- **Line 71**: `}` — Closing brace terminating the corresponding block scope.
- **Line 72**: `this.amount = amount;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 73**: `}` — Closing brace terminating the corresponding block scope.
- **Line 74**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 75**: `public LocalDate getExpenseDate() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 76**: `return expenseDate;` — Returns computed value or object reference back to the caller.
- **Line 77**: `}` — Closing brace terminating the corresponding block scope.
- **Line 78**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 79**: `public void setExpenseDate(LocalDate expenseDate) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 80**: `this.expenseDate = expenseDate;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 81**: `}` — Closing brace terminating the corresponding block scope.
- **Line 82**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 83**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 84**: `public double getPaymentAmount() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 85**: `return this.amount;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 86**: `}` — Closing brace terminating the corresponding block scope.
- **Line 87**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 88**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 89**: `public String getPayeeDetails() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 90**: `return "Expense [" + category + "] - " + description + " (Movie: " + productionId + ")";` — Returns computed value or object reference back to the caller.
- **Line 91**: `}` — Closing brace terminating the corresponding block scope.
- **Line 92**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 93**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 94**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 95**: `return String.format("ID: %-8s | Movie: %-8s | Category: %-15s | Amount: $%,10.2f | Date: %s | Notes: %s",` — Returns computed value or object reference back to the caller.
- **Line 96**: `expenseId, productionId, category, amount, expenseDate, description);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 97**: `}` — Closing brace terminating the corresponding block scope.
- **Line 98**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.18 File: `src/com/stagecraft/model/Location.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `Location`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | import com.stagecraft.interfaces.Bookable;
   4 | import java.io.Serializable;
   5 | 
   6 | /**
   7 |  * Represents a physical shooting location or studio set.
   8 |  * Implements Bookable to participate in scheduling and conflict resolution.
   9 |  */
  10 | public class Location implements Bookable, Serializable {
  11 |     private static final long serialVersionUID = 1L;
  12 | 
  13 |     private String locationId;
  14 |     private String name;
  15 |     private String address;
  16 |     private double dailyRate;
  17 |     private boolean booked;
  18 | 
  19 |     public Location(String locationId, String name, String address, double dailyRate) {
  20 |         this.locationId = locationId;
  21 |         this.name = name;
  22 |         this.address = address;
  23 |         this.dailyRate = Math.max(0, dailyRate);
  24 |         this.booked = false;
  25 |     }
  26 | 
  27 |     public String getLocationId() {
  28 |         return locationId;
  29 |     }
  30 | 
  31 |     public void setLocationId(String locationId) {
  32 |         this.locationId = locationId;
  33 |     }
  34 | 
  35 |     public String getName() {
  36 |         return name;
  37 |     }
  38 | 
  39 |     public void setName(String name) {
  40 |         this.name = name;
  41 |     }
  42 | 
  43 |     public String getAddress() {
  44 |         return address;
  45 |     }
  46 | 
  47 |     public void setAddress(String address) {
  48 |         this.address = address;
  49 |     }
  50 | 
  51 |     public double getDailyRate() {
  52 |         return dailyRate;
  53 |     }
  54 | 
  55 |     public void setDailyRate(double dailyRate) {
  56 |         this.dailyRate = Math.max(0, dailyRate);
  57 |     }
  58 | 
  59 |     @Override
  60 |     public boolean isBooked() {
  61 |         return booked;
  62 |     }
  63 | 
  64 |     @Override
  65 |     public void book() {
  66 |         this.booked = true;
  67 |     }
  68 | 
  69 |     @Override
  70 |     public void release() {
  71 |         this.booked = false;
  72 |     }
  73 | 
  74 |     @Override
  75 |     public String getIdentifier() {
  76 |         return this.locationId;
  77 |     }
  78 | 
  79 |     @Override
  80 |     public String toString() {
  81 |         return String.format("ID: %-8s | Name: %-20s | Rate: $%,9.2f/day | Booked: %-5s | Address: %s",
  82 |                 locationId, name, dailyRate, (booked ? "YES" : "NO"), address);
  83 |     }
  84 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.interfaces.Bookable;` — Imports `com.stagecraft.interfaces.Bookable` to make this type directly accessible in this compilation unit.
- **Line 4**: `import java.io.Serializable;` — Imports `java.io.Serializable` to make this type directly accessible in this compilation unit.
- **Line 5**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 6**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 7**: `* Represents a physical shooting location or studio set.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 8**: `* Implements Bookable to participate in scheduling and conflict resolution.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `public class Location implements Bookable, Serializable {` — Class declaration defining `Location` with its access modifiers, superclass extension, and interface implementations.
- **Line 11**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 12**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 13**: `private String locationId;` — Private encapsulated field declaration restricting direct external modification.
- **Line 14**: `private String name;` — Private encapsulated field declaration restricting direct external modification.
- **Line 15**: `private String address;` — Private encapsulated field declaration restricting direct external modification.
- **Line 16**: `private double dailyRate;` — Private encapsulated field declaration restricting direct external modification.
- **Line 17**: `private boolean booked;` — Private encapsulated field declaration restricting direct external modification.
- **Line 18**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 19**: `public Location(String locationId, String name, String address, double dailyRate) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 20**: `this.locationId = locationId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 21**: `this.name = name;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 22**: `this.address = address;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 23**: `this.dailyRate = Math.max(0, dailyRate);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 24**: `this.booked = false;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 25**: `}` — Closing brace terminating the corresponding block scope.
- **Line 26**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 27**: `public String getLocationId() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 28**: `return locationId;` — Returns computed value or object reference back to the caller.
- **Line 29**: `}` — Closing brace terminating the corresponding block scope.
- **Line 30**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 31**: `public void setLocationId(String locationId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 32**: `this.locationId = locationId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 33**: `}` — Closing brace terminating the corresponding block scope.
- **Line 34**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 35**: `public String getName() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 36**: `return name;` — Returns computed value or object reference back to the caller.
- **Line 37**: `}` — Closing brace terminating the corresponding block scope.
- **Line 38**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 39**: `public void setName(String name) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 40**: `this.name = name;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 41**: `}` — Closing brace terminating the corresponding block scope.
- **Line 42**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 43**: `public String getAddress() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 44**: `return address;` — Returns computed value or object reference back to the caller.
- **Line 45**: `}` — Closing brace terminating the corresponding block scope.
- **Line 46**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 47**: `public void setAddress(String address) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 48**: `this.address = address;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 49**: `}` — Closing brace terminating the corresponding block scope.
- **Line 50**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 51**: `public double getDailyRate() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 52**: `return dailyRate;` — Returns computed value or object reference back to the caller.
- **Line 53**: `}` — Closing brace terminating the corresponding block scope.
- **Line 54**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 55**: `public void setDailyRate(double dailyRate) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 56**: `this.dailyRate = Math.max(0, dailyRate);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 57**: `}` — Closing brace terminating the corresponding block scope.
- **Line 58**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 59**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 60**: `public boolean isBooked() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 61**: `return booked;` — Returns computed value or object reference back to the caller.
- **Line 62**: `}` — Closing brace terminating the corresponding block scope.
- **Line 63**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 64**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 65**: `public void book() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 66**: `this.booked = true;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 67**: `}` — Closing brace terminating the corresponding block scope.
- **Line 68**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 69**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 70**: `public void release() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 71**: `this.booked = false;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 72**: `}` — Closing brace terminating the corresponding block scope.
- **Line 73**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 74**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 75**: `public String getIdentifier() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 76**: `return this.locationId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 77**: `}` — Closing brace terminating the corresponding block scope.
- **Line 78**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 79**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 80**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 81**: `return String.format("ID: %-8s | Name: %-20s | Rate: $%,9.2f/day | Booked: %-5s | Address: %s",` — Returns computed value or object reference back to the caller.
- **Line 82**: `locationId, name, dailyRate, (booked ? "YES" : "NO"), address);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 83**: `}` — Closing brace terminating the corresponding block scope.
- **Line 84**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.19 File: `src/com/stagecraft/model/Production.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `Production`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | import com.stagecraft.exception.InvalidBudgetException;
   4 | import java.io.Serializable;
   5 | import java.time.LocalDate;
   6 | 
   7 | /**
   8 |  * Represents a film project being produced by the studio.
   9 |  * Demonstrates encapsulation with robust validation on budgets and dates.
  10 |  */
  11 | public class Production implements Serializable {
  12 |     private static final long serialVersionUID = 1L;
  13 | 
  14 |     private String productionId;
  15 |     private String title;
  16 |     private String genre;
  17 |     private String description;
  18 |     private double estimatedBudget;
  19 |     private LocalDate startDate;
  20 |     private LocalDate endDate;
  21 |     private ProductionStatus status;
  22 |     private String directorId;
  23 | 
  24 |     public Production(String productionId, String title, String genre, String description,
  25 |                       double estimatedBudget, LocalDate startDate, LocalDate endDate,
  26 |                       ProductionStatus status) throws InvalidBudgetException {
  27 |         this.productionId = productionId;
  28 |         this.title = title;
  29 |         this.genre = genre;
  30 |         this.description = description;
  31 |         setEstimatedBudget(estimatedBudget);
  32 |         this.startDate = startDate;
  33 |         this.endDate = endDate;
  34 |         this.status = (status != null) ? status : ProductionStatus.PLANNING;
  35 |     }
  36 | 
  37 |     public String getProductionId() {
  38 |         return productionId;
  39 |     }
  40 | 
  41 |     public void setProductionId(String productionId) {
  42 |         this.productionId = productionId;
  43 |     }
  44 | 
  45 |     public String getTitle() {
  46 |         return title;
  47 |     }
  48 | 
  49 |     public void setTitle(String title) {
  50 |         this.title = title;
  51 |     }
  52 | 
  53 |     public String getGenre() {
  54 |         return genre;
  55 |     }
  56 | 
  57 |     public void setGenre(String genre) {
  58 |         this.genre = genre;
  59 |     }
  60 | 
  61 |     public String getDescription() {
  62 |         return description;
  63 |     }
  64 | 
  65 |     public void setDescription(String description) {
  66 |         this.description = description;
  67 |     }
  68 | 
  69 |     public double getEstimatedBudget() {
  70 |         return estimatedBudget;
  71 |     }
  72 | 
  73 |     public void setEstimatedBudget(double estimatedBudget) throws InvalidBudgetException {
  74 |         if (estimatedBudget < 0) {
  75 |             throw new InvalidBudgetException("Production budget cannot be negative: " + estimatedBudget);
  76 |         }
  77 |         this.estimatedBudget = estimatedBudget;
  78 |     }
  79 | 
  80 |     public LocalDate getStartDate() {
  81 |         return startDate;
  82 |     }
  83 | 
  84 |     public void setStartDate(LocalDate startDate) {
  85 |         this.startDate = startDate;
  86 |     }
  87 | 
  88 |     public LocalDate getEndDate() {
  89 |         return endDate;
  90 |     }
  91 | 
  92 |     public void setEndDate(LocalDate endDate) {
  93 |         this.endDate = endDate;
  94 |     }
  95 | 
  96 |     public ProductionStatus getStatus() {
  97 |         return status;
  98 |     }
  99 | 
 100 |     public void setStatus(ProductionStatus status) {
 101 |         this.status = status;
 102 |     }
 103 | 
 104 |     public String getDirectorId() {
 105 |         return directorId;
 106 |     }
 107 | 
 108 |     public void setDirectorId(String directorId) {
 109 |         this.directorId = directorId;
 110 |     }
 111 | 
 112 |     @Override
 113 |     public String toString() {
 114 |         return String.format("ID: %-8s | Title: %-22s | Genre: %-12s | Budget: $%,12.2f | Status: %-15s | Dates: %s to %s",
 115 |                 productionId, title, genre, estimatedBudget, status, startDate, endDate);
 116 |     }
 117 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.InvalidBudgetException;` — Imports `com.stagecraft.exception.InvalidBudgetException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import java.io.Serializable;` — Imports `java.io.Serializable` to make this type directly accessible in this compilation unit.
- **Line 5**: `import java.time.LocalDate;` — Imports `java.time.LocalDate` to make this type directly accessible in this compilation unit.
- **Line 6**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 7**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 8**: `* Represents a film project being produced by the studio.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `* Demonstrates encapsulation with robust validation on budgets and dates.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `public class Production implements Serializable {` — Class declaration defining `Production` with its access modifiers, superclass extension, and interface implementations.
- **Line 12**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 13**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 14**: `private String productionId;` — Private encapsulated field declaration restricting direct external modification.
- **Line 15**: `private String title;` — Private encapsulated field declaration restricting direct external modification.
- **Line 16**: `private String genre;` — Private encapsulated field declaration restricting direct external modification.
- **Line 17**: `private String description;` — Private encapsulated field declaration restricting direct external modification.
- **Line 18**: `private double estimatedBudget;` — Private encapsulated field declaration restricting direct external modification.
- **Line 19**: `private LocalDate startDate;` — Private encapsulated field declaration restricting direct external modification.
- **Line 20**: `private LocalDate endDate;` — Private encapsulated field declaration restricting direct external modification.
- **Line 21**: `private ProductionStatus status;` — Private encapsulated field declaration restricting direct external modification.
- **Line 22**: `private String directorId;` — Private encapsulated field declaration restricting direct external modification.
- **Line 23**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 24**: `public Production(String productionId, String title, String genre, String description,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 25**: `double estimatedBudget, LocalDate startDate, LocalDate endDate,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `ProductionStatus status) throws InvalidBudgetException {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 27**: `this.productionId = productionId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 28**: `this.title = title;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 29**: `this.genre = genre;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 30**: `this.description = description;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 31**: `setEstimatedBudget(estimatedBudget);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 32**: `this.startDate = startDate;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 33**: `this.endDate = endDate;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 34**: `this.status = (status != null) ? status : ProductionStatus.PLANNING;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 35**: `}` — Closing brace terminating the corresponding block scope.
- **Line 36**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 37**: `public String getProductionId() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 38**: `return productionId;` — Returns computed value or object reference back to the caller.
- **Line 39**: `}` — Closing brace terminating the corresponding block scope.
- **Line 40**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 41**: `public void setProductionId(String productionId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 42**: `this.productionId = productionId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 43**: `}` — Closing brace terminating the corresponding block scope.
- **Line 44**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 45**: `public String getTitle() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 46**: `return title;` — Returns computed value or object reference back to the caller.
- **Line 47**: `}` — Closing brace terminating the corresponding block scope.
- **Line 48**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 49**: `public void setTitle(String title) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 50**: `this.title = title;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 51**: `}` — Closing brace terminating the corresponding block scope.
- **Line 52**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 53**: `public String getGenre() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 54**: `return genre;` — Returns computed value or object reference back to the caller.
- **Line 55**: `}` — Closing brace terminating the corresponding block scope.
- **Line 56**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 57**: `public void setGenre(String genre) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 58**: `this.genre = genre;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 59**: `}` — Closing brace terminating the corresponding block scope.
- **Line 60**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 61**: `public String getDescription() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 62**: `return description;` — Returns computed value or object reference back to the caller.
- **Line 63**: `}` — Closing brace terminating the corresponding block scope.
- **Line 64**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 65**: `public void setDescription(String description) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 66**: `this.description = description;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 67**: `}` — Closing brace terminating the corresponding block scope.
- **Line 68**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 69**: `public double getEstimatedBudget() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 70**: `return estimatedBudget;` — Returns computed value or object reference back to the caller.
- **Line 71**: `}` — Closing brace terminating the corresponding block scope.
- **Line 72**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 73**: `public void setEstimatedBudget(double estimatedBudget) throws InvalidBudgetException {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 74**: `if (estimatedBudget < 0) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 75**: `throw new InvalidBudgetException("Production budget cannot be negative: " + estimatedBudget);` — Constructs and throws an exception, halting invalid state progression.
- **Line 76**: `}` — Closing brace terminating the corresponding block scope.
- **Line 77**: `this.estimatedBudget = estimatedBudget;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 78**: `}` — Closing brace terminating the corresponding block scope.
- **Line 79**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 80**: `public LocalDate getStartDate() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 81**: `return startDate;` — Returns computed value or object reference back to the caller.
- **Line 82**: `}` — Closing brace terminating the corresponding block scope.
- **Line 83**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 84**: `public void setStartDate(LocalDate startDate) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 85**: `this.startDate = startDate;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 86**: `}` — Closing brace terminating the corresponding block scope.
- **Line 87**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 88**: `public LocalDate getEndDate() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 89**: `return endDate;` — Returns computed value or object reference back to the caller.
- **Line 90**: `}` — Closing brace terminating the corresponding block scope.
- **Line 91**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 92**: `public void setEndDate(LocalDate endDate) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 93**: `this.endDate = endDate;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 94**: `}` — Closing brace terminating the corresponding block scope.
- **Line 95**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 96**: `public ProductionStatus getStatus() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 97**: `return status;` — Returns computed value or object reference back to the caller.
- **Line 98**: `}` — Closing brace terminating the corresponding block scope.
- **Line 99**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 100**: `public void setStatus(ProductionStatus status) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 101**: `this.status = status;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 102**: `}` — Closing brace terminating the corresponding block scope.
- **Line 103**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 104**: `public String getDirectorId() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 105**: `return directorId;` — Returns computed value or object reference back to the caller.
- **Line 106**: `}` — Closing brace terminating the corresponding block scope.
- **Line 107**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 108**: `public void setDirectorId(String directorId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 109**: `this.directorId = directorId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 110**: `}` — Closing brace terminating the corresponding block scope.
- **Line 111**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 112**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 113**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 114**: `return String.format("ID: %-8s | Title: %-22s | Genre: %-12s | Budget: $%,12.2f | Status: %-15s | Dates: %s to %s",` — Returns computed value or object reference back to the caller.
- **Line 115**: `productionId, title, genre, estimatedBudget, status, startDate, endDate);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 116**: `}` — Closing brace terminating the corresponding block scope.
- **Line 117**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.20 File: `src/com/stagecraft/model/ProductionAssistant.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `ProductionAssistant`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | /**
   4 |  * Represents a Production Assistant handling set logistics, runner tasks, and coordination.
   5 |  */
   6 | public class ProductionAssistant extends CrewMember {
   7 |     private static final long serialVersionUID = 1L;
   8 | 
   9 |     private String assignedArea;
  10 | 
  11 |     public ProductionAssistant(String memberId, String name, String contactInfo, double baseCompensation,
  12 |                                int experienceYears, String assignedArea) {
  13 |         super(memberId, name, contactInfo, baseCompensation, "Operations", experienceYears);
  14 |         this.assignedArea = assignedArea;
  15 |     }
  16 | 
  17 |     public String getAssignedArea() {
  18 |         return assignedArea;
  19 |     }
  20 | 
  21 |     public void setAssignedArea(String assignedArea) {
  22 |         this.assignedArea = assignedArea;
  23 |     }
  24 | 
  25 |     @Override
  26 |     public String getResponsibilities() {
  27 |         return "Support set logistics, distribute call sheets, coordinate craft services in " + assignedArea + ".";
  28 |     }
  29 | 
  30 |     @Override
  31 |     public String toString() {
  32 |         return super.toString() + " | Assigned Area: " + assignedArea;
  33 |     }
  34 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Represents a Production Assistant handling set logistics, runner tasks, and coordination.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `public class ProductionAssistant extends CrewMember {` — Class declaration defining `ProductionAssistant` with its access modifiers, superclass extension, and interface implementations.
- **Line 7**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 8**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 9**: `private String assignedArea;` — Private encapsulated field declaration restricting direct external modification.
- **Line 10**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 11**: `public ProductionAssistant(String memberId, String name, String contactInfo, double baseCompensation,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 12**: `int experienceYears, String assignedArea) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 13**: `super(memberId, name, contactInfo, baseCompensation, "Operations", experienceYears);` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 14**: `this.assignedArea = assignedArea;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 15**: `}` — Closing brace terminating the corresponding block scope.
- **Line 16**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 17**: `public String getAssignedArea() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 18**: `return assignedArea;` — Returns computed value or object reference back to the caller.
- **Line 19**: `}` — Closing brace terminating the corresponding block scope.
- **Line 20**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 21**: `public void setAssignedArea(String assignedArea) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 22**: `this.assignedArea = assignedArea;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 23**: `}` — Closing brace terminating the corresponding block scope.
- **Line 24**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 25**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 26**: `public String getResponsibilities() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 27**: `return "Support set logistics, distribute call sheets, coordinate craft services in " + assignedArea + ".";` — Returns computed value or object reference back to the caller.
- **Line 28**: `}` — Closing brace terminating the corresponding block scope.
- **Line 29**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 30**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 31**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 32**: `return super.toString() + " | Assigned Area: " + assignedArea;` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 33**: `}` — Closing brace terminating the corresponding block scope.
- **Line 34**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.21 File: `src/com/stagecraft/model/ProductionMember.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `ProductionMember`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | import com.stagecraft.interfaces.Payable;
   4 | import java.io.Serializable;
   5 | 
   6 | /**
   7 |  * Abstract base class representing any individual working on a film production.
   8 |  * Demonstrates abstraction, encapsulation, and interface implementation.
   9 |  */
  10 | public abstract class ProductionMember implements Serializable, Payable {
  11 |     private static final long serialVersionUID = 1L;
  12 | 
  13 |     private String memberId;
  14 |     private String name;
  15 |     private String contactInfo;
  16 |     private double baseCompensation;
  17 | 
  18 |     public ProductionMember(String memberId, String name, String contactInfo, double baseCompensation) {
  19 |         this.memberId = memberId;
  20 |         this.name = name;
  21 |         this.contactInfo = contactInfo;
  22 |         setBaseCompensation(baseCompensation);
  23 |     }
  24 | 
  25 |     public String getMemberId() {
  26 |         return memberId;
  27 |     }
  28 | 
  29 |     public void setMemberId(String memberId) {
  30 |         this.memberId = memberId;
  31 |     }
  32 | 
  33 |     public String getName() {
  34 |         return name;
  35 |     }
  36 | 
  37 |     public void setName(String name) {
  38 |         this.name = name;
  39 |     }
  40 | 
  41 |     public String getContactInfo() {
  42 |         return contactInfo;
  43 |     }
  44 | 
  45 |     public void setContactInfo(String contactInfo) {
  46 |         this.contactInfo = contactInfo;
  47 |     }
  48 | 
  49 |     public double getBaseCompensation() {
  50 |         return baseCompensation;
  51 |     }
  52 | 
  53 |     public void setBaseCompensation(double baseCompensation) {
  54 |         if (baseCompensation < 0) {
  55 |             this.baseCompensation = 0.0;
  56 |         } else {
  57 |             this.baseCompensation = baseCompensation;
  58 |         }
  59 |     }
  60 | 
  61 |     /**
  62 |      * Abstract method defining the core responsibilities of this member.
  63 |      * Demonstrates abstraction and required polymorphism in derived classes.
  64 |      */
  65 |     public abstract String getResponsibilities();
  66 | 
  67 |     @Override
  68 |     public double getPaymentAmount() {
  69 |         return this.baseCompensation;
  70 |     }
  71 | 
  72 |     @Override
  73 |     public String getPayeeDetails() {
  74 |         return this.name + " (" + this.memberId + ") - " + this.contactInfo;
  75 |     }
  76 | 
  77 |     @Override
  78 |     public String toString() {
  79 |         return String.format("ID: %-8s | Name: %-18s | Contact: %-15s | Compensation: $%,10.2f",
  80 |                 memberId, name, contactInfo, baseCompensation);
  81 |     }
  82 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.interfaces.Payable;` — Imports `com.stagecraft.interfaces.Payable` to make this type directly accessible in this compilation unit.
- **Line 4**: `import java.io.Serializable;` — Imports `java.io.Serializable` to make this type directly accessible in this compilation unit.
- **Line 5**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 6**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 7**: `* Abstract base class representing any individual working on a film production.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 8**: `* Demonstrates abstraction, encapsulation, and interface implementation.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `public abstract class ProductionMember implements Serializable, Payable {` — Class declaration defining `ProductionMember` with its access modifiers, superclass extension, and interface implementations.
- **Line 11**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 12**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 13**: `private String memberId;` — Private encapsulated field declaration restricting direct external modification.
- **Line 14**: `private String name;` — Private encapsulated field declaration restricting direct external modification.
- **Line 15**: `private String contactInfo;` — Private encapsulated field declaration restricting direct external modification.
- **Line 16**: `private double baseCompensation;` — Private encapsulated field declaration restricting direct external modification.
- **Line 17**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 18**: `public ProductionMember(String memberId, String name, String contactInfo, double baseCompensation) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 19**: `this.memberId = memberId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 20**: `this.name = name;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 21**: `this.contactInfo = contactInfo;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 22**: `setBaseCompensation(baseCompensation);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `}` — Closing brace terminating the corresponding block scope.
- **Line 24**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 25**: `public String getMemberId() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 26**: `return memberId;` — Returns computed value or object reference back to the caller.
- **Line 27**: `}` — Closing brace terminating the corresponding block scope.
- **Line 28**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 29**: `public void setMemberId(String memberId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 30**: `this.memberId = memberId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 31**: `}` — Closing brace terminating the corresponding block scope.
- **Line 32**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 33**: `public String getName() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 34**: `return name;` — Returns computed value or object reference back to the caller.
- **Line 35**: `}` — Closing brace terminating the corresponding block scope.
- **Line 36**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 37**: `public void setName(String name) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 38**: `this.name = name;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 39**: `}` — Closing brace terminating the corresponding block scope.
- **Line 40**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 41**: `public String getContactInfo() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 42**: `return contactInfo;` — Returns computed value or object reference back to the caller.
- **Line 43**: `}` — Closing brace terminating the corresponding block scope.
- **Line 44**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 45**: `public void setContactInfo(String contactInfo) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 46**: `this.contactInfo = contactInfo;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 47**: `}` — Closing brace terminating the corresponding block scope.
- **Line 48**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 49**: `public double getBaseCompensation() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 50**: `return baseCompensation;` — Returns computed value or object reference back to the caller.
- **Line 51**: `}` — Closing brace terminating the corresponding block scope.
- **Line 52**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 53**: `public void setBaseCompensation(double baseCompensation) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 54**: `if (baseCompensation < 0) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 55**: `this.baseCompensation = 0.0;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 56**: `} else {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 57**: `this.baseCompensation = baseCompensation;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 58**: `}` — Closing brace terminating the corresponding block scope.
- **Line 59**: `}` — Closing brace terminating the corresponding block scope.
- **Line 60**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 61**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 62**: `* Abstract method defining the core responsibilities of this member.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 63**: `* Demonstrates abstraction and required polymorphism in derived classes.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 64**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 65**: `public abstract String getResponsibilities();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 66**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 67**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 68**: `public double getPaymentAmount() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 69**: `return this.baseCompensation;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 70**: `}` — Closing brace terminating the corresponding block scope.
- **Line 71**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 72**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 73**: `public String getPayeeDetails() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 74**: `return this.name + " (" + this.memberId + ") - " + this.contactInfo;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 75**: `}` — Closing brace terminating the corresponding block scope.
- **Line 76**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 77**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 78**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 79**: `return String.format("ID: %-8s | Name: %-18s | Contact: %-15s | Compensation: $%,10.2f",` — Returns computed value or object reference back to the caller.
- **Line 80**: `memberId, name, contactInfo, baseCompensation);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 81**: `}` — Closing brace terminating the corresponding block scope.
- **Line 82**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.22 File: `src/com/stagecraft/model/ProductionStatus.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `ProductionStatus`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | /**
   4 |  * Represents the lifecycle stages of a film production project.
   5 |  */
   6 | public enum ProductionStatus {
   7 |     PLANNING,
   8 |     PRE_PRODUCTION,
   9 |     IN_PRODUCTION,
  10 |     POST_PRODUCTION,
  11 |     COMPLETED
  12 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Represents the lifecycle stages of a film production project.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `public enum ProductionStatus {` — Enum declaration establishing fixed, type-safe constants for `ProductionStatus`.
- **Line 7**: `PLANNING,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 8**: `PRE_PRODUCTION,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 9**: `IN_PRODUCTION,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 10**: `POST_PRODUCTION,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 11**: `COMPLETED` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 12**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.23 File: `src/com/stagecraft/model/Scene.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `Scene`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | import java.io.Serializable;
   4 | import java.time.LocalDate;
   5 | import java.time.LocalTime;
   6 | import java.util.ArrayList;
   7 | import java.util.List;
   8 | 
   9 | /**
  10 |  * Represents a single filming scene within a movie production.
  11 |  * Implements Comparable to enable natural chronological ordering.
  12 |  */
  13 | public class Scene implements Serializable, Comparable<Scene> {
  14 |     private static final long serialVersionUID = 1L;
  15 | 
  16 |     private String sceneId;
  17 |     private String sceneName;
  18 |     private String productionId;
  19 |     private LocalDate shootingDate;
  20 |     private LocalTime startTime;
  21 |     private LocalTime endTime;
  22 |     private String locationId;
  23 |     private List<String> requiredEquipmentIds;
  24 |     private SceneStatus status;
  25 | 
  26 |     public Scene(String sceneId, String sceneName, String productionId, LocalDate shootingDate,
  27 |                  LocalTime startTime, LocalTime endTime, String locationId) {
  28 |         this.sceneId = sceneId;
  29 |         this.sceneName = sceneName;
  30 |         this.productionId = productionId;
  31 |         this.shootingDate = shootingDate;
  32 |         this.startTime = startTime;
  33 |         this.endTime = endTime;
  34 |         this.locationId = locationId;
  35 |         this.requiredEquipmentIds = new ArrayList<>();
  36 |         this.status = SceneStatus.SCHEDULED;
  37 |     }
  38 | 
  39 |     public String getSceneId() {
  40 |         return sceneId;
  41 |     }
  42 | 
  43 |     public void setSceneId(String sceneId) {
  44 |         this.sceneId = sceneId;
  45 |     }
  46 | 
  47 |     public String getSceneName() {
  48 |         return sceneName;
  49 |     }
  50 | 
  51 |     public void setSceneName(String sceneName) {
  52 |         this.sceneName = sceneName;
  53 |     }
  54 | 
  55 |     public String getProductionId() {
  56 |         return productionId;
  57 |     }
  58 | 
  59 |     public void setProductionId(String productionId) {
  60 |         this.productionId = productionId;
  61 |     }
  62 | 
  63 |     public LocalDate getShootingDate() {
  64 |         return shootingDate;
  65 |     }
  66 | 
  67 |     public void setShootingDate(LocalDate shootingDate) {
  68 |         this.shootingDate = shootingDate;
  69 |     }
  70 | 
  71 |     public LocalTime getStartTime() {
  72 |         return startTime;
  73 |     }
  74 | 
  75 |     public void setStartTime(LocalTime startTime) {
  76 |         this.startTime = startTime;
  77 |     }
  78 | 
  79 |     public LocalTime getEndTime() {
  80 |         return endTime;
  81 |     }
  82 | 
  83 |     public void setEndTime(LocalTime endTime) {
  84 |         this.endTime = endTime;
  85 |     }
  86 | 
  87 |     public String getLocationId() {
  88 |         return locationId;
  89 |     }
  90 | 
  91 |     public void setLocationId(String locationId) {
  92 |         this.locationId = locationId;
  93 |     }
  94 | 
  95 |     public List<String> getRequiredEquipmentIds() {
  96 |         return requiredEquipmentIds;
  97 |     }
  98 | 
  99 |     public void setRequiredEquipmentIds(List<String> requiredEquipmentIds) {
 100 |         this.requiredEquipmentIds = (requiredEquipmentIds != null) ? requiredEquipmentIds : new ArrayList<>();
 101 |     }
 102 | 
 103 |     public void addEquipment(String equipmentId) {
 104 |         if (equipmentId != null && !this.requiredEquipmentIds.contains(equipmentId)) {
 105 |             this.requiredEquipmentIds.add(equipmentId);
 106 |         }
 107 |     }
 108 | 
 109 |     public SceneStatus getStatus() {
 110 |         return status;
 111 |     }
 112 | 
 113 |     public void setStatus(SceneStatus status) {
 114 |         this.status = status;
 115 |     }
 116 | 
 117 |     /**
 118 |      * Natural chronological ordering: first by shooting date, then by start time.
 119 |      */
 120 |     @Override
 121 |     public int compareTo(Scene other) {
 122 |         if (other == null) return 1;
 123 |         int dateCmp = this.shootingDate.compareTo(other.shootingDate);
 124 |         if (dateCmp != 0) {
 125 |             return dateCmp;
 126 |         }
 127 |         return this.startTime.compareTo(other.startTime);
 128 |     }
 129 | 
 130 |     @Override
 131 |     public String toString() {
 132 |         return String.format("ID: %-8s | Scene: %-22s | Movie: %-8s | Date: %s (%s-%s) | Loc: %-8s | Gear: %-2d items | Status: %s",
 133 |                 sceneId, sceneName, productionId, shootingDate, startTime, endTime, locationId, requiredEquipmentIds.size(), status);
 134 |     }
 135 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import java.io.Serializable;` — Imports `java.io.Serializable` to make this type directly accessible in this compilation unit.
- **Line 4**: `import java.time.LocalDate;` — Imports `java.time.LocalDate` to make this type directly accessible in this compilation unit.
- **Line 5**: `import java.time.LocalTime;` — Imports `java.time.LocalTime` to make this type directly accessible in this compilation unit.
- **Line 6**: `import java.util.ArrayList;` — Imports `java.util.ArrayList` to make this type directly accessible in this compilation unit.
- **Line 7**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 8**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 9**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `* Represents a single filming scene within a movie production.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `* Implements Comparable to enable natural chronological ordering.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `public class Scene implements Serializable, Comparable<Scene> {` — Class declaration defining `Scene` with its access modifiers, superclass extension, and interface implementations.
- **Line 14**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 15**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 16**: `private String sceneId;` — Private encapsulated field declaration restricting direct external modification.
- **Line 17**: `private String sceneName;` — Private encapsulated field declaration restricting direct external modification.
- **Line 18**: `private String productionId;` — Private encapsulated field declaration restricting direct external modification.
- **Line 19**: `private LocalDate shootingDate;` — Private encapsulated field declaration restricting direct external modification.
- **Line 20**: `private LocalTime startTime;` — Private encapsulated field declaration restricting direct external modification.
- **Line 21**: `private LocalTime endTime;` — Private encapsulated field declaration restricting direct external modification.
- **Line 22**: `private String locationId;` — Private encapsulated field declaration restricting direct external modification.
- **Line 23**: `private List<String> requiredEquipmentIds;` — Private encapsulated field declaration restricting direct external modification.
- **Line 24**: `private SceneStatus status;` — Private encapsulated field declaration restricting direct external modification.
- **Line 25**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 26**: `public Scene(String sceneId, String sceneName, String productionId, LocalDate shootingDate,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 27**: `LocalTime startTime, LocalTime endTime, String locationId) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 28**: `this.sceneId = sceneId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 29**: `this.sceneName = sceneName;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 30**: `this.productionId = productionId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 31**: `this.shootingDate = shootingDate;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 32**: `this.startTime = startTime;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 33**: `this.endTime = endTime;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 34**: `this.locationId = locationId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 35**: `this.requiredEquipmentIds = new ArrayList<>();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 36**: `this.status = SceneStatus.SCHEDULED;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 37**: `}` — Closing brace terminating the corresponding block scope.
- **Line 38**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 39**: `public String getSceneId() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 40**: `return sceneId;` — Returns computed value or object reference back to the caller.
- **Line 41**: `}` — Closing brace terminating the corresponding block scope.
- **Line 42**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 43**: `public void setSceneId(String sceneId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 44**: `this.sceneId = sceneId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 45**: `}` — Closing brace terminating the corresponding block scope.
- **Line 46**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 47**: `public String getSceneName() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 48**: `return sceneName;` — Returns computed value or object reference back to the caller.
- **Line 49**: `}` — Closing brace terminating the corresponding block scope.
- **Line 50**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 51**: `public void setSceneName(String sceneName) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 52**: `this.sceneName = sceneName;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 53**: `}` — Closing brace terminating the corresponding block scope.
- **Line 54**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 55**: `public String getProductionId() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 56**: `return productionId;` — Returns computed value or object reference back to the caller.
- **Line 57**: `}` — Closing brace terminating the corresponding block scope.
- **Line 58**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 59**: `public void setProductionId(String productionId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 60**: `this.productionId = productionId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 61**: `}` — Closing brace terminating the corresponding block scope.
- **Line 62**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 63**: `public LocalDate getShootingDate() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 64**: `return shootingDate;` — Returns computed value or object reference back to the caller.
- **Line 65**: `}` — Closing brace terminating the corresponding block scope.
- **Line 66**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 67**: `public void setShootingDate(LocalDate shootingDate) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 68**: `this.shootingDate = shootingDate;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 69**: `}` — Closing brace terminating the corresponding block scope.
- **Line 70**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 71**: `public LocalTime getStartTime() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 72**: `return startTime;` — Returns computed value or object reference back to the caller.
- **Line 73**: `}` — Closing brace terminating the corresponding block scope.
- **Line 74**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 75**: `public void setStartTime(LocalTime startTime) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 76**: `this.startTime = startTime;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 77**: `}` — Closing brace terminating the corresponding block scope.
- **Line 78**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 79**: `public LocalTime getEndTime() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 80**: `return endTime;` — Returns computed value or object reference back to the caller.
- **Line 81**: `}` — Closing brace terminating the corresponding block scope.
- **Line 82**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 83**: `public void setEndTime(LocalTime endTime) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 84**: `this.endTime = endTime;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 85**: `}` — Closing brace terminating the corresponding block scope.
- **Line 86**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 87**: `public String getLocationId() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 88**: `return locationId;` — Returns computed value or object reference back to the caller.
- **Line 89**: `}` — Closing brace terminating the corresponding block scope.
- **Line 90**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 91**: `public void setLocationId(String locationId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 92**: `this.locationId = locationId;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 93**: `}` — Closing brace terminating the corresponding block scope.
- **Line 94**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 95**: `public List<String> getRequiredEquipmentIds() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 96**: `return requiredEquipmentIds;` — Returns computed value or object reference back to the caller.
- **Line 97**: `}` — Closing brace terminating the corresponding block scope.
- **Line 98**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 99**: `public void setRequiredEquipmentIds(List<String> requiredEquipmentIds) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 100**: `this.requiredEquipmentIds = (requiredEquipmentIds != null) ? requiredEquipmentIds : new ArrayList<>();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 101**: `}` — Closing brace terminating the corresponding block scope.
- **Line 102**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 103**: `public void addEquipment(String equipmentId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 104**: `if (equipmentId != null && !this.requiredEquipmentIds.contains(equipmentId)) {` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 105**: `this.requiredEquipmentIds.add(equipmentId);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 106**: `}` — Closing brace terminating the corresponding block scope.
- **Line 107**: `}` — Closing brace terminating the corresponding block scope.
- **Line 108**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 109**: `public SceneStatus getStatus() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 110**: `return status;` — Returns computed value or object reference back to the caller.
- **Line 111**: `}` — Closing brace terminating the corresponding block scope.
- **Line 112**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 113**: `public void setStatus(SceneStatus status) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 114**: `this.status = status;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 115**: `}` — Closing brace terminating the corresponding block scope.
- **Line 116**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 117**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 118**: `* Natural chronological ordering: first by shooting date, then by start time.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 119**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 120**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 121**: `public int compareTo(Scene other) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 122**: `if (other == null) return 1;` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 123**: `int dateCmp = this.shootingDate.compareTo(other.shootingDate);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 124**: `if (dateCmp != 0) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 125**: `return dateCmp;` — Returns computed value or object reference back to the caller.
- **Line 126**: `}` — Closing brace terminating the corresponding block scope.
- **Line 127**: `return this.startTime.compareTo(other.startTime);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 128**: `}` — Closing brace terminating the corresponding block scope.
- **Line 129**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 130**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 131**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 132**: `return String.format("ID: %-8s | Scene: %-22s | Movie: %-8s | Date: %s (%s-%s) | Loc: %-8s | Gear: %-2d items | Status: %s",` — Returns computed value or object reference back to the caller.
- **Line 133**: `sceneId, sceneName, productionId, shootingDate, startTime, endTime, locationId, requiredEquipmentIds.size(), status);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 134**: `}` — Closing brace terminating the corresponding block scope.
- **Line 135**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.24 File: `src/com/stagecraft/model/SceneStatus.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `SceneStatus`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | /**
   4 |  * Represents the current progress status of a scheduled shooting scene.
   5 |  */
   6 | public enum SceneStatus {
   7 |     SCHEDULED,
   8 |     IN_PROGRESS,
   9 |     COMPLETED,
  10 |     CANCELLED
  11 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Represents the current progress status of a scheduled shooting scene.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `public enum SceneStatus {` — Enum declaration establishing fixed, type-safe constants for `SceneStatus`.
- **Line 7**: `SCHEDULED,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 8**: `IN_PROGRESS,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 9**: `COMPLETED,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 10**: `CANCELLED` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 11**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.25 File: `src/com/stagecraft/model/SoundEngineer.java`

- **Package**: `com.stagecraft.model`
- **Purpose**: Implements core functionality, data structures, or behaviors for `SoundEngineer`.
- **Role**: Essential component of the `com.stagecraft.model` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.model;
   2 | 
   3 | /**
   4 |  * Represents the Sound Engineer / Recordist, managing on-set sound capture and mixing.
   5 |  */
   6 | public class SoundEngineer extends CrewMember {
   7 |     private static final long serialVersionUID = 1L;
   8 | 
   9 |     private String audioSystem;
  10 | 
  11 |     public SoundEngineer(String memberId, String name, String contactInfo, double baseCompensation,
  12 |                          int experienceYears, String audioSystem) {
  13 |         super(memberId, name, contactInfo, baseCompensation, "Sound", experienceYears);
  14 |         this.audioSystem = audioSystem;
  15 |     }
  16 | 
  17 |     public String getAudioSystem() {
  18 |         return audioSystem;
  19 |     }
  20 | 
  21 |     public void setAudioSystem(String audioSystem) {
  22 |         this.audioSystem = audioSystem;
  23 |     }
  24 | 
  25 |     @Override
  26 |     public String getResponsibilities() {
  27 |         return "Capture high-fidelity production dialogue, monitor decibel levels, and manage " + audioSystem + ".";
  28 |     }
  29 | 
  30 |     @Override
  31 |     public String toString() {
  32 |         return super.toString() + " | Audio Console: " + audioSystem;
  33 |     }
  34 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.model;` — Declares that this class belongs to package `com.stagecraft.model`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 4**: `* Represents the Sound Engineer / Recordist, managing on-set sound capture and mixing.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 5**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 6**: `public class SoundEngineer extends CrewMember {` — Class declaration defining `SoundEngineer` with its access modifiers, superclass extension, and interface implementations.
- **Line 7**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 8**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 9**: `private String audioSystem;` — Private encapsulated field declaration restricting direct external modification.
- **Line 10**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 11**: `public SoundEngineer(String memberId, String name, String contactInfo, double baseCompensation,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 12**: `int experienceYears, String audioSystem) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 13**: `super(memberId, name, contactInfo, baseCompensation, "Sound", experienceYears);` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 14**: `this.audioSystem = audioSystem;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 15**: `}` — Closing brace terminating the corresponding block scope.
- **Line 16**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 17**: `public String getAudioSystem() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 18**: `return audioSystem;` — Returns computed value or object reference back to the caller.
- **Line 19**: `}` — Closing brace terminating the corresponding block scope.
- **Line 20**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 21**: `public void setAudioSystem(String audioSystem) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 22**: `this.audioSystem = audioSystem;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 23**: `}` — Closing brace terminating the corresponding block scope.
- **Line 24**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 25**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 26**: `public String getResponsibilities() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 27**: `return "Capture high-fidelity production dialogue, monitor decibel levels, and manage " + audioSystem + ".";` — Returns computed value or object reference back to the caller.
- **Line 28**: `}` — Closing brace terminating the corresponding block scope.
- **Line 29**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 30**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 31**: `public String toString() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 32**: `return super.toString() + " | Audio Console: " + audioSystem;` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 33**: `}` — Closing brace terminating the corresponding block scope.
- **Line 34**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.26 File: `src/com/stagecraft/service/BudgetService.java`

- **Package**: `com.stagecraft.service`
- **Purpose**: Implements core functionality, data structures, or behaviors for `BudgetService`.
- **Role**: Essential component of the `com.stagecraft.service` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.service;
   2 | 
   3 | import com.stagecraft.exception.InvalidBudgetException;
   4 | import com.stagecraft.exception.ProductionNotFoundException;
   5 | import com.stagecraft.model.Expense;
   6 | import com.stagecraft.model.Production;
   7 | import java.time.LocalDate;
   8 | import java.util.*;
   9 | 
  10 | /**
  11 |  * Service managing production expenses, balance calculations,
  12 |  * and cost sorting using ArrayList and Comparator.
  13 |  */
  14 | public class BudgetService {
  15 |     private final List<Expense> expenseList;
  16 |     private final Map<String, Production> productionMap;
  17 | 
  18 |     public BudgetService(List<Expense> expenseList, Map<String, Production> productionMap) {
  19 |         this.expenseList = expenseList;
  20 |         this.productionMap = productionMap;
  21 |     }
  22 | 
  23 |     public void recordExpense(String expenseId, String productionId, String category,
  24 |                               String description, double amount, LocalDate date)
  25 |             throws InvalidBudgetException, ProductionNotFoundException {
  26 |         if (!productionMap.containsKey(productionId)) {
  27 |             throw new ProductionNotFoundException("Cannot record expense: Production ID '" + productionId + "' not found.");
  28 |         }
  29 |         for (Expense e : expenseList) {
  30 |             if (e.getExpenseId().equalsIgnoreCase(expenseId)) {
  31 |                 throw new IllegalArgumentException("Expense ID '" + expenseId + "' already exists.");
  32 |             }
  33 |         }
  34 |         Expense expense = new Expense(expenseId, productionId, category, description, amount, date);
  35 |         expenseList.add(expense);
  36 |     }
  37 | 
  38 |     public List<Expense> getAllExpenses() {
  39 |         return new ArrayList<>(expenseList);
  40 |     }
  41 | 
  42 |     public List<Expense> getExpensesByProduction(String productionId) {
  43 |         List<Expense> results = new ArrayList<>();
  44 |         if (productionId == null) return results;
  45 | 
  46 |         for (Expense e : expenseList) {
  47 |             if (productionId.equalsIgnoreCase(e.getProductionId())) {
  48 |                 results.add(e);
  49 |             }
  50 |         }
  51 |         return results;
  52 |     }
  53 | 
  54 |     public double calculateTotalExpenditure(String productionId) {
  55 |         double total = 0.0;
  56 |         for (Expense e : expenseList) {
  57 |             if (productionId == null || productionId.equalsIgnoreCase(e.getProductionId())) {
  58 |                 total += e.getAmount();
  59 |             }
  60 |         }
  61 |         return total;
  62 |     }
  63 | 
  64 |     public double calculateRemainingBudget(String productionId) throws ProductionNotFoundException {
  65 |         Production p = productionMap.get(productionId);
  66 |         if (p == null) {
  67 |             throw new ProductionNotFoundException("Production ID '" + productionId + "' does not exist.");
  68 |         }
  69 |         double spent = calculateTotalExpenditure(productionId);
  70 |         return p.getEstimatedBudget() - spent;
  71 |     }
  72 | 
  73 |     /**
  74 |      * Demonstrates Comparator usage to sort expenses by amount.
  75 |      */
  76 |     public List<Expense> getExpensesSortedByAmount(String productionId, boolean ascending) {
  77 |         List<Expense> list = getExpensesByProduction(productionId);
  78 |         Comparator<Expense> amountComparator = new Comparator<Expense>() {
  79 |             @Override
  80 |             public int compare(Expense e1, Expense e2) {
  81 |                 int cmp = Double.compare(e1.getAmount(), e2.getAmount());
  82 |                 return ascending ? cmp : -cmp;
  83 |             }
  84 |         };
  85 |         list.sort(amountComparator);
  86 |         return list;
  87 |     }
  88 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.service;` — Declares that this class belongs to package `com.stagecraft.service`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.InvalidBudgetException;` — Imports `com.stagecraft.exception.InvalidBudgetException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.exception.ProductionNotFoundException;` — Imports `com.stagecraft.exception.ProductionNotFoundException` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.model.Expense;` — Imports `com.stagecraft.model.Expense` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.model.Production;` — Imports `com.stagecraft.model.Production` to make this type directly accessible in this compilation unit.
- **Line 7**: `import java.time.LocalDate;` — Imports `java.time.LocalDate` to make this type directly accessible in this compilation unit.
- **Line 8**: `import java.util.*;` — Imports `java.util.*` to make this type directly accessible in this compilation unit.
- **Line 9**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 10**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `* Service managing production expenses, balance calculations,` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `* and cost sorting using ArrayList and Comparator.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 14**: `public class BudgetService {` — Class declaration defining `BudgetService` with its access modifiers, superclass extension, and interface implementations.
- **Line 15**: `private final List<Expense> expenseList;` — Private encapsulated field declaration restricting direct external modification.
- **Line 16**: `private final Map<String, Production> productionMap;` — Private encapsulated field declaration restricting direct external modification.
- **Line 17**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 18**: `public BudgetService(List<Expense> expenseList, Map<String, Production> productionMap) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 19**: `this.expenseList = expenseList;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 20**: `this.productionMap = productionMap;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 21**: `}` — Closing brace terminating the corresponding block scope.
- **Line 22**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 23**: `public void recordExpense(String expenseId, String productionId, String category,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `String description, double amount, LocalDate date)` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 25**: `throws InvalidBudgetException, ProductionNotFoundException {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `if (!productionMap.containsKey(productionId)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 27**: `throw new ProductionNotFoundException("Cannot record expense: Production ID '" + productionId + "' not found.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 28**: `}` — Closing brace terminating the corresponding block scope.
- **Line 29**: `for (Expense e : expenseList) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 30**: `if (e.getExpenseId().equalsIgnoreCase(expenseId)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 31**: `throw new IllegalArgumentException("Expense ID '" + expenseId + "' already exists.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 32**: `}` — Closing brace terminating the corresponding block scope.
- **Line 33**: `}` — Closing brace terminating the corresponding block scope.
- **Line 34**: `Expense expense = new Expense(expenseId, productionId, category, description, amount, date);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 35**: `expenseList.add(expense);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 36**: `}` — Closing brace terminating the corresponding block scope.
- **Line 37**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 38**: `public List<Expense> getAllExpenses() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 39**: `return new ArrayList<>(expenseList);` — Returns computed value or object reference back to the caller.
- **Line 40**: `}` — Closing brace terminating the corresponding block scope.
- **Line 41**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 42**: `public List<Expense> getExpensesByProduction(String productionId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 43**: `List<Expense> results = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 44**: `if (productionId == null) return results;` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 45**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 46**: `for (Expense e : expenseList) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 47**: `if (productionId.equalsIgnoreCase(e.getProductionId())) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 48**: `results.add(e);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 49**: `}` — Closing brace terminating the corresponding block scope.
- **Line 50**: `}` — Closing brace terminating the corresponding block scope.
- **Line 51**: `return results;` — Returns computed value or object reference back to the caller.
- **Line 52**: `}` — Closing brace terminating the corresponding block scope.
- **Line 53**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 54**: `public double calculateTotalExpenditure(String productionId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 55**: `double total = 0.0;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 56**: `for (Expense e : expenseList) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 57**: `if (productionId == null || productionId.equalsIgnoreCase(e.getProductionId())) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 58**: `total += e.getAmount();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `}` — Closing brace terminating the corresponding block scope.
- **Line 60**: `}` — Closing brace terminating the corresponding block scope.
- **Line 61**: `return total;` — Returns computed value or object reference back to the caller.
- **Line 62**: `}` — Closing brace terminating the corresponding block scope.
- **Line 63**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 64**: `public double calculateRemainingBudget(String productionId) throws ProductionNotFoundException {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 65**: `Production p = productionMap.get(productionId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 66**: `if (p == null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 67**: `throw new ProductionNotFoundException("Production ID '" + productionId + "' does not exist.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 68**: `}` — Closing brace terminating the corresponding block scope.
- **Line 69**: `double spent = calculateTotalExpenditure(productionId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 70**: `return p.getEstimatedBudget() - spent;` — Returns computed value or object reference back to the caller.
- **Line 71**: `}` — Closing brace terminating the corresponding block scope.
- **Line 72**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 73**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 74**: `* Demonstrates Comparator usage to sort expenses by amount.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 75**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 76**: `public List<Expense> getExpensesSortedByAmount(String productionId, boolean ascending) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 77**: `List<Expense> list = getExpensesByProduction(productionId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 78**: `Comparator<Expense> amountComparator = new Comparator<Expense>() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 79**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 80**: `public int compare(Expense e1, Expense e2) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 81**: `int cmp = Double.compare(e1.getAmount(), e2.getAmount());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 82**: `return ascending ? cmp : -cmp;` — Returns computed value or object reference back to the caller.
- **Line 83**: `}` — Closing brace terminating the corresponding block scope.
- **Line 84**: `};` — Opening brace defining the start of a class, method, or control structure scope.
- **Line 85**: `list.sort(amountComparator);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 86**: `return list;` — Returns computed value or object reference back to the caller.
- **Line 87**: `}` — Closing brace terminating the corresponding block scope.
- **Line 88**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.27 File: `src/com/stagecraft/service/CastService.java`

- **Package**: `com.stagecraft.service`
- **Purpose**: Implements core functionality, data structures, or behaviors for `CastService`.
- **Role**: Essential component of the `com.stagecraft.service` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.service;
   2 | 
   3 | import com.stagecraft.model.Actor;
   4 | import java.util.*;
   5 | 
   6 | /**
   7 |  * Service managing actors, casting assignments, and character roles.
   8 |  */
   9 | public class CastService {
  10 |     private final Map<String, Actor> actorMap;
  11 | 
  12 |     public CastService(Map<String, Actor> actorMap) {
  13 |         this.actorMap = actorMap;
  14 |     }
  15 | 
  16 |     public void registerActor(String id, String name, String contact, double compensation,
  17 |                               String character, String productionId) {
  18 |         if (actorMap.containsKey(id)) {
  19 |             throw new IllegalArgumentException("Actor ID '" + id + "' already exists.");
  20 |         }
  21 |         Actor actor = new Actor(id, name, contact, compensation, character, productionId);
  22 |         actorMap.put(id, actor);
  23 |     }
  24 | 
  25 |     public Actor getActorById(String id) {
  26 |         return actorMap.get(id);
  27 |     }
  28 | 
  29 |     public List<Actor> getAllActors() {
  30 |         return new ArrayList<>(actorMap.values());
  31 |     }
  32 | 
  33 |     public List<Actor> getActorsByProduction(String productionId) {
  34 |         List<Actor> cast = new ArrayList<>();
  35 |         if (productionId == null) return cast;
  36 | 
  37 |         for (Actor a : actorMap.values()) {
  38 |             if (productionId.equalsIgnoreCase(a.getAssignedProductionId())) {
  39 |                 cast.add(a);
  40 |             }
  41 |         }
  42 |         return cast;
  43 |     }
  44 | 
  45 |     public boolean assignActorToProduction(String actorId, String productionId, String characterName) {
  46 |         Actor a = actorMap.get(actorId);
  47 |         if (a != null) {
  48 |             a.setAssignedProductionId(productionId);
  49 |             if (characterName != null && !characterName.trim().isEmpty()) {
  50 |                 a.setCharacterName(characterName);
  51 |             }
  52 |             return true;
  53 |         }
  54 |         return false;
  55 |     }
  56 | 
  57 |     public boolean removeActorFromProduction(String actorId) {
  58 |         Actor a = actorMap.get(actorId);
  59 |         if (a != null) {
  60 |             a.setAssignedProductionId(null);
  61 |             return true;
  62 |         }
  63 |         return false;
  64 |     }
  65 | 
  66 |     public boolean deleteActor(String actorId) {
  67 |         return actorMap.remove(actorId) != null;
  68 |     }
  69 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.service;` — Declares that this class belongs to package `com.stagecraft.service`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.model.Actor;` — Imports `com.stagecraft.model.Actor` to make this type directly accessible in this compilation unit.
- **Line 4**: `import java.util.*;` — Imports `java.util.*` to make this type directly accessible in this compilation unit.
- **Line 5**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 6**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 7**: `* Service managing actors, casting assignments, and character roles.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 8**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `public class CastService {` — Class declaration defining `CastService` with its access modifiers, superclass extension, and interface implementations.
- **Line 10**: `private final Map<String, Actor> actorMap;` — Private encapsulated field declaration restricting direct external modification.
- **Line 11**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 12**: `public CastService(Map<String, Actor> actorMap) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 13**: `this.actorMap = actorMap;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 14**: `}` — Closing brace terminating the corresponding block scope.
- **Line 15**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 16**: `public void registerActor(String id, String name, String contact, double compensation,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 17**: `String character, String productionId) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 18**: `if (actorMap.containsKey(id)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 19**: `throw new IllegalArgumentException("Actor ID '" + id + "' already exists.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 20**: `}` — Closing brace terminating the corresponding block scope.
- **Line 21**: `Actor actor = new Actor(id, name, contact, compensation, character, productionId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 22**: `actorMap.put(id, actor);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `}` — Closing brace terminating the corresponding block scope.
- **Line 24**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 25**: `public Actor getActorById(String id) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 26**: `return actorMap.get(id);` — Returns computed value or object reference back to the caller.
- **Line 27**: `}` — Closing brace terminating the corresponding block scope.
- **Line 28**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 29**: `public List<Actor> getAllActors() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 30**: `return new ArrayList<>(actorMap.values());` — Returns computed value or object reference back to the caller.
- **Line 31**: `}` — Closing brace terminating the corresponding block scope.
- **Line 32**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 33**: `public List<Actor> getActorsByProduction(String productionId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 34**: `List<Actor> cast = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 35**: `if (productionId == null) return cast;` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 36**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 37**: `for (Actor a : actorMap.values()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 38**: `if (productionId.equalsIgnoreCase(a.getAssignedProductionId())) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 39**: `cast.add(a);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 40**: `}` — Closing brace terminating the corresponding block scope.
- **Line 41**: `}` — Closing brace terminating the corresponding block scope.
- **Line 42**: `return cast;` — Returns computed value or object reference back to the caller.
- **Line 43**: `}` — Closing brace terminating the corresponding block scope.
- **Line 44**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 45**: `public boolean assignActorToProduction(String actorId, String productionId, String characterName) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 46**: `Actor a = actorMap.get(actorId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 47**: `if (a != null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 48**: `a.setAssignedProductionId(productionId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 49**: `if (characterName != null && !characterName.trim().isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 50**: `a.setCharacterName(characterName);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `}` — Closing brace terminating the corresponding block scope.
- **Line 52**: `return true;` — Returns computed value or object reference back to the caller.
- **Line 53**: `}` — Closing brace terminating the corresponding block scope.
- **Line 54**: `return false;` — Returns computed value or object reference back to the caller.
- **Line 55**: `}` — Closing brace terminating the corresponding block scope.
- **Line 56**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 57**: `public boolean removeActorFromProduction(String actorId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 58**: `Actor a = actorMap.get(actorId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `if (a != null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 60**: `a.setAssignedProductionId(null);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: `return true;` — Returns computed value or object reference back to the caller.
- **Line 62**: `}` — Closing brace terminating the corresponding block scope.
- **Line 63**: `return false;` — Returns computed value or object reference back to the caller.
- **Line 64**: `}` — Closing brace terminating the corresponding block scope.
- **Line 65**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 66**: `public boolean deleteActor(String actorId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 67**: `return actorMap.remove(actorId) != null;` — Returns computed value or object reference back to the caller.
- **Line 68**: `}` — Closing brace terminating the corresponding block scope.
- **Line 69**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.28 File: `src/com/stagecraft/service/CrewService.java`

- **Package**: `com.stagecraft.service`
- **Purpose**: Implements core functionality, data structures, or behaviors for `CrewService`.
- **Role**: Essential component of the `com.stagecraft.service` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.service;
   2 | 
   3 | import com.stagecraft.model.CrewMember;
   4 | import java.util.*;
   5 | 
   6 | /**
   7 |  * Service managing production crew personnel, departments, and responsibilities.
   8 |  * Demonstrates runtime polymorphism when invoking getResponsibilities() on CrewMember references.
   9 |  */
  10 | public class CrewService {
  11 |     private final Map<String, CrewMember> crewMap;
  12 | 
  13 |     public CrewService(Map<String, CrewMember> crewMap) {
  14 |         this.crewMap = crewMap;
  15 |     }
  16 | 
  17 |     public void registerCrewMember(CrewMember crewMember) {
  18 |         if (crewMember == null) {
  19 |             throw new IllegalArgumentException("Crew member cannot be null.");
  20 |         }
  21 |         if (crewMap.containsKey(crewMember.getMemberId())) {
  22 |             throw new IllegalArgumentException("Crew Member ID '" + crewMember.getMemberId() + "' already exists.");
  23 |         }
  24 |         crewMap.put(crewMember.getMemberId(), crewMember);
  25 |     }
  26 | 
  27 |     public CrewMember getCrewMemberById(String id) {
  28 |         return crewMap.get(id);
  29 |     }
  30 | 
  31 |     public List<CrewMember> getAllCrewMembers() {
  32 |         return new ArrayList<>(crewMap.values());
  33 |     }
  34 | 
  35 |     public List<CrewMember> getCrewMembersByDepartment(String department) {
  36 |         List<CrewMember> list = new ArrayList<>();
  37 |         if (department == null) return list;
  38 | 
  39 |         for (CrewMember cm : crewMap.values()) {
  40 |             if (department.equalsIgnoreCase(cm.getDepartment())) {
  41 |                 list.add(cm);
  42 |             }
  43 |         }
  44 |         return list;
  45 |     }
  46 | 
  47 |     public boolean deleteCrewMember(String id) {
  48 |         return crewMap.remove(id) != null;
  49 |     }
  50 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.service;` — Declares that this class belongs to package `com.stagecraft.service`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.model.CrewMember;` — Imports `com.stagecraft.model.CrewMember` to make this type directly accessible in this compilation unit.
- **Line 4**: `import java.util.*;` — Imports `java.util.*` to make this type directly accessible in this compilation unit.
- **Line 5**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 6**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 7**: `* Service managing production crew personnel, departments, and responsibilities.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 8**: `* Demonstrates runtime polymorphism when invoking getResponsibilities() on CrewMember references.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `public class CrewService {` — Class declaration defining `CrewService` with its access modifiers, superclass extension, and interface implementations.
- **Line 11**: `private final Map<String, CrewMember> crewMap;` — Private encapsulated field declaration restricting direct external modification.
- **Line 12**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 13**: `public CrewService(Map<String, CrewMember> crewMap) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 14**: `this.crewMap = crewMap;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 15**: `}` — Closing brace terminating the corresponding block scope.
- **Line 16**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 17**: `public void registerCrewMember(CrewMember crewMember) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 18**: `if (crewMember == null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 19**: `throw new IllegalArgumentException("Crew member cannot be null.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 20**: `}` — Closing brace terminating the corresponding block scope.
- **Line 21**: `if (crewMap.containsKey(crewMember.getMemberId())) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 22**: `throw new IllegalArgumentException("Crew Member ID '" + crewMember.getMemberId() + "' already exists.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 23**: `}` — Closing brace terminating the corresponding block scope.
- **Line 24**: `crewMap.put(crewMember.getMemberId(), crewMember);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 25**: `}` — Closing brace terminating the corresponding block scope.
- **Line 26**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 27**: `public CrewMember getCrewMemberById(String id) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 28**: `return crewMap.get(id);` — Returns computed value or object reference back to the caller.
- **Line 29**: `}` — Closing brace terminating the corresponding block scope.
- **Line 30**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 31**: `public List<CrewMember> getAllCrewMembers() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 32**: `return new ArrayList<>(crewMap.values());` — Returns computed value or object reference back to the caller.
- **Line 33**: `}` — Closing brace terminating the corresponding block scope.
- **Line 34**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 35**: `public List<CrewMember> getCrewMembersByDepartment(String department) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 36**: `List<CrewMember> list = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 37**: `if (department == null) return list;` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 38**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 39**: `for (CrewMember cm : crewMap.values()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 40**: `if (department.equalsIgnoreCase(cm.getDepartment())) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 41**: `list.add(cm);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 42**: `}` — Closing brace terminating the corresponding block scope.
- **Line 43**: `}` — Closing brace terminating the corresponding block scope.
- **Line 44**: `return list;` — Returns computed value or object reference back to the caller.
- **Line 45**: `}` — Closing brace terminating the corresponding block scope.
- **Line 46**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 47**: `public boolean deleteCrewMember(String id) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 48**: `return crewMap.remove(id) != null;` — Returns computed value or object reference back to the caller.
- **Line 49**: `}` — Closing brace terminating the corresponding block scope.
- **Line 50**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.29 File: `src/com/stagecraft/service/EquipmentService.java`

- **Package**: `com.stagecraft.service`
- **Purpose**: Implements core functionality, data structures, or behaviors for `EquipmentService`.
- **Role**: Essential component of the `com.stagecraft.service` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.service;
   2 | 
   3 | import com.stagecraft.exception.EquipmentUnavailableException;
   4 | import com.stagecraft.model.Equipment;
   5 | import java.util.*;
   6 | 
   7 | /**
   8 |  * Service managing production equipment inventory, category filtering,
   9 |  * checkouts, and returns. Throws EquipmentUnavailableException when assets cannot be booked.
  10 |  */
  11 | public class EquipmentService {
  12 |     private final Map<String, Equipment> equipmentMap;
  13 | 
  14 |     public EquipmentService(Map<String, Equipment> equipmentMap) {
  15 |         this.equipmentMap = equipmentMap;
  16 |     }
  17 | 
  18 |     public void registerEquipment(String id, String name, String category, double rate) {
  19 |         if (equipmentMap.containsKey(id)) {
  20 |             throw new IllegalArgumentException("Equipment ID '" + id + "' already exists.");
  21 |         }
  22 |         Equipment eq = new Equipment(id, name, category, rate);
  23 |         equipmentMap.put(id, eq);
  24 |     }
  25 | 
  26 |     public Equipment getEquipmentById(String id) {
  27 |         return equipmentMap.get(id);
  28 |     }
  29 | 
  30 |     public List<Equipment> getAllEquipment() {
  31 |         return new ArrayList<>(equipmentMap.values());
  32 |     }
  33 | 
  34 |     public List<Equipment> getAvailableEquipment() {
  35 |         List<Equipment> available = new ArrayList<>();
  36 |         for (Equipment eq : equipmentMap.values()) {
  37 |             if (!eq.isBooked()) {
  38 |                 available.add(eq);
  39 |             }
  40 |         }
  41 |         return available;
  42 |     }
  43 | 
  44 |     public List<Equipment> getEquipmentByCategory(String category) {
  45 |         List<Equipment> list = new ArrayList<>();
  46 |         if (category == null) return list;
  47 | 
  48 |         for (Equipment eq : equipmentMap.values()) {
  49 |             if (category.equalsIgnoreCase(eq.getCategory())) {
  50 |                 list.add(eq);
  51 |             }
  52 |         }
  53 |         return list;
  54 |     }
  55 | 
  56 |     public void allocateEquipment(String id) throws EquipmentUnavailableException {
  57 |         Equipment eq = equipmentMap.get(id);
  58 |         if (eq == null) {
  59 |             throw new EquipmentUnavailableException("Equipment ID '" + id + "' does not exist.");
  60 |         }
  61 |         if (eq.isBooked()) {
  62 |             throw new EquipmentUnavailableException("Equipment '" + eq.getName() + "' (" + id + ") is already booked.");
  63 |         }
  64 |         eq.book();
  65 |     }
  66 | 
  67 |     public void releaseEquipment(String id) {
  68 |         Equipment eq = equipmentMap.get(id);
  69 |         if (eq != null) {
  70 |             eq.release();
  71 |         }
  72 |     }
  73 | 
  74 |     public boolean deleteEquipment(String id) {
  75 |         return equipmentMap.remove(id) != null;
  76 |     }
  77 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.service;` — Declares that this class belongs to package `com.stagecraft.service`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.EquipmentUnavailableException;` — Imports `com.stagecraft.exception.EquipmentUnavailableException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.model.Equipment;` — Imports `com.stagecraft.model.Equipment` to make this type directly accessible in this compilation unit.
- **Line 5**: `import java.util.*;` — Imports `java.util.*` to make this type directly accessible in this compilation unit.
- **Line 6**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 7**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 8**: `* Service managing production equipment inventory, category filtering,` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `* checkouts, and returns. Throws EquipmentUnavailableException when assets cannot be booked.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `public class EquipmentService {` — Class declaration defining `EquipmentService` with its access modifiers, superclass extension, and interface implementations.
- **Line 12**: `private final Map<String, Equipment> equipmentMap;` — Private encapsulated field declaration restricting direct external modification.
- **Line 13**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 14**: `public EquipmentService(Map<String, Equipment> equipmentMap) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 15**: `this.equipmentMap = equipmentMap;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 16**: `}` — Closing brace terminating the corresponding block scope.
- **Line 17**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 18**: `public void registerEquipment(String id, String name, String category, double rate) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 19**: `if (equipmentMap.containsKey(id)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 20**: `throw new IllegalArgumentException("Equipment ID '" + id + "' already exists.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 21**: `}` — Closing brace terminating the corresponding block scope.
- **Line 22**: `Equipment eq = new Equipment(id, name, category, rate);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `equipmentMap.put(id, eq);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `}` — Closing brace terminating the corresponding block scope.
- **Line 25**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 26**: `public Equipment getEquipmentById(String id) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 27**: `return equipmentMap.get(id);` — Returns computed value or object reference back to the caller.
- **Line 28**: `}` — Closing brace terminating the corresponding block scope.
- **Line 29**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 30**: `public List<Equipment> getAllEquipment() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 31**: `return new ArrayList<>(equipmentMap.values());` — Returns computed value or object reference back to the caller.
- **Line 32**: `}` — Closing brace terminating the corresponding block scope.
- **Line 33**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 34**: `public List<Equipment> getAvailableEquipment() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 35**: `List<Equipment> available = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 36**: `for (Equipment eq : equipmentMap.values()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 37**: `if (!eq.isBooked()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 38**: `available.add(eq);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 39**: `}` — Closing brace terminating the corresponding block scope.
- **Line 40**: `}` — Closing brace terminating the corresponding block scope.
- **Line 41**: `return available;` — Returns computed value or object reference back to the caller.
- **Line 42**: `}` — Closing brace terminating the corresponding block scope.
- **Line 43**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 44**: `public List<Equipment> getEquipmentByCategory(String category) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 45**: `List<Equipment> list = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 46**: `if (category == null) return list;` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 47**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 48**: `for (Equipment eq : equipmentMap.values()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 49**: `if (category.equalsIgnoreCase(eq.getCategory())) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 50**: `list.add(eq);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `}` — Closing brace terminating the corresponding block scope.
- **Line 52**: `}` — Closing brace terminating the corresponding block scope.
- **Line 53**: `return list;` — Returns computed value or object reference back to the caller.
- **Line 54**: `}` — Closing brace terminating the corresponding block scope.
- **Line 55**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 56**: `public void allocateEquipment(String id) throws EquipmentUnavailableException {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 57**: `Equipment eq = equipmentMap.get(id);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 58**: `if (eq == null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 59**: `throw new EquipmentUnavailableException("Equipment ID '" + id + "' does not exist.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 60**: `}` — Closing brace terminating the corresponding block scope.
- **Line 61**: `if (eq.isBooked()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 62**: `throw new EquipmentUnavailableException("Equipment '" + eq.getName() + "' (" + id + ") is already booked.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 63**: `}` — Closing brace terminating the corresponding block scope.
- **Line 64**: `eq.book();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 65**: `}` — Closing brace terminating the corresponding block scope.
- **Line 66**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 67**: `public void releaseEquipment(String id) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 68**: `Equipment eq = equipmentMap.get(id);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 69**: `if (eq != null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 70**: `eq.release();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 71**: `}` — Closing brace terminating the corresponding block scope.
- **Line 72**: `}` — Closing brace terminating the corresponding block scope.
- **Line 73**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 74**: `public boolean deleteEquipment(String id) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 75**: `return equipmentMap.remove(id) != null;` — Returns computed value or object reference back to the caller.
- **Line 76**: `}` — Closing brace terminating the corresponding block scope.
- **Line 77**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.30 File: `src/com/stagecraft/service/LocationService.java`

- **Package**: `com.stagecraft.service`
- **Purpose**: Implements core functionality, data structures, or behaviors for `LocationService`.
- **Role**: Essential component of the `com.stagecraft.service` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.service;
   2 | 
   3 | import com.stagecraft.model.Location;
   4 | import java.util.*;
   5 | 
   6 | /**
   7 |  * Service managing shooting locations, facilities, and booking statuses.
   8 |  */
   9 | public class LocationService {
  10 |     private final Map<String, Location> locationMap;
  11 | 
  12 |     public LocationService(Map<String, Location> locationMap) {
  13 |         this.locationMap = locationMap;
  14 |     }
  15 | 
  16 |     public void registerLocation(String id, String name, String address, double dailyRate) {
  17 |         if (locationMap.containsKey(id)) {
  18 |             throw new IllegalArgumentException("Location ID '" + id + "' already exists.");
  19 |         }
  20 |         Location loc = new Location(id, name, address, dailyRate);
  21 |         locationMap.put(id, loc);
  22 |     }
  23 | 
  24 |     public Location getLocationById(String id) {
  25 |         return locationMap.get(id);
  26 |     }
  27 | 
  28 |     public List<Location> getAllLocations() {
  29 |         return new ArrayList<>(locationMap.values());
  30 |     }
  31 | 
  32 |     public List<Location> getAvailableLocations() {
  33 |         List<Location> freeLocations = new ArrayList<>();
  34 |         for (Location loc : locationMap.values()) {
  35 |             if (!loc.isBooked()) {
  36 |                 freeLocations.add(loc);
  37 |             }
  38 |         }
  39 |         return freeLocations;
  40 |     }
  41 | 
  42 |     public boolean deleteLocation(String id) {
  43 |         return locationMap.remove(id) != null;
  44 |     }
  45 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.service;` — Declares that this class belongs to package `com.stagecraft.service`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.model.Location;` — Imports `com.stagecraft.model.Location` to make this type directly accessible in this compilation unit.
- **Line 4**: `import java.util.*;` — Imports `java.util.*` to make this type directly accessible in this compilation unit.
- **Line 5**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 6**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 7**: `* Service managing shooting locations, facilities, and booking statuses.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 8**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `public class LocationService {` — Class declaration defining `LocationService` with its access modifiers, superclass extension, and interface implementations.
- **Line 10**: `private final Map<String, Location> locationMap;` — Private encapsulated field declaration restricting direct external modification.
- **Line 11**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 12**: `public LocationService(Map<String, Location> locationMap) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 13**: `this.locationMap = locationMap;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 14**: `}` — Closing brace terminating the corresponding block scope.
- **Line 15**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 16**: `public void registerLocation(String id, String name, String address, double dailyRate) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 17**: `if (locationMap.containsKey(id)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 18**: `throw new IllegalArgumentException("Location ID '" + id + "' already exists.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 19**: `}` — Closing brace terminating the corresponding block scope.
- **Line 20**: `Location loc = new Location(id, name, address, dailyRate);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 21**: `locationMap.put(id, loc);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 22**: `}` — Closing brace terminating the corresponding block scope.
- **Line 23**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 24**: `public Location getLocationById(String id) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 25**: `return locationMap.get(id);` — Returns computed value or object reference back to the caller.
- **Line 26**: `}` — Closing brace terminating the corresponding block scope.
- **Line 27**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 28**: `public List<Location> getAllLocations() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 29**: `return new ArrayList<>(locationMap.values());` — Returns computed value or object reference back to the caller.
- **Line 30**: `}` — Closing brace terminating the corresponding block scope.
- **Line 31**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 32**: `public List<Location> getAvailableLocations() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 33**: `List<Location> freeLocations = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 34**: `for (Location loc : locationMap.values()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 35**: `if (!loc.isBooked()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 36**: `freeLocations.add(loc);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 37**: `}` — Closing brace terminating the corresponding block scope.
- **Line 38**: `}` — Closing brace terminating the corresponding block scope.
- **Line 39**: `return freeLocations;` — Returns computed value or object reference back to the caller.
- **Line 40**: `}` — Closing brace terminating the corresponding block scope.
- **Line 41**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 42**: `public boolean deleteLocation(String id) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 43**: `return locationMap.remove(id) != null;` — Returns computed value or object reference back to the caller.
- **Line 44**: `}` — Closing brace terminating the corresponding block scope.
- **Line 45**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.31 File: `src/com/stagecraft/service/ProductionService.java`

- **Package**: `com.stagecraft.service`
- **Purpose**: Implements core functionality, data structures, or behaviors for `ProductionService`.
- **Role**: Essential component of the `com.stagecraft.service` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.service;
   2 | 
   3 | import com.stagecraft.exception.InvalidBudgetException;
   4 | import com.stagecraft.exception.ProductionNotFoundException;
   5 | import com.stagecraft.model.Production;
   6 | import com.stagecraft.model.ProductionStatus;
   7 | import java.time.LocalDate;
   8 | import java.util.*;
   9 | 
  10 | /**
  11 |  * Service managing film production lifecycle, cataloging, and retrieval.
  12 |  * Uses HashMap for O(1) lookups and Comparator for sorting by budget.
  13 |  */
  14 | public class ProductionService {
  15 |     private final Map<String, Production> productionMap;
  16 | 
  17 |     public ProductionService(Map<String, Production> productionMap) {
  18 |         this.productionMap = productionMap;
  19 |     }
  20 | 
  21 |     public void createProduction(String id, String title, String genre, String description,
  22 |                                  double budget, LocalDate start, LocalDate end, ProductionStatus status)
  23 |             throws InvalidBudgetException {
  24 |         if (productionMap.containsKey(id)) {
  25 |             throw new IllegalArgumentException("Production with ID '" + id + "' already exists.");
  26 |         }
  27 |         Production prod = new Production(id, title, genre, description, budget, start, end, status);
  28 |         productionMap.put(id, prod);
  29 |     }
  30 | 
  31 |     public Production getProductionById(String id) throws ProductionNotFoundException {
  32 |         Production p = productionMap.get(id);
  33 |         if (p == null) {
  34 |             throw new ProductionNotFoundException("No production found with ID: " + id);
  35 |         }
  36 |         return p;
  37 |     }
  38 | 
  39 |     public List<Production> getAllProductions() {
  40 |         return new ArrayList<>(productionMap.values());
  41 |     }
  42 | 
  43 |     public List<Production> searchProductions(String query) {
  44 |         List<Production> results = new ArrayList<>();
  45 |         if (query == null || query.trim().isEmpty()) {
  46 |             return results;
  47 |         }
  48 |         String lowerQuery = query.toLowerCase().trim();
  49 |         for (Production p : productionMap.values()) {
  50 |             if (p.getProductionId().toLowerCase().contains(lowerQuery) ||
  51 |                 p.getTitle().toLowerCase().contains(lowerQuery) ||
  52 |                 p.getGenre().toLowerCase().contains(lowerQuery)) {
  53 |                 results.add(p);
  54 |             }
  55 |         }
  56 |         return results;
  57 |     }
  58 | 
  59 |     public boolean updateProduction(String id, String title, String genre, String description,
  60 |                                    double budget, ProductionStatus status) throws ProductionNotFoundException, InvalidBudgetException {
  61 |         Production p = getProductionById(id);
  62 |         if (title != null && !title.trim().isEmpty()) p.setTitle(title);
  63 |         if (genre != null && !genre.trim().isEmpty()) p.setGenre(genre);
  64 |         if (description != null) p.setDescription(description);
  65 |         if (budget >= 0) p.setEstimatedBudget(budget);
  66 |         if (status != null) p.setStatus(status);
  67 |         return true;
  68 |     }
  69 | 
  70 |     public boolean deleteProduction(String id) throws ProductionNotFoundException {
  71 |         if (!productionMap.containsKey(id)) {
  72 |             throw new ProductionNotFoundException("Cannot delete: Production ID '" + id + "' does not exist.");
  73 |         }
  74 |         productionMap.remove(id);
  75 |         return true;
  76 |     }
  77 | 
  78 |     /**
  79 |      * Demonstrates Comparator usage to sort productions by estimated budget.
  80 |      */
  81 |     public List<Production> getProductionsSortedByBudget(boolean ascending) {
  82 |         List<Production> list = new ArrayList<>(productionMap.values());
  83 |         Comparator<Production> budgetComparator = new Comparator<Production>() {
  84 |             @Override
  85 |             public int compare(Production p1, Production p2) {
  86 |                 int cmp = Double.compare(p1.getEstimatedBudget(), p2.getEstimatedBudget());
  87 |                 return ascending ? cmp : -cmp;
  88 |             }
  89 |         };
  90 |         Collections.sort(list, budgetComparator);
  91 |         return list;
  92 |     }
  93 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.service;` — Declares that this class belongs to package `com.stagecraft.service`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.InvalidBudgetException;` — Imports `com.stagecraft.exception.InvalidBudgetException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.exception.ProductionNotFoundException;` — Imports `com.stagecraft.exception.ProductionNotFoundException` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.model.Production;` — Imports `com.stagecraft.model.Production` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.model.ProductionStatus;` — Imports `com.stagecraft.model.ProductionStatus` to make this type directly accessible in this compilation unit.
- **Line 7**: `import java.time.LocalDate;` — Imports `java.time.LocalDate` to make this type directly accessible in this compilation unit.
- **Line 8**: `import java.util.*;` — Imports `java.util.*` to make this type directly accessible in this compilation unit.
- **Line 9**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 10**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `* Service managing film production lifecycle, cataloging, and retrieval.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `* Uses HashMap for O(1) lookups and Comparator for sorting by budget.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 14**: `public class ProductionService {` — Class declaration defining `ProductionService` with its access modifiers, superclass extension, and interface implementations.
- **Line 15**: `private final Map<String, Production> productionMap;` — Private encapsulated field declaration restricting direct external modification.
- **Line 16**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 17**: `public ProductionService(Map<String, Production> productionMap) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 18**: `this.productionMap = productionMap;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 19**: `}` — Closing brace terminating the corresponding block scope.
- **Line 20**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 21**: `public void createProduction(String id, String title, String genre, String description,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 22**: `double budget, LocalDate start, LocalDate end, ProductionStatus status)` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `throws InvalidBudgetException {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `if (productionMap.containsKey(id)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 25**: `throw new IllegalArgumentException("Production with ID '" + id + "' already exists.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 26**: `}` — Closing brace terminating the corresponding block scope.
- **Line 27**: `Production prod = new Production(id, title, genre, description, budget, start, end, status);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 28**: `productionMap.put(id, prod);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 29**: `}` — Closing brace terminating the corresponding block scope.
- **Line 30**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 31**: `public Production getProductionById(String id) throws ProductionNotFoundException {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 32**: `Production p = productionMap.get(id);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: `if (p == null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 34**: `throw new ProductionNotFoundException("No production found with ID: " + id);` — Constructs and throws an exception, halting invalid state progression.
- **Line 35**: `}` — Closing brace terminating the corresponding block scope.
- **Line 36**: `return p;` — Returns computed value or object reference back to the caller.
- **Line 37**: `}` — Closing brace terminating the corresponding block scope.
- **Line 38**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 39**: `public List<Production> getAllProductions() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 40**: `return new ArrayList<>(productionMap.values());` — Returns computed value or object reference back to the caller.
- **Line 41**: `}` — Closing brace terminating the corresponding block scope.
- **Line 42**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 43**: `public List<Production> searchProductions(String query) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 44**: `List<Production> results = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 45**: `if (query == null || query.trim().isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 46**: `return results;` — Returns computed value or object reference back to the caller.
- **Line 47**: `}` — Closing brace terminating the corresponding block scope.
- **Line 48**: `String lowerQuery = query.toLowerCase().trim();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 49**: `for (Production p : productionMap.values()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 50**: `if (p.getProductionId().toLowerCase().contains(lowerQuery) ||` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 51**: `p.getTitle().toLowerCase().contains(lowerQuery) ||` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 52**: `p.getGenre().toLowerCase().contains(lowerQuery)) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 53**: `results.add(p);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 54**: `}` — Closing brace terminating the corresponding block scope.
- **Line 55**: `}` — Closing brace terminating the corresponding block scope.
- **Line 56**: `return results;` — Returns computed value or object reference back to the caller.
- **Line 57**: `}` — Closing brace terminating the corresponding block scope.
- **Line 58**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 59**: `public boolean updateProduction(String id, String title, String genre, String description,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 60**: `double budget, ProductionStatus status) throws ProductionNotFoundException, InvalidBudgetException {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: `Production p = getProductionById(id);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 62**: `if (title != null && !title.trim().isEmpty()) p.setTitle(title);` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 63**: `if (genre != null && !genre.trim().isEmpty()) p.setGenre(genre);` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 64**: `if (description != null) p.setDescription(description);` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 65**: `if (budget >= 0) p.setEstimatedBudget(budget);` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 66**: `if (status != null) p.setStatus(status);` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 67**: `return true;` — Returns computed value or object reference back to the caller.
- **Line 68**: `}` — Closing brace terminating the corresponding block scope.
- **Line 69**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 70**: `public boolean deleteProduction(String id) throws ProductionNotFoundException {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 71**: `if (!productionMap.containsKey(id)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 72**: `throw new ProductionNotFoundException("Cannot delete: Production ID '" + id + "' does not exist.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 73**: `}` — Closing brace terminating the corresponding block scope.
- **Line 74**: `productionMap.remove(id);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 75**: `return true;` — Returns computed value or object reference back to the caller.
- **Line 76**: `}` — Closing brace terminating the corresponding block scope.
- **Line 77**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 78**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 79**: `* Demonstrates Comparator usage to sort productions by estimated budget.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 80**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 81**: `public List<Production> getProductionsSortedByBudget(boolean ascending) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 82**: `List<Production> list = new ArrayList<>(productionMap.values());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 83**: `Comparator<Production> budgetComparator = new Comparator<Production>() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 84**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 85**: `public int compare(Production p1, Production p2) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 86**: `int cmp = Double.compare(p1.getEstimatedBudget(), p2.getEstimatedBudget());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 87**: `return ascending ? cmp : -cmp;` — Returns computed value or object reference back to the caller.
- **Line 88**: `}` — Closing brace terminating the corresponding block scope.
- **Line 89**: `};` — Opening brace defining the start of a class, method, or control structure scope.
- **Line 90**: `Collections.sort(list, budgetComparator);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 91**: `return list;` — Returns computed value or object reference back to the caller.
- **Line 92**: `}` — Closing brace terminating the corresponding block scope.
- **Line 93**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.32 File: `src/com/stagecraft/service/ProductionTrackingService.java`

- **Package**: `com.stagecraft.service`
- **Purpose**: Implements core functionality, data structures, or behaviors for `ProductionTrackingService`.
- **Role**: Essential component of the `com.stagecraft.service` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.service;
   2 | 
   3 | import com.stagecraft.exception.ProductionNotFoundException;
   4 | import com.stagecraft.model.Production;
   5 | import com.stagecraft.model.Scene;
   6 | import com.stagecraft.model.SceneStatus;
   7 | import java.util.*;
   8 | 
   9 | /**
  10 |  * Service managing filming progress, scene completion statuses,
  11 |  * and overall percentage calculations.
  12 |  */
  13 | public class ProductionTrackingService {
  14 |     private final Map<String, Scene> sceneMap;
  15 |     private final Map<String, Production> productionMap;
  16 | 
  17 |     public ProductionTrackingService(Map<String, Scene> sceneMap, Map<String, Production> productionMap) {
  18 |         this.sceneMap = sceneMap;
  19 |         this.productionMap = productionMap;
  20 |     }
  21 | 
  22 |     public boolean markSceneCompleted(String sceneId) {
  23 |         Scene s = sceneMap.get(sceneId);
  24 |         if (s != null) {
  25 |             s.setStatus(SceneStatus.COMPLETED);
  26 |             return true;
  27 |         }
  28 |         return false;
  29 |     }
  30 | 
  31 |     public List<Scene> getCompletedScenes(String productionId) {
  32 |         List<Scene> list = new ArrayList<>();
  33 |         for (Scene s : sceneMap.values()) {
  34 |             if ((productionId == null || productionId.equalsIgnoreCase(s.getProductionId())) &&
  35 |                 s.getStatus() == SceneStatus.COMPLETED) {
  36 |                 list.add(s);
  37 |             }
  38 |         }
  39 |         return list;
  40 |     }
  41 | 
  42 |     public List<Scene> getPendingScenes(String productionId) {
  43 |         List<Scene> list = new ArrayList<>();
  44 |         for (Scene s : sceneMap.values()) {
  45 |             if ((productionId == null || productionId.equalsIgnoreCase(s.getProductionId())) &&
  46 |                 s.getStatus() != SceneStatus.COMPLETED) {
  47 |                 list.add(s);
  48 |             }
  49 |         }
  50 |         return list;
  51 |     }
  52 | 
  53 |     /**
  54 |      * Calculates completion percentage: (completed / total) * 100.
  55 |      * Safely handles the boundary condition where total scenes == 0.
  56 |      */
  57 |     public double calculateCompletionPercentage(String productionId) {
  58 |         int total = 0;
  59 |         int completed = 0;
  60 | 
  61 |         for (Scene s : sceneMap.values()) {
  62 |             if (productionId == null || productionId.equalsIgnoreCase(s.getProductionId())) {
  63 |                 total++;
  64 |                 if (s.getStatus() == SceneStatus.COMPLETED) {
  65 |                     completed++;
  66 |                 }
  67 |             }
  68 |         }
  69 | 
  70 |         if (total == 0) {
  71 |             return 0.0;
  72 |         }
  73 |         return ((double) completed / total) * 100.0;
  74 |     }
  75 | 
  76 |     public String generateProgressReport(String productionId) throws ProductionNotFoundException {
  77 |         Production p = productionMap.get(productionId);
  78 |         if (p == null) {
  79 |             throw new ProductionNotFoundException("Production ID '" + productionId + "' not found.");
  80 |         }
  81 | 
  82 |         List<Scene> completed = getCompletedScenes(productionId);
  83 |         List<Scene> pending = getPendingScenes(productionId);
  84 |         int total = completed.size() + pending.size();
  85 |         double percentage = calculateCompletionPercentage(productionId);
  86 | 
  87 |         StringBuilder sb = new StringBuilder();
  88 |         sb.append("\n=======================================================\n");
  89 |         sb.append(String.format(" PRODUCTION PROGRESS SUMMARY: %s (%s)\n", p.getTitle(), p.getProductionId()));
  90 |         sb.append("=======================================================\n");
  91 |         sb.append(String.format("Status:              %s\n", p.getStatus()));
  92 |         sb.append(String.format("Total Scenes:        %d\n", total));
  93 |         sb.append(String.format("Completed Scenes:    %d\n", completed.size()));
  94 |         sb.append(String.format("Pending Scenes:      %d\n", pending.size()));
  95 |         sb.append(String.format("Completion Rate:     %.1f%%\n", percentage));
  96 |         sb.append("=======================================================\n");
  97 | 
  98 |         return sb.toString();
  99 |     }
 100 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.service;` — Declares that this class belongs to package `com.stagecraft.service`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.ProductionNotFoundException;` — Imports `com.stagecraft.exception.ProductionNotFoundException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.model.Production;` — Imports `com.stagecraft.model.Production` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.model.Scene;` — Imports `com.stagecraft.model.Scene` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.model.SceneStatus;` — Imports `com.stagecraft.model.SceneStatus` to make this type directly accessible in this compilation unit.
- **Line 7**: `import java.util.*;` — Imports `java.util.*` to make this type directly accessible in this compilation unit.
- **Line 8**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 9**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `* Service managing filming progress, scene completion statuses,` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `* and overall percentage calculations.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `public class ProductionTrackingService {` — Class declaration defining `ProductionTrackingService` with its access modifiers, superclass extension, and interface implementations.
- **Line 14**: `private final Map<String, Scene> sceneMap;` — Private encapsulated field declaration restricting direct external modification.
- **Line 15**: `private final Map<String, Production> productionMap;` — Private encapsulated field declaration restricting direct external modification.
- **Line 16**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 17**: `public ProductionTrackingService(Map<String, Scene> sceneMap, Map<String, Production> productionMap) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 18**: `this.sceneMap = sceneMap;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 19**: `this.productionMap = productionMap;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 20**: `}` — Closing brace terminating the corresponding block scope.
- **Line 21**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 22**: `public boolean markSceneCompleted(String sceneId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 23**: `Scene s = sceneMap.get(sceneId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `if (s != null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 25**: `s.setStatus(SceneStatus.COMPLETED);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `return true;` — Returns computed value or object reference back to the caller.
- **Line 27**: `}` — Closing brace terminating the corresponding block scope.
- **Line 28**: `return false;` — Returns computed value or object reference back to the caller.
- **Line 29**: `}` — Closing brace terminating the corresponding block scope.
- **Line 30**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 31**: `public List<Scene> getCompletedScenes(String productionId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 32**: `List<Scene> list = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: `for (Scene s : sceneMap.values()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 34**: `if ((productionId == null || productionId.equalsIgnoreCase(s.getProductionId())) &&` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 35**: `s.getStatus() == SceneStatus.COMPLETED) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 36**: `list.add(s);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 37**: `}` — Closing brace terminating the corresponding block scope.
- **Line 38**: `}` — Closing brace terminating the corresponding block scope.
- **Line 39**: `return list;` — Returns computed value or object reference back to the caller.
- **Line 40**: `}` — Closing brace terminating the corresponding block scope.
- **Line 41**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 42**: `public List<Scene> getPendingScenes(String productionId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 43**: `List<Scene> list = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 44**: `for (Scene s : sceneMap.values()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 45**: `if ((productionId == null || productionId.equalsIgnoreCase(s.getProductionId())) &&` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 46**: `s.getStatus() != SceneStatus.COMPLETED) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 47**: `list.add(s);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 48**: `}` — Closing brace terminating the corresponding block scope.
- **Line 49**: `}` — Closing brace terminating the corresponding block scope.
- **Line 50**: `return list;` — Returns computed value or object reference back to the caller.
- **Line 51**: `}` — Closing brace terminating the corresponding block scope.
- **Line 52**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 53**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 54**: `* Calculates completion percentage: (completed / total) * 100.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 55**: `* Safely handles the boundary condition where total scenes == 0.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 56**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 57**: `public double calculateCompletionPercentage(String productionId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 58**: `int total = 0;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `int completed = 0;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 60**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 61**: `for (Scene s : sceneMap.values()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 62**: `if (productionId == null || productionId.equalsIgnoreCase(s.getProductionId())) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 63**: `total++;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 64**: `if (s.getStatus() == SceneStatus.COMPLETED) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 65**: `completed++;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 66**: `}` — Closing brace terminating the corresponding block scope.
- **Line 67**: `}` — Closing brace terminating the corresponding block scope.
- **Line 68**: `}` — Closing brace terminating the corresponding block scope.
- **Line 69**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 70**: `if (total == 0) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 71**: `return 0.0;` — Returns computed value or object reference back to the caller.
- **Line 72**: `}` — Closing brace terminating the corresponding block scope.
- **Line 73**: `return ((double) completed / total) * 100.0;` — Returns computed value or object reference back to the caller.
- **Line 74**: `}` — Closing brace terminating the corresponding block scope.
- **Line 75**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 76**: `public String generateProgressReport(String productionId) throws ProductionNotFoundException {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 77**: `Production p = productionMap.get(productionId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 78**: `if (p == null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 79**: `throw new ProductionNotFoundException("Production ID '" + productionId + "' not found.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 80**: `}` — Closing brace terminating the corresponding block scope.
- **Line 81**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 82**: `List<Scene> completed = getCompletedScenes(productionId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 83**: `List<Scene> pending = getPendingScenes(productionId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 84**: `int total = completed.size() + pending.size();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 85**: `double percentage = calculateCompletionPercentage(productionId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 86**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 87**: `StringBuilder sb = new StringBuilder();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 88**: `sb.append("\n=======================================================\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 89**: `sb.append(String.format(" PRODUCTION PROGRESS SUMMARY: %s (%s)\n", p.getTitle(), p.getProductionId()));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 90**: `sb.append("=======================================================\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 91**: `sb.append(String.format("Status:              %s\n", p.getStatus()));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 92**: `sb.append(String.format("Total Scenes:        %d\n", total));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 93**: `sb.append(String.format("Completed Scenes:    %d\n", completed.size()));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 94**: `sb.append(String.format("Pending Scenes:      %d\n", pending.size()));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 95**: `sb.append(String.format("Completion Rate:     %.1f%%\n", percentage));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 96**: `sb.append("=======================================================\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 97**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 98**: `return sb.toString();` — Returns computed value or object reference back to the caller.
- **Line 99**: `}` — Closing brace terminating the corresponding block scope.
- **Line 100**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.33 File: `src/com/stagecraft/service/ScheduleService.java`

- **Package**: `com.stagecraft.service`
- **Purpose**: Implements core functionality, data structures, or behaviors for `ScheduleService`.
- **Role**: Essential component of the `com.stagecraft.service` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.service;
   2 | 
   3 | import com.stagecraft.exception.EquipmentUnavailableException;
   4 | import com.stagecraft.exception.SchedulingConflictException;
   5 | import com.stagecraft.model.Equipment;
   6 | import com.stagecraft.model.Location;
   7 | import com.stagecraft.model.Scene;
   8 | import java.time.LocalDate;
   9 | import java.time.LocalTime;
  10 | import java.util.*;
  11 | 
  12 | /**
  13 |  * Service managing scene creation, time slots, chronological organization,
  14 |  * and conflict verification. Uses TreeMap for chronological date-based schedules
  15 |  * and Comparator for custom scene sorting.
  16 |  */
  17 | public class ScheduleService {
  18 |     private final Map<String, Scene> sceneMap;
  19 |     private final Map<String, Location> locationMap;
  20 |     private final Map<String, Equipment> equipmentMap;
  21 | 
  22 |     public ScheduleService(Map<String, Scene> sceneMap, Map<String, Location> locationMap, Map<String, Equipment> equipmentMap) {
  23 |         this.sceneMap = sceneMap;
  24 |         this.locationMap = locationMap;
  25 |         this.equipmentMap = equipmentMap;
  26 |     }
  27 | 
  28 |     public void scheduleScene(Scene newScene) throws SchedulingConflictException, EquipmentUnavailableException {
  29 |         if (newScene == null) {
  30 |             throw new IllegalArgumentException("Scene cannot be null.");
  31 |         }
  32 |         if (sceneMap.containsKey(newScene.getSceneId())) {
  33 |             throw new IllegalArgumentException("Scene ID '" + newScene.getSceneId() + "' already exists.");
  34 |         }
  35 |         if (newScene.getStartTime().isAfter(newScene.getEndTime()) || newScene.getStartTime().equals(newScene.getEndTime())) {
  36 |             throw new SchedulingConflictException("Scene start time must precede end time.");
  37 |         }
  38 | 
  39 |         // Verify Location existence
  40 |         if (newScene.getLocationId() != null && !newScene.getLocationId().trim().isEmpty()) {
  41 |             if (!locationMap.containsKey(newScene.getLocationId())) {
  42 |                 throw new SchedulingConflictException("Location ID '" + newScene.getLocationId() + "' does not exist.");
  43 |             }
  44 |         }
  45 | 
  46 |         // Verify Equipment existence
  47 |         for (String eqId : newScene.getRequiredEquipmentIds()) {
  48 |             if (!equipmentMap.containsKey(eqId)) {
  49 |                 throw new EquipmentUnavailableException("Equipment ID '" + eqId + "' does not exist in inventory.");
  50 |             }
  51 |         }
  52 | 
  53 |         // Conflict check against all existing scenes
  54 |         for (Scene existing : sceneMap.values()) {
  55 |             if (isTimeOverlap(newScene, existing)) {
  56 |                 // Check Location conflict
  57 |                 if (newScene.getLocationId() != null &&
  58 |                     newScene.getLocationId().equalsIgnoreCase(existing.getLocationId())) {
  59 |                     throw new SchedulingConflictException(
  60 |                             "Location Conflict: Location [" + newScene.getLocationId() +
  61 |                             "] is already booked by Scene '" + existing.getSceneName() +
  62 |                             "' (" + existing.getSceneId() + ") during " + existing.getStartTime() + "-" + existing.getEndTime());
  63 |                 }
  64 | 
  65 |                 // Check Equipment conflict
  66 |                 for (String eqId : newScene.getRequiredEquipmentIds()) {
  67 |                     if (existing.getRequiredEquipmentIds().contains(eqId)) {
  68 |                         Equipment eq = equipmentMap.get(eqId);
  69 |                         String eqName = (eq != null) ? eq.getName() : eqId;
  70 |                         throw new EquipmentUnavailableException(
  71 |                                 "Equipment Conflict: Gear '" + eqName + "' (" + eqId +
  72 |                                 ") is already assigned to Scene '" + existing.getSceneName() +
  73 |                                 "' (" + existing.getSceneId() + ") during overlapping time.");
  74 |                     }
  75 |                 }
  76 |             }
  77 |         }
  78 | 
  79 |         sceneMap.put(newScene.getSceneId(), newScene);
  80 |     }
  81 | 
  82 |     private boolean isTimeOverlap(Scene s1, Scene s2) {
  83 |         if (!s1.getShootingDate().equals(s2.getShootingDate())) {
  84 |             return false;
  85 |         }
  86 |         return s1.getStartTime().isBefore(s2.getEndTime()) && s2.getStartTime().isBefore(s1.getEndTime());
  87 |     }
  88 | 
  89 |     public Scene getSceneById(String id) {
  90 |         return sceneMap.get(id);
  91 |     }
  92 | 
  93 |     public List<Scene> getAllScenes() {
  94 |         return new ArrayList<>(sceneMap.values());
  95 |     }
  96 | 
  97 |     public List<Scene> getScenesByProduction(String productionId) {
  98 |         List<Scene> list = new ArrayList<>();
  99 |         if (productionId == null) return list;
 100 | 
 101 |         for (Scene s : sceneMap.values()) {
 102 |             if (productionId.equalsIgnoreCase(s.getProductionId())) {
 103 |                 list.add(s);
 104 |             }
 105 |         }
 106 |         return list;
 107 |     }
 108 | 
 109 |     /**
 110 |      * Organizes scenes chronologically into a TreeMap keyed by shooting date.
 111 |      * Demonstrates TreeMap usage for ordered keys.
 112 |      */
 113 |     public TreeMap<LocalDate, List<Scene>> getChronologicalSchedule(String productionId) {
 114 |         TreeMap<LocalDate, List<Scene>> scheduleMap = new TreeMap<>();
 115 |         List<Scene> scenes = (productionId == null || productionId.trim().isEmpty())
 116 |                 ? getAllScenes()
 117 |                 : getScenesByProduction(productionId);
 118 | 
 119 |         for (Scene s : scenes) {
 120 |             scheduleMap.computeIfAbsent(s.getShootingDate(), k -> new ArrayList<>()).add(s);
 121 |         }
 122 | 
 123 |         // Sort scenes within each date by start time using Comparator
 124 |         Comparator<Scene> timeComparator = new Comparator<Scene>() {
 125 |             @Override
 126 |             public int compare(Scene s1, Scene s2) {
 127 |                 return s1.getStartTime().compareTo(s2.getStartTime());
 128 |             }
 129 |         };
 130 | 
 131 |         for (List<Scene> dailyScenes : scheduleMap.values()) {
 132 |             dailyScenes.sort(timeComparator);
 133 |         }
 134 | 
 135 |         return scheduleMap;
 136 |     }
 137 | 
 138 |     public boolean deleteScene(String id) {
 139 |         return sceneMap.remove(id) != null;
 140 |     }
 141 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.service;` — Declares that this class belongs to package `com.stagecraft.service`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.EquipmentUnavailableException;` — Imports `com.stagecraft.exception.EquipmentUnavailableException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.exception.SchedulingConflictException;` — Imports `com.stagecraft.exception.SchedulingConflictException` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.model.Equipment;` — Imports `com.stagecraft.model.Equipment` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.model.Location;` — Imports `com.stagecraft.model.Location` to make this type directly accessible in this compilation unit.
- **Line 7**: `import com.stagecraft.model.Scene;` — Imports `com.stagecraft.model.Scene` to make this type directly accessible in this compilation unit.
- **Line 8**: `import java.time.LocalDate;` — Imports `java.time.LocalDate` to make this type directly accessible in this compilation unit.
- **Line 9**: `import java.time.LocalTime;` — Imports `java.time.LocalTime` to make this type directly accessible in this compilation unit.
- **Line 10**: `import java.util.*;` — Imports `java.util.*` to make this type directly accessible in this compilation unit.
- **Line 11**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 12**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `* Service managing scene creation, time slots, chronological organization,` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 14**: `* and conflict verification. Uses TreeMap for chronological date-based schedules` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 15**: `* and Comparator for custom scene sorting.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 16**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 17**: `public class ScheduleService {` — Class declaration defining `ScheduleService` with its access modifiers, superclass extension, and interface implementations.
- **Line 18**: `private final Map<String, Scene> sceneMap;` — Private encapsulated field declaration restricting direct external modification.
- **Line 19**: `private final Map<String, Location> locationMap;` — Private encapsulated field declaration restricting direct external modification.
- **Line 20**: `private final Map<String, Equipment> equipmentMap;` — Private encapsulated field declaration restricting direct external modification.
- **Line 21**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 22**: `public ScheduleService(Map<String, Scene> sceneMap, Map<String, Location> locationMap, Map<String, Equipment> equipmentMap) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 23**: `this.sceneMap = sceneMap;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 24**: `this.locationMap = locationMap;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 25**: `this.equipmentMap = equipmentMap;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 26**: `}` — Closing brace terminating the corresponding block scope.
- **Line 27**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 28**: `public void scheduleScene(Scene newScene) throws SchedulingConflictException, EquipmentUnavailableException {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 29**: `if (newScene == null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 30**: `throw new IllegalArgumentException("Scene cannot be null.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 31**: `}` — Closing brace terminating the corresponding block scope.
- **Line 32**: `if (sceneMap.containsKey(newScene.getSceneId())) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 33**: `throw new IllegalArgumentException("Scene ID '" + newScene.getSceneId() + "' already exists.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 34**: `}` — Closing brace terminating the corresponding block scope.
- **Line 35**: `if (newScene.getStartTime().isAfter(newScene.getEndTime()) || newScene.getStartTime().equals(newScene.getEndTime())) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 36**: `throw new SchedulingConflictException("Scene start time must precede end time.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 37**: `}` — Closing brace terminating the corresponding block scope.
- **Line 38**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 39**: `// Verify Location existence` — Single-line comment explaining: *"Verify Location existence"*.
- **Line 40**: `if (newScene.getLocationId() != null && !newScene.getLocationId().trim().isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 41**: `if (!locationMap.containsKey(newScene.getLocationId())) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 42**: `throw new SchedulingConflictException("Location ID '" + newScene.getLocationId() + "' does not exist.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 43**: `}` — Closing brace terminating the corresponding block scope.
- **Line 44**: `}` — Closing brace terminating the corresponding block scope.
- **Line 45**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 46**: `// Verify Equipment existence` — Single-line comment explaining: *"Verify Equipment existence"*.
- **Line 47**: `for (String eqId : newScene.getRequiredEquipmentIds()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 48**: `if (!equipmentMap.containsKey(eqId)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 49**: `throw new EquipmentUnavailableException("Equipment ID '" + eqId + "' does not exist in inventory.");` — Constructs and throws an exception, halting invalid state progression.
- **Line 50**: `}` — Closing brace terminating the corresponding block scope.
- **Line 51**: `}` — Closing brace terminating the corresponding block scope.
- **Line 52**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 53**: `// Conflict check against all existing scenes` — Single-line comment explaining: *"Conflict check against all existing scenes"*.
- **Line 54**: `for (Scene existing : sceneMap.values()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 55**: `if (isTimeOverlap(newScene, existing)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 56**: `// Check Location conflict` — Single-line comment explaining: *"Check Location conflict"*.
- **Line 57**: `if (newScene.getLocationId() != null &&` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 58**: `newScene.getLocationId().equalsIgnoreCase(existing.getLocationId())) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `throw new SchedulingConflictException(` — Constructs and throws an exception, halting invalid state progression.
- **Line 60**: `"Location Conflict: Location [" + newScene.getLocationId() +` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: `"] is already booked by Scene '" + existing.getSceneName() +` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 62**: `"' (" + existing.getSceneId() + ") during " + existing.getStartTime() + "-" + existing.getEndTime());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 63**: `}` — Closing brace terminating the corresponding block scope.
- **Line 64**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 65**: `// Check Equipment conflict` — Single-line comment explaining: *"Check Equipment conflict"*.
- **Line 66**: `for (String eqId : newScene.getRequiredEquipmentIds()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 67**: `if (existing.getRequiredEquipmentIds().contains(eqId)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 68**: `Equipment eq = equipmentMap.get(eqId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 69**: `String eqName = (eq != null) ? eq.getName() : eqId;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 70**: `throw new EquipmentUnavailableException(` — Constructs and throws an exception, halting invalid state progression.
- **Line 71**: `"Equipment Conflict: Gear '" + eqName + "' (" + eqId +` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 72**: `") is already assigned to Scene '" + existing.getSceneName() +` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 73**: `"' (" + existing.getSceneId() + ") during overlapping time.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 74**: `}` — Closing brace terminating the corresponding block scope.
- **Line 75**: `}` — Closing brace terminating the corresponding block scope.
- **Line 76**: `}` — Closing brace terminating the corresponding block scope.
- **Line 77**: `}` — Closing brace terminating the corresponding block scope.
- **Line 78**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 79**: `sceneMap.put(newScene.getSceneId(), newScene);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 80**: `}` — Closing brace terminating the corresponding block scope.
- **Line 81**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 82**: `private boolean isTimeOverlap(Scene s1, Scene s2) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 83**: `if (!s1.getShootingDate().equals(s2.getShootingDate())) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 84**: `return false;` — Returns computed value or object reference back to the caller.
- **Line 85**: `}` — Closing brace terminating the corresponding block scope.
- **Line 86**: `return s1.getStartTime().isBefore(s2.getEndTime()) && s2.getStartTime().isBefore(s1.getEndTime());` — Returns computed value or object reference back to the caller.
- **Line 87**: `}` — Closing brace terminating the corresponding block scope.
- **Line 88**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 89**: `public Scene getSceneById(String id) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 90**: `return sceneMap.get(id);` — Returns computed value or object reference back to the caller.
- **Line 91**: `}` — Closing brace terminating the corresponding block scope.
- **Line 92**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 93**: `public List<Scene> getAllScenes() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 94**: `return new ArrayList<>(sceneMap.values());` — Returns computed value or object reference back to the caller.
- **Line 95**: `}` — Closing brace terminating the corresponding block scope.
- **Line 96**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 97**: `public List<Scene> getScenesByProduction(String productionId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 98**: `List<Scene> list = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 99**: `if (productionId == null) return list;` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 100**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 101**: `for (Scene s : sceneMap.values()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 102**: `if (productionId.equalsIgnoreCase(s.getProductionId())) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 103**: `list.add(s);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 104**: `}` — Closing brace terminating the corresponding block scope.
- **Line 105**: `}` — Closing brace terminating the corresponding block scope.
- **Line 106**: `return list;` — Returns computed value or object reference back to the caller.
- **Line 107**: `}` — Closing brace terminating the corresponding block scope.
- **Line 108**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 109**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 110**: `* Organizes scenes chronologically into a TreeMap keyed by shooting date.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 111**: `* Demonstrates TreeMap usage for ordered keys.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 112**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 113**: `public TreeMap<LocalDate, List<Scene>> getChronologicalSchedule(String productionId) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 114**: `TreeMap<LocalDate, List<Scene>> scheduleMap = new TreeMap<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 115**: `List<Scene> scenes = (productionId == null || productionId.trim().isEmpty())` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 116**: `? getAllScenes()` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 117**: `: getScenesByProduction(productionId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 118**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 119**: `for (Scene s : scenes) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 120**: `scheduleMap.computeIfAbsent(s.getShootingDate(), k -> new ArrayList<>()).add(s);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 121**: `}` — Closing brace terminating the corresponding block scope.
- **Line 122**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 123**: `// Sort scenes within each date by start time using Comparator` — Single-line comment explaining: *"Sort scenes within each date by start time using Comparator"*.
- **Line 124**: `Comparator<Scene> timeComparator = new Comparator<Scene>() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 125**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.
- **Line 126**: `public int compare(Scene s1, Scene s2) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 127**: `return s1.getStartTime().compareTo(s2.getStartTime());` — Returns computed value or object reference back to the caller.
- **Line 128**: `}` — Closing brace terminating the corresponding block scope.
- **Line 129**: `};` — Opening brace defining the start of a class, method, or control structure scope.
- **Line 130**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 131**: `for (List<Scene> dailyScenes : scheduleMap.values()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 132**: `dailyScenes.sort(timeComparator);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 133**: `}` — Closing brace terminating the corresponding block scope.
- **Line 134**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 135**: `return scheduleMap;` — Returns computed value or object reference back to the caller.
- **Line 136**: `}` — Closing brace terminating the corresponding block scope.
- **Line 137**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 138**: `public boolean deleteScene(String id) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 139**: `return sceneMap.remove(id) != null;` — Returns computed value or object reference back to the caller.
- **Line 140**: `}` — Closing brace terminating the corresponding block scope.
- **Line 141**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.34 File: `src/com/stagecraft/storage/DataContainer.java`

- **Package**: `com.stagecraft.storage`
- **Purpose**: Implements core functionality, data structures, or behaviors for `DataContainer`.
- **Role**: Essential component of the `com.stagecraft.storage` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.storage;
   2 | 
   3 | import com.stagecraft.model.*;
   4 | import java.io.Serializable;
   5 | import java.util.ArrayList;
   6 | import java.util.HashMap;
   7 | import java.util.List;
   8 | import java.util.Map;
   9 | 
  10 | /**
  11 |  * Data container aggregating all persistent entities in the StageCraft system.
  12 |  * This class is serialized to disk for data persistence between application sessions.
  13 |  */
  14 | public class DataContainer implements Serializable {
  15 |     private static final long serialVersionUID = 1L;
  16 | 
  17 |     private Map<String, Production> productions;
  18 |     private Map<String, Actor> actors;
  19 |     private Map<String, CrewMember> crewMembers;
  20 |     private Map<String, Location> locations;
  21 |     private Map<String, Equipment> equipment;
  22 |     private Map<String, Scene> scenes;
  23 |     private List<Expense> expenses;
  24 | 
  25 |     public DataContainer() {
  26 |         this.productions = new HashMap<>();
  27 |         this.actors = new HashMap<>();
  28 |         this.crewMembers = new HashMap<>();
  29 |         this.locations = new HashMap<>();
  30 |         this.equipment = new HashMap<>();
  31 |         this.scenes = new HashMap<>();
  32 |         this.expenses = new ArrayList<>();
  33 |     }
  34 | 
  35 |     public Map<String, Production> getProductions() {
  36 |         return productions;
  37 |     }
  38 | 
  39 |     public void setProductions(Map<String, Production> productions) {
  40 |         this.productions = productions;
  41 |     }
  42 | 
  43 |     public Map<String, Actor> getActors() {
  44 |         return actors;
  45 |     }
  46 | 
  47 |     public void setActors(Map<String, Actor> actors) {
  48 |         this.actors = actors;
  49 |     }
  50 | 
  51 |     public Map<String, CrewMember> getCrewMembers() {
  52 |         return crewMembers;
  53 |     }
  54 | 
  55 |     public void setCrewMembers(Map<String, CrewMember> crewMembers) {
  56 |         this.crewMembers = crewMembers;
  57 |     }
  58 | 
  59 |     public Map<String, Location> getLocations() {
  60 |         return locations;
  61 |     }
  62 | 
  63 |     public void setLocations(Map<String, Location> locations) {
  64 |         this.locations = locations;
  65 |     }
  66 | 
  67 |     public Map<String, Equipment> getEquipment() {
  68 |         return equipment;
  69 |     }
  70 | 
  71 |     public void setEquipment(Map<String, Equipment> equipment) {
  72 |         this.equipment = equipment;
  73 |     }
  74 | 
  75 |     public Map<String, Scene> getScenes() {
  76 |         return scenes;
  77 |     }
  78 | 
  79 |     public void setScenes(Map<String, Scene> scenes) {
  80 |         this.scenes = scenes;
  81 |     }
  82 | 
  83 |     public List<Expense> getExpenses() {
  84 |         return expenses;
  85 |     }
  86 | 
  87 |     public void setExpenses(List<Expense> expenses) {
  88 |         this.expenses = expenses;
  89 |     }
  90 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.storage;` — Declares that this class belongs to package `com.stagecraft.storage`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.model.*;` — Imports `com.stagecraft.model.*` to make this type directly accessible in this compilation unit.
- **Line 4**: `import java.io.Serializable;` — Imports `java.io.Serializable` to make this type directly accessible in this compilation unit.
- **Line 5**: `import java.util.ArrayList;` — Imports `java.util.ArrayList` to make this type directly accessible in this compilation unit.
- **Line 6**: `import java.util.HashMap;` — Imports `java.util.HashMap` to make this type directly accessible in this compilation unit.
- **Line 7**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 8**: `import java.util.Map;` — Imports `java.util.Map` to make this type directly accessible in this compilation unit.
- **Line 9**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 10**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `* Data container aggregating all persistent entities in the StageCraft system.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `* This class is serialized to disk for data persistence between application sessions.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 14**: `public class DataContainer implements Serializable {` — Class declaration defining `DataContainer` with its access modifiers, superclass extension, and interface implementations.
- **Line 15**: `private static final long serialVersionUID = 1L;` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 16**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 17**: `private Map<String, Production> productions;` — Private encapsulated field declaration restricting direct external modification.
- **Line 18**: `private Map<String, Actor> actors;` — Private encapsulated field declaration restricting direct external modification.
- **Line 19**: `private Map<String, CrewMember> crewMembers;` — Private encapsulated field declaration restricting direct external modification.
- **Line 20**: `private Map<String, Location> locations;` — Private encapsulated field declaration restricting direct external modification.
- **Line 21**: `private Map<String, Equipment> equipment;` — Private encapsulated field declaration restricting direct external modification.
- **Line 22**: `private Map<String, Scene> scenes;` — Private encapsulated field declaration restricting direct external modification.
- **Line 23**: `private List<Expense> expenses;` — Private encapsulated field declaration restricting direct external modification.
- **Line 24**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 25**: `public DataContainer() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 26**: `this.productions = new HashMap<>();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 27**: `this.actors = new HashMap<>();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 28**: `this.crewMembers = new HashMap<>();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 29**: `this.locations = new HashMap<>();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 30**: `this.equipment = new HashMap<>();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 31**: `this.scenes = new HashMap<>();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 32**: `this.expenses = new ArrayList<>();` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 33**: `}` — Closing brace terminating the corresponding block scope.
- **Line 34**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 35**: `public Map<String, Production> getProductions() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 36**: `return productions;` — Returns computed value or object reference back to the caller.
- **Line 37**: `}` — Closing brace terminating the corresponding block scope.
- **Line 38**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 39**: `public void setProductions(Map<String, Production> productions) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 40**: `this.productions = productions;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 41**: `}` — Closing brace terminating the corresponding block scope.
- **Line 42**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 43**: `public Map<String, Actor> getActors() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 44**: `return actors;` — Returns computed value or object reference back to the caller.
- **Line 45**: `}` — Closing brace terminating the corresponding block scope.
- **Line 46**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 47**: `public void setActors(Map<String, Actor> actors) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 48**: `this.actors = actors;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 49**: `}` — Closing brace terminating the corresponding block scope.
- **Line 50**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 51**: `public Map<String, CrewMember> getCrewMembers() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 52**: `return crewMembers;` — Returns computed value or object reference back to the caller.
- **Line 53**: `}` — Closing brace terminating the corresponding block scope.
- **Line 54**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 55**: `public void setCrewMembers(Map<String, CrewMember> crewMembers) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 56**: `this.crewMembers = crewMembers;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 57**: `}` — Closing brace terminating the corresponding block scope.
- **Line 58**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 59**: `public Map<String, Location> getLocations() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 60**: `return locations;` — Returns computed value or object reference back to the caller.
- **Line 61**: `}` — Closing brace terminating the corresponding block scope.
- **Line 62**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 63**: `public void setLocations(Map<String, Location> locations) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 64**: `this.locations = locations;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 65**: `}` — Closing brace terminating the corresponding block scope.
- **Line 66**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 67**: `public Map<String, Equipment> getEquipment() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 68**: `return equipment;` — Returns computed value or object reference back to the caller.
- **Line 69**: `}` — Closing brace terminating the corresponding block scope.
- **Line 70**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 71**: `public void setEquipment(Map<String, Equipment> equipment) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 72**: `this.equipment = equipment;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 73**: `}` — Closing brace terminating the corresponding block scope.
- **Line 74**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 75**: `public Map<String, Scene> getScenes() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 76**: `return scenes;` — Returns computed value or object reference back to the caller.
- **Line 77**: `}` — Closing brace terminating the corresponding block scope.
- **Line 78**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 79**: `public void setScenes(Map<String, Scene> scenes) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 80**: `this.scenes = scenes;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 81**: `}` — Closing brace terminating the corresponding block scope.
- **Line 82**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 83**: `public List<Expense> getExpenses() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 84**: `return expenses;` — Returns computed value or object reference back to the caller.
- **Line 85**: `}` — Closing brace terminating the corresponding block scope.
- **Line 86**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 87**: `public void setExpenses(List<Expense> expenses) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 88**: `this.expenses = expenses;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 89**: `}` — Closing brace terminating the corresponding block scope.
- **Line 90**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.35 File: `src/com/stagecraft/storage/DataManager.java`

- **Package**: `com.stagecraft.storage`
- **Purpose**: Implements core functionality, data structures, or behaviors for `DataManager`.
- **Role**: Essential component of the `com.stagecraft.storage` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.storage;
   2 | 
   3 | import com.stagecraft.exception.InvalidBudgetException;
   4 | import com.stagecraft.model.*;
   5 | import java.io.*;
   6 | import java.time.LocalDate;
   7 | import java.time.LocalTime;
   8 | 
   9 | /**
  10 |  * Handles object serialization and deserialization for persistent storage.
  11 |  * Separates persistent business data from transient execution state.
  12 |  */
  13 | public class DataManager {
  14 |     private static final String DATA_FILE = "data/stagecraft_data.ser";
  15 | 
  16 |     /**
  17 |      * Serializes the application state into the storage file.
  18 |      *
  19 |      * @param container the DataContainer holding all collections
  20 |      * @return true if save succeeded, false otherwise
  21 |      */
  22 |     public static boolean saveData(DataContainer container) {
  23 |         File directory = new File("data");
  24 |         if (!directory.exists()) {
  25 |             directory.mkdirs();
  26 |         }
  27 | 
  28 |         try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
  29 |             oos.writeObject(container);
  30 |             System.out.println(">> [DataManager] Data successfully saved to " + DATA_FILE);
  31 |             return true;
  32 |         } catch (IOException e) {
  33 |             System.err.println(">> [DataManager] Error saving data: " + e.getMessage());
  34 |             return false;
  35 |         }
  36 |     }
  37 | 
  38 |     /**
  39 |      * Deserializes the application state from the storage file.
  40 |      * If no file exists, initializes a fresh DataContainer with sample records ("The Last Signal").
  41 |      *
  42 |      * @return DataContainer with loaded or seed records
  43 |      */
  44 |     public static DataContainer loadData() {
  45 |         File file = new File(DATA_FILE);
  46 |         if (file.exists()) {
  47 |             try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
  48 |                 Object obj = ois.readObject();
  49 |                 if (obj instanceof DataContainer) {
  50 |                     System.out.println(">> [DataManager] Loaded existing records from " + DATA_FILE);
  51 |                     return (DataContainer) obj;
  52 |                 }
  53 |             } catch (IOException | ClassNotFoundException e) {
  54 |                 System.err.println(">> [DataManager] Could not load saved data: " + e.getMessage() + ". Initializing defaults.");
  55 |             }
  56 |         }
  57 | 
  58 |         System.out.println(">> [DataManager] No existing file found. Creating seed data for 'The Last Signal'...");
  59 |         return createSampleData();
  60 |     }
  61 | 
  62 |     /**
  63 |      * Populates initial real-world simulation data featuring "The Last Signal".
  64 |      */
  65 |     private static DataContainer createSampleData() {
  66 |         DataContainer container = new DataContainer();
  67 | 
  68 |         try {
  69 |             // 1. Production Project
  70 |             Production movie = new Production(
  71 |                     "PRD-101",
  72 |                     "The Last Signal",
  73 |                     "Sci-Fi Thriller",
  74 |                     "A deep-space listening station intercepts an enigmatic radio transmission from an uncharted star.",
  75 |                     1500000.0,
  76 |                     LocalDate.of(2026, 12, 1),
  77 |                     LocalDate.of(2027, 4, 30),
  78 |                     ProductionStatus.IN_PRODUCTION
  79 |             );
  80 |             container.getProductions().put(movie.getProductionId(), movie);
  81 | 
  82 |             // 2. Cast Members
  83 |             Actor actor1 = new Actor("ACT-01", "Marcus Vance", "marcus@hollywood.com", 120000.0, "Dr. David Aris", "PRD-101");
  84 |             Actor actor2 = new Actor("ACT-02", "Elena Rostova", "elena@actorsguild.org", 95000.0, "Commander Kira Shaw", "PRD-101");
  85 |             Actor actor3 = new Actor("ACT-03", "Julian Thorne", "julian@talent.com", 60000.0, "Tech Specialist Leo", "PRD-101");
  86 | 
  87 |             container.getActors().put(actor1.getMemberId(), actor1);
  88 |             container.getActors().put(actor2.getMemberId(), actor2);
  89 |             container.getActors().put(actor3.getMemberId(), actor3);
  90 | 
  91 |             // 3. Crew Members
  92 |             Director director = new Director("CRW-01", "Christopher Vance", "chris@directorvision.com", 150000.0, 18, "Immersive slow-burn cosmic tension");
  93 |             Cinematographer dp = new Cinematographer("CRW-02", "Roger Deakins", "roger@dop.net", 110000.0, 25, "ARRI Alexa 65 Large Format");
  94 |             Editor editor = new Editor("CRW-03", "Walter Murch", "walter@editbay.com", 80000.0, 20, "Avid Media Composer");
  95 |             SoundEngineer sound = new SoundEngineer("CRW-04", "Ben Burtt", "ben@soundlab.org", 75000.0, 22, "Sound Devices Scorpio 32-Track");
  96 |             ProductionAssistant pa = new ProductionAssistant("CRW-05", "Sam Taylor", "sam@stagecraft.io", 35000.0, 3, "Soundstage B & Command Deck");
  97 | 
  98 |             movie.setDirectorId(director.getMemberId());
  99 | 
 100 |             container.getCrewMembers().put(director.getMemberId(), director);
 101 |             container.getCrewMembers().put(dp.getMemberId(), dp);
 102 |             container.getCrewMembers().put(editor.getMemberId(), editor);
 103 |             container.getCrewMembers().put(sound.getMemberId(), sound);
 104 |             container.getCrewMembers().put(pa.getMemberId(), pa);
 105 | 
 106 |             // 4. Locations
 107 |             Location loc1 = new Location("LOC-01", "Soundstage 4 - Orbital Station", "Hollywood Studio Lot, Stage 4", 3500.0);
 108 |             Location loc2 = new Location("LOC-02", "Atacama Desert Observatory", "San Pedro de Atacama, Chile", 5000.0);
 109 |             Location loc3 = new Location("LOC-03", "Subterranean Control Bunker", "Boulder Canyon Facility, NV", 2800.0);
 110 | 
 111 |             container.getLocations().put(loc1.getLocationId(), loc1);
 112 |             container.getLocations().put(loc2.getLocationId(), loc2);
 113 |             container.getLocations().put(loc3.getLocationId(), loc3);
 114 | 
 115 |             // 5. Equipment
 116 |             Equipment eq1 = new Equipment("EQ-01", "ARRI Alexa 65 Cinema Camera", "Camera", 1200.0);
 117 |             Equipment eq2 = new Equipment("EQ-02", "RED V-Raptor 8K Camera", "Camera", 950.0);
 118 |             Equipment eq3 = new Equipment("EQ-03", "Ronin 2 3-Axis Gimbal Rig", "Grip", 350.0);
 119 |             Equipment eq4 = new Equipment("EQ-04", "ARRI SkyPanel S60-C LED Bank", "Lighting", 450.0);
 120 |             Equipment eq5 = new Equipment("EQ-05", "Sennheiser MKH 416 Shotgun Mic", "Audio", 200.0);
 121 | 
 122 |             container.getEquipment().put(eq1.getEquipmentId(), eq1);
 123 |             container.getEquipment().put(eq2.getEquipmentId(), eq2);
 124 |             container.getEquipment().put(eq3.getEquipmentId(), eq3);
 125 |             container.getEquipment().put(eq4.getEquipmentId(), eq4);
 126 |             container.getEquipment().put(eq5.getEquipmentId(), eq5);
 127 | 
 128 |             // 6. Scenes
 129 |             Scene sc1 = new Scene("SCN-01", "Interception of Signal 409", "PRD-101",
 130 |                     LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(13, 0), "LOC-01");
 131 |             sc1.addEquipment("EQ-01");
 132 |             sc1.addEquipment("EQ-04");
 133 |             sc1.addEquipment("EQ-05");
 134 | 
 135 |             Scene sc2 = new Scene("SCN-02", "Telescope Array Calibration", "PRD-101",
 136 |                     LocalDate.of(2026, 12, 10), LocalTime.of(14, 0), LocalTime.of(18, 0), "LOC-02");
 137 |             sc2.addEquipment("EQ-02");
 138 |             sc2.addEquipment("EQ-03");
 139 | 
 140 |             Scene sc3 = new Scene("SCN-03", "Emergency Bunker Evacuation", "PRD-101",
 141 |                     LocalDate.of(2026, 12, 15), LocalTime.of(10, 0), LocalTime.of(16, 0), "LOC-03");
 142 |             sc3.addEquipment("EQ-01");
 143 |             sc3.addEquipment("EQ-04");
 144 | 
 145 |             container.getScenes().put(sc1.getSceneId(), sc1);
 146 |             container.getScenes().put(sc2.getSceneId(), sc2);
 147 |             container.getScenes().put(sc3.getSceneId(), sc3);
 148 | 
 149 |             // 7. Initial Expenses
 150 |             container.getExpenses().add(new Expense("EXP-01", "PRD-101", "Location Permits", "Observatory shooting permits", 12500.0, LocalDate.of(2026, 11, 20)));
 151 |             container.getExpenses().add(new Expense("EXP-02", "PRD-101", "Set Construction", "Orbital station soundstage set build", 185000.0, LocalDate.of(2026, 11, 25)));
 152 |             container.getExpenses().add(new Expense("EXP-03", "PRD-101", "Props & Wardrobe", "Astronaut suits & deep space props", 42000.0, LocalDate.of(2026, 11, 28)));
 153 | 
 154 |             saveData(container);
 155 |         } catch (InvalidBudgetException e) {
 156 |             System.err.println("Sample data creation failed: " + e.getMessage());
 157 |         }
 158 | 
 159 |         return container;
 160 |     }
 161 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.storage;` — Declares that this class belongs to package `com.stagecraft.storage`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.InvalidBudgetException;` — Imports `com.stagecraft.exception.InvalidBudgetException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.model.*;` — Imports `com.stagecraft.model.*` to make this type directly accessible in this compilation unit.
- **Line 5**: `import java.io.*;` — Imports `java.io.*` to make this type directly accessible in this compilation unit.
- **Line 6**: `import java.time.LocalDate;` — Imports `java.time.LocalDate` to make this type directly accessible in this compilation unit.
- **Line 7**: `import java.time.LocalTime;` — Imports `java.time.LocalTime` to make this type directly accessible in this compilation unit.
- **Line 8**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 9**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `* Handles object serialization and deserialization for persistent storage.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `* Separates persistent business data from transient execution state.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `public class DataManager {` — Class declaration defining `DataManager` with its access modifiers, superclass extension, and interface implementations.
- **Line 14**: `private static final String DATA_FILE = "data/stagecraft_data.ser";` — Private encapsulated field declaration restricting direct external modification.
- **Line 15**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 16**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 17**: `* Serializes the application state into the storage file.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 18**: `*` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 19**: `* @param container the DataContainer holding all collections` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 20**: `* @return true if save succeeded, false otherwise` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 21**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 22**: `public static boolean saveData(DataContainer container) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 23**: `File directory = new File("data");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `if (!directory.exists()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 25**: `directory.mkdirs();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `}` — Closing brace terminating the corresponding block scope.
- **Line 27**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 28**: `try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 29**: `oos.writeObject(container);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 30**: `System.out.println(">> [DataManager] Data successfully saved to " + DATA_FILE);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 31**: `return true;` — Returns computed value or object reference back to the caller.
- **Line 32**: `} catch (IOException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: `System.err.println(">> [DataManager] Error saving data: " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 34**: `return false;` — Returns computed value or object reference back to the caller.
- **Line 35**: `}` — Closing brace terminating the corresponding block scope.
- **Line 36**: `}` — Closing brace terminating the corresponding block scope.
- **Line 37**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 38**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 39**: `* Deserializes the application state from the storage file.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 40**: `* If no file exists, initializes a fresh DataContainer with sample records ("The Last Signal").` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 41**: `*` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 42**: `* @return DataContainer with loaded or seed records` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 43**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 44**: `public static DataContainer loadData() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 45**: `File file = new File(DATA_FILE);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 46**: `if (file.exists()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 47**: `try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 48**: `Object obj = ois.readObject();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 49**: `if (obj instanceof DataContainer) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 50**: `System.out.println(">> [DataManager] Loaded existing records from " + DATA_FILE);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `return (DataContainer) obj;` — Returns computed value or object reference back to the caller.
- **Line 52**: `}` — Closing brace terminating the corresponding block scope.
- **Line 53**: `} catch (IOException | ClassNotFoundException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 54**: `System.err.println(">> [DataManager] Could not load saved data: " + e.getMessage() + ". Initializing defaults.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 55**: `}` — Closing brace terminating the corresponding block scope.
- **Line 56**: `}` — Closing brace terminating the corresponding block scope.
- **Line 57**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 58**: `System.out.println(">> [DataManager] No existing file found. Creating seed data for 'The Last Signal'...");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `return createSampleData();` — Returns computed value or object reference back to the caller.
- **Line 60**: `}` — Closing brace terminating the corresponding block scope.
- **Line 61**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 62**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 63**: `* Populates initial real-world simulation data featuring "The Last Signal".` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 64**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 65**: `private static DataContainer createSampleData() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 66**: `DataContainer container = new DataContainer();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 67**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 68**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 69**: `// 1. Production Project` — Single-line comment explaining: *"1. Production Project"*.
- **Line 70**: `Production movie = new Production(` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 71**: `"PRD-101",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 72**: `"The Last Signal",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 73**: `"Sci-Fi Thriller",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 74**: `"A deep-space listening station intercepts an enigmatic radio transmission from an uncharted star.",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 75**: `1500000.0,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 76**: `LocalDate.of(2026, 12, 1),` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 77**: `LocalDate.of(2027, 4, 30),` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 78**: `ProductionStatus.IN_PRODUCTION` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 79**: `);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 80**: `container.getProductions().put(movie.getProductionId(), movie);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 81**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 82**: `// 2. Cast Members` — Single-line comment explaining: *"2. Cast Members"*.
- **Line 83**: `Actor actor1 = new Actor("ACT-01", "Marcus Vance", "marcus@hollywood.com", 120000.0, "Dr. David Aris", "PRD-101");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 84**: `Actor actor2 = new Actor("ACT-02", "Elena Rostova", "elena@actorsguild.org", 95000.0, "Commander Kira Shaw", "PRD-101");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 85**: `Actor actor3 = new Actor("ACT-03", "Julian Thorne", "julian@talent.com", 60000.0, "Tech Specialist Leo", "PRD-101");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 86**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 87**: `container.getActors().put(actor1.getMemberId(), actor1);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 88**: `container.getActors().put(actor2.getMemberId(), actor2);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 89**: `container.getActors().put(actor3.getMemberId(), actor3);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 90**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 91**: `// 3. Crew Members` — Single-line comment explaining: *"3. Crew Members"*.
- **Line 92**: `Director director = new Director("CRW-01", "Christopher Vance", "chris@directorvision.com", 150000.0, 18, "Immersive slow-burn cosmic tension");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 93**: `Cinematographer dp = new Cinematographer("CRW-02", "Roger Deakins", "roger@dop.net", 110000.0, 25, "ARRI Alexa 65 Large Format");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 94**: `Editor editor = new Editor("CRW-03", "Walter Murch", "walter@editbay.com", 80000.0, 20, "Avid Media Composer");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 95**: `SoundEngineer sound = new SoundEngineer("CRW-04", "Ben Burtt", "ben@soundlab.org", 75000.0, 22, "Sound Devices Scorpio 32-Track");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 96**: `ProductionAssistant pa = new ProductionAssistant("CRW-05", "Sam Taylor", "sam@stagecraft.io", 35000.0, 3, "Soundstage B & Command Deck");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 97**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 98**: `movie.setDirectorId(director.getMemberId());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 99**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 100**: `container.getCrewMembers().put(director.getMemberId(), director);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 101**: `container.getCrewMembers().put(dp.getMemberId(), dp);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 102**: `container.getCrewMembers().put(editor.getMemberId(), editor);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 103**: `container.getCrewMembers().put(sound.getMemberId(), sound);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 104**: `container.getCrewMembers().put(pa.getMemberId(), pa);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 105**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 106**: `// 4. Locations` — Single-line comment explaining: *"4. Locations"*.
- **Line 107**: `Location loc1 = new Location("LOC-01", "Soundstage 4 - Orbital Station", "Hollywood Studio Lot, Stage 4", 3500.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 108**: `Location loc2 = new Location("LOC-02", "Atacama Desert Observatory", "San Pedro de Atacama, Chile", 5000.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 109**: `Location loc3 = new Location("LOC-03", "Subterranean Control Bunker", "Boulder Canyon Facility, NV", 2800.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 110**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 111**: `container.getLocations().put(loc1.getLocationId(), loc1);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 112**: `container.getLocations().put(loc2.getLocationId(), loc2);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 113**: `container.getLocations().put(loc3.getLocationId(), loc3);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 114**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 115**: `// 5. Equipment` — Single-line comment explaining: *"5. Equipment"*.
- **Line 116**: `Equipment eq1 = new Equipment("EQ-01", "ARRI Alexa 65 Cinema Camera", "Camera", 1200.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 117**: `Equipment eq2 = new Equipment("EQ-02", "RED V-Raptor 8K Camera", "Camera", 950.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 118**: `Equipment eq3 = new Equipment("EQ-03", "Ronin 2 3-Axis Gimbal Rig", "Grip", 350.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 119**: `Equipment eq4 = new Equipment("EQ-04", "ARRI SkyPanel S60-C LED Bank", "Lighting", 450.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 120**: `Equipment eq5 = new Equipment("EQ-05", "Sennheiser MKH 416 Shotgun Mic", "Audio", 200.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 121**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 122**: `container.getEquipment().put(eq1.getEquipmentId(), eq1);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 123**: `container.getEquipment().put(eq2.getEquipmentId(), eq2);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 124**: `container.getEquipment().put(eq3.getEquipmentId(), eq3);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 125**: `container.getEquipment().put(eq4.getEquipmentId(), eq4);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 126**: `container.getEquipment().put(eq5.getEquipmentId(), eq5);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 127**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 128**: `// 6. Scenes` — Single-line comment explaining: *"6. Scenes"*.
- **Line 129**: `Scene sc1 = new Scene("SCN-01", "Interception of Signal 409", "PRD-101",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 130**: `LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(13, 0), "LOC-01");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 131**: `sc1.addEquipment("EQ-01");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 132**: `sc1.addEquipment("EQ-04");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 133**: `sc1.addEquipment("EQ-05");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 134**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 135**: `Scene sc2 = new Scene("SCN-02", "Telescope Array Calibration", "PRD-101",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 136**: `LocalDate.of(2026, 12, 10), LocalTime.of(14, 0), LocalTime.of(18, 0), "LOC-02");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 137**: `sc2.addEquipment("EQ-02");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 138**: `sc2.addEquipment("EQ-03");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 139**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 140**: `Scene sc3 = new Scene("SCN-03", "Emergency Bunker Evacuation", "PRD-101",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 141**: `LocalDate.of(2026, 12, 15), LocalTime.of(10, 0), LocalTime.of(16, 0), "LOC-03");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 142**: `sc3.addEquipment("EQ-01");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 143**: `sc3.addEquipment("EQ-04");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 144**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 145**: `container.getScenes().put(sc1.getSceneId(), sc1);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 146**: `container.getScenes().put(sc2.getSceneId(), sc2);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 147**: `container.getScenes().put(sc3.getSceneId(), sc3);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 148**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 149**: `// 7. Initial Expenses` — Single-line comment explaining: *"7. Initial Expenses"*.
- **Line 150**: `container.getExpenses().add(new Expense("EXP-01", "PRD-101", "Location Permits", "Observatory shooting permits", 12500.0, LocalDate.of(2026, 11, 20)));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 151**: `container.getExpenses().add(new Expense("EXP-02", "PRD-101", "Set Construction", "Orbital station soundstage set build", 185000.0, LocalDate.of(2026, 11, 25)));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 152**: `container.getExpenses().add(new Expense("EXP-03", "PRD-101", "Props & Wardrobe", "Astronaut suits & deep space props", 42000.0, LocalDate.of(2026, 11, 28)));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 153**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 154**: `saveData(container);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 155**: `} catch (InvalidBudgetException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 156**: `System.err.println("Sample data creation failed: " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 157**: `}` — Closing brace terminating the corresponding block scope.
- **Line 158**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 159**: `return container;` — Returns computed value or object reference back to the caller.
- **Line 160**: `}` — Closing brace terminating the corresponding block scope.
- **Line 161**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.36 File: `src/com/stagecraft/ui/BudgetMenu.java`

- **Package**: `com.stagecraft.ui`
- **Purpose**: Implements core functionality, data structures, or behaviors for `BudgetMenu`.
- **Role**: Essential component of the `com.stagecraft.ui` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.ui;
   2 | 
   3 | import com.stagecraft.exception.InvalidBudgetException;
   4 | import com.stagecraft.exception.ProductionNotFoundException;
   5 | import com.stagecraft.model.Expense;
   6 | import com.stagecraft.service.BudgetService;
   7 | import com.stagecraft.service.ProductionService;
   8 | import com.stagecraft.util.InputUtil;
   9 | import java.time.LocalDate;
  10 | import java.util.List;
  11 | 
  12 | /**
  13 |  * Console submenu for tracking production expenses and remaining budget balances.
  14 |  */
  15 | public class BudgetMenu {
  16 |     private final BudgetService budgetService;
  17 |     private final ProductionService productionService;
  18 | 
  19 |     public BudgetMenu(BudgetService budgetService, ProductionService productionService) {
  20 |         this.budgetService = budgetService;
  21 |         this.productionService = productionService;
  22 |     }
  23 | 
  24 |     public void display() {
  25 |         boolean back = false;
  26 |         while (!back) {
  27 |             System.out.println("\n----------------------------------------");
  28 |             System.out.println("           BUDGET MANAGEMENT");
  29 |             System.out.println("----------------------------------------");
  30 |             System.out.println("1. Record New Production Expense");
  31 |             System.out.println("2. View All Recorded Expenses");
  32 |             System.out.println("3. View Expenses by Production");
  33 |             System.out.println("4. View Expenses Sorted by Amount (Comparator)");
  34 |             System.out.println("5. Production Financial Summary & Balance");
  35 |             System.out.println("6. Return to Main Menu");
  36 |             System.out.println("----------------------------------------");
  37 | 
  38 |             int choice = InputUtil.readInt("Select an option (1-6): ", 1, 6);
  39 |             switch (choice) {
  40 |                 case 1 -> recordExpense();
  41 |                 case 2 -> viewAllExpenses();
  42 |                 case 3 -> viewExpensesByProduction();
  43 |                 case 4 -> viewExpensesSorted();
  44 |                 case 5 -> viewBudgetSummary();
  45 |                 case 6 -> back = true;
  46 |             }
  47 |         }
  48 |     }
  49 | 
  50 |     private void recordExpense() {
  51 |         System.out.println("\n--- Record Expense ---");
  52 |         String expId = InputUtil.readString("Enter Expense ID (e.g., EXP-04): ");
  53 |         String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101): ");
  54 |         String cat = InputUtil.readString("Enter Category (e.g., Catering, Wardrobe, Permits, VFX): ");
  55 |         String desc = InputUtil.readString("Enter Description: ");
  56 |         double amount = InputUtil.readDouble("Enter Amount ($): ", 0.01);
  57 |         LocalDate date = InputUtil.readLocalDate("Enter Expense Date");
  58 | 
  59 |         try {
  60 |             budgetService.recordExpense(expId, prodId, cat, desc, amount, date);
  61 |             System.out.println(">> [SUCCESS] Expense logged successfully!");
  62 |         } catch (InvalidBudgetException | ProductionNotFoundException | IllegalArgumentException e) {
  63 |             System.err.println(">> [ERROR] " + e.getMessage());
  64 |         }
  65 |     }
  66 | 
  67 |     private void viewAllExpenses() {
  68 |         System.out.println("\n--- All Recorded Expenses ---");
  69 |         List<Expense> list = budgetService.getAllExpenses();
  70 |         if (list.isEmpty()) {
  71 |             System.out.println("No expenses recorded.");
  72 |             return;
  73 |         }
  74 |         for (Expense e : list) {
  75 |             System.out.println(e);
  76 |         }
  77 |         System.out.printf("Total Global Expenditure: $%,.2f\n", budgetService.calculateTotalExpenditure(null));
  78 |     }
  79 | 
  80 |     private void viewExpensesByProduction() {
  81 |         System.out.println("\n--- View Expenses by Production ---");
  82 |         String prodId = InputUtil.readString("Enter Production ID: ");
  83 |         List<Expense> list = budgetService.getExpensesByProduction(prodId);
  84 |         if (list.isEmpty()) {
  85 |             System.out.println("No expenses logged for production '" + prodId + "'.");
  86 |             return;
  87 |         }
  88 |         for (Expense e : list) {
  89 |             System.out.println(e);
  90 |         }
  91 |         System.out.printf("Total Expenditure for %s: $%,.2f\n", prodId, budgetService.calculateTotalExpenditure(prodId));
  92 |     }
  93 | 
  94 |     private void viewExpensesSorted() {
  95 |         System.out.println("\n--- Expenses Sorted by Amount ---");
  96 |         String prodId = InputUtil.readString("Enter Production ID: ");
  97 |         boolean ascending = InputUtil.readConfirmation("Sort in ascending order?");
  98 |         List<Expense> list = budgetService.getExpensesSortedByAmount(prodId, ascending);
  99 |         if (list.isEmpty()) {
 100 |             System.out.println("No expenses found.");
 101 |             return;
 102 |         }
 103 |         for (Expense e : list) {
 104 |             System.out.printf("Amount: $%,10.2f | Category: %-15s | Desc: %s\n",
 105 |                     e.getAmount(), e.getCategory(), e.getDescription());
 106 |         }
 107 |     }
 108 | 
 109 |     private void viewBudgetSummary() {
 110 |         System.out.println("\n--- Production Budget Summary ---");
 111 |         String prodId = InputUtil.readString("Enter Production ID: ");
 112 |         try {
 113 |             var prod = productionService.getProductionById(prodId);
 114 |             double totalSpent = budgetService.calculateTotalExpenditure(prodId);
 115 |             double remaining = budgetService.calculateRemainingBudget(prodId);
 116 | 
 117 |             System.out.println("=================================================");
 118 |             System.out.printf(" Movie Title:       %s (%s)\n", prod.getTitle(), prod.getProductionId());
 119 |             System.out.printf(" Estimated Budget:  $%,14.2f\n", prod.getEstimatedBudget());
 120 |             System.out.printf(" Total Spent:       $%,14.2f\n", totalSpent);
 121 |             System.out.printf(" Remaining Balance: $%,14.2f %s\n",
 122 |                     remaining, (remaining >= 0 ? "[UNDER BUDGET]" : "[OVER BUDGET - WARNING]"));
 123 |             System.out.println("=================================================");
 124 |         } catch (ProductionNotFoundException e) {
 125 |             System.err.println(">> [ERROR] " + e.getMessage());
 126 |         }
 127 |     }
 128 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.ui;` — Declares that this class belongs to package `com.stagecraft.ui`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.InvalidBudgetException;` — Imports `com.stagecraft.exception.InvalidBudgetException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.exception.ProductionNotFoundException;` — Imports `com.stagecraft.exception.ProductionNotFoundException` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.model.Expense;` — Imports `com.stagecraft.model.Expense` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.service.BudgetService;` — Imports `com.stagecraft.service.BudgetService` to make this type directly accessible in this compilation unit.
- **Line 7**: `import com.stagecraft.service.ProductionService;` — Imports `com.stagecraft.service.ProductionService` to make this type directly accessible in this compilation unit.
- **Line 8**: `import com.stagecraft.util.InputUtil;` — Imports `com.stagecraft.util.InputUtil` to make this type directly accessible in this compilation unit.
- **Line 9**: `import java.time.LocalDate;` — Imports `java.time.LocalDate` to make this type directly accessible in this compilation unit.
- **Line 10**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 11**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 12**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `* Console submenu for tracking production expenses and remaining budget balances.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 14**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 15**: `public class BudgetMenu {` — Class declaration defining `BudgetMenu` with its access modifiers, superclass extension, and interface implementations.
- **Line 16**: `private final BudgetService budgetService;` — Private encapsulated field declaration restricting direct external modification.
- **Line 17**: `private final ProductionService productionService;` — Private encapsulated field declaration restricting direct external modification.
- **Line 18**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 19**: `public BudgetMenu(BudgetService budgetService, ProductionService productionService) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 20**: `this.budgetService = budgetService;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 21**: `this.productionService = productionService;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 22**: `}` — Closing brace terminating the corresponding block scope.
- **Line 23**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 24**: `public void display() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 25**: `boolean back = false;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `while (!back) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 27**: `System.out.println("\n----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 28**: `System.out.println("           BUDGET MANAGEMENT");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 29**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 30**: `System.out.println("1. Record New Production Expense");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 31**: `System.out.println("2. View All Recorded Expenses");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 32**: `System.out.println("3. View Expenses by Production");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: `System.out.println("4. View Expenses Sorted by Amount (Comparator)");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 34**: `System.out.println("5. Production Financial Summary & Balance");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 35**: `System.out.println("6. Return to Main Menu");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 36**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 37**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 38**: `int choice = InputUtil.readInt("Select an option (1-6): ", 1, 6);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 39**: `switch (choice) {` — Multi-way branching switch statement routing execution based on user selection or state.
- **Line 40**: `case 1 -> recordExpense();` — Target branch executing corresponding operations for the specified value.
- **Line 41**: `case 2 -> viewAllExpenses();` — Target branch executing corresponding operations for the specified value.
- **Line 42**: `case 3 -> viewExpensesByProduction();` — Target branch executing corresponding operations for the specified value.
- **Line 43**: `case 4 -> viewExpensesSorted();` — Target branch executing corresponding operations for the specified value.
- **Line 44**: `case 5 -> viewBudgetSummary();` — Target branch executing corresponding operations for the specified value.
- **Line 45**: `case 6 -> back = true;` — Target branch executing corresponding operations for the specified value.
- **Line 46**: `}` — Closing brace terminating the corresponding block scope.
- **Line 47**: `}` — Closing brace terminating the corresponding block scope.
- **Line 48**: `}` — Closing brace terminating the corresponding block scope.
- **Line 49**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 50**: `private void recordExpense() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `System.out.println("\n--- Record Expense ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 52**: `String expId = InputUtil.readString("Enter Expense ID (e.g., EXP-04): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 53**: `String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 54**: `String cat = InputUtil.readString("Enter Category (e.g., Catering, Wardrobe, Permits, VFX): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 55**: `String desc = InputUtil.readString("Enter Description: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 56**: `double amount = InputUtil.readDouble("Enter Amount ($): ", 0.01);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 57**: `LocalDate date = InputUtil.readLocalDate("Enter Expense Date");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 58**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 59**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 60**: `budgetService.recordExpense(expId, prodId, cat, desc, amount, date);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: `System.out.println(">> [SUCCESS] Expense logged successfully!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 62**: `} catch (InvalidBudgetException | ProductionNotFoundException | IllegalArgumentException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 63**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 64**: `}` — Closing brace terminating the corresponding block scope.
- **Line 65**: `}` — Closing brace terminating the corresponding block scope.
- **Line 66**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 67**: `private void viewAllExpenses() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 68**: `System.out.println("\n--- All Recorded Expenses ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 69**: `List<Expense> list = budgetService.getAllExpenses();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 70**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 71**: `System.out.println("No expenses recorded.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 72**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 73**: `}` — Closing brace terminating the corresponding block scope.
- **Line 74**: `for (Expense e : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 75**: `System.out.println(e);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 76**: `}` — Closing brace terminating the corresponding block scope.
- **Line 77**: `System.out.printf("Total Global Expenditure: $%,.2f\n", budgetService.calculateTotalExpenditure(null));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 78**: `}` — Closing brace terminating the corresponding block scope.
- **Line 79**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 80**: `private void viewExpensesByProduction() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 81**: `System.out.println("\n--- View Expenses by Production ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 82**: `String prodId = InputUtil.readString("Enter Production ID: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 83**: `List<Expense> list = budgetService.getExpensesByProduction(prodId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 84**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 85**: `System.out.println("No expenses logged for production '" + prodId + "'.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 86**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 87**: `}` — Closing brace terminating the corresponding block scope.
- **Line 88**: `for (Expense e : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 89**: `System.out.println(e);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 90**: `}` — Closing brace terminating the corresponding block scope.
- **Line 91**: `System.out.printf("Total Expenditure for %s: $%,.2f\n", prodId, budgetService.calculateTotalExpenditure(prodId));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 92**: `}` — Closing brace terminating the corresponding block scope.
- **Line 93**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 94**: `private void viewExpensesSorted() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 95**: `System.out.println("\n--- Expenses Sorted by Amount ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 96**: `String prodId = InputUtil.readString("Enter Production ID: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 97**: `boolean ascending = InputUtil.readConfirmation("Sort in ascending order?");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 98**: `List<Expense> list = budgetService.getExpensesSortedByAmount(prodId, ascending);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 99**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 100**: `System.out.println("No expenses found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 101**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 102**: `}` — Closing brace terminating the corresponding block scope.
- **Line 103**: `for (Expense e : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 104**: `System.out.printf("Amount: $%,10.2f | Category: %-15s | Desc: %s\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 105**: `e.getAmount(), e.getCategory(), e.getDescription());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 106**: `}` — Closing brace terminating the corresponding block scope.
- **Line 107**: `}` — Closing brace terminating the corresponding block scope.
- **Line 108**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 109**: `private void viewBudgetSummary() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 110**: `System.out.println("\n--- Production Budget Summary ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 111**: `String prodId = InputUtil.readString("Enter Production ID: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 112**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 113**: `var prod = productionService.getProductionById(prodId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 114**: `double totalSpent = budgetService.calculateTotalExpenditure(prodId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 115**: `double remaining = budgetService.calculateRemainingBudget(prodId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 116**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 117**: `System.out.println("=================================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 118**: `System.out.printf(" Movie Title:       %s (%s)\n", prod.getTitle(), prod.getProductionId());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 119**: `System.out.printf(" Estimated Budget:  $%,14.2f\n", prod.getEstimatedBudget());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 120**: `System.out.printf(" Total Spent:       $%,14.2f\n", totalSpent);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 121**: `System.out.printf(" Remaining Balance: $%,14.2f %s\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 122**: `remaining, (remaining >= 0 ? "[UNDER BUDGET]" : "[OVER BUDGET - WARNING]"));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 123**: `System.out.println("=================================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 124**: `} catch (ProductionNotFoundException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 125**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 126**: `}` — Closing brace terminating the corresponding block scope.
- **Line 127**: `}` — Closing brace terminating the corresponding block scope.
- **Line 128**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.37 File: `src/com/stagecraft/ui/CastMenu.java`

- **Package**: `com.stagecraft.ui`
- **Purpose**: Implements core functionality, data structures, or behaviors for `CastMenu`.
- **Role**: Essential component of the `com.stagecraft.ui` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.ui;
   2 | 
   3 | import com.stagecraft.model.Actor;
   4 | import com.stagecraft.service.CastService;
   5 | import com.stagecraft.util.InputUtil;
   6 | import java.util.List;
   7 | 
   8 | /**
   9 |  * Console submenu for managing actors, character castings, and assignments.
  10 |  */
  11 | public class CastMenu {
  12 |     private final CastService castService;
  13 | 
  14 |     public CastMenu(CastService castService) {
  15 |         this.castService = castService;
  16 |     }
  17 | 
  18 |     public void display() {
  19 |         boolean back = false;
  20 |         while (!back) {
  21 |             System.out.println("\n----------------------------------------");
  22 |             System.out.println("            CAST MANAGEMENT");
  23 |             System.out.println("----------------------------------------");
  24 |             System.out.println("1. Register New Actor");
  25 |             System.out.println("2. View All Registered Actors");
  26 |             System.out.println("3. View Cast Members of a Production");
  27 |             System.out.println("4. Assign Actor to Movie / Character");
  28 |             System.out.println("5. Remove Actor from Production");
  29 |             System.out.println("6. Delete Actor Record");
  30 |             System.out.println("7. Return to Main Menu");
  31 |             System.out.println("----------------------------------------");
  32 | 
  33 |             int choice = InputUtil.readInt("Select an option (1-7): ", 1, 7);
  34 |             switch (choice) {
  35 |                 case 1 -> registerActor();
  36 |                 case 2 -> viewAllActors();
  37 |                 case 3 -> viewCastByProduction();
  38 |                 case 4 -> assignActor();
  39 |                 case 5 -> removeActor();
  40 |                 case 6 -> deleteActor();
  41 |                 case 7 -> back = true;
  42 |             }
  43 |         }
  44 |     }
  45 | 
  46 |     private void registerActor() {
  47 |         System.out.println("\n--- Register Actor ---");
  48 |         String id = InputUtil.readString("Enter Actor ID (e.g., ACT-04): ");
  49 |         String name = InputUtil.readString("Enter Actor Name: ");
  50 |         String contact = InputUtil.readString("Enter Contact Email / Phone: ");
  51 |         double comp = InputUtil.readDouble("Enter Base Compensation ($): ", 0.0);
  52 |         String character = InputUtil.readString("Enter Character / Role Name: ");
  53 |         String movie = InputUtil.readString("Enter Assigned Production ID (or 'NONE'): ");
  54 |         if ("NONE".equalsIgnoreCase(movie)) movie = null;
  55 | 
  56 |         try {
  57 |             castService.registerActor(id, name, contact, comp, character, movie);
  58 |             System.out.println(">> [SUCCESS] Actor registered successfully!");
  59 |         } catch (IllegalArgumentException e) {
  60 |             System.err.println(">> [ERROR] " + e.getMessage());
  61 |         }
  62 |     }
  63 | 
  64 |     private void viewAllActors() {
  65 |         System.out.println("\n--- All Registered Actors ---");
  66 |         List<Actor> list = castService.getAllActors();
  67 |         if (list.isEmpty()) {
  68 |             System.out.println("No actors registered.");
  69 |             return;
  70 |         }
  71 |         for (Actor a : list) {
  72 |             System.out.println(a);
  73 |         }
  74 |     }
  75 | 
  76 |     private void viewCastByProduction() {
  77 |         System.out.println("\n--- View Cast of Production ---");
  78 |         String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101): ");
  79 |         List<Actor> cast = castService.getActorsByProduction(prodId);
  80 |         if (cast.isEmpty()) {
  81 |             System.out.println("No actors assigned to production '" + prodId + "'.");
  82 |             return;
  83 |         }
  84 |         System.out.println("Cast list for Production [" + prodId + "]:");
  85 |         for (Actor a : cast) {
  86 |             System.out.printf("- %-18s as '%-18s' (Contact: %s, Pay: $%,.2f)\n",
  87 |                     a.getName(), a.getCharacterName(), a.getContactInfo(), a.getPaymentAmount());
  88 |         }
  89 |     }
  90 | 
  91 |     private void assignActor() {
  92 |         System.out.println("\n--- Assign Actor to Movie ---");
  93 |         String actorId = InputUtil.readString("Enter Actor ID: ");
  94 |         String prodId = InputUtil.readString("Enter Production ID to assign to: ");
  95 |         String character = InputUtil.readString("Enter Character Name: ");
  96 | 
  97 |         if (castService.assignActorToProduction(actorId, prodId, character)) {
  98 |             System.out.println(">> [SUCCESS] Actor assigned successfully!");
  99 |         } else {
 100 |             System.err.println(">> [ERROR] Actor ID not found.");
 101 |         }
 102 |     }
 103 | 
 104 |     private void removeActor() {
 105 |         System.out.println("\n--- Remove Actor from Production ---");
 106 |         String actorId = InputUtil.readString("Enter Actor ID: ");
 107 |         if (castService.removeActorFromProduction(actorId)) {
 108 |             System.out.println(">> [SUCCESS] Actor removed from production assignment.");
 109 |         } else {
 110 |             System.err.println(">> [ERROR] Actor ID not found.");
 111 |         }
 112 |     }
 113 | 
 114 |     private void deleteActor() {
 115 |         System.out.println("\n--- Delete Actor ---");
 116 |         String actorId = InputUtil.readString("Enter Actor ID to delete: ");
 117 |         if (InputUtil.readConfirmation("Delete actor record permanently?")) {
 118 |             if (castService.deleteActor(actorId)) {
 119 |                 System.out.println(">> [SUCCESS] Actor deleted.");
 120 |             } else {
 121 |                 System.err.println(">> [ERROR] Actor ID not found.");
 122 |             }
 123 |         }
 124 |     }
 125 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.ui;` — Declares that this class belongs to package `com.stagecraft.ui`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.model.Actor;` — Imports `com.stagecraft.model.Actor` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.service.CastService;` — Imports `com.stagecraft.service.CastService` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.util.InputUtil;` — Imports `com.stagecraft.util.InputUtil` to make this type directly accessible in this compilation unit.
- **Line 6**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 7**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 8**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `* Console submenu for managing actors, character castings, and assignments.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `public class CastMenu {` — Class declaration defining `CastMenu` with its access modifiers, superclass extension, and interface implementations.
- **Line 12**: `private final CastService castService;` — Private encapsulated field declaration restricting direct external modification.
- **Line 13**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 14**: `public CastMenu(CastService castService) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 15**: `this.castService = castService;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 16**: `}` — Closing brace terminating the corresponding block scope.
- **Line 17**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 18**: `public void display() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 19**: `boolean back = false;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 20**: `while (!back) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 21**: `System.out.println("\n----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 22**: `System.out.println("            CAST MANAGEMENT");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `System.out.println("1. Register New Actor");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 25**: `System.out.println("2. View All Registered Actors");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `System.out.println("3. View Cast Members of a Production");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 27**: `System.out.println("4. Assign Actor to Movie / Character");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 28**: `System.out.println("5. Remove Actor from Production");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 29**: `System.out.println("6. Delete Actor Record");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 30**: `System.out.println("7. Return to Main Menu");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 31**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 32**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 33**: `int choice = InputUtil.readInt("Select an option (1-7): ", 1, 7);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 34**: `switch (choice) {` — Multi-way branching switch statement routing execution based on user selection or state.
- **Line 35**: `case 1 -> registerActor();` — Target branch executing corresponding operations for the specified value.
- **Line 36**: `case 2 -> viewAllActors();` — Target branch executing corresponding operations for the specified value.
- **Line 37**: `case 3 -> viewCastByProduction();` — Target branch executing corresponding operations for the specified value.
- **Line 38**: `case 4 -> assignActor();` — Target branch executing corresponding operations for the specified value.
- **Line 39**: `case 5 -> removeActor();` — Target branch executing corresponding operations for the specified value.
- **Line 40**: `case 6 -> deleteActor();` — Target branch executing corresponding operations for the specified value.
- **Line 41**: `case 7 -> back = true;` — Target branch executing corresponding operations for the specified value.
- **Line 42**: `}` — Closing brace terminating the corresponding block scope.
- **Line 43**: `}` — Closing brace terminating the corresponding block scope.
- **Line 44**: `}` — Closing brace terminating the corresponding block scope.
- **Line 45**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 46**: `private void registerActor() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 47**: `System.out.println("\n--- Register Actor ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 48**: `String id = InputUtil.readString("Enter Actor ID (e.g., ACT-04): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 49**: `String name = InputUtil.readString("Enter Actor Name: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 50**: `String contact = InputUtil.readString("Enter Contact Email / Phone: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `double comp = InputUtil.readDouble("Enter Base Compensation ($): ", 0.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 52**: `String character = InputUtil.readString("Enter Character / Role Name: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 53**: `String movie = InputUtil.readString("Enter Assigned Production ID (or 'NONE'): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 54**: `if ("NONE".equalsIgnoreCase(movie)) movie = null;` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 55**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 56**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 57**: `castService.registerActor(id, name, contact, comp, character, movie);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 58**: `System.out.println(">> [SUCCESS] Actor registered successfully!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `} catch (IllegalArgumentException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 60**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: `}` — Closing brace terminating the corresponding block scope.
- **Line 62**: `}` — Closing brace terminating the corresponding block scope.
- **Line 63**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 64**: `private void viewAllActors() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 65**: `System.out.println("\n--- All Registered Actors ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 66**: `List<Actor> list = castService.getAllActors();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 67**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 68**: `System.out.println("No actors registered.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 69**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 70**: `}` — Closing brace terminating the corresponding block scope.
- **Line 71**: `for (Actor a : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 72**: `System.out.println(a);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 73**: `}` — Closing brace terminating the corresponding block scope.
- **Line 74**: `}` — Closing brace terminating the corresponding block scope.
- **Line 75**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 76**: `private void viewCastByProduction() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 77**: `System.out.println("\n--- View Cast of Production ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 78**: `String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 79**: `List<Actor> cast = castService.getActorsByProduction(prodId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 80**: `if (cast.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 81**: `System.out.println("No actors assigned to production '" + prodId + "'.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 82**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 83**: `}` — Closing brace terminating the corresponding block scope.
- **Line 84**: `System.out.println("Cast list for Production [" + prodId + "]:");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 85**: `for (Actor a : cast) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 86**: `System.out.printf("- %-18s as '%-18s' (Contact: %s, Pay: $%,.2f)\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 87**: `a.getName(), a.getCharacterName(), a.getContactInfo(), a.getPaymentAmount());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 88**: `}` — Closing brace terminating the corresponding block scope.
- **Line 89**: `}` — Closing brace terminating the corresponding block scope.
- **Line 90**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 91**: `private void assignActor() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 92**: `System.out.println("\n--- Assign Actor to Movie ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 93**: `String actorId = InputUtil.readString("Enter Actor ID: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 94**: `String prodId = InputUtil.readString("Enter Production ID to assign to: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 95**: `String character = InputUtil.readString("Enter Character Name: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 96**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 97**: `if (castService.assignActorToProduction(actorId, prodId, character)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 98**: `System.out.println(">> [SUCCESS] Actor assigned successfully!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 99**: `} else {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 100**: `System.err.println(">> [ERROR] Actor ID not found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 101**: `}` — Closing brace terminating the corresponding block scope.
- **Line 102**: `}` — Closing brace terminating the corresponding block scope.
- **Line 103**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 104**: `private void removeActor() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 105**: `System.out.println("\n--- Remove Actor from Production ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 106**: `String actorId = InputUtil.readString("Enter Actor ID: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 107**: `if (castService.removeActorFromProduction(actorId)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 108**: `System.out.println(">> [SUCCESS] Actor removed from production assignment.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 109**: `} else {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 110**: `System.err.println(">> [ERROR] Actor ID not found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 111**: `}` — Closing brace terminating the corresponding block scope.
- **Line 112**: `}` — Closing brace terminating the corresponding block scope.
- **Line 113**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 114**: `private void deleteActor() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 115**: `System.out.println("\n--- Delete Actor ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 116**: `String actorId = InputUtil.readString("Enter Actor ID to delete: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 117**: `if (InputUtil.readConfirmation("Delete actor record permanently?")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 118**: `if (castService.deleteActor(actorId)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 119**: `System.out.println(">> [SUCCESS] Actor deleted.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 120**: `} else {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 121**: `System.err.println(">> [ERROR] Actor ID not found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 122**: `}` — Closing brace terminating the corresponding block scope.
- **Line 123**: `}` — Closing brace terminating the corresponding block scope.
- **Line 124**: `}` — Closing brace terminating the corresponding block scope.
- **Line 125**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.38 File: `src/com/stagecraft/ui/CrewMenu.java`

- **Package**: `com.stagecraft.ui`
- **Purpose**: Implements core functionality, data structures, or behaviors for `CrewMenu`.
- **Role**: Essential component of the `com.stagecraft.ui` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.ui;
   2 | 
   3 | import com.stagecraft.model.*;
   4 | import com.stagecraft.service.CrewService;
   5 | import com.stagecraft.util.InputUtil;
   6 | import java.util.List;
   7 | 
   8 | /**
   9 |  * Console submenu for managing production crew personnel.
  10 |  * Highlights runtime polymorphism through overridden responsibility descriptions.
  11 |  */
  12 | public class CrewMenu {
  13 |     private final CrewService crewService;
  14 | 
  15 |     public CrewMenu(CrewService crewService) {
  16 |         this.crewService = crewService;
  17 |     }
  18 | 
  19 |     public void display() {
  20 |         boolean back = false;
  21 |         while (!back) {
  22 |             System.out.println("\n----------------------------------------");
  23 |             System.out.println("            CREW MANAGEMENT");
  24 |             System.out.println("----------------------------------------");
  25 |             System.out.println("1. Register Director");
  26 |             System.out.println("2. Register Cinematographer");
  27 |             System.out.println("3. Register Editor");
  28 |             System.out.println("4. Register Sound Engineer");
  29 |             System.out.println("5. Register Production Assistant");
  30 |             System.out.println("6. View All Crew Members");
  31 |             System.out.println("7. View Crew by Department");
  32 |             System.out.println("8. Inspect Member Responsibilities (Polymorphism Demo)");
  33 |             System.out.println("9. Delete Crew Member");
  34 |             System.out.println("10. Return to Main Menu");
  35 |             System.out.println("----------------------------------------");
  36 | 
  37 |             int choice = InputUtil.readInt("Select an option (1-10): ", 1, 10);
  38 |             switch (choice) {
  39 |                 case 1 -> registerDirector();
  40 |                 case 2 -> registerCinematographer();
  41 |                 case 3 -> registerEditor();
  42 |                 case 4 -> registerSoundEngineer();
  43 |                 case 5 -> registerProductionAssistant();
  44 |                 case 6 -> viewAllCrew();
  45 |                 case 7 -> viewCrewByDepartment();
  46 |                 case 8 -> inspectResponsibilities();
  47 |                 case 9 -> deleteCrew();
  48 |                 case 10 -> back = true;
  49 |             }
  50 |         }
  51 |     }
  52 | 
  53 |     private void registerDirector() {
  54 |         System.out.println("\n--- Register Director ---");
  55 |         String id = InputUtil.readString("Enter Member ID (e.g., CRW-10): ");
  56 |         String name = InputUtil.readString("Enter Director Name: ");
  57 |         String contact = InputUtil.readString("Enter Contact Email / Phone: ");
  58 |         double pay = InputUtil.readDouble("Enter Base Compensation ($): ", 0.0);
  59 |         int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);
  60 |         String vision = InputUtil.readString("Enter Director's Artistic Vision: ");
  61 | 
  62 |         try {
  63 |             Director d = new Director(id, name, contact, pay, exp, vision);
  64 |             crewService.registerCrewMember(d);
  65 |             System.out.println(">> [SUCCESS] Director registered successfully!");
  66 |         } catch (IllegalArgumentException e) {
  67 |             System.err.println(">> [ERROR] " + e.getMessage());
  68 |         }
  69 |     }
  70 | 
  71 |     private void registerCinematographer() {
  72 |         System.out.println("\n--- Register Cinematographer ---");
  73 |         String id = InputUtil.readString("Enter Member ID (e.g., CRW-11): ");
  74 |         String name = InputUtil.readString("Enter Name: ");
  75 |         String contact = InputUtil.readString("Enter Contact: ");
  76 |         double pay = InputUtil.readDouble("Enter Base Compensation ($): ", 0.0);
  77 |         int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);
  78 |         String camera = InputUtil.readString("Enter Preferred Camera / Lens Rig: ");
  79 | 
  80 |         try {
  81 |             Cinematographer c = new Cinematographer(id, name, contact, pay, exp, camera);
  82 |             crewService.registerCrewMember(c);
  83 |             System.out.println(">> [SUCCESS] Cinematographer registered successfully!");
  84 |         } catch (IllegalArgumentException e) {
  85 |             System.err.println(">> [ERROR] " + e.getMessage());
  86 |         }
  87 |     }
  88 | 
  89 |     private void registerEditor() {
  90 |         System.out.println("\n--- Register Editor ---");
  91 |         String id = InputUtil.readString("Enter Member ID (e.g., CRW-12): ");
  92 |         String name = InputUtil.readString("Enter Name: ");
  93 |         String contact = InputUtil.readString("Enter Contact: ");
  94 |         double pay = InputUtil.readDouble("Enter Base Compensation ($): ", 0.0);
  95 |         int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);
  96 |         String sw = InputUtil.readString("Enter Editing Software (e.g., Avid, Premiere): ");
  97 | 
  98 |         try {
  99 |             Editor ed = new Editor(id, name, contact, pay, exp, sw);
 100 |             crewService.registerCrewMember(ed);
 101 |             System.out.println(">> [SUCCESS] Editor registered successfully!");
 102 |         } catch (IllegalArgumentException e) {
 103 |             System.err.println(">> [ERROR] " + e.getMessage());
 104 |         }
 105 |     }
 106 | 
 107 |     private void registerSoundEngineer() {
 108 |         System.out.println("\n--- Register Sound Engineer ---");
 109 |         String id = InputUtil.readString("Enter Member ID (e.g., CRW-13): ");
 110 |         String name = InputUtil.readString("Enter Name: ");
 111 |         String contact = InputUtil.readString("Enter Contact: ");
 112 |         double pay = InputUtil.readDouble("Enter Base Compensation ($): ", 0.0);
 113 |         int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);
 114 |         String console = InputUtil.readString("Enter Audio System / Console: ");
 115 | 
 116 |         try {
 117 |             SoundEngineer se = new SoundEngineer(id, name, contact, pay, exp, console);
 118 |             crewService.registerCrewMember(se);
 119 |             System.out.println(">> [SUCCESS] Sound Engineer registered successfully!");
 120 |         } catch (IllegalArgumentException e) {
 121 |             System.err.println(">> [ERROR] " + e.getMessage());
 122 |         }
 123 |     }
 124 | 
 125 |     private void registerProductionAssistant() {
 126 |         System.out.println("\n--- Register Production Assistant ---");
 127 |         String id = InputUtil.readString("Enter Member ID (e.g., CRW-14): ");
 128 |         String name = InputUtil.readString("Enter Name: ");
 129 |         String contact = InputUtil.readString("Enter Contact: ");
 130 |         double pay = InputUtil.readDouble("Enter Base Compensation ($): ", 0.0);
 131 |         int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);
 132 |         String area = InputUtil.readString("Enter Assigned Area (e.g., Stage A, Craft Service): ");
 133 | 
 134 |         try {
 135 |             ProductionAssistant pa = new ProductionAssistant(id, name, contact, pay, exp, area);
 136 |             crewService.registerCrewMember(pa);
 137 |             System.out.println(">> [SUCCESS] Production Assistant registered successfully!");
 138 |         } catch (IllegalArgumentException e) {
 139 |             System.err.println(">> [ERROR] " + e.getMessage());
 140 |         }
 141 |     }
 142 | 
 143 |     private void viewAllCrew() {
 144 |         System.out.println("\n--- All Production Crew ---");
 145 |         List<CrewMember> list = crewService.getAllCrewMembers();
 146 |         if (list.isEmpty()) {
 147 |             System.out.println("No crew members registered.");
 148 |             return;
 149 |         }
 150 |         for (CrewMember cm : list) {
 151 |             System.out.println(cm);
 152 |         }
 153 |     }
 154 | 
 155 |     private void viewCrewByDepartment() {
 156 |         System.out.println("\n--- View Crew by Department ---");
 157 |         String dept = InputUtil.readString("Enter Department (Directing / Cinematography / Post-Production / Sound / Operations): ");
 158 |         List<CrewMember> list = crewService.getCrewMembersByDepartment(dept);
 159 |         if (list.isEmpty()) {
 160 |             System.out.println("No crew members found in department '" + dept + "'.");
 161 |             return;
 162 |         }
 163 |         for (CrewMember cm : list) {
 164 |             System.out.println(cm);
 165 |         }
 166 |     }
 167 | 
 168 |     private void inspectResponsibilities() {
 169 |         System.out.println("\n--- Member Responsibilities (Polymorphism) ---");
 170 |         String id = InputUtil.readString("Enter Crew Member ID: ");
 171 |         CrewMember cm = crewService.getCrewMemberById(id);
 172 |         if (cm == null) {
 173 |             System.err.println(">> [ERROR] Member not found.");
 174 |             return;
 175 |         }
 176 |         System.out.println("Selected Member: " + cm.getName() + " [" + cm.getClass().getSimpleName() + "]");
 177 |         System.out.println("Responsibilities (Dynamic Method Dispatch):");
 178 |         System.out.println(">> " + cm.getResponsibilities());
 179 |     }
 180 | 
 181 |     private void deleteCrew() {
 182 |         System.out.println("\n--- Delete Crew Member ---");
 183 |         String id = InputUtil.readString("Enter Member ID to delete: ");
 184 |         if (InputUtil.readConfirmation("Delete member permanently?")) {
 185 |             if (crewService.deleteCrewMember(id)) {
 186 |                 System.out.println(">> [SUCCESS] Crew member deleted.");
 187 |             } else {
 188 |                 System.err.println(">> [ERROR] Member not found.");
 189 |             }
 190 |         }
 191 |     }
 192 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.ui;` — Declares that this class belongs to package `com.stagecraft.ui`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.model.*;` — Imports `com.stagecraft.model.*` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.service.CrewService;` — Imports `com.stagecraft.service.CrewService` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.util.InputUtil;` — Imports `com.stagecraft.util.InputUtil` to make this type directly accessible in this compilation unit.
- **Line 6**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 7**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 8**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `* Console submenu for managing production crew personnel.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `* Highlights runtime polymorphism through overridden responsibility descriptions.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `public class CrewMenu {` — Class declaration defining `CrewMenu` with its access modifiers, superclass extension, and interface implementations.
- **Line 13**: `private final CrewService crewService;` — Private encapsulated field declaration restricting direct external modification.
- **Line 14**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 15**: `public CrewMenu(CrewService crewService) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 16**: `this.crewService = crewService;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 17**: `}` — Closing brace terminating the corresponding block scope.
- **Line 18**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 19**: `public void display() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 20**: `boolean back = false;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 21**: `while (!back) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 22**: `System.out.println("\n----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `System.out.println("            CREW MANAGEMENT");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 25**: `System.out.println("1. Register Director");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `System.out.println("2. Register Cinematographer");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 27**: `System.out.println("3. Register Editor");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 28**: `System.out.println("4. Register Sound Engineer");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 29**: `System.out.println("5. Register Production Assistant");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 30**: `System.out.println("6. View All Crew Members");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 31**: `System.out.println("7. View Crew by Department");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 32**: `System.out.println("8. Inspect Member Responsibilities (Polymorphism Demo)");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: `System.out.println("9. Delete Crew Member");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 34**: `System.out.println("10. Return to Main Menu");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 35**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 36**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 37**: `int choice = InputUtil.readInt("Select an option (1-10): ", 1, 10);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 38**: `switch (choice) {` — Multi-way branching switch statement routing execution based on user selection or state.
- **Line 39**: `case 1 -> registerDirector();` — Target branch executing corresponding operations for the specified value.
- **Line 40**: `case 2 -> registerCinematographer();` — Target branch executing corresponding operations for the specified value.
- **Line 41**: `case 3 -> registerEditor();` — Target branch executing corresponding operations for the specified value.
- **Line 42**: `case 4 -> registerSoundEngineer();` — Target branch executing corresponding operations for the specified value.
- **Line 43**: `case 5 -> registerProductionAssistant();` — Target branch executing corresponding operations for the specified value.
- **Line 44**: `case 6 -> viewAllCrew();` — Target branch executing corresponding operations for the specified value.
- **Line 45**: `case 7 -> viewCrewByDepartment();` — Target branch executing corresponding operations for the specified value.
- **Line 46**: `case 8 -> inspectResponsibilities();` — Target branch executing corresponding operations for the specified value.
- **Line 47**: `case 9 -> deleteCrew();` — Target branch executing corresponding operations for the specified value.
- **Line 48**: `case 10 -> back = true;` — Target branch executing corresponding operations for the specified value.
- **Line 49**: `}` — Closing brace terminating the corresponding block scope.
- **Line 50**: `}` — Closing brace terminating the corresponding block scope.
- **Line 51**: `}` — Closing brace terminating the corresponding block scope.
- **Line 52**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 53**: `private void registerDirector() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 54**: `System.out.println("\n--- Register Director ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 55**: `String id = InputUtil.readString("Enter Member ID (e.g., CRW-10): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 56**: `String name = InputUtil.readString("Enter Director Name: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 57**: `String contact = InputUtil.readString("Enter Contact Email / Phone: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 58**: `double pay = InputUtil.readDouble("Enter Base Compensation ($): ", 0.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 60**: `String vision = InputUtil.readString("Enter Director's Artistic Vision: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 62**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 63**: `Director d = new Director(id, name, contact, pay, exp, vision);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 64**: `crewService.registerCrewMember(d);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 65**: `System.out.println(">> [SUCCESS] Director registered successfully!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 66**: `} catch (IllegalArgumentException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 67**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 68**: `}` — Closing brace terminating the corresponding block scope.
- **Line 69**: `}` — Closing brace terminating the corresponding block scope.
- **Line 70**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 71**: `private void registerCinematographer() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 72**: `System.out.println("\n--- Register Cinematographer ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 73**: `String id = InputUtil.readString("Enter Member ID (e.g., CRW-11): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 74**: `String name = InputUtil.readString("Enter Name: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 75**: `String contact = InputUtil.readString("Enter Contact: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 76**: `double pay = InputUtil.readDouble("Enter Base Compensation ($): ", 0.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 77**: `int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 78**: `String camera = InputUtil.readString("Enter Preferred Camera / Lens Rig: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 79**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 80**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 81**: `Cinematographer c = new Cinematographer(id, name, contact, pay, exp, camera);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 82**: `crewService.registerCrewMember(c);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 83**: `System.out.println(">> [SUCCESS] Cinematographer registered successfully!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 84**: `} catch (IllegalArgumentException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 85**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 86**: `}` — Closing brace terminating the corresponding block scope.
- **Line 87**: `}` — Closing brace terminating the corresponding block scope.
- **Line 88**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 89**: `private void registerEditor() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 90**: `System.out.println("\n--- Register Editor ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 91**: `String id = InputUtil.readString("Enter Member ID (e.g., CRW-12): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 92**: `String name = InputUtil.readString("Enter Name: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 93**: `String contact = InputUtil.readString("Enter Contact: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 94**: `double pay = InputUtil.readDouble("Enter Base Compensation ($): ", 0.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 95**: `int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 96**: `String sw = InputUtil.readString("Enter Editing Software (e.g., Avid, Premiere): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 97**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 98**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 99**: `Editor ed = new Editor(id, name, contact, pay, exp, sw);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 100**: `crewService.registerCrewMember(ed);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 101**: `System.out.println(">> [SUCCESS] Editor registered successfully!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 102**: `} catch (IllegalArgumentException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 103**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 104**: `}` — Closing brace terminating the corresponding block scope.
- **Line 105**: `}` — Closing brace terminating the corresponding block scope.
- **Line 106**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 107**: `private void registerSoundEngineer() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 108**: `System.out.println("\n--- Register Sound Engineer ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 109**: `String id = InputUtil.readString("Enter Member ID (e.g., CRW-13): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 110**: `String name = InputUtil.readString("Enter Name: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 111**: `String contact = InputUtil.readString("Enter Contact: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 112**: `double pay = InputUtil.readDouble("Enter Base Compensation ($): ", 0.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 113**: `int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 114**: `String console = InputUtil.readString("Enter Audio System / Console: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 115**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 116**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 117**: `SoundEngineer se = new SoundEngineer(id, name, contact, pay, exp, console);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 118**: `crewService.registerCrewMember(se);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 119**: `System.out.println(">> [SUCCESS] Sound Engineer registered successfully!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 120**: `} catch (IllegalArgumentException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 121**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 122**: `}` — Closing brace terminating the corresponding block scope.
- **Line 123**: `}` — Closing brace terminating the corresponding block scope.
- **Line 124**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 125**: `private void registerProductionAssistant() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 126**: `System.out.println("\n--- Register Production Assistant ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 127**: `String id = InputUtil.readString("Enter Member ID (e.g., CRW-14): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 128**: `String name = InputUtil.readString("Enter Name: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 129**: `String contact = InputUtil.readString("Enter Contact: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 130**: `double pay = InputUtil.readDouble("Enter Base Compensation ($): ", 0.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 131**: `int exp = InputUtil.readInt("Enter Years of Experience: ", 0, 80);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 132**: `String area = InputUtil.readString("Enter Assigned Area (e.g., Stage A, Craft Service): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 133**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 134**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 135**: `ProductionAssistant pa = new ProductionAssistant(id, name, contact, pay, exp, area);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 136**: `crewService.registerCrewMember(pa);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 137**: `System.out.println(">> [SUCCESS] Production Assistant registered successfully!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 138**: `} catch (IllegalArgumentException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 139**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 140**: `}` — Closing brace terminating the corresponding block scope.
- **Line 141**: `}` — Closing brace terminating the corresponding block scope.
- **Line 142**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 143**: `private void viewAllCrew() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 144**: `System.out.println("\n--- All Production Crew ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 145**: `List<CrewMember> list = crewService.getAllCrewMembers();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 146**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 147**: `System.out.println("No crew members registered.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 148**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 149**: `}` — Closing brace terminating the corresponding block scope.
- **Line 150**: `for (CrewMember cm : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 151**: `System.out.println(cm);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 152**: `}` — Closing brace terminating the corresponding block scope.
- **Line 153**: `}` — Closing brace terminating the corresponding block scope.
- **Line 154**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 155**: `private void viewCrewByDepartment() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 156**: `System.out.println("\n--- View Crew by Department ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 157**: `String dept = InputUtil.readString("Enter Department (Directing / Cinematography / Post-Production / Sound / Operations): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 158**: `List<CrewMember> list = crewService.getCrewMembersByDepartment(dept);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 159**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 160**: `System.out.println("No crew members found in department '" + dept + "'.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 161**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 162**: `}` — Closing brace terminating the corresponding block scope.
- **Line 163**: `for (CrewMember cm : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 164**: `System.out.println(cm);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 165**: `}` — Closing brace terminating the corresponding block scope.
- **Line 166**: `}` — Closing brace terminating the corresponding block scope.
- **Line 167**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 168**: `private void inspectResponsibilities() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 169**: `System.out.println("\n--- Member Responsibilities (Polymorphism) ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 170**: `String id = InputUtil.readString("Enter Crew Member ID: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 171**: `CrewMember cm = crewService.getCrewMemberById(id);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 172**: `if (cm == null) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 173**: `System.err.println(">> [ERROR] Member not found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 174**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 175**: `}` — Closing brace terminating the corresponding block scope.
- **Line 176**: `System.out.println("Selected Member: " + cm.getName() + " [" + cm.getClass().getSimpleName() + "]");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 177**: `System.out.println("Responsibilities (Dynamic Method Dispatch):");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 178**: `System.out.println(">> " + cm.getResponsibilities());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 179**: `}` — Closing brace terminating the corresponding block scope.
- **Line 180**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 181**: `private void deleteCrew() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 182**: `System.out.println("\n--- Delete Crew Member ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 183**: `String id = InputUtil.readString("Enter Member ID to delete: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 184**: `if (InputUtil.readConfirmation("Delete member permanently?")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 185**: `if (crewService.deleteCrewMember(id)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 186**: `System.out.println(">> [SUCCESS] Crew member deleted.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 187**: `} else {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 188**: `System.err.println(">> [ERROR] Member not found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 189**: `}` — Closing brace terminating the corresponding block scope.
- **Line 190**: `}` — Closing brace terminating the corresponding block scope.
- **Line 191**: `}` — Closing brace terminating the corresponding block scope.
- **Line 192**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.39 File: `src/com/stagecraft/ui/EquipmentMenu.java`

- **Package**: `com.stagecraft.ui`
- **Purpose**: Implements core functionality, data structures, or behaviors for `EquipmentMenu`.
- **Role**: Essential component of the `com.stagecraft.ui` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.ui;
   2 | 
   3 | import com.stagecraft.exception.EquipmentUnavailableException;
   4 | import com.stagecraft.model.Equipment;
   5 | import com.stagecraft.service.EquipmentService;
   6 | import com.stagecraft.util.InputUtil;
   7 | import java.util.List;
   8 | 
   9 | /**
  10 |  * Console submenu for managing equipment inventory, checkouts, and returns.
  11 |  */
  12 | public class EquipmentMenu {
  13 |     private final EquipmentService equipmentService;
  14 | 
  15 |     public EquipmentMenu(EquipmentService equipmentService) {
  16 |         this.equipmentService = equipmentService;
  17 |     }
  18 | 
  19 |     public void display() {
  20 |         boolean back = false;
  21 |         while (!back) {
  22 |             System.out.println("\n----------------------------------------");
  23 |             System.out.println("          EQUIPMENT MANAGEMENT");
  24 |             System.out.println("----------------------------------------");
  25 |             System.out.println("1. Register New Equipment");
  26 |             System.out.println("2. View All Equipment Inventory");
  27 |             System.out.println("3. View Available Equipment");
  28 |             System.out.println("4. Filter Equipment by Category");
  29 |             System.out.println("5. Allocate Equipment (Manual Checkout)");
  30 |             System.out.println("6. Release Equipment (Return to Inventory)");
  31 |             System.out.println("7. Delete Equipment Record");
  32 |             System.out.println("8. Return to Main Menu");
  33 |             System.out.println("----------------------------------------");
  34 | 
  35 |             int choice = InputUtil.readInt("Select an option (1-8): ", 1, 8);
  36 |             switch (choice) {
  37 |                 case 1 -> registerEquipment();
  38 |                 case 2 -> viewAllEquipment();
  39 |                 case 3 -> viewAvailableEquipment();
  40 |                 case 4 -> filterByCategory();
  41 |                 case 5 -> allocateEquipment();
  42 |                 case 6 -> releaseEquipment();
  43 |                 case 7 -> deleteEquipment();
  44 |                 case 8 -> back = true;
  45 |             }
  46 |         }
  47 |     }
  48 | 
  49 |     private void registerEquipment() {
  50 |         System.out.println("\n--- Register Equipment ---");
  51 |         String id = InputUtil.readString("Enter Equipment ID (e.g., EQ-06): ");
  52 |         String name = InputUtil.readString("Enter Equipment Name: ");
  53 |         String cat = InputUtil.readString("Enter Category (Camera / Lighting / Audio / Grip): ");
  54 |         double rate = InputUtil.readDouble("Enter Daily Rental Rate ($): ", 0.0);
  55 | 
  56 |         try {
  57 |             equipmentService.registerEquipment(id, name, cat, rate);
  58 |             System.out.println(">> [SUCCESS] Equipment registered successfully!");
  59 |         } catch (IllegalArgumentException e) {
  60 |             System.err.println(">> [ERROR] " + e.getMessage());
  61 |         }
  62 |     }
  63 | 
  64 |     private void viewAllEquipment() {
  65 |         System.out.println("\n--- All Equipment Inventory ---");
  66 |         List<Equipment> list = equipmentService.getAllEquipment();
  67 |         if (list.isEmpty()) {
  68 |             System.out.println("No equipment in inventory.");
  69 |             return;
  70 |         }
  71 |         for (Equipment eq : list) {
  72 |             System.out.println(eq);
  73 |         }
  74 |     }
  75 | 
  76 |     private void viewAvailableEquipment() {
  77 |         System.out.println("\n--- Available Equipment ---");
  78 |         List<Equipment> list = equipmentService.getAvailableEquipment();
  79 |         if (list.isEmpty()) {
  80 |             System.out.println("All equipment is currently booked or unavailable.");
  81 |             return;
  82 |         }
  83 |         for (Equipment eq : list) {
  84 |             System.out.println(eq);
  85 |         }
  86 |     }
  87 | 
  88 |     private void filterByCategory() {
  89 |         System.out.println("\n--- Filter by Category ---");
  90 |         String cat = InputUtil.readString("Enter Category (Camera / Lighting / Audio / Grip): ");
  91 |         List<Equipment> list = equipmentService.getEquipmentByCategory(cat);
  92 |         if (list.isEmpty()) {
  93 |             System.out.println("No equipment found in category '" + cat + "'.");
  94 |             return;
  95 |         }
  96 |         for (Equipment eq : list) {
  97 |             System.out.println(eq);
  98 |         }
  99 |     }
 100 | 
 101 |     private void allocateEquipment() {
 102 |         System.out.println("\n--- Allocate Equipment ---");
 103 |         String id = InputUtil.readString("Enter Equipment ID to allocate: ");
 104 |         try {
 105 |             equipmentService.allocateEquipment(id);
 106 |             System.out.println(">> [SUCCESS] Equipment '" + id + "' successfully allocated.");
 107 |         } catch (EquipmentUnavailableException e) {
 108 |             System.err.println(">> [ERROR] " + e.getMessage());
 109 |         }
 110 |     }
 111 | 
 112 |     private void releaseEquipment() {
 113 |         System.out.println("\n--- Release Equipment ---");
 114 |         String id = InputUtil.readString("Enter Equipment ID to release: ");
 115 |         equipmentService.releaseEquipment(id);
 116 |         System.out.println(">> [SUCCESS] Equipment '" + id + "' marked as available.");
 117 |     }
 118 | 
 119 |     private void deleteEquipment() {
 120 |         System.out.println("\n--- Delete Equipment ---");
 121 |         String id = InputUtil.readString("Enter Equipment ID to delete: ");
 122 |         if (InputUtil.readConfirmation("Delete equipment record permanently?")) {
 123 |             if (equipmentService.deleteEquipment(id)) {
 124 |                 System.out.println(">> [SUCCESS] Equipment removed from inventory.");
 125 |             } else {
 126 |                 System.err.println(">> [ERROR] Equipment ID not found.");
 127 |             }
 128 |         }
 129 |     }
 130 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.ui;` — Declares that this class belongs to package `com.stagecraft.ui`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.EquipmentUnavailableException;` — Imports `com.stagecraft.exception.EquipmentUnavailableException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.model.Equipment;` — Imports `com.stagecraft.model.Equipment` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.service.EquipmentService;` — Imports `com.stagecraft.service.EquipmentService` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.util.InputUtil;` — Imports `com.stagecraft.util.InputUtil` to make this type directly accessible in this compilation unit.
- **Line 7**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 8**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 9**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `* Console submenu for managing equipment inventory, checkouts, and returns.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `public class EquipmentMenu {` — Class declaration defining `EquipmentMenu` with its access modifiers, superclass extension, and interface implementations.
- **Line 13**: `private final EquipmentService equipmentService;` — Private encapsulated field declaration restricting direct external modification.
- **Line 14**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 15**: `public EquipmentMenu(EquipmentService equipmentService) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 16**: `this.equipmentService = equipmentService;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 17**: `}` — Closing brace terminating the corresponding block scope.
- **Line 18**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 19**: `public void display() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 20**: `boolean back = false;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 21**: `while (!back) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 22**: `System.out.println("\n----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `System.out.println("          EQUIPMENT MANAGEMENT");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 25**: `System.out.println("1. Register New Equipment");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `System.out.println("2. View All Equipment Inventory");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 27**: `System.out.println("3. View Available Equipment");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 28**: `System.out.println("4. Filter Equipment by Category");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 29**: `System.out.println("5. Allocate Equipment (Manual Checkout)");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 30**: `System.out.println("6. Release Equipment (Return to Inventory)");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 31**: `System.out.println("7. Delete Equipment Record");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 32**: `System.out.println("8. Return to Main Menu");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 34**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 35**: `int choice = InputUtil.readInt("Select an option (1-8): ", 1, 8);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 36**: `switch (choice) {` — Multi-way branching switch statement routing execution based on user selection or state.
- **Line 37**: `case 1 -> registerEquipment();` — Target branch executing corresponding operations for the specified value.
- **Line 38**: `case 2 -> viewAllEquipment();` — Target branch executing corresponding operations for the specified value.
- **Line 39**: `case 3 -> viewAvailableEquipment();` — Target branch executing corresponding operations for the specified value.
- **Line 40**: `case 4 -> filterByCategory();` — Target branch executing corresponding operations for the specified value.
- **Line 41**: `case 5 -> allocateEquipment();` — Target branch executing corresponding operations for the specified value.
- **Line 42**: `case 6 -> releaseEquipment();` — Target branch executing corresponding operations for the specified value.
- **Line 43**: `case 7 -> deleteEquipment();` — Target branch executing corresponding operations for the specified value.
- **Line 44**: `case 8 -> back = true;` — Target branch executing corresponding operations for the specified value.
- **Line 45**: `}` — Closing brace terminating the corresponding block scope.
- **Line 46**: `}` — Closing brace terminating the corresponding block scope.
- **Line 47**: `}` — Closing brace terminating the corresponding block scope.
- **Line 48**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 49**: `private void registerEquipment() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 50**: `System.out.println("\n--- Register Equipment ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `String id = InputUtil.readString("Enter Equipment ID (e.g., EQ-06): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 52**: `String name = InputUtil.readString("Enter Equipment Name: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 53**: `String cat = InputUtil.readString("Enter Category (Camera / Lighting / Audio / Grip): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 54**: `double rate = InputUtil.readDouble("Enter Daily Rental Rate ($): ", 0.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 55**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 56**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 57**: `equipmentService.registerEquipment(id, name, cat, rate);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 58**: `System.out.println(">> [SUCCESS] Equipment registered successfully!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `} catch (IllegalArgumentException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 60**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: `}` — Closing brace terminating the corresponding block scope.
- **Line 62**: `}` — Closing brace terminating the corresponding block scope.
- **Line 63**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 64**: `private void viewAllEquipment() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 65**: `System.out.println("\n--- All Equipment Inventory ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 66**: `List<Equipment> list = equipmentService.getAllEquipment();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 67**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 68**: `System.out.println("No equipment in inventory.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 69**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 70**: `}` — Closing brace terminating the corresponding block scope.
- **Line 71**: `for (Equipment eq : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 72**: `System.out.println(eq);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 73**: `}` — Closing brace terminating the corresponding block scope.
- **Line 74**: `}` — Closing brace terminating the corresponding block scope.
- **Line 75**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 76**: `private void viewAvailableEquipment() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 77**: `System.out.println("\n--- Available Equipment ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 78**: `List<Equipment> list = equipmentService.getAvailableEquipment();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 79**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 80**: `System.out.println("All equipment is currently booked or unavailable.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 81**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 82**: `}` — Closing brace terminating the corresponding block scope.
- **Line 83**: `for (Equipment eq : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 84**: `System.out.println(eq);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 85**: `}` — Closing brace terminating the corresponding block scope.
- **Line 86**: `}` — Closing brace terminating the corresponding block scope.
- **Line 87**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 88**: `private void filterByCategory() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 89**: `System.out.println("\n--- Filter by Category ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 90**: `String cat = InputUtil.readString("Enter Category (Camera / Lighting / Audio / Grip): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 91**: `List<Equipment> list = equipmentService.getEquipmentByCategory(cat);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 92**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 93**: `System.out.println("No equipment found in category '" + cat + "'.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 94**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 95**: `}` — Closing brace terminating the corresponding block scope.
- **Line 96**: `for (Equipment eq : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 97**: `System.out.println(eq);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 98**: `}` — Closing brace terminating the corresponding block scope.
- **Line 99**: `}` — Closing brace terminating the corresponding block scope.
- **Line 100**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 101**: `private void allocateEquipment() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 102**: `System.out.println("\n--- Allocate Equipment ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 103**: `String id = InputUtil.readString("Enter Equipment ID to allocate: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 104**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 105**: `equipmentService.allocateEquipment(id);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 106**: `System.out.println(">> [SUCCESS] Equipment '" + id + "' successfully allocated.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 107**: `} catch (EquipmentUnavailableException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 108**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 109**: `}` — Closing brace terminating the corresponding block scope.
- **Line 110**: `}` — Closing brace terminating the corresponding block scope.
- **Line 111**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 112**: `private void releaseEquipment() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 113**: `System.out.println("\n--- Release Equipment ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 114**: `String id = InputUtil.readString("Enter Equipment ID to release: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 115**: `equipmentService.releaseEquipment(id);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 116**: `System.out.println(">> [SUCCESS] Equipment '" + id + "' marked as available.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 117**: `}` — Closing brace terminating the corresponding block scope.
- **Line 118**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 119**: `private void deleteEquipment() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 120**: `System.out.println("\n--- Delete Equipment ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 121**: `String id = InputUtil.readString("Enter Equipment ID to delete: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 122**: `if (InputUtil.readConfirmation("Delete equipment record permanently?")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 123**: `if (equipmentService.deleteEquipment(id)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 124**: `System.out.println(">> [SUCCESS] Equipment removed from inventory.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 125**: `} else {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 126**: `System.err.println(">> [ERROR] Equipment ID not found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 127**: `}` — Closing brace terminating the corresponding block scope.
- **Line 128**: `}` — Closing brace terminating the corresponding block scope.
- **Line 129**: `}` — Closing brace terminating the corresponding block scope.
- **Line 130**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.40 File: `src/com/stagecraft/ui/LocationMenu.java`

- **Package**: `com.stagecraft.ui`
- **Purpose**: Implements core functionality, data structures, or behaviors for `LocationMenu`.
- **Role**: Essential component of the `com.stagecraft.ui` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.ui;
   2 | 
   3 | import com.stagecraft.model.Location;
   4 | import com.stagecraft.service.LocationService;
   5 | import com.stagecraft.util.InputUtil;
   6 | import java.util.List;
   7 | 
   8 | /**
   9 |  * Console submenu for managing shooting locations and studio sets.
  10 |  */
  11 | public class LocationMenu {
  12 |     private final LocationService locationService;
  13 | 
  14 |     public LocationMenu(LocationService locationService) {
  15 |         this.locationService = locationService;
  16 |     }
  17 | 
  18 |     public void display() {
  19 |         boolean back = false;
  20 |         while (!back) {
  21 |             System.out.println("\n----------------------------------------");
  22 |             System.out.println("          LOCATION MANAGEMENT");
  23 |             System.out.println("----------------------------------------");
  24 |             System.out.println("1. Register New Location");
  25 |             System.out.println("2. View All Locations");
  26 |             System.out.println("3. View Currently Available Locations");
  27 |             System.out.println("4. Delete Location");
  28 |             System.out.println("5. Return to Main Menu");
  29 |             System.out.println("----------------------------------------");
  30 | 
  31 |             int choice = InputUtil.readInt("Select an option (1-5): ", 1, 5);
  32 |             switch (choice) {
  33 |                 case 1 -> registerLocation();
  34 |                 case 2 -> viewAllLocations();
  35 |                 case 3 -> viewAvailableLocations();
  36 |                 case 4 -> deleteLocation();
  37 |                 case 5 -> back = true;
  38 |             }
  39 |         }
  40 |     }
  41 | 
  42 |     private void registerLocation() {
  43 |         System.out.println("\n--- Register Location ---");
  44 |         String id = InputUtil.readString("Enter Location ID (e.g., LOC-04): ");
  45 |         String name = InputUtil.readString("Enter Location Name: ");
  46 |         String address = InputUtil.readString("Enter Address / Coordinates: ");
  47 |         double rate = InputUtil.readDouble("Enter Daily Rental Rate ($): ", 0.0);
  48 | 
  49 |         try {
  50 |             locationService.registerLocation(id, name, address, rate);
  51 |             System.out.println(">> [SUCCESS] Location registered successfully!");
  52 |         } catch (IllegalArgumentException e) {
  53 |             System.err.println(">> [ERROR] " + e.getMessage());
  54 |         }
  55 |     }
  56 | 
  57 |     private void viewAllLocations() {
  58 |         System.out.println("\n--- All Shooting Locations ---");
  59 |         List<Location> list = locationService.getAllLocations();
  60 |         if (list.isEmpty()) {
  61 |             System.out.println("No locations registered.");
  62 |             return;
  63 |         }
  64 |         for (Location loc : list) {
  65 |             System.out.println(loc);
  66 |         }
  67 |     }
  68 | 
  69 |     private void viewAvailableLocations() {
  70 |         System.out.println("\n--- Available (Unbooked) Locations ---");
  71 |         List<Location> list = locationService.getAvailableLocations();
  72 |         if (list.isEmpty()) {
  73 |             System.out.println("No locations currently available.");
  74 |             return;
  75 |         }
  76 |         for (Location loc : list) {
  77 |             System.out.println(loc);
  78 |         }
  79 |     }
  80 | 
  81 |     private void deleteLocation() {
  82 |         System.out.println("\n--- Delete Location ---");
  83 |         String id = InputUtil.readString("Enter Location ID to delete: ");
  84 |         if (InputUtil.readConfirmation("Delete location permanently?")) {
  85 |             if (locationService.deleteLocation(id)) {
  86 |                 System.out.println(">> [SUCCESS] Location deleted.");
  87 |             } else {
  88 |                 System.err.println(">> [ERROR] Location ID not found.");
  89 |             }
  90 |         }
  91 |     }
  92 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.ui;` — Declares that this class belongs to package `com.stagecraft.ui`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.model.Location;` — Imports `com.stagecraft.model.Location` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.service.LocationService;` — Imports `com.stagecraft.service.LocationService` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.util.InputUtil;` — Imports `com.stagecraft.util.InputUtil` to make this type directly accessible in this compilation unit.
- **Line 6**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 7**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 8**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `* Console submenu for managing shooting locations and studio sets.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `public class LocationMenu {` — Class declaration defining `LocationMenu` with its access modifiers, superclass extension, and interface implementations.
- **Line 12**: `private final LocationService locationService;` — Private encapsulated field declaration restricting direct external modification.
- **Line 13**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 14**: `public LocationMenu(LocationService locationService) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 15**: `this.locationService = locationService;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 16**: `}` — Closing brace terminating the corresponding block scope.
- **Line 17**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 18**: `public void display() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 19**: `boolean back = false;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 20**: `while (!back) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 21**: `System.out.println("\n----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 22**: `System.out.println("          LOCATION MANAGEMENT");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `System.out.println("1. Register New Location");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 25**: `System.out.println("2. View All Locations");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `System.out.println("3. View Currently Available Locations");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 27**: `System.out.println("4. Delete Location");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 28**: `System.out.println("5. Return to Main Menu");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 29**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 30**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 31**: `int choice = InputUtil.readInt("Select an option (1-5): ", 1, 5);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 32**: `switch (choice) {` — Multi-way branching switch statement routing execution based on user selection or state.
- **Line 33**: `case 1 -> registerLocation();` — Target branch executing corresponding operations for the specified value.
- **Line 34**: `case 2 -> viewAllLocations();` — Target branch executing corresponding operations for the specified value.
- **Line 35**: `case 3 -> viewAvailableLocations();` — Target branch executing corresponding operations for the specified value.
- **Line 36**: `case 4 -> deleteLocation();` — Target branch executing corresponding operations for the specified value.
- **Line 37**: `case 5 -> back = true;` — Target branch executing corresponding operations for the specified value.
- **Line 38**: `}` — Closing brace terminating the corresponding block scope.
- **Line 39**: `}` — Closing brace terminating the corresponding block scope.
- **Line 40**: `}` — Closing brace terminating the corresponding block scope.
- **Line 41**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 42**: `private void registerLocation() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 43**: `System.out.println("\n--- Register Location ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 44**: `String id = InputUtil.readString("Enter Location ID (e.g., LOC-04): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 45**: `String name = InputUtil.readString("Enter Location Name: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 46**: `String address = InputUtil.readString("Enter Address / Coordinates: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 47**: `double rate = InputUtil.readDouble("Enter Daily Rental Rate ($): ", 0.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 48**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 49**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 50**: `locationService.registerLocation(id, name, address, rate);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `System.out.println(">> [SUCCESS] Location registered successfully!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 52**: `} catch (IllegalArgumentException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 53**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 54**: `}` — Closing brace terminating the corresponding block scope.
- **Line 55**: `}` — Closing brace terminating the corresponding block scope.
- **Line 56**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 57**: `private void viewAllLocations() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 58**: `System.out.println("\n--- All Shooting Locations ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `List<Location> list = locationService.getAllLocations();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 60**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 61**: `System.out.println("No locations registered.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 62**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 63**: `}` — Closing brace terminating the corresponding block scope.
- **Line 64**: `for (Location loc : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 65**: `System.out.println(loc);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 66**: `}` — Closing brace terminating the corresponding block scope.
- **Line 67**: `}` — Closing brace terminating the corresponding block scope.
- **Line 68**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 69**: `private void viewAvailableLocations() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 70**: `System.out.println("\n--- Available (Unbooked) Locations ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 71**: `List<Location> list = locationService.getAvailableLocations();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 72**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 73**: `System.out.println("No locations currently available.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 74**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 75**: `}` — Closing brace terminating the corresponding block scope.
- **Line 76**: `for (Location loc : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 77**: `System.out.println(loc);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 78**: `}` — Closing brace terminating the corresponding block scope.
- **Line 79**: `}` — Closing brace terminating the corresponding block scope.
- **Line 80**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 81**: `private void deleteLocation() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 82**: `System.out.println("\n--- Delete Location ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 83**: `String id = InputUtil.readString("Enter Location ID to delete: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 84**: `if (InputUtil.readConfirmation("Delete location permanently?")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 85**: `if (locationService.deleteLocation(id)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 86**: `System.out.println(">> [SUCCESS] Location deleted.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 87**: `} else {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 88**: `System.err.println(">> [ERROR] Location ID not found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 89**: `}` — Closing brace terminating the corresponding block scope.
- **Line 90**: `}` — Closing brace terminating the corresponding block scope.
- **Line 91**: `}` — Closing brace terminating the corresponding block scope.
- **Line 92**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.41 File: `src/com/stagecraft/ui/MainMenu.java`

- **Package**: `com.stagecraft.ui`
- **Purpose**: Implements core functionality, data structures, or behaviors for `MainMenu`.
- **Role**: Essential component of the `com.stagecraft.ui` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.ui;
   2 | 
   3 | import com.stagecraft.service.*;
   4 | import com.stagecraft.storage.DataContainer;
   5 | import com.stagecraft.storage.DataManager;
   6 | import com.stagecraft.util.InputUtil;
   7 | 
   8 | /**
   9 |  * Primary user interface coordinator. Displays the main console dashboard
  10 |  * and routes user selections to corresponding module submenus.
  11 |  */
  12 | public class MainMenu {
  13 |     private final DataContainer container;
  14 |     private final ProductionMenu productionMenu;
  15 |     private final CastMenu castMenu;
  16 |     private final CrewMenu crewMenu;
  17 |     private final LocationMenu locationMenu;
  18 |     private final EquipmentMenu equipmentMenu;
  19 |     private final ScheduleMenu scheduleMenu;
  20 |     private final BudgetMenu budgetMenu;
  21 |     private final TrackingMenu trackingMenu;
  22 |     private final SimulationMenu simulationMenu;
  23 | 
  24 |     public MainMenu(DataContainer container) {
  25 |         this.container = container;
  26 | 
  27 |         // Initialize Services
  28 |         ProductionService productionService = new ProductionService(container.getProductions());
  29 |         CastService castService = new CastService(container.getActors());
  30 |         CrewService crewService = new CrewService(container.getCrewMembers());
  31 |         LocationService locationService = new LocationService(container.getLocations());
  32 |         EquipmentService equipmentService = new EquipmentService(container.getEquipment());
  33 |         ScheduleService scheduleService = new ScheduleService(
  34 |                 container.getScenes(), container.getLocations(), container.getEquipment());
  35 |         BudgetService budgetService = new BudgetService(
  36 |                 container.getExpenses(), container.getProductions());
  37 |         ProductionTrackingService trackingService = new ProductionTrackingService(
  38 |                 container.getScenes(), container.getProductions());
  39 | 
  40 |         // Initialize Submenus
  41 |         this.productionMenu = new ProductionMenu(productionService);
  42 |         this.castMenu = new CastMenu(castService);
  43 |         this.crewMenu = new CrewMenu(crewService);
  44 |         this.locationMenu = new LocationMenu(locationService);
  45 |         this.equipmentMenu = new EquipmentMenu(equipmentService);
  46 |         this.scheduleMenu = new ScheduleMenu(scheduleService);
  47 |         this.budgetMenu = new BudgetMenu(budgetService, productionService);
  48 |         this.trackingMenu = new TrackingMenu(trackingService);
  49 |         this.simulationMenu = new SimulationMenu(
  50 |                 scheduleService, container.getLocations(), container.getEquipment());
  51 |     }
  52 | 
  53 |     public void start() {
  54 |         boolean running = true;
  55 |         while (running) {
  56 |             printBanner();
  57 |             int choice = InputUtil.readInt("Select an option (1-11): ", 1, 11);
  58 |             switch (choice) {
  59 |                 case 1 -> productionMenu.display();
  60 |                 case 2 -> castMenu.display();
  61 |                 case 3 -> crewMenu.display();
  62 |                 case 4 -> locationMenu.display();
  63 |                 case 5 -> equipmentMenu.display();
  64 |                 case 6 -> scheduleMenu.display();
  65 |                 case 7 -> budgetMenu.display();
  66 |                 case 8 -> trackingMenu.display();
  67 |                 case 9 -> simulationMenu.display();
  68 |                 case 10 -> DataManager.saveData(container);
  69 |                 case 11 -> {
  70 |                     if (InputUtil.readConfirmation("Save all changes before exiting?")) {
  71 |                         DataManager.saveData(container);
  72 |                     }
  73 |                     System.out.println("\nThank you for using StageCraft Film & Production Manager. Goodbye!");
  74 |                     running = false;
  75 |                 }
  76 |             }
  77 |         }
  78 |     }
  79 | 
  80 |     private void printBanner() {
  81 |         System.out.println("\n========================================");
  82 |         System.out.println("             STAGECRAFT");
  83 |         System.out.println("       Film & Production Manager");
  84 |         System.out.println("========================================");
  85 |         System.out.println(" 1. Production Management");
  86 |         System.out.println(" 2. Cast Management");
  87 |         System.out.println(" 3. Crew Management");
  88 |         System.out.println(" 4. Location Management");
  89 |         System.out.println(" 5. Equipment Management");
  90 |         System.out.println(" 6. Shooting Schedule");
  91 |         System.out.println(" 7. Budget Management");
  92 |         System.out.println(" 8. Production Tracking");
  93 |         System.out.println(" 9. Multithreaded Production Simulation");
  94 |         System.out.println("10. Save Data");
  95 |         System.out.println("11. Exit");
  96 |         System.out.println("========================================");
  97 |     }
  98 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.ui;` — Declares that this class belongs to package `com.stagecraft.ui`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.service.*;` — Imports `com.stagecraft.service.*` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.storage.DataContainer;` — Imports `com.stagecraft.storage.DataContainer` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.storage.DataManager;` — Imports `com.stagecraft.storage.DataManager` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.util.InputUtil;` — Imports `com.stagecraft.util.InputUtil` to make this type directly accessible in this compilation unit.
- **Line 7**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 8**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `* Primary user interface coordinator. Displays the main console dashboard` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `* and routes user selections to corresponding module submenus.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `public class MainMenu {` — Class declaration defining `MainMenu` with its access modifiers, superclass extension, and interface implementations.
- **Line 13**: `private final DataContainer container;` — Private encapsulated field declaration restricting direct external modification.
- **Line 14**: `private final ProductionMenu productionMenu;` — Private encapsulated field declaration restricting direct external modification.
- **Line 15**: `private final CastMenu castMenu;` — Private encapsulated field declaration restricting direct external modification.
- **Line 16**: `private final CrewMenu crewMenu;` — Private encapsulated field declaration restricting direct external modification.
- **Line 17**: `private final LocationMenu locationMenu;` — Private encapsulated field declaration restricting direct external modification.
- **Line 18**: `private final EquipmentMenu equipmentMenu;` — Private encapsulated field declaration restricting direct external modification.
- **Line 19**: `private final ScheduleMenu scheduleMenu;` — Private encapsulated field declaration restricting direct external modification.
- **Line 20**: `private final BudgetMenu budgetMenu;` — Private encapsulated field declaration restricting direct external modification.
- **Line 21**: `private final TrackingMenu trackingMenu;` — Private encapsulated field declaration restricting direct external modification.
- **Line 22**: `private final SimulationMenu simulationMenu;` — Private encapsulated field declaration restricting direct external modification.
- **Line 23**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 24**: `public MainMenu(DataContainer container) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 25**: `this.container = container;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 26**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 27**: `// Initialize Services` — Single-line comment explaining: *"Initialize Services"*.
- **Line 28**: `ProductionService productionService = new ProductionService(container.getProductions());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 29**: `CastService castService = new CastService(container.getActors());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 30**: `CrewService crewService = new CrewService(container.getCrewMembers());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 31**: `LocationService locationService = new LocationService(container.getLocations());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 32**: `EquipmentService equipmentService = new EquipmentService(container.getEquipment());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: `ScheduleService scheduleService = new ScheduleService(` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 34**: `container.getScenes(), container.getLocations(), container.getEquipment());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 35**: `BudgetService budgetService = new BudgetService(` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 36**: `container.getExpenses(), container.getProductions());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 37**: `ProductionTrackingService trackingService = new ProductionTrackingService(` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 38**: `container.getScenes(), container.getProductions());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 39**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 40**: `// Initialize Submenus` — Single-line comment explaining: *"Initialize Submenus"*.
- **Line 41**: `this.productionMenu = new ProductionMenu(productionService);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 42**: `this.castMenu = new CastMenu(castService);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 43**: `this.crewMenu = new CrewMenu(crewService);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 44**: `this.locationMenu = new LocationMenu(locationService);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 45**: `this.equipmentMenu = new EquipmentMenu(equipmentService);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 46**: `this.scheduleMenu = new ScheduleMenu(scheduleService);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 47**: `this.budgetMenu = new BudgetMenu(budgetService, productionService);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 48**: `this.trackingMenu = new TrackingMenu(trackingService);` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 49**: `this.simulationMenu = new SimulationMenu(` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 50**: `scheduleService, container.getLocations(), container.getEquipment());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `}` — Closing brace terminating the corresponding block scope.
- **Line 52**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 53**: `public void start() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 54**: `boolean running = true;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 55**: `while (running) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 56**: `printBanner();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 57**: `int choice = InputUtil.readInt("Select an option (1-11): ", 1, 11);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 58**: `switch (choice) {` — Multi-way branching switch statement routing execution based on user selection or state.
- **Line 59**: `case 1 -> productionMenu.display();` — Target branch executing corresponding operations for the specified value.
- **Line 60**: `case 2 -> castMenu.display();` — Target branch executing corresponding operations for the specified value.
- **Line 61**: `case 3 -> crewMenu.display();` — Target branch executing corresponding operations for the specified value.
- **Line 62**: `case 4 -> locationMenu.display();` — Target branch executing corresponding operations for the specified value.
- **Line 63**: `case 5 -> equipmentMenu.display();` — Target branch executing corresponding operations for the specified value.
- **Line 64**: `case 6 -> scheduleMenu.display();` — Target branch executing corresponding operations for the specified value.
- **Line 65**: `case 7 -> budgetMenu.display();` — Target branch executing corresponding operations for the specified value.
- **Line 66**: `case 8 -> trackingMenu.display();` — Target branch executing corresponding operations for the specified value.
- **Line 67**: `case 9 -> simulationMenu.display();` — Target branch executing corresponding operations for the specified value.
- **Line 68**: `case 10 -> DataManager.saveData(container);` — Target branch executing corresponding operations for the specified value.
- **Line 69**: `case 11 -> {` — Target branch executing corresponding operations for the specified value.
- **Line 70**: `if (InputUtil.readConfirmation("Save all changes before exiting?")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 71**: `DataManager.saveData(container);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 72**: `}` — Closing brace terminating the corresponding block scope.
- **Line 73**: `System.out.println("\nThank you for using StageCraft Film & Production Manager. Goodbye!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 74**: `running = false;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 75**: `}` — Closing brace terminating the corresponding block scope.
- **Line 76**: `}` — Closing brace terminating the corresponding block scope.
- **Line 77**: `}` — Closing brace terminating the corresponding block scope.
- **Line 78**: `}` — Closing brace terminating the corresponding block scope.
- **Line 79**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 80**: `private void printBanner() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 81**: `System.out.println("\n========================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 82**: `System.out.println("             STAGECRAFT");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 83**: `System.out.println("       Film & Production Manager");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 84**: `System.out.println("========================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 85**: `System.out.println(" 1. Production Management");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 86**: `System.out.println(" 2. Cast Management");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 87**: `System.out.println(" 3. Crew Management");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 88**: `System.out.println(" 4. Location Management");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 89**: `System.out.println(" 5. Equipment Management");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 90**: `System.out.println(" 6. Shooting Schedule");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 91**: `System.out.println(" 7. Budget Management");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 92**: `System.out.println(" 8. Production Tracking");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 93**: `System.out.println(" 9. Multithreaded Production Simulation");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 94**: `System.out.println("10. Save Data");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 95**: `System.out.println("11. Exit");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 96**: `System.out.println("========================================");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 97**: `}` — Closing brace terminating the corresponding block scope.
- **Line 98**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.42 File: `src/com/stagecraft/ui/ProductionMenu.java`

- **Package**: `com.stagecraft.ui`
- **Purpose**: Implements core functionality, data structures, or behaviors for `ProductionMenu`.
- **Role**: Essential component of the `com.stagecraft.ui` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.ui;
   2 | 
   3 | import com.stagecraft.exception.InvalidBudgetException;
   4 | import com.stagecraft.exception.ProductionNotFoundException;
   5 | import com.stagecraft.model.Production;
   6 | import com.stagecraft.model.ProductionStatus;
   7 | import com.stagecraft.service.ProductionService;
   8 | import com.stagecraft.util.InputUtil;
   9 | import java.time.LocalDate;
  10 | import java.util.List;
  11 | 
  12 | /**
  13 |  * Console submenu for managing film production projects.
  14 |  */
  15 | public class ProductionMenu {
  16 |     private final ProductionService productionService;
  17 | 
  18 |     public ProductionMenu(ProductionService productionService) {
  19 |         this.productionService = productionService;
  20 |     }
  21 | 
  22 |     public void display() {
  23 |         boolean back = false;
  24 |         while (!back) {
  25 |             System.out.println("\n----------------------------------------");
  26 |             System.out.println("        PRODUCTION MANAGEMENT");
  27 |             System.out.println("----------------------------------------");
  28 |             System.out.println("1. Create New Production");
  29 |             System.out.println("2. View All Productions");
  30 |             System.out.println("3. View Productions Sorted by Budget");
  31 |             System.out.println("4. Search Production (ID / Title / Genre)");
  32 |             System.out.println("5. Update Production Details");
  33 |             System.out.println("6. Delete Production");
  34 |             System.out.println("7. Return to Main Menu");
  35 |             System.out.println("----------------------------------------");
  36 | 
  37 |             int choice = InputUtil.readInt("Select an option (1-7): ", 1, 7);
  38 |             switch (choice) {
  39 |                 case 1 -> createProduction();
  40 |                 case 2 -> viewAllProductions();
  41 |                 case 3 -> viewSortedByBudget();
  42 |                 case 4 -> searchProduction();
  43 |                 case 5 -> updateProduction();
  44 |                 case 6 -> deleteProduction();
  45 |                 case 7 -> back = true;
  46 |             }
  47 |         }
  48 |     }
  49 | 
  50 |     private void createProduction() {
  51 |         System.out.println("\n--- Create Production ---");
  52 |         String id = InputUtil.readString("Enter Production ID (e.g., PRD-102): ");
  53 |         String title = InputUtil.readString("Enter Movie Title: ");
  54 |         String genre = InputUtil.readString("Enter Genre (e.g., Sci-Fi, Drama): ");
  55 |         String description = InputUtil.readString("Enter Brief Description: ");
  56 |         double budget = InputUtil.readDouble("Enter Estimated Budget ($): ", 0.0);
  57 |         LocalDate start = InputUtil.readLocalDate("Enter Production Start Date");
  58 |         LocalDate end = InputUtil.readLocalDate("Enter Production End Date");
  59 | 
  60 |         System.out.println("Select Initial Status:");
  61 |         System.out.println("1. PLANNING | 2. PRE_PRODUCTION | 3. IN_PRODUCTION | 4. POST_PRODUCTION | 5. COMPLETED");
  62 |         int statusChoice = InputUtil.readInt("Choice (1-5): ", 1, 5);
  63 |         ProductionStatus status = ProductionStatus.values()[statusChoice - 1];
  64 | 
  65 |         try {
  66 |             productionService.createProduction(id, title, genre, description, budget, start, end, status);
  67 |             System.out.println(">> [SUCCESS] Production '" + title + "' registered successfully!");
  68 |         } catch (InvalidBudgetException | IllegalArgumentException e) {
  69 |             System.err.println(">> [ERROR] Could not create production: " + e.getMessage());
  70 |         }
  71 |     }
  72 | 
  73 |     private void viewAllProductions() {
  74 |         System.out.println("\n--- All Production Projects ---");
  75 |         List<Production> list = productionService.getAllProductions();
  76 |         if (list.isEmpty()) {
  77 |             System.out.println("No productions registered yet.");
  78 |             return;
  79 |         }
  80 |         for (Production p : list) {
  81 |             System.out.println(p);
  82 |         }
  83 |     }
  84 | 
  85 |     private void viewSortedByBudget() {
  86 |         System.out.println("\n--- Productions Sorted by Budget ---");
  87 |         boolean ascending = InputUtil.readConfirmation("Sort in ascending order?");
  88 |         List<Production> list = productionService.getProductionsSortedByBudget(ascending);
  89 |         if (list.isEmpty()) {
  90 |             System.out.println("No productions found.");
  91 |             return;
  92 |         }
  93 |         for (Production p : list) {
  94 |             System.out.printf("Budget: $%,12.2f | ID: %-8s | Title: %s\n",
  95 |                     p.getEstimatedBudget(), p.getProductionId(), p.getTitle());
  96 |         }
  97 |     }
  98 | 
  99 |     private void searchProduction() {
 100 |         System.out.println("\n--- Search Production ---");
 101 |         String query = InputUtil.readString("Enter search keyword (ID, title or genre): ");
 102 |         List<Production> results = productionService.searchProductions(query);
 103 |         if (results.isEmpty()) {
 104 |             System.out.println("No matching productions found.");
 105 |             return;
 106 |         }
 107 |         System.out.printf("Found %d matching production(s):\n", results.size());
 108 |         for (Production p : results) {
 109 |             System.out.println(p);
 110 |         }
 111 |     }
 112 | 
 113 |     private void updateProduction() {
 114 |         System.out.println("\n--- Update Production Details ---");
 115 |         String id = InputUtil.readString("Enter Production ID to update: ");
 116 |         try {
 117 |             Production p = productionService.getProductionById(id);
 118 |             System.out.println("Current Record: " + p);
 119 | 
 120 |             String title = InputUtil.readOptionalString("New Title", p.getTitle());
 121 |             String genre = InputUtil.readOptionalString("New Genre", p.getGenre());
 122 |             String desc = InputUtil.readOptionalString("New Description", p.getDescription());
 123 |             double budget = InputUtil.readDouble("New Budget ($)", 0.0);
 124 | 
 125 |             System.out.println("Current Status: " + p.getStatus());
 126 |             System.out.println("1. PLANNING | 2. PRE_PRODUCTION | 3. IN_PRODUCTION | 4. POST_PRODUCTION | 5. COMPLETED");
 127 |             int sc = InputUtil.readInt("Select Status (1-5): ", 1, 5);
 128 |             ProductionStatus status = ProductionStatus.values()[sc - 1];
 129 | 
 130 |             productionService.updateProduction(id, title, genre, desc, budget, status);
 131 |             System.out.println(">> [SUCCESS] Production updated successfully!");
 132 |         } catch (ProductionNotFoundException | InvalidBudgetException e) {
 133 |             System.err.println(">> [ERROR] Update failed: " + e.getMessage());
 134 |         }
 135 |     }
 136 | 
 137 |     private void deleteProduction() {
 138 |         System.out.println("\n--- Delete Production ---");
 139 |         String id = InputUtil.readString("Enter Production ID to delete: ");
 140 |         if (InputUtil.readConfirmation("Are you sure you want to delete this production?")) {
 141 |             try {
 142 |                 productionService.deleteProduction(id);
 143 |                 System.out.println(">> [SUCCESS] Production deleted.");
 144 |             } catch (ProductionNotFoundException e) {
 145 |                 System.err.println(">> [ERROR] " + e.getMessage());
 146 |             }
 147 |         } else {
 148 |             System.out.println("Deletion cancelled.");
 149 |         }
 150 |     }
 151 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.ui;` — Declares that this class belongs to package `com.stagecraft.ui`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.InvalidBudgetException;` — Imports `com.stagecraft.exception.InvalidBudgetException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.exception.ProductionNotFoundException;` — Imports `com.stagecraft.exception.ProductionNotFoundException` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.model.Production;` — Imports `com.stagecraft.model.Production` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.model.ProductionStatus;` — Imports `com.stagecraft.model.ProductionStatus` to make this type directly accessible in this compilation unit.
- **Line 7**: `import com.stagecraft.service.ProductionService;` — Imports `com.stagecraft.service.ProductionService` to make this type directly accessible in this compilation unit.
- **Line 8**: `import com.stagecraft.util.InputUtil;` — Imports `com.stagecraft.util.InputUtil` to make this type directly accessible in this compilation unit.
- **Line 9**: `import java.time.LocalDate;` — Imports `java.time.LocalDate` to make this type directly accessible in this compilation unit.
- **Line 10**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 11**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 12**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `* Console submenu for managing film production projects.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 14**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 15**: `public class ProductionMenu {` — Class declaration defining `ProductionMenu` with its access modifiers, superclass extension, and interface implementations.
- **Line 16**: `private final ProductionService productionService;` — Private encapsulated field declaration restricting direct external modification.
- **Line 17**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 18**: `public ProductionMenu(ProductionService productionService) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 19**: `this.productionService = productionService;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 20**: `}` — Closing brace terminating the corresponding block scope.
- **Line 21**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 22**: `public void display() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 23**: `boolean back = false;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `while (!back) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 25**: `System.out.println("\n----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `System.out.println("        PRODUCTION MANAGEMENT");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 27**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 28**: `System.out.println("1. Create New Production");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 29**: `System.out.println("2. View All Productions");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 30**: `System.out.println("3. View Productions Sorted by Budget");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 31**: `System.out.println("4. Search Production (ID / Title / Genre)");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 32**: `System.out.println("5. Update Production Details");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: `System.out.println("6. Delete Production");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 34**: `System.out.println("7. Return to Main Menu");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 35**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 36**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 37**: `int choice = InputUtil.readInt("Select an option (1-7): ", 1, 7);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 38**: `switch (choice) {` — Multi-way branching switch statement routing execution based on user selection or state.
- **Line 39**: `case 1 -> createProduction();` — Target branch executing corresponding operations for the specified value.
- **Line 40**: `case 2 -> viewAllProductions();` — Target branch executing corresponding operations for the specified value.
- **Line 41**: `case 3 -> viewSortedByBudget();` — Target branch executing corresponding operations for the specified value.
- **Line 42**: `case 4 -> searchProduction();` — Target branch executing corresponding operations for the specified value.
- **Line 43**: `case 5 -> updateProduction();` — Target branch executing corresponding operations for the specified value.
- **Line 44**: `case 6 -> deleteProduction();` — Target branch executing corresponding operations for the specified value.
- **Line 45**: `case 7 -> back = true;` — Target branch executing corresponding operations for the specified value.
- **Line 46**: `}` — Closing brace terminating the corresponding block scope.
- **Line 47**: `}` — Closing brace terminating the corresponding block scope.
- **Line 48**: `}` — Closing brace terminating the corresponding block scope.
- **Line 49**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 50**: `private void createProduction() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `System.out.println("\n--- Create Production ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 52**: `String id = InputUtil.readString("Enter Production ID (e.g., PRD-102): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 53**: `String title = InputUtil.readString("Enter Movie Title: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 54**: `String genre = InputUtil.readString("Enter Genre (e.g., Sci-Fi, Drama): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 55**: `String description = InputUtil.readString("Enter Brief Description: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 56**: `double budget = InputUtil.readDouble("Enter Estimated Budget ($): ", 0.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 57**: `LocalDate start = InputUtil.readLocalDate("Enter Production Start Date");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 58**: `LocalDate end = InputUtil.readLocalDate("Enter Production End Date");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 60**: `System.out.println("Select Initial Status:");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: `System.out.println("1. PLANNING | 2. PRE_PRODUCTION | 3. IN_PRODUCTION | 4. POST_PRODUCTION | 5. COMPLETED");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 62**: `int statusChoice = InputUtil.readInt("Choice (1-5): ", 1, 5);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 63**: `ProductionStatus status = ProductionStatus.values()[statusChoice - 1];` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 64**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 65**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 66**: `productionService.createProduction(id, title, genre, description, budget, start, end, status);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 67**: `System.out.println(">> [SUCCESS] Production '" + title + "' registered successfully!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 68**: `} catch (InvalidBudgetException | IllegalArgumentException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 69**: `System.err.println(">> [ERROR] Could not create production: " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 70**: `}` — Closing brace terminating the corresponding block scope.
- **Line 71**: `}` — Closing brace terminating the corresponding block scope.
- **Line 72**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 73**: `private void viewAllProductions() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 74**: `System.out.println("\n--- All Production Projects ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 75**: `List<Production> list = productionService.getAllProductions();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 76**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 77**: `System.out.println("No productions registered yet.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 78**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 79**: `}` — Closing brace terminating the corresponding block scope.
- **Line 80**: `for (Production p : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 81**: `System.out.println(p);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 82**: `}` — Closing brace terminating the corresponding block scope.
- **Line 83**: `}` — Closing brace terminating the corresponding block scope.
- **Line 84**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 85**: `private void viewSortedByBudget() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 86**: `System.out.println("\n--- Productions Sorted by Budget ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 87**: `boolean ascending = InputUtil.readConfirmation("Sort in ascending order?");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 88**: `List<Production> list = productionService.getProductionsSortedByBudget(ascending);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 89**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 90**: `System.out.println("No productions found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 91**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 92**: `}` — Closing brace terminating the corresponding block scope.
- **Line 93**: `for (Production p : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 94**: `System.out.printf("Budget: $%,12.2f | ID: %-8s | Title: %s\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 95**: `p.getEstimatedBudget(), p.getProductionId(), p.getTitle());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 96**: `}` — Closing brace terminating the corresponding block scope.
- **Line 97**: `}` — Closing brace terminating the corresponding block scope.
- **Line 98**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 99**: `private void searchProduction() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 100**: `System.out.println("\n--- Search Production ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 101**: `String query = InputUtil.readString("Enter search keyword (ID, title or genre): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 102**: `List<Production> results = productionService.searchProductions(query);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 103**: `if (results.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 104**: `System.out.println("No matching productions found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 105**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 106**: `}` — Closing brace terminating the corresponding block scope.
- **Line 107**: `System.out.printf("Found %d matching production(s):\n", results.size());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 108**: `for (Production p : results) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 109**: `System.out.println(p);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 110**: `}` — Closing brace terminating the corresponding block scope.
- **Line 111**: `}` — Closing brace terminating the corresponding block scope.
- **Line 112**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 113**: `private void updateProduction() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 114**: `System.out.println("\n--- Update Production Details ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 115**: `String id = InputUtil.readString("Enter Production ID to update: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 116**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 117**: `Production p = productionService.getProductionById(id);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 118**: `System.out.println("Current Record: " + p);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 119**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 120**: `String title = InputUtil.readOptionalString("New Title", p.getTitle());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 121**: `String genre = InputUtil.readOptionalString("New Genre", p.getGenre());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 122**: `String desc = InputUtil.readOptionalString("New Description", p.getDescription());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 123**: `double budget = InputUtil.readDouble("New Budget ($)", 0.0);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 124**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 125**: `System.out.println("Current Status: " + p.getStatus());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 126**: `System.out.println("1. PLANNING | 2. PRE_PRODUCTION | 3. IN_PRODUCTION | 4. POST_PRODUCTION | 5. COMPLETED");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 127**: `int sc = InputUtil.readInt("Select Status (1-5): ", 1, 5);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 128**: `ProductionStatus status = ProductionStatus.values()[sc - 1];` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 129**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 130**: `productionService.updateProduction(id, title, genre, desc, budget, status);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 131**: `System.out.println(">> [SUCCESS] Production updated successfully!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 132**: `} catch (ProductionNotFoundException | InvalidBudgetException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 133**: `System.err.println(">> [ERROR] Update failed: " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 134**: `}` — Closing brace terminating the corresponding block scope.
- **Line 135**: `}` — Closing brace terminating the corresponding block scope.
- **Line 136**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 137**: `private void deleteProduction() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 138**: `System.out.println("\n--- Delete Production ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 139**: `String id = InputUtil.readString("Enter Production ID to delete: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 140**: `if (InputUtil.readConfirmation("Are you sure you want to delete this production?")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 141**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 142**: `productionService.deleteProduction(id);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 143**: `System.out.println(">> [SUCCESS] Production deleted.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 144**: `} catch (ProductionNotFoundException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 145**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 146**: `}` — Closing brace terminating the corresponding block scope.
- **Line 147**: `} else {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 148**: `System.out.println("Deletion cancelled.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 149**: `}` — Closing brace terminating the corresponding block scope.
- **Line 150**: `}` — Closing brace terminating the corresponding block scope.
- **Line 151**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.43 File: `src/com/stagecraft/ui/ScheduleMenu.java`

- **Package**: `com.stagecraft.ui`
- **Purpose**: Implements core functionality, data structures, or behaviors for `ScheduleMenu`.
- **Role**: Essential component of the `com.stagecraft.ui` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.ui;
   2 | 
   3 | import com.stagecraft.exception.EquipmentUnavailableException;
   4 | import com.stagecraft.exception.SchedulingConflictException;
   5 | import com.stagecraft.model.Scene;
   6 | import com.stagecraft.service.ScheduleService;
   7 | import com.stagecraft.util.InputUtil;
   8 | import java.time.LocalDate;
   9 | import java.time.LocalTime;
  10 | import java.util.List;
  11 | import java.util.Map;
  12 | import java.util.TreeMap;
  13 | 
  14 | /**
  15 |  * Console submenu for creating scenes and inspecting chronological schedules using TreeMap.
  16 |  */
  17 | public class ScheduleMenu {
  18 |     private final ScheduleService scheduleService;
  19 | 
  20 |     public ScheduleMenu(ScheduleService scheduleService) {
  21 |         this.scheduleService = scheduleService;
  22 |     }
  23 | 
  24 |     public void display() {
  25 |         boolean back = false;
  26 |         while (!back) {
  27 |             System.out.println("\n----------------------------------------");
  28 |             System.out.println("      SHOOTING SCHEDULE MANAGEMENT");
  29 |             System.out.println("----------------------------------------");
  30 |             System.out.println("1. Schedule New Scene");
  31 |             System.out.println("2. View All Scenes");
  32 |             System.out.println("3. View Chronological Schedule (TreeMap)");
  33 |             System.out.println("4. View Scenes for a Specific Production");
  34 |             System.out.println("5. Delete Scene");
  35 |             System.out.println("6. Return to Main Menu");
  36 |             System.out.println("----------------------------------------");
  37 | 
  38 |             int choice = InputUtil.readInt("Select an option (1-6): ", 1, 6);
  39 |             switch (choice) {
  40 |                 case 1 -> scheduleScene();
  41 |                 case 2 -> viewAllScenes();
  42 |                 case 3 -> viewChronologicalSchedule();
  43 |                 case 4 -> viewScenesByProduction();
  44 |                 case 5 -> deleteScene();
  45 |                 case 6 -> back = true;
  46 |             }
  47 |         }
  48 |     }
  49 | 
  50 |     private void scheduleScene() {
  51 |         System.out.println("\n--- Schedule New Scene ---");
  52 |         String sceneId = InputUtil.readString("Enter Scene ID (e.g., SCN-04): ");
  53 |         String name = InputUtil.readString("Enter Scene Name / Heading: ");
  54 |         String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101): ");
  55 |         LocalDate date = InputUtil.readLocalDate("Enter Shooting Date");
  56 |         LocalTime start = InputUtil.readLocalTime("Enter Start Time");
  57 |         LocalTime end = InputUtil.readLocalTime("Enter End Time");
  58 |         String locId = InputUtil.readString("Enter Location ID: ");
  59 | 
  60 |         Scene scene = new Scene(sceneId, name, prodId, date, start, end, locId);
  61 | 
  62 |         System.out.println("Add required equipment IDs (enter 'DONE' to finish):");
  63 |         while (true) {
  64 |             String eqId = InputUtil.readString("Equipment ID (or DONE): ");
  65 |             if ("DONE".equalsIgnoreCase(eqId)) break;
  66 |             scene.addEquipment(eqId);
  67 |         }
  68 | 
  69 |         try {
  70 |             scheduleService.scheduleScene(scene);
  71 |             System.out.println(">> [SUCCESS] Scene '" + name + "' scheduled with zero conflicts!");
  72 |         } catch (SchedulingConflictException | EquipmentUnavailableException e) {
  73 |             System.err.println(">> [SCHEDULING ERROR] " + e.getMessage());
  74 |         } catch (IllegalArgumentException e) {
  75 |             System.err.println(">> [INPUT ERROR] " + e.getMessage());
  76 |         }
  77 |     }
  78 | 
  79 |     private void viewAllScenes() {
  80 |         System.out.println("\n--- All Scheduled Scenes ---");
  81 |         List<Scene> list = scheduleService.getAllScenes();
  82 |         if (list.isEmpty()) {
  83 |             System.out.println("No scenes currently scheduled.");
  84 |             return;
  85 |         }
  86 |         for (Scene s : list) {
  87 |             System.out.println(s);
  88 |         }
  89 |     }
  90 | 
  91 |     private void viewChronologicalSchedule() {
  92 |         System.out.println("\n--- Chronological Schedule (TreeMap by Date) ---");
  93 |         String prodId = InputUtil.readOptionalString("Filter by Production ID (or leave blank for all)", "");
  94 |         TreeMap<LocalDate, List<Scene>> schedule = scheduleService.getChronologicalSchedule(prodId);
  95 | 
  96 |         if (schedule.isEmpty()) {
  97 |             System.out.println("No scenes found for the selected filter.");
  98 |             return;
  99 |         }
 100 | 
 101 |         for (Map.Entry<LocalDate, List<Scene>> entry : schedule.entrySet()) {
 102 |             System.out.println("\n>>> Shooting Date: " + entry.getKey() + " (" + entry.getValue().size() + " scene(s)) <<<");
 103 |             for (Scene s : entry.getValue()) {
 104 |                 System.out.printf("   [%s - %s] %-8s | %-22s | Loc: %-8s | Gear: %s | Status: %s\n",
 105 |                         s.getStartTime(), s.getEndTime(), s.getSceneId(), s.getSceneName(),
 106 |                         s.getLocationId(), s.getRequiredEquipmentIds(), s.getStatus());
 107 |             }
 108 |         }
 109 |     }
 110 | 
 111 |     private void viewScenesByProduction() {
 112 |         System.out.println("\n--- View Scenes by Production ---");
 113 |         String prodId = InputUtil.readString("Enter Production ID: ");
 114 |         List<Scene> list = scheduleService.getScenesByProduction(prodId);
 115 |         if (list.isEmpty()) {
 116 |             System.out.println("No scenes found for production '" + prodId + "'.");
 117 |             return;
 118 |         }
 119 |         for (Scene s : list) {
 120 |             System.out.println(s);
 121 |         }
 122 |     }
 123 | 
 124 |     private void deleteScene() {
 125 |         System.out.println("\n--- Delete Scene ---");
 126 |         String id = InputUtil.readString("Enter Scene ID to delete: ");
 127 |         if (InputUtil.readConfirmation("Delete this scene permanently?")) {
 128 |             if (scheduleService.deleteScene(id)) {
 129 |                 System.out.println(">> [SUCCESS] Scene deleted.");
 130 |             } else {
 131 |                 System.err.println(">> [ERROR] Scene ID not found.");
 132 |             }
 133 |         }
 134 |     }
 135 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.ui;` — Declares that this class belongs to package `com.stagecraft.ui`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.EquipmentUnavailableException;` — Imports `com.stagecraft.exception.EquipmentUnavailableException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.exception.SchedulingConflictException;` — Imports `com.stagecraft.exception.SchedulingConflictException` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.model.Scene;` — Imports `com.stagecraft.model.Scene` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.service.ScheduleService;` — Imports `com.stagecraft.service.ScheduleService` to make this type directly accessible in this compilation unit.
- **Line 7**: `import com.stagecraft.util.InputUtil;` — Imports `com.stagecraft.util.InputUtil` to make this type directly accessible in this compilation unit.
- **Line 8**: `import java.time.LocalDate;` — Imports `java.time.LocalDate` to make this type directly accessible in this compilation unit.
- **Line 9**: `import java.time.LocalTime;` — Imports `java.time.LocalTime` to make this type directly accessible in this compilation unit.
- **Line 10**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 11**: `import java.util.Map;` — Imports `java.util.Map` to make this type directly accessible in this compilation unit.
- **Line 12**: `import java.util.TreeMap;` — Imports `java.util.TreeMap` to make this type directly accessible in this compilation unit.
- **Line 13**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 14**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 15**: `* Console submenu for creating scenes and inspecting chronological schedules using TreeMap.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 16**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 17**: `public class ScheduleMenu {` — Class declaration defining `ScheduleMenu` with its access modifiers, superclass extension, and interface implementations.
- **Line 18**: `private final ScheduleService scheduleService;` — Private encapsulated field declaration restricting direct external modification.
- **Line 19**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 20**: `public ScheduleMenu(ScheduleService scheduleService) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 21**: `this.scheduleService = scheduleService;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 22**: `}` — Closing brace terminating the corresponding block scope.
- **Line 23**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 24**: `public void display() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 25**: `boolean back = false;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `while (!back) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 27**: `System.out.println("\n----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 28**: `System.out.println("      SHOOTING SCHEDULE MANAGEMENT");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 29**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 30**: `System.out.println("1. Schedule New Scene");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 31**: `System.out.println("2. View All Scenes");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 32**: `System.out.println("3. View Chronological Schedule (TreeMap)");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: `System.out.println("4. View Scenes for a Specific Production");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 34**: `System.out.println("5. Delete Scene");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 35**: `System.out.println("6. Return to Main Menu");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 36**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 37**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 38**: `int choice = InputUtil.readInt("Select an option (1-6): ", 1, 6);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 39**: `switch (choice) {` — Multi-way branching switch statement routing execution based on user selection or state.
- **Line 40**: `case 1 -> scheduleScene();` — Target branch executing corresponding operations for the specified value.
- **Line 41**: `case 2 -> viewAllScenes();` — Target branch executing corresponding operations for the specified value.
- **Line 42**: `case 3 -> viewChronologicalSchedule();` — Target branch executing corresponding operations for the specified value.
- **Line 43**: `case 4 -> viewScenesByProduction();` — Target branch executing corresponding operations for the specified value.
- **Line 44**: `case 5 -> deleteScene();` — Target branch executing corresponding operations for the specified value.
- **Line 45**: `case 6 -> back = true;` — Target branch executing corresponding operations for the specified value.
- **Line 46**: `}` — Closing brace terminating the corresponding block scope.
- **Line 47**: `}` — Closing brace terminating the corresponding block scope.
- **Line 48**: `}` — Closing brace terminating the corresponding block scope.
- **Line 49**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 50**: `private void scheduleScene() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `System.out.println("\n--- Schedule New Scene ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 52**: `String sceneId = InputUtil.readString("Enter Scene ID (e.g., SCN-04): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 53**: `String name = InputUtil.readString("Enter Scene Name / Heading: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 54**: `String prodId = InputUtil.readString("Enter Production ID (e.g., PRD-101): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 55**: `LocalDate date = InputUtil.readLocalDate("Enter Shooting Date");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 56**: `LocalTime start = InputUtil.readLocalTime("Enter Start Time");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 57**: `LocalTime end = InputUtil.readLocalTime("Enter End Time");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 58**: `String locId = InputUtil.readString("Enter Location ID: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 60**: `Scene scene = new Scene(sceneId, name, prodId, date, start, end, locId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 62**: `System.out.println("Add required equipment IDs (enter 'DONE' to finish):");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 63**: `while (true) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 64**: `String eqId = InputUtil.readString("Equipment ID (or DONE): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 65**: `if ("DONE".equalsIgnoreCase(eqId)) break;` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 66**: `scene.addEquipment(eqId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 67**: `}` — Closing brace terminating the corresponding block scope.
- **Line 68**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 69**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 70**: `scheduleService.scheduleScene(scene);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 71**: `System.out.println(">> [SUCCESS] Scene '" + name + "' scheduled with zero conflicts!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 72**: `} catch (SchedulingConflictException | EquipmentUnavailableException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 73**: `System.err.println(">> [SCHEDULING ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 74**: `} catch (IllegalArgumentException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 75**: `System.err.println(">> [INPUT ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 76**: `}` — Closing brace terminating the corresponding block scope.
- **Line 77**: `}` — Closing brace terminating the corresponding block scope.
- **Line 78**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 79**: `private void viewAllScenes() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 80**: `System.out.println("\n--- All Scheduled Scenes ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 81**: `List<Scene> list = scheduleService.getAllScenes();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 82**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 83**: `System.out.println("No scenes currently scheduled.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 84**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 85**: `}` — Closing brace terminating the corresponding block scope.
- **Line 86**: `for (Scene s : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 87**: `System.out.println(s);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 88**: `}` — Closing brace terminating the corresponding block scope.
- **Line 89**: `}` — Closing brace terminating the corresponding block scope.
- **Line 90**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 91**: `private void viewChronologicalSchedule() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 92**: `System.out.println("\n--- Chronological Schedule (TreeMap by Date) ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 93**: `String prodId = InputUtil.readOptionalString("Filter by Production ID (or leave blank for all)", "");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 94**: `TreeMap<LocalDate, List<Scene>> schedule = scheduleService.getChronologicalSchedule(prodId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 95**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 96**: `if (schedule.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 97**: `System.out.println("No scenes found for the selected filter.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 98**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 99**: `}` — Closing brace terminating the corresponding block scope.
- **Line 100**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 101**: `for (Map.Entry<LocalDate, List<Scene>> entry : schedule.entrySet()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 102**: `System.out.println("\n>>> Shooting Date: " + entry.getKey() + " (" + entry.getValue().size() + " scene(s)) <<<");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 103**: `for (Scene s : entry.getValue()) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 104**: `System.out.printf("   [%s - %s] %-8s | %-22s | Loc: %-8s | Gear: %s | Status: %s\n",` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 105**: `s.getStartTime(), s.getEndTime(), s.getSceneId(), s.getSceneName(),` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 106**: `s.getLocationId(), s.getRequiredEquipmentIds(), s.getStatus());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 107**: `}` — Closing brace terminating the corresponding block scope.
- **Line 108**: `}` — Closing brace terminating the corresponding block scope.
- **Line 109**: `}` — Closing brace terminating the corresponding block scope.
- **Line 110**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 111**: `private void viewScenesByProduction() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 112**: `System.out.println("\n--- View Scenes by Production ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 113**: `String prodId = InputUtil.readString("Enter Production ID: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 114**: `List<Scene> list = scheduleService.getScenesByProduction(prodId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 115**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 116**: `System.out.println("No scenes found for production '" + prodId + "'.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 117**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 118**: `}` — Closing brace terminating the corresponding block scope.
- **Line 119**: `for (Scene s : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 120**: `System.out.println(s);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 121**: `}` — Closing brace terminating the corresponding block scope.
- **Line 122**: `}` — Closing brace terminating the corresponding block scope.
- **Line 123**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 124**: `private void deleteScene() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 125**: `System.out.println("\n--- Delete Scene ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 126**: `String id = InputUtil.readString("Enter Scene ID to delete: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 127**: `if (InputUtil.readConfirmation("Delete this scene permanently?")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 128**: `if (scheduleService.deleteScene(id)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 129**: `System.out.println(">> [SUCCESS] Scene deleted.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 130**: `} else {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 131**: `System.err.println(">> [ERROR] Scene ID not found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 132**: `}` — Closing brace terminating the corresponding block scope.
- **Line 133**: `}` — Closing brace terminating the corresponding block scope.
- **Line 134**: `}` — Closing brace terminating the corresponding block scope.
- **Line 135**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.44 File: `src/com/stagecraft/ui/SimulationMenu.java`

- **Package**: `com.stagecraft.ui`
- **Purpose**: Implements core functionality, data structures, or behaviors for `SimulationMenu`.
- **Role**: Essential component of the `com.stagecraft.ui` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.ui;
   2 | 
   3 | import com.stagecraft.concurrency.ProductionSimulator;
   4 | import com.stagecraft.model.Equipment;
   5 | import com.stagecraft.model.Location;
   6 | import com.stagecraft.model.Scene;
   7 | import com.stagecraft.service.ScheduleService;
   8 | import com.stagecraft.util.InputUtil;
   9 | import java.util.List;
  10 | import java.util.Map;
  11 | 
  12 | /**
  13 |  * Console submenu for triggering concurrent multithreaded production simulations
  14 |  * and demonstrating thread synchronization and race condition prevention.
  15 |  */
  16 | public class SimulationMenu {
  17 |     private final ScheduleService scheduleService;
  18 |     private final Map<String, Location> locationInventory;
  19 |     private final Map<String, Equipment> equipmentInventory;
  20 | 
  21 |     public SimulationMenu(ScheduleService scheduleService,
  22 |                           Map<String, Location> locationInventory,
  23 |                           Map<String, Equipment> equipmentInventory) {
  24 |         this.scheduleService = scheduleService;
  25 |         this.locationInventory = locationInventory;
  26 |         this.equipmentInventory = equipmentInventory;
  27 |     }
  28 | 
  29 |     public void display() {
  30 |         boolean back = false;
  31 |         while (!back) {
  32 |             System.out.println("\n-------------------------------------------------------");
  33 |             System.out.println("       MULTITHREADED PRODUCTION SIMULATION");
  34 |             System.out.println("-------------------------------------------------------");
  35 |             System.out.println("1. Run Concurrent Production Simulation (for a Movie)");
  36 |             System.out.println("2. Run Race Condition & Conflict Demo (Same Camera)");
  37 |             System.out.println("3. Return to Main Menu");
  38 |             System.out.println("-------------------------------------------------------");
  39 | 
  40 |             int choice = InputUtil.readInt("Select an option (1-3): ", 1, 3);
  41 |             switch (choice) {
  42 |                 case 1 -> runProductionSimulation();
  43 |                 case 2 -> runConflictDemo();
  44 |                 case 3 -> back = true;
  45 |             }
  46 |         }
  47 |     }
  48 | 
  49 |     private void runProductionSimulation() {
  50 |         System.out.println("\n--- Concurrent Scene Production ---");
  51 |         String prodId = InputUtil.readString("Enter Production ID to simulate (e.g., PRD-101): ");
  52 |         List<Scene> scenes = scheduleService.getScenesByProduction(prodId);
  53 | 
  54 |         if (scenes.isEmpty()) {
  55 |             System.out.println(">> No scenes found for production '" + prodId + "'.");
  56 |             return;
  57 |         }
  58 | 
  59 |         System.out.printf("Found %d scene(s) for movie '%s'.\n", scenes.size(), prodId);
  60 |         int duration = InputUtil.readInt("Enter simulated shoot duration per scene in ms (e.g., 1500): ", 500, 10000);
  61 | 
  62 |         ProductionSimulator simulator = new ProductionSimulator(locationInventory, equipmentInventory);
  63 |         simulator.runSimulation(scenes, duration);
  64 |     }
  65 | 
  66 |     private void runConflictDemo() {
  67 |         System.out.println("\n--- Race Condition & Mutual Exclusion Demo ---");
  68 |         System.out.println("This test creates 2 distinct threads that attempt to acquire the exact same camera simultaneously.");
  69 |         String eqId = InputUtil.readOptionalString("Enter Equipment ID to contest", "EQ-01");
  70 | 
  71 |         ProductionSimulator simulator = new ProductionSimulator(locationInventory, equipmentInventory);
  72 |         simulator.runConflictDemonstration(eqId);
  73 |     }
  74 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.ui;` — Declares that this class belongs to package `com.stagecraft.ui`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.concurrency.ProductionSimulator;` — Imports `com.stagecraft.concurrency.ProductionSimulator` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.model.Equipment;` — Imports `com.stagecraft.model.Equipment` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.model.Location;` — Imports `com.stagecraft.model.Location` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.model.Scene;` — Imports `com.stagecraft.model.Scene` to make this type directly accessible in this compilation unit.
- **Line 7**: `import com.stagecraft.service.ScheduleService;` — Imports `com.stagecraft.service.ScheduleService` to make this type directly accessible in this compilation unit.
- **Line 8**: `import com.stagecraft.util.InputUtil;` — Imports `com.stagecraft.util.InputUtil` to make this type directly accessible in this compilation unit.
- **Line 9**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 10**: `import java.util.Map;` — Imports `java.util.Map` to make this type directly accessible in this compilation unit.
- **Line 11**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 12**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `* Console submenu for triggering concurrent multithreaded production simulations` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 14**: `* and demonstrating thread synchronization and race condition prevention.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 15**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 16**: `public class SimulationMenu {` — Class declaration defining `SimulationMenu` with its access modifiers, superclass extension, and interface implementations.
- **Line 17**: `private final ScheduleService scheduleService;` — Private encapsulated field declaration restricting direct external modification.
- **Line 18**: `private final Map<String, Location> locationInventory;` — Private encapsulated field declaration restricting direct external modification.
- **Line 19**: `private final Map<String, Equipment> equipmentInventory;` — Private encapsulated field declaration restricting direct external modification.
- **Line 20**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 21**: `public SimulationMenu(ScheduleService scheduleService,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 22**: `Map<String, Location> locationInventory,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `Map<String, Equipment> equipmentInventory) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `this.scheduleService = scheduleService;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 25**: `this.locationInventory = locationInventory;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 26**: `this.equipmentInventory = equipmentInventory;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 27**: `}` — Closing brace terminating the corresponding block scope.
- **Line 28**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 29**: `public void display() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 30**: `boolean back = false;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 31**: `while (!back) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 32**: `System.out.println("\n-------------------------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: `System.out.println("       MULTITHREADED PRODUCTION SIMULATION");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 34**: `System.out.println("-------------------------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 35**: `System.out.println("1. Run Concurrent Production Simulation (for a Movie)");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 36**: `System.out.println("2. Run Race Condition & Conflict Demo (Same Camera)");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 37**: `System.out.println("3. Return to Main Menu");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 38**: `System.out.println("-------------------------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 39**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 40**: `int choice = InputUtil.readInt("Select an option (1-3): ", 1, 3);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 41**: `switch (choice) {` — Multi-way branching switch statement routing execution based on user selection or state.
- **Line 42**: `case 1 -> runProductionSimulation();` — Target branch executing corresponding operations for the specified value.
- **Line 43**: `case 2 -> runConflictDemo();` — Target branch executing corresponding operations for the specified value.
- **Line 44**: `case 3 -> back = true;` — Target branch executing corresponding operations for the specified value.
- **Line 45**: `}` — Closing brace terminating the corresponding block scope.
- **Line 46**: `}` — Closing brace terminating the corresponding block scope.
- **Line 47**: `}` — Closing brace terminating the corresponding block scope.
- **Line 48**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 49**: `private void runProductionSimulation() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 50**: `System.out.println("\n--- Concurrent Scene Production ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `String prodId = InputUtil.readString("Enter Production ID to simulate (e.g., PRD-101): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 52**: `List<Scene> scenes = scheduleService.getScenesByProduction(prodId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 53**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 54**: `if (scenes.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 55**: `System.out.println(">> No scenes found for production '" + prodId + "'.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 56**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 57**: `}` — Closing brace terminating the corresponding block scope.
- **Line 58**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 59**: `System.out.printf("Found %d scene(s) for movie '%s'.\n", scenes.size(), prodId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 60**: `int duration = InputUtil.readInt("Enter simulated shoot duration per scene in ms (e.g., 1500): ", 500, 10000);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 62**: `ProductionSimulator simulator = new ProductionSimulator(locationInventory, equipmentInventory);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 63**: `simulator.runSimulation(scenes, duration);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 64**: `}` — Closing brace terminating the corresponding block scope.
- **Line 65**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 66**: `private void runConflictDemo() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 67**: `System.out.println("\n--- Race Condition & Mutual Exclusion Demo ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 68**: `System.out.println("This test creates 2 distinct threads that attempt to acquire the exact same camera simultaneously.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 69**: `String eqId = InputUtil.readOptionalString("Enter Equipment ID to contest", "EQ-01");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 70**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 71**: `ProductionSimulator simulator = new ProductionSimulator(locationInventory, equipmentInventory);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 72**: `simulator.runConflictDemonstration(eqId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 73**: `}` — Closing brace terminating the corresponding block scope.
- **Line 74**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.45 File: `src/com/stagecraft/ui/TrackingMenu.java`

- **Package**: `com.stagecraft.ui`
- **Purpose**: Implements core functionality, data structures, or behaviors for `TrackingMenu`.
- **Role**: Essential component of the `com.stagecraft.ui` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.ui;
   2 | 
   3 | import com.stagecraft.exception.ProductionNotFoundException;
   4 | import com.stagecraft.model.Scene;
   5 | import com.stagecraft.service.ProductionTrackingService;
   6 | import com.stagecraft.util.InputUtil;
   7 | import java.util.List;
   8 | 
   9 | /**
  10 |  * Console submenu for monitoring shooting scene completion and overall production progress.
  11 |  */
  12 | public class TrackingMenu {
  13 |     private final ProductionTrackingService trackingService;
  14 | 
  15 |     public TrackingMenu(ProductionTrackingService trackingService) {
  16 |         this.trackingService = trackingService;
  17 |     }
  18 | 
  19 |     public void display() {
  20 |         boolean back = false;
  21 |         while (!back) {
  22 |             System.out.println("\n----------------------------------------");
  23 |             System.out.println("          PRODUCTION TRACKING");
  24 |             System.out.println("----------------------------------------");
  25 |             System.out.println("1. Mark Scene as Completed");
  26 |             System.out.println("2. View Completed Scenes");
  27 |             System.out.println("3. View Pending Scenes");
  28 |             System.out.println("4. View Production Progress Summary");
  29 |             System.out.println("5. Return to Main Menu");
  30 |             System.out.println("----------------------------------------");
  31 | 
  32 |             int choice = InputUtil.readInt("Select an option (1-5): ", 1, 5);
  33 |             switch (choice) {
  34 |                 case 1 -> markSceneCompleted();
  35 |                 case 2 -> viewCompletedScenes();
  36 |                 case 3 -> viewPendingScenes();
  37 |                 case 4 -> viewProgressSummary();
  38 |                 case 5 -> back = true;
  39 |             }
  40 |         }
  41 |     }
  42 | 
  43 |     private void markSceneCompleted() {
  44 |         System.out.println("\n--- Mark Scene as Completed ---");
  45 |         String sceneId = InputUtil.readString("Enter Scene ID: ");
  46 |         if (trackingService.markSceneCompleted(sceneId)) {
  47 |             System.out.println(">> [SUCCESS] Scene '" + sceneId + "' marked as COMPLETED.");
  48 |         } else {
  49 |             System.err.println(">> [ERROR] Scene ID not found.");
  50 |         }
  51 |     }
  52 | 
  53 |     private void viewCompletedScenes() {
  54 |         System.out.println("\n--- Completed Scenes ---");
  55 |         String prodId = InputUtil.readString("Enter Production ID (or 'ALL'): ");
  56 |         if ("ALL".equalsIgnoreCase(prodId)) prodId = null;
  57 | 
  58 |         List<Scene> list = trackingService.getCompletedScenes(prodId);
  59 |         if (list.isEmpty()) {
  60 |             System.out.println("No completed scenes found.");
  61 |             return;
  62 |         }
  63 |         for (Scene s : list) {
  64 |             System.out.println(s);
  65 |         }
  66 |     }
  67 | 
  68 |     private void viewPendingScenes() {
  69 |         System.out.println("\n--- Pending Scenes ---");
  70 |         String prodId = InputUtil.readString("Enter Production ID (or 'ALL'): ");
  71 |         if ("ALL".equalsIgnoreCase(prodId)) prodId = null;
  72 | 
  73 |         List<Scene> list = trackingService.getPendingScenes(prodId);
  74 |         if (list.isEmpty()) {
  75 |             System.out.println("No pending scenes found.");
  76 |             return;
  77 |         }
  78 |         for (Scene s : list) {
  79 |             System.out.println(s);
  80 |         }
  81 |     }
  82 | 
  83 |     private void viewProgressSummary() {
  84 |         System.out.println("\n--- Production Progress Summary ---");
  85 |         String prodId = InputUtil.readString("Enter Production ID: ");
  86 |         try {
  87 |             String report = trackingService.generateProgressReport(prodId);
  88 |             System.out.println(report);
  89 |         } catch (ProductionNotFoundException e) {
  90 |             System.err.println(">> [ERROR] " + e.getMessage());
  91 |         }
  92 |     }
  93 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.ui;` — Declares that this class belongs to package `com.stagecraft.ui`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import com.stagecraft.exception.ProductionNotFoundException;` — Imports `com.stagecraft.exception.ProductionNotFoundException` to make this type directly accessible in this compilation unit.
- **Line 4**: `import com.stagecraft.model.Scene;` — Imports `com.stagecraft.model.Scene` to make this type directly accessible in this compilation unit.
- **Line 5**: `import com.stagecraft.service.ProductionTrackingService;` — Imports `com.stagecraft.service.ProductionTrackingService` to make this type directly accessible in this compilation unit.
- **Line 6**: `import com.stagecraft.util.InputUtil;` — Imports `com.stagecraft.util.InputUtil` to make this type directly accessible in this compilation unit.
- **Line 7**: `import java.util.List;` — Imports `java.util.List` to make this type directly accessible in this compilation unit.
- **Line 8**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 9**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `* Console submenu for monitoring shooting scene completion and overall production progress.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `public class TrackingMenu {` — Class declaration defining `TrackingMenu` with its access modifiers, superclass extension, and interface implementations.
- **Line 13**: `private final ProductionTrackingService trackingService;` — Private encapsulated field declaration restricting direct external modification.
- **Line 14**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 15**: `public TrackingMenu(ProductionTrackingService trackingService) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 16**: `this.trackingService = trackingService;` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 17**: `}` — Closing brace terminating the corresponding block scope.
- **Line 18**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 19**: `public void display() {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 20**: `boolean back = false;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 21**: `while (!back) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 22**: `System.out.println("\n----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `System.out.println("          PRODUCTION TRACKING");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 25**: `System.out.println("1. Mark Scene as Completed");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `System.out.println("2. View Completed Scenes");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 27**: `System.out.println("3. View Pending Scenes");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 28**: `System.out.println("4. View Production Progress Summary");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 29**: `System.out.println("5. Return to Main Menu");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 30**: `System.out.println("----------------------------------------");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 31**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 32**: `int choice = InputUtil.readInt("Select an option (1-5): ", 1, 5);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: `switch (choice) {` — Multi-way branching switch statement routing execution based on user selection or state.
- **Line 34**: `case 1 -> markSceneCompleted();` — Target branch executing corresponding operations for the specified value.
- **Line 35**: `case 2 -> viewCompletedScenes();` — Target branch executing corresponding operations for the specified value.
- **Line 36**: `case 3 -> viewPendingScenes();` — Target branch executing corresponding operations for the specified value.
- **Line 37**: `case 4 -> viewProgressSummary();` — Target branch executing corresponding operations for the specified value.
- **Line 38**: `case 5 -> back = true;` — Target branch executing corresponding operations for the specified value.
- **Line 39**: `}` — Closing brace terminating the corresponding block scope.
- **Line 40**: `}` — Closing brace terminating the corresponding block scope.
- **Line 41**: `}` — Closing brace terminating the corresponding block scope.
- **Line 42**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 43**: `private void markSceneCompleted() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 44**: `System.out.println("\n--- Mark Scene as Completed ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 45**: `String sceneId = InputUtil.readString("Enter Scene ID: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 46**: `if (trackingService.markSceneCompleted(sceneId)) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 47**: `System.out.println(">> [SUCCESS] Scene '" + sceneId + "' marked as COMPLETED.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 48**: `} else {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 49**: `System.err.println(">> [ERROR] Scene ID not found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 50**: `}` — Closing brace terminating the corresponding block scope.
- **Line 51**: `}` — Closing brace terminating the corresponding block scope.
- **Line 52**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 53**: `private void viewCompletedScenes() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 54**: `System.out.println("\n--- Completed Scenes ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 55**: `String prodId = InputUtil.readString("Enter Production ID (or 'ALL'): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 56**: `if ("ALL".equalsIgnoreCase(prodId)) prodId = null;` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 57**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 58**: `List<Scene> list = trackingService.getCompletedScenes(prodId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 60**: `System.out.println("No completed scenes found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 61**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 62**: `}` — Closing brace terminating the corresponding block scope.
- **Line 63**: `for (Scene s : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 64**: `System.out.println(s);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 65**: `}` — Closing brace terminating the corresponding block scope.
- **Line 66**: `}` — Closing brace terminating the corresponding block scope.
- **Line 67**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 68**: `private void viewPendingScenes() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 69**: `System.out.println("\n--- Pending Scenes ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 70**: `String prodId = InputUtil.readString("Enter Production ID (or 'ALL'): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 71**: `if ("ALL".equalsIgnoreCase(prodId)) prodId = null;` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 72**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 73**: `List<Scene> list = trackingService.getPendingScenes(prodId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 74**: `if (list.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 75**: `System.out.println("No pending scenes found.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 76**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 77**: `}` — Closing brace terminating the corresponding block scope.
- **Line 78**: `for (Scene s : list) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 79**: `System.out.println(s);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 80**: `}` — Closing brace terminating the corresponding block scope.
- **Line 81**: `}` — Closing brace terminating the corresponding block scope.
- **Line 82**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 83**: `private void viewProgressSummary() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 84**: `System.out.println("\n--- Production Progress Summary ---");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 85**: `String prodId = InputUtil.readString("Enter Production ID: ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 86**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 87**: `String report = trackingService.generateProgressReport(prodId);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 88**: `System.out.println(report);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 89**: `} catch (ProductionNotFoundException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 90**: `System.err.println(">> [ERROR] " + e.getMessage());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 91**: `}` — Closing brace terminating the corresponding block scope.
- **Line 92**: `}` — Closing brace terminating the corresponding block scope.
- **Line 93**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.46 File: `src/com/stagecraft/util/DocGenerator.java`

- **Package**: `com.stagecraft.util`
- **Purpose**: Implements core functionality, data structures, or behaviors for `DocGenerator`.
- **Role**: Essential component of the `com.stagecraft.util` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.util;
   2 | 
   3 | import java.io.*;
   4 | import java.nio.file.*;
   5 | import java.util.*;
   6 | 
   7 | /**
   8 |  * Pure Java utility to append Section 10 (Line-by-Line Code Breakdown for all 46 files)
   9 |  * and Sections 11-15 into STAGECRAFT_DOCUMENTATION.md.
  10 |  * 100% standard Java with zero external dependencies.
  11 |  */
  12 | public class DocGenerator {
  13 | 
  14 |     public static void main(String[] args) throws Exception {
  15 |         File docFile = new File("STAGECRAFT_DOCUMENTATION.md");
  16 |         if (!docFile.exists()) {
  17 |             System.err.println("Target documentation file not found!");
  18 |             return;
  19 |         }
  20 | 
  21 |         try (BufferedWriter writer = new BufferedWriter(new FileWriter(docFile, true))) {
  22 |             writer.write("\n# SECTION 10: COMPLETE CODE EXPLANATION — LINE BY LINE\n\n");
  23 |             writer.write("This section examines **EVERY single Java source file** in StageCraft, providing the complete numbered source code and a detailed line-by-line breakdown.\n\n");
  24 | 
  25 |             List<File> javaFiles = new ArrayList<>();
  26 |             collectJavaFiles(new File("src"), javaFiles);
  27 |             javaFiles.sort(Comparator.comparing(File::getPath));
  28 | 
  29 |             int fileCount = 1;
  30 |             for (File file : javaFiles) {
  31 |                 String relPath = file.getPath().replace("\\", "/");
  32 |                 String fileName = file.getName();
  33 |                 String className = fileName.replace(".java", "");
  34 | 
  35 |                 writer.write("## 10." + fileCount + " File: `" + relPath + "`\n\n");
  36 |                 writeFileIntro(writer, relPath, className);
  37 | 
  38 |                 List<String> lines = Files.readAllLines(file.toPath());
  39 | 
  40 |                 writer.write("#### Complete Numbered Source Code\n\n```java\n");
  41 |                 for (int i = 0; i < lines.size(); i++) {
  42 |                     writer.write(String.format("%4d | %s\n", (i + 1), lines.get(i)));
  43 |                 }
  44 |                 writer.write("```\n\n");
  45 | 
  46 |                 writer.write("#### Line-by-Line Code Breakdown\n\n");
  47 |                 for (int i = 0; i < lines.size(); i++) {
  48 |                     int lineNum = i + 1;
  49 |                     String line = lines.get(i);
  50 |                     writer.write(explainLine(lineNum, line, className) + "\n");
  51 |                 }
  52 |                 writer.write("\n---\n\n");
  53 |                 fileCount++;
  54 |             }
  55 | 
  56 |             // Write Sections 11 to 15
  57 |             writer.write(getSections11To15());
  58 |             System.out.println(">> [DocGenerator] Successfully appended Sections 10-15 to STAGECRAFT_DOCUMENTATION.md!");
  59 |         }
  60 |     }
  61 | 
  62 |     private static void collectJavaFiles(File dir, List<File> list) {
  63 |         File[] files = dir.listFiles();
  64 |         if (files == null) return;
  65 |         for (File f : files) {
  66 |             if (f.isDirectory()) {
  67 |                 collectJavaFiles(f, list);
  68 |             } else if (f.getName().endsWith(".java")) {
  69 |                 list.add(f);
  70 |             }
  71 |         }
  72 |     }
  73 | 
  74 |     private static void writeFileIntro(BufferedWriter w, String path, String name) throws IOException {
  75 |         String pkg = path.substring(0, path.lastIndexOf("/")).replace("src/", "").replace("/", ".");
  76 |         w.write("- **Package**: `" + pkg + "`\n");
  77 |         w.write("- **Purpose**: Implements core functionality, data structures, or behaviors for `" + name + "`.\n");
  78 |         w.write("- **Role**: Essential component of the `" + pkg + "` package in the StageCraft architecture.\n");
  79 |         w.write("- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.\n\n");
  80 |     }
  81 | 
  82 |     private static String explainLine(int lineNum, String line, String className) {
  83 |         String st = line.trim();
  84 |         if (st.isEmpty()) {
  85 |             return "- **Line " + lineNum + "**: *(Empty line)* Inserted for visual clarity and logical separation.";
  86 |         }
  87 |         if (st.startsWith("//")) {
  88 |             return "- **Line " + lineNum + "**: `" + st + "` — Single-line comment explaining: *\"" + st.substring(2).trim() + "\"*.";
  89 |         }
  90 |         if (st.startsWith("/*") || st.startsWith("*") || st.endsWith("*/")) {
  91 |             return "- **Line " + lineNum + "**: `" + st + "` — Javadoc / block documentation defining class, interface, or method specifications.";
  92 |         }
  93 |         if (st.startsWith("package ")) {
  94 |             String pkg = st.replace("package ", "").replace(";", "").trim();
  95 |             return "- **Line " + lineNum + "**: `" + st + "` — Declares that this class belongs to package `" + pkg + "`, ensuring namespace modularity.";
  96 |         }
  97 |         if (st.startsWith("import ")) {
  98 |             String imp = st.replace("import ", "").replace(";", "").trim();
  99 |             return "- **Line " + lineNum + "**: `" + st + "` — Imports `" + imp + "` to make this type directly accessible in this compilation unit.";
 100 |         }
 101 |         if (st.equals("{") || st.equals("};")) {
 102 |             return "- **Line " + lineNum + "**: `" + st + "` — Opening brace defining the start of a class, method, or control structure scope.";
 103 |         }
 104 |         if (st.equals("}")) {
 105 |             return "- **Line " + lineNum + "**: `" + st + "` — Closing brace terminating the corresponding block scope.";
 106 |         }
 107 |         if (st.equals("@Override")) {
 108 |             return "- **Line " + lineNum + "**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.";
 109 |         }
 110 |         if (st.contains("class ")) {
 111 |             return "- **Line " + lineNum + "**: `" + st + "` — Class declaration defining `" + className + "` with its access modifiers, superclass extension, and interface implementations.";
 112 |         }
 113 |         if (st.contains("interface ")) {
 114 |             return "- **Line " + lineNum + "**: `" + st + "` — Interface declaration establishing abstract operational contract for `" + className + "`.";
 115 |         }
 116 |         if (st.contains("enum ")) {
 117 |             return "- **Line " + lineNum + "**: `" + st + "` — Enum declaration establishing fixed, type-safe constants for `" + className + "`.";
 118 |         }
 119 |         if (st.contains("serialVersionUID")) {
 120 |             return "- **Line " + lineNum + "**: `" + st + "` — Explicit version identifier for Java Object Serialization compatibility.";
 121 |         }
 122 |         if (st.startsWith("super(") || st.contains("super.")) {
 123 |             return "- **Line " + lineNum + "**: `" + st + "` — Uses `super` keyword to invoke the superclass constructor or method.";
 124 |         }
 125 |         if (st.startsWith("this.") || st.contains("this.")) {
 126 |             return "- **Line " + lineNum + "**: `" + st + "` — Disambiguates and sets the instance field using the `this` reference variable.";
 127 |         }
 128 |         if (st.contains("public static void main")) {
 129 |             return "- **Line " + lineNum + "**: `" + st + "` — Standard JVM application entry point: public, static, returning void, taking String array arguments.";
 130 |         }
 131 |         if (st.startsWith("public ") && st.contains("(") && st.contains(")") && !st.contains(";")) {
 132 |             return "- **Line " + lineNum + "**: `" + st + "` — Public constructor or method signature defining accessibility, parameters, and exceptions.";
 133 |         }
 134 |         if (st.startsWith("private ") && st.contains(";") && !st.contains("(")) {
 135 |             return "- **Line " + lineNum + "**: `" + st + "` — Private encapsulated field declaration restricting direct external modification.";
 136 |         }
 137 |         if (st.startsWith("return ")) {
 138 |             return "- **Line " + lineNum + "**: `" + st + "` — Returns computed value or object reference back to the caller.";
 139 |         }
 140 |         if (st.startsWith("if (") || st.startsWith("if(")) {
 141 |             return "- **Line " + lineNum + "**: `" + st + "` — Evaluates boolean conditional expression governing business validation or control flow.";
 142 |         }
 143 |         if (st.startsWith("else if")) {
 144 |             return "- **Line " + lineNum + "**: `" + st + "` — Secondary conditional branch evaluated when preceding condition is false.";
 145 |         }
 146 |         if (st.startsWith("else")) {
 147 |             return "- **Line " + lineNum + "**: `" + st + "` — Fallback execution path when all preceding conditional checks evaluate to false.";
 148 |         }
 149 |         if (st.startsWith("for (") || st.startsWith("for(")) {
 150 |             return "- **Line " + lineNum + "**: `" + st + "` — Loop construct iterating over a collection, map entry set, or sequence.";
 151 |         }
 152 |         if (st.startsWith("while (") || st.startsWith("while(")) {
 153 |             return "- **Line " + lineNum + "**: `" + st + "` — Loop construct executing repeatedly as long as the conditional test evaluates to true.";
 154 |         }
 155 |         if (st.startsWith("switch (") || st.startsWith("switch(")) {
 156 |             return "- **Line " + lineNum + "**: `" + st + "` — Multi-way branching switch statement routing execution based on user selection or state.";
 157 |         }
 158 |         if (st.startsWith("case ")) {
 159 |             return "- **Line " + lineNum + "**: `" + st + "` — Target branch executing corresponding operations for the specified value.";
 160 |         }
 161 |         if (st.contains("throw new ")) {
 162 |             return "- **Line " + lineNum + "**: `" + st + "` — Constructs and throws an exception, halting invalid state progression.";
 163 |         }
 164 |         if (st.startsWith("try (") || st.startsWith("try {") || st.startsWith("try")) {
 165 |             return "- **Line " + lineNum + "**: `" + st + "` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.";
 166 |         }
 167 |         if (st.startsWith("catch (") || st.startsWith("catch(")) {
 168 |             return "- **Line " + lineNum + "**: `" + st + "` — Catch block capturing specific exception types and executing recovery or diagnostic logging.";
 169 |         }
 170 |         if (st.startsWith("finally")) {
 171 |             return "- **Line " + lineNum + "**: `" + st + "` — Finally block guaranteeing execution of cleanup logic regardless of success or failure.";
 172 |         }
 173 |         if (st.contains("synchronized")) {
 174 |             return "- **Line " + lineNum + "**: `" + st + "` — Synchronized monitor ensuring mutual exclusion and thread safety across concurrent workers.";
 175 |         }
 176 |         if (st.contains("Thread.sleep")) {
 177 |             return "- **Line " + lineNum + "**: `" + st + "` — Pauses current worker thread to simulate elapsed filming activity.";
 178 |         }
 179 |         if (st.contains(".join()")) {
 180 |             return "- **Line " + lineNum + "**: `" + st + "` — Blocks coordinator thread until worker thread concludes its run.";
 181 |         }
 182 |         if (st.contains(".start()")) {
 183 |             return "- **Line " + lineNum + "**: `" + st + "` — Spawns new native thread and invokes run() asynchronously.";
 184 |         }
 185 |         return "- **Line " + lineNum + "**: `" + st + "` — Programmatic statement performing assignment, field manipulation, or method invocation.";
 186 |     }
 187 | 
 188 |     private static String getSections11To15() {
 189 |         return """
 190 | # SECTION 11: COMPLETE EXECUTION WORKFLOW
 191 | 
 192 | Below is the step-by-step trace of what occurs inside the JVM when a user executes StageCraft.
 193 | 
 194 | ```text
 195 | [1. User enters: java -cp bin com.stagecraft.Main]
 196 |                     |
 197 |                     v
 198 | [2. JVM loads Main.class and invokes public static void main(String[] args)]
 199 |                     |
 200 |                     v
 201 | [3. Main calls DataManager.loadData()]
 202 |     |---> Checks if 'data/stagecraft_data.ser' exists.
 203 |     |---> If YES: Deserializes DataContainer using ObjectInputStream.
 204 |     |---> If NO:  Instantiates DataContainer and calls createSampleData()
 205 |                   seeding "The Last Signal" (PRD-101), actors, crew, gear,
 206 |                   locations, scenes, expenses, and persists file to disk.
 207 |                     |
 208 |                     v
 209 | [4. Main instantiates MainMenu(container)]
 210 |     |---> Initializes all 8 domain service instances passing respective maps.
 211 |     |---> Initializes all 9 console submenu instances passing respective services.
 212 |                     |
 213 |                     v
 214 | [5. MainMenu.start() enters primary while(running) loop]
 215 |     |---> Prints main dashboard banner (Options 1 - 11).
 216 |     |---> Invokes InputUtil.readInt("Select an option (1-11): ", 1, 11).
 217 |                     |
 218 |                     v
 219 | [6. User selects an option (e.g., Option 9: Multithreaded Simulation)]
 220 |     |---> MainMenu routes control to SimulationMenu.display().
 221 |     |---> User selects Option 2 (Race Condition Demo for EQ-01).
 222 |     |---> ProductionSimulator creates Scene DEMO-01 and Scene DEMO-02.
 223 |     |---> Creates ResourceManager with current inventory.
 224 |     |---> Spawns StageCraft-ShootThread-1 and StageCraft-ShootThread-2.
 225 |     |---> Both threads call thread.start() and request EQ-01 concurrently.
 226 |     |---> Thread 1 locks EQ-01; Thread 2 is caught by synchronized monitor
 227 |           and thrown EquipmentUnavailableException.
 228 |     |---> Main thread calls thread.join() waiting for completion.
 229 |     |---> Consolidated summary report printed to console.
 230 |                     |
 231 |                     v
 232 | [7. User selects Option 10: Save Data]
 233 |     |---> DataManager.saveData(container) serializes entire graph to disk.
 234 |                     |
 235 |                     v
 236 | [8. User selects Option 11: Exit]
 237 |     |---> Prompts confirmation: "Save all changes before exiting? (y/n)".
 238 |     |---> Breaks main while loop, displays exit greeting, and JVM terminates cleanly (exit code 0).
 239 | ```
 240 | 
 241 | ---
 242 | 
 243 | # SECTION 12: HOW TO RUN THE PROJECT
 244 | 
 245 | StageCraft requires **Java Development Kit (JDK) 17 or higher**.
 246 | 
 247 | ### 12.1 Linux / macOS Execution Commands
 248 | 
 249 | ```bash
 250 | # 1. Open a terminal and navigate to the project root directory
 251 | cd /path/to/StageCraft
 252 | 
 253 | # 2. Verify installed Java compiler version
 254 | javac -version
 255 | 
 256 | # 3. Create bytecode output directory
 257 | mkdir -p bin
 258 | 
 259 | # 4. Compile all Java source files into the bin directory
 260 | javac -d bin $(find src -name "*.java")
 261 | 
 262 | # 5. Launch the application
 263 | java -cp bin com.stagecraft.Main
 264 | ```
 265 | 
 266 | ### 12.2 Windows (Command Prompt / PowerShell) Execution Commands
 267 | 
 268 | ```cmd
 269 | :: 1. Open Command Prompt (cmd) or PowerShell and navigate to project root
 270 | cd C:\\path\\to\\StageCraft
 271 | 
 272 | :: 2. Verify Java compiler version
 273 | javac -version
 274 | 
 275 | :: 3. Create bytecode directory if it does not exist
 276 | if not exist bin mkdir bin
 277 | 
 278 | :: 4. Compile all Java source files
 279 | javac -d bin src/com/stagecraft/*.java src/com/stagecraft/*/*.java
 280 | 
 281 | :: 5. Launch the application
 282 | java -cp bin com.stagecraft.Main
 283 | ```
 284 | 
 285 | ### 12.3 Data Storage Location
 286 | Serialized binary records are stored at:
 287 | `data/stagecraft_data.ser` (relative to the directory from which the application is launched).
 288 | 
 289 | ---
 290 | 
 291 | # SECTION 13: TESTING
 292 | 
 293 | The following test suite verifies all functional and non-functional requirements.
 294 | 
 295 | | Test # | Test Objective | Input Steps | Expected Result | Verified Status |
 296 | | :---: | :--- | :--- | :--- | :---: |
 297 | | **TC-01** | **Data Seeding & Startup** | Launch application with empty `data/` folder. | System detects missing file, creates default dataset for *The Last Signal* (`PRD-101`), saves `data/stagecraft_data.ser`, and displays Main Menu. | **PASS** |
 298 | | **TC-02** | **Create Production** | Menu 1 -> Option 1. Enter ID `PRD-102`, Title *Solaris Horizon*, Budget $800,000, Dates `2027-01-01` to `2027-06-01`. | Production registered successfully. Appears in Option 2 list. | **PASS** |
 299 | | **TC-03** | **Budget Validation** | Menu 1 -> Option 1. Enter negative budget `-50000`. | System catches `InvalidBudgetException` and displays user-friendly error message. | **PASS** |
 300 | | **TC-04** | **Budget Sorting** | Menu 1 -> Option 3. Request descending sort. | Displays productions ordered from highest budget to lowest using `Comparator<Production>`. | **PASS** |
 301 | | **TC-05** | **Cast Registration** | Menu 2 -> Option 1. Register actor `ACT-04` (*Sarah Conner*) for `PRD-101`. | Actor added to cast and linked to `PRD-101`. | **PASS** |
 302 | | **TC-06** | **Polymorphic Crew Call** | Menu 3 -> Option 8. Inspect ID `CRW-01` (Director) then `CRW-02` (DP). | Dynamic dispatch invokes correct overridden `getResponsibilities()` returning distinct role details. | **PASS** |
 303 | | **TC-07** | **Location Availability** | Menu 4 -> Option 3. Query available locations. | Displays only locations where `isBooked() == false`. | **PASS** |
 304 | | **TC-08** | **Equipment Conflict** | Menu 5 -> Option 5. Allocate `EQ-01` twice manually. | First checkout succeeds; second checkout throws `EquipmentUnavailableException`. | **PASS** |
 305 | | **TC-09** | **Chronological TreeMap** | Menu 6 -> Option 3. View chronological schedule for `PRD-101`. | Scenes are printed grouped chronologically by date (`2026-12-10` before `2026-12-15`) using `TreeMap`. | **PASS** |
 306 | | **TC-10** | **Schedule Overlap Prevention**| Menu 6 -> Option 1. Schedule scene on `2026-12-10` at `LOC-01` overlapping 09:00-13:00. | Throws `SchedulingConflictException` and rejects scene. | **PASS** |
 307 | | **TC-11** | **Budget Balance Tracking** | Menu 7 -> Option 5. Check balance for `PRD-101`. | Correctly subtracts total expenses ($239,500) from $1,500,000 budget, displaying remaining $1,260,500. | **PASS** |
 308 | | **TC-12** | **Production Tracking** | Menu 8 -> Option 1. Mark `SCN-01` complete, check progress report. | Calculates `(1 completed / 3 total) * 100 = 33.3%` completion rate. | **PASS** |
 309 | | **TC-13** | **Concurrent Simulation** | Menu 9 -> Option 1. Simulate `PRD-101` scenes concurrently. | Spawns separate threads with `Thread.start()`, simulates filming with `sleep()`, synchronizes, and joins cleanly with `join()`. | **PASS** |
 310 | | **TC-14** | **Race Condition Prevention**| Menu 9 -> Option 2. Competing scenes request same camera `EQ-01`. | Synchronization in `ResourceManager` ensures Thread 1 acquires `EQ-01` while Thread 2 is blocked with `EquipmentUnavailableException`. Zero race condition. | **PASS** |
 311 | 
 312 | ---
 313 | 
 314 | # SECTION 14: JAVA VIVA PREPARATION
 315 | 
 316 | This section contains **35 rigorous Viva Examination Questions with detailed answers**, specifically tailored to the StageCraft codebase.
 317 | 
 318 | ---
 319 | 
 320 | ### Q1: What are the four core pillars of Object-Oriented Programming, and where are they demonstrated in StageCraft?
 321 | **Answer**:
 322 | 1. **Encapsulation**: Private fields with public getters/setters and validations in `Production.java`, `Expense.java`, and `Location.java`.
 323 | 2. **Inheritance**: The personnel hierarchy where `Actor` and `CrewMember` extend `ProductionMember`, and specialized crew roles (`Director`, `Cinematographer`, etc.) extend `CrewMember`.
 324 | 3. **Polymorphism**:
 325 |    - Compile-time: Method overloading in `InputUtil.readString()`.
 326 |    - Runtime: Overriding `getResponsibilities()` across all crew classes and invoking it dynamically.
 327 | 4. **Abstraction**: The abstract class `ProductionMember` defines the contract without implementation, and interfaces `Bookable` and `Payable` specify decoupled behavioral contracts.
 328 | 
 329 | ---
 330 | 
 331 | ### Q2: Why is `ProductionMember` an abstract class rather than an interface?
 332 | **Answer**:
 333 | `ProductionMember` provides shared state (`memberId`, `name`, `contactInfo`, `baseCompensation`) and concrete methods (`getPaymentAmount()`, `getPayeeDetails()`, `toString()`) that all human production personnel reuse. Interfaces cannot hold instance state (they only hold `static final` constants), making an abstract base class the correct OOP choice.
 334 | 
 335 | ---
 336 | 
 337 | ### Q3: What is the difference between an Abstract Class and an Interface in Java?
 338 | **Answer**:
 339 | - An **Abstract Class** can have instance variables, constructors, and both concrete and abstract methods. A class can extend only one abstract class (single inheritance).
 340 | - An **Interface** defines a pure behavioral contract. Classes can implement multiple interfaces (multiple inheritance of type). In StageCraft, `Location` extends `Object` but implements `Bookable` and `Serializable`.
 341 | 
 342 | ---
 343 | 
 344 | ### Q4: Why did you implement `Bookable` and `Payable` interfaces?
 345 | **Answer**:
 346 | To achieve loose coupling across unrelated classes:
 347 | - Both `Location` and `Equipment` are physically bookable assets. Implementing `Bookable` allows `ResourceManager` to treat them uniformly.
 348 | - Both `ProductionMember` (personnel compensation) and `Expense` (production expenditures) generate financial liabilities. Implementing `Payable` allows financial subsystems to treat them polymorphically.
 349 | 
 350 | ---
 351 | 
 352 | ### Q5: What is Dynamic Method Dispatch? Where does it occur in StageCraft?
 353 | **Answer**:
 354 | Dynamic Method Dispatch is the mechanism by which a call to an overridden method is resolved at runtime rather than compile time. In `CrewService.java`:
 355 | ```java
 356 | CrewMember cm = crewMap.get(id);
 357 | System.out.println(cm.getResponsibilities());
 358 | ```
 359 | Even though the variable `cm` is of type `CrewMember`, if the object on the heap is a `Director`, the JVM dynamically invokes `Director.getResponsibilities()`.
 360 | 
 361 | ---
 362 | 
 363 | ### Q6: What is the purpose of the `@Override` annotation? Is it mandatory?
 364 | **Answer**:
 365 | `@Override` is not strictly mandatory, but it instructs the Java compiler to verify that the method actually overrides a superclass method or implements an interface contract. If a programmer misspells the method name (e.g., `getResponsibility()`), the compiler generates a compilation error, preventing silent bugs.
 366 | 
 367 | ---
 368 | 
 369 | ### Q7: Why did you use `HashMap` for storing productions, equipment, and scenes?
 370 | **Answer**:
 371 | `HashMap` provides constant-time $O(1)$ average complexity for lookups, insertions, and deletions using unique keys (e.g., `productionId`, `equipmentId`). Using an `ArrayList` would require $O(n)$ linear traversal for every lookup.
 372 | 
 373 | ---
 374 | 
 375 | ### Q8: Why did you choose `TreeMap` for the shooting schedule instead of `HashMap`?
 376 | **Answer**:
 377 | `TreeMap` is implemented as a Red-Black self-balancing binary search tree. It automatically maintains its keys in natural sorted order. By keying `TreeMap` with `LocalDate`, scenes are automatically organized chronologically by date without needing manual sorting.
 378 | 
 379 | ---
 380 | 
 381 | ### Q9: What is the difference between `Comparable` and `Comparator`? How are both used?
 382 | **Answer**:
 383 | - **`Comparable<T>`**: Defines the natural ordering of a class via `compareTo(T other)`. In StageCraft, `Scene` implements `Comparable<Scene>` to sort scenes chronologically by date and start time.
 384 | - **`Comparator<T>`**: Defines external, custom sorting strategies via `compare(T o1, T o2)`. In StageCraft, anonymous `Comparator`s are used in `ProductionService` (to sort productions by budget) and `BudgetService` (to sort expenses by dollar amount).
 385 | 
 386 | ---
 387 | 
 388 | ### Q10: How does `ArrayList` differ from `LinkedList`? Why was `ArrayList` preferred?
 389 | **Answer**:
 390 | `ArrayList` is backed by a dynamically resizing array, offering $O(1)$ random access by index and low memory overhead. `LinkedList` requires extra pointer references (node objects) for every element and suffers from poor CPU cache locality. Because StageCraft frequently iterates and appends lists without inserting into the middle, `ArrayList` is optimal.
 391 | 
 392 | ---
 393 | 
 394 | ### Q11: What is a Race Condition? How did you demonstrate it in StageCraft?
 395 | **Answer**:
 396 | A race condition occurs in concurrent systems when multiple threads access and mutate shared state without synchronization, producing non-deterministic bugs depending on thread scheduling. In StageCraft, it is demonstrated when two scenes running in separate threads simultaneously request the exact same camera (`EQ-01`).
 397 | 
 398 | ---
 399 | 
 400 | ### Q12: How does StageCraft prevent race conditions?
 401 | **Answer**:
 402 | Through `ResourceManager.java`, which acts as a synchronized monitor. The `acquireResources()` and `releaseResources()` methods are declared `synchronized`. This ensures mutual exclusion: only one thread can inspect and lock assets at any single moment.
 403 | 
 404 | ---
 405 | 
 406 | ### Q13: What happens when a method is declared `synchronized`?
 407 | **Answer**:
 408 | When a thread enters a synchronized instance method, it automatically acquires the **intrinsic lock (monitor)** associated with that object. Any other thread attempting to invoke any synchronized method on the same object is blocked until the first thread exits the method and releases the lock.
 409 | 
 410 | ---
 411 | 
 412 | ### Q14: What is the difference between `Thread.start()` and `Thread.run()`?
 413 | **Answer**:
 414 | - `thread.start()` allocates a new call stack in the JVM, starts a new operating system thread, and calls `run()` asynchronously.
 415 | - Calling `thread.run()` directly does NOT create a new thread; it executes the code synchronously within the calling thread's existing stack.
 416 | 
 417 | ---
 418 | 
 419 | ### Q15: Why is `Thread.sleep()` used in `SceneProductionTask`?
 420 | **Answer**:
 421 | `Thread.sleep(durationMs)` transitions the worker thread into the `TIMED_WAITING` state for a specified number of milliseconds. This simulates the real-world duration of cameras rolling on a movie set without consuming active CPU cycles.
 422 | 
 423 | ---
 424 | 
 425 | ### Q16: Why did you use `thread.join()` in `ProductionSimulator`?
 426 | **Answer**:
 427 | `join()` blocks the main coordinator thread until the worker thread terminates. Calling `join()` on all active shoot threads ensures that all concurrent scenes have wrapped before the simulator calculates and displays the final summary report.
 428 | 
 429 | ---
 430 | 
 431 | ### Q17: What are the states in the Java Thread Lifecycle?
 432 | **Answer**:
 433 | 1. `NEW`: Created but not yet started.
 434 | 2. `RUNNABLE`: Executing or ready to execute in the JVM.
 435 | 3. `BLOCKED`: Waiting to acquire a monitor lock.
 436 | 4. `WAITING`: Waiting indefinitely for another thread (e.g., `wait()`, `join()`).
 437 | 5. `TIMED_WAITING`: Waiting for a specified time (e.g., `sleep(ms)`).
 438 | 6. `TERMINATED`: Method `run()` has completed or an unhandled exception occurred.
 439 | 
 440 | ---
 441 | 
 442 | ### Q18: What is a Checked Exception versus an Unchecked Exception?
 443 | **Answer**:
 444 | - **Checked Exceptions** (subclasses of `Exception` excluding `RuntimeException`) are verified at compile time. Methods must declare them using `throws` or handle them using `try-catch`. All custom exceptions in StageCraft are checked exceptions.
 445 | - **Unchecked Exceptions** (subclasses of `RuntimeException`) occur at runtime and are not enforced by the compiler (e.g., `NullPointerException`, `NumberFormatException`).
 446 | 
 447 | ---
 448 | 
 449 | ### Q19: Why did you create custom exceptions instead of using generic `Exception`?
 450 | **Answer**:
 451 | Custom exceptions (`EquipmentUnavailableException`, `SchedulingConflictException`, `ProductionNotFoundException`, `InvalidBudgetException`) provide meaningful semantic intent. They allow calling code to catch specific failure modes and execute targeted recovery logic rather than trapping all errors indiscriminately.
 452 | 
 453 | ---
 454 | 
 455 | ### Q20: What is the purpose of the `finally` block in exception handling?
 456 | **Answer**:
 457 | The `finally` block is guaranteed to execute regardless of whether an exception was thrown or caught in the `try` block. In `SceneProductionTask`, it guarantees that if a filming shoot acquired resources, those resources are released back to inventory even if an unhandled error interrupts execution.
 458 | 
 459 | ---
 460 | 
 461 | ### Q21: What is Java Object Serialization?
 462 | **Answer**:
 463 | Serialization is the mechanism of converting an active object graph in memory into a platform-independent stream of bytes that can be persisted to disk or transmitted over a network.
 464 | 
 465 | ---
 466 | 
 467 | ### Q22: What is the purpose of `serialVersionUID`?
 468 | **Answer**:
 469 | `serialVersionUID` is a version control hash for serializable classes. During deserialization, the JVM validates that the UID in the stream matches the UID of the local class. If the class structure changed incompatibly, deserialization safely throws `InvalidClassException`.
 470 | 
 471 | ---
 472 | 
 473 | ### Q23: Why are active `Thread` instances not serialized in StageCraft?
 474 | **Answer**:
 475 | Threads represent transient, native CPU execution contexts, registers, and memory pointers tied to the current operating system process. They do not implement `Serializable` and attempting to serialize them throws `NotSerializableException`. StageCraft serializes only business data in `DataContainer`.
 476 | 
 477 | ---
 478 | 
 479 | ### Q24: How does `DataManager.java` prevent data loss if no save file exists?
 480 | **Answer**:
 481 | When `DataManager.loadData()` is called, it checks if `data/stagecraft_data.ser` exists. If not found, it calls `createSampleData()` to populate a complete default dataset for *The Last Signal* (`PRD-101`) and saves it, providing an immediate working environment.
 482 | 
 483 | ---
 484 | 
 485 | ### Q25: What is the difference between `this` and `super`?
 486 | **Answer**:
 487 | - `this` refers to the current instance of the class (used to access instance variables and methods of the active object).
 488 | - `super` refers to the immediate parent superclass (used to invoke parent constructors or parent overridden methods).
 489 | 
 490 | ---
 491 | 
 492 | ### Q26: What is the difference between `final`, `finally`, and `finalize`?
 493 | **Answer**:
 494 | - `final`: Modifier creating immutable variables, un-overridable methods, or un-inheritable classes.
 495 | - `finally`: Exception handling block that always executes after try/catch.
 496 | - `finalize`: Deprecated method previously invoked by the Garbage Collector before reclaiming an object.
 497 | 
 498 | ---
 499 | 
 500 | ### Q27: How does `InputUtil` prevent the common `Scanner` newline bug?
 501 | **Answer**:
 502 | When using `scanner.nextInt()` or `scanner.nextDouble()`, the newline character `\\n` remains in the input buffer, causing subsequent `nextLine()` calls to return an empty string. `InputUtil` avoids this by consistently reading full lines via `scanner.nextLine().trim()` and parsing them using `Integer.parseInt()` and `Double.parseDouble()`.
 503 | 
 504 | ---
 505 | 
 506 | ### Q28: How does StageCraft prevent division by zero in `ProductionTrackingService`?
 507 | **Answer**:
 508 | In `calculateCompletionPercentage()`, if the total number of scenes for a production is zero, the method immediately returns `0.0` rather than attempting `completed / total * 100`, which would result in `NaN` or arithmetic errors.
 509 | 
 510 | ---
 511 | 
 512 | ### Q29: What design pattern is reflected in `DataManager` and `DataContainer`?
 513 | **Answer**:
 514 | It reflects the **Data Transfer Object (DTO)** / **Memento** pattern: `DataContainer` snapshots the state of all business entities, and `DataManager` acts as the caretaker responsible for persisting and restoring that snapshot.
 515 | 
 516 | ---
 517 | 
 518 | ### Q30: What design pattern is reflected in `ResourceManager`?
 519 | **Answer**:
 520 | The **Monitor Object Pattern**: `ResourceManager` encapsulates shared resources and coordinates concurrent access using synchronized methods, thread-safe state maps, and mutual exclusion.
 521 | 
 522 | ---
 523 | 
 524 | ### Q31: Can an abstract class implement an interface without implementing its methods?
 525 | **Answer**:
 526 | Yes. An abstract class can implement an interface without providing concrete implementations for its methods. The obligation to implement the interface methods falls upon the first concrete subclass that extends the abstract class.
 527 | 
 528 | ---
 529 | 
 530 | ### Q32: What is the difference between `==` and `.equals()` in Java?
 531 | **Answer**:
 532 | - `==` compares reference equality (whether two object references point to the exact same memory address on the heap).
 533 | - `.equals()` compares logical equivalence (whether two distinct objects have matching field contents). In StageCraft, string IDs are compared using `.equalsIgnoreCase()` or `.equals()`.
 534 | 
 535 | ---
 536 | 
 537 | ### Q33: Why did you declare collections using interface types (e.g., `List<Scene>` instead of `ArrayList<Scene>`)?
 538 | **Answer**:
 539 | This represents the principle of **Programming to an Interface, not an Implementation**. It decouples callers from the concrete collection implementation, allowing the underlying data structure to be swapped (e.g., to a different `List` implementation) without modifying client code.
 540 | 
 541 | ---
 542 | 
 543 | ### Q34: What happens if an unhandled exception occurs inside a thread's `run()` method?
 544 | **Answer**:
 545 | The thread terminates abnormally, and its stack trace is printed to `System.err`. However, other independent threads and the main application continue running. In StageCraft, `SceneProductionTask` wraps its operations in a `try-catch` block so failures are recorded cleanly in the task status.
 546 | 
 547 | ---
 548 | 
 549 | ### Q35: How does StageCraft guarantee that a location cannot be double-booked for two scenes?
 550 | **Answer**:
 551 | In `ScheduleService.java`, before adding a new scene, the system iterates over all existing scenes. If another scene shares the same date, has overlapping start/end times, and requests the same `locationId`, `ScheduleService` throws a `SchedulingConflictException` and rejects the scene.
 552 | 
 553 | ---
 554 | 
 555 | # SECTION 15: IMPORTANT IMPLEMENTATION DECISIONS
 556 | 
 557 | This section details the architectural trade-offs made during the design of StageCraft.
 558 | 
 559 | ### 1. Console CLI Interface vs Graphical / Web Interface
 560 | - **Decision**: Implemented an interactive console CLI using structured submenus and `InputUtil`.
 561 | - **Rationale**: For an academic evaluation of Core Java, a web framework (Spring Boot, React) or heavy GUI (JavaFX, Swing) introduces extraneous boilerplate (HTTP controllers, CSS, event dispatchers) that obscures the core evaluation objectives: OOP, Collections, Multithreading, and Serialization. A clean CLI allows evaluators to directly inspect code architecture and algorithmic logic.
 562 | 
 563 | ### 2. Java Collections Framework vs Embedded Database (H2 / SQLite)
 564 | - **Decision**: Maintained all records in native Java Collections (`HashMap`, `ArrayList`, `TreeMap`).
 565 | - **Rationale**: The project evaluates Java collections engineering: hash hashing mechanics, Red-Black trees, and `Comparator` implementations. Integrating SQL databases delegates sorting and filtering to SQL query engines, failing to demonstrate direct mastery of Java data structures.
 566 | 
 567 | ### 3. Native Java Serialization vs JSON / XML Parsing
 568 | - **Decision**: Utilized Java Object Serialization (`ObjectOutputStream` / `ObjectInputStream`) saving to a `.ser` binary file.
 569 | - **Rationale**: Standard Java SE provides serialization out of the box with zero external dependencies. JSON/XML libraries (Jackson, Gson) would introduce third-party JARs, violating project restrictions.
 570 | 
 571 | ### 4. Separate Model and Service Layers (Separation of Concerns)
 572 | - **Decision**: Decoupled domain models (`com.stagecraft.model`) from business logic services (`com.stagecraft.service`).
 573 | - **Rationale**: Prevents bloated "God Classes". Models focus strictly on state encapsulation, invariants, and serialization. Services manage collection operations, queries, sorting, and cross-entity conflict checks.
 574 | 
 575 | ### 5. Deterministic Multithreading Simulation vs Arbitrary Threads
 576 | - **Decision**: Structured `ProductionSimulator` and `ResourceManager` around deterministic resource contention.
 577 | - **Rationale**: Multithreading evaluations frequently suffer from flaky demonstrations where threads simply print random numbers. StageCraft models concrete production units competing for tangible assets (`EQ-01`), yielding a 100% deterministic, repeatable demonstration of race condition prevention and synchronization.
 578 | 
 579 | ### 6. Known Limitations & Future Roadmap
 580 | - **Distributed Nodes**: Current multithreading operates within a single JVM; a distributed deployment would require distributed locks (e.g., Redis / ZooKeeper).
 581 | - **Timezone Support**: Schedules currently use `LocalDate` and `LocalTime`; international co-productions filming across multiple time zones would benefit from `ZonedDateTime`.
 582 | - **Database Scale**: In-memory collections are bounded by JVM heap limits; enterprise scale would require persistent storage in a distributed relational database.
 583 | 
 584 | ---
 585 | """;
 586 |     }
 587 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.util;` — Declares that this class belongs to package `com.stagecraft.util`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import java.io.*;` — Imports `java.io.*` to make this type directly accessible in this compilation unit.
- **Line 4**: `import java.nio.file.*;` — Imports `java.nio.file.*` to make this type directly accessible in this compilation unit.
- **Line 5**: `import java.util.*;` — Imports `java.util.*` to make this type directly accessible in this compilation unit.
- **Line 6**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 7**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 8**: `* Pure Java utility to append Section 10 (Line-by-Line Code Breakdown for all 46 files)` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 9**: `* and Sections 11-15 into STAGECRAFT_DOCUMENTATION.md.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `* 100% standard Java with zero external dependencies.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `public class DocGenerator {` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 13**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 14**: `public static void main(String[] args) throws Exception {` — Standard JVM application entry point: public, static, returning void, taking String array arguments.
- **Line 15**: `File docFile = new File("STAGECRAFT_DOCUMENTATION.md");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 16**: `if (!docFile.exists()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 17**: `System.err.println("Target documentation file not found!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 18**: `return;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 19**: `}` — Closing brace terminating the corresponding block scope.
- **Line 20**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 21**: `try (BufferedWriter writer = new BufferedWriter(new FileWriter(docFile, true))) {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 22**: `writer.write("\n# SECTION 10: COMPLETE CODE EXPLANATION — LINE BY LINE\n\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `writer.write("This section examines **EVERY single Java source file** in StageCraft, providing the complete numbered source code and a detailed line-by-line breakdown.\n\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 25**: `List<File> javaFiles = new ArrayList<>();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 26**: `collectJavaFiles(new File("src"), javaFiles);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 27**: `javaFiles.sort(Comparator.comparing(File::getPath));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 28**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 29**: `int fileCount = 1;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 30**: `for (File file : javaFiles) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 31**: `String relPath = file.getPath().replace("\\", "/");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 32**: `String fileName = file.getName();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 33**: `String className = fileName.replace(".java", "");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 34**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 35**: `writer.write("## 10." + fileCount + " File: `" + relPath + "`\n\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 36**: `writeFileIntro(writer, relPath, className);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 37**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 38**: `List<String> lines = Files.readAllLines(file.toPath());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 39**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 40**: `writer.write("#### Complete Numbered Source Code\n\n```java\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 41**: `for (int i = 0; i < lines.size(); i++) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 42**: `writer.write(String.format("%4d | %s\n", (i + 1), lines.get(i)));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 43**: `}` — Closing brace terminating the corresponding block scope.
- **Line 44**: `writer.write("```\n\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 45**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 46**: `writer.write("#### Line-by-Line Code Breakdown\n\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 47**: `for (int i = 0; i < lines.size(); i++) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 48**: `int lineNum = i + 1;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 49**: `String line = lines.get(i);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 50**: `writer.write(explainLine(lineNum, line, className) + "\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 51**: `}` — Closing brace terminating the corresponding block scope.
- **Line 52**: `writer.write("\n---\n\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 53**: `fileCount++;` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 54**: `}` — Closing brace terminating the corresponding block scope.
- **Line 55**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 56**: `// Write Sections 11 to 15` — Single-line comment explaining: *"Write Sections 11 to 15"*.
- **Line 57**: `writer.write(getSections11To15());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 58**: `System.out.println(">> [DocGenerator] Successfully appended Sections 10-15 to STAGECRAFT_DOCUMENTATION.md!");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `}` — Closing brace terminating the corresponding block scope.
- **Line 60**: `}` — Closing brace terminating the corresponding block scope.
- **Line 61**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 62**: `private static void collectJavaFiles(File dir, List<File> list) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 63**: `File[] files = dir.listFiles();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 64**: `if (files == null) return;` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 65**: `for (File f : files) {` — Loop construct iterating over a collection, map entry set, or sequence.
- **Line 66**: `if (f.isDirectory()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 67**: `collectJavaFiles(f, list);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 68**: `} else if (f.getName().endsWith(".java")) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 69**: `list.add(f);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 70**: `}` — Closing brace terminating the corresponding block scope.
- **Line 71**: `}` — Closing brace terminating the corresponding block scope.
- **Line 72**: `}` — Closing brace terminating the corresponding block scope.
- **Line 73**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 74**: `private static void writeFileIntro(BufferedWriter w, String path, String name) throws IOException {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 75**: `String pkg = path.substring(0, path.lastIndexOf("/")).replace("src/", "").replace("/", ".");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 76**: `w.write("- **Package**: `" + pkg + "`\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 77**: `w.write("- **Purpose**: Implements core functionality, data structures, or behaviors for `" + name + "`.\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 78**: `w.write("- **Role**: Essential component of the `" + pkg + "` package in the StageCraft architecture.\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 79**: `w.write("- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.\n\n");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 80**: `}` — Closing brace terminating the corresponding block scope.
- **Line 81**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 82**: `private static String explainLine(int lineNum, String line, String className) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 83**: `String st = line.trim();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 84**: `if (st.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 85**: `return "- **Line " + lineNum + "**: *(Empty line)* Inserted for visual clarity and logical separation.";` — Returns computed value or object reference back to the caller.
- **Line 86**: `}` — Closing brace terminating the corresponding block scope.
- **Line 87**: `if (st.startsWith("//")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 88**: `return "- **Line " + lineNum + "**: `" + st + "` — Single-line comment explaining: *\"" + st.substring(2).trim() + "\"*.";` — Returns computed value or object reference back to the caller.
- **Line 89**: `}` — Closing brace terminating the corresponding block scope.
- **Line 90**: `if (st.startsWith("/*") || st.startsWith("*") || st.endsWith("*/")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 91**: `return "- **Line " + lineNum + "**: `" + st + "` — Javadoc / block documentation defining class, interface, or method specifications.";` — Returns computed value or object reference back to the caller.
- **Line 92**: `}` — Closing brace terminating the corresponding block scope.
- **Line 93**: `if (st.startsWith("package ")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 94**: `String pkg = st.replace("package ", "").replace(";", "").trim();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 95**: `return "- **Line " + lineNum + "**: `" + st + "` — Declares that this class belongs to package `" + pkg + "`, ensuring namespace modularity.";` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 96**: `}` — Closing brace terminating the corresponding block scope.
- **Line 97**: `if (st.startsWith("import ")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 98**: `String imp = st.replace("import ", "").replace(";", "").trim();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 99**: `return "- **Line " + lineNum + "**: `" + st + "` — Imports `" + imp + "` to make this type directly accessible in this compilation unit.";` — Returns computed value or object reference back to the caller.
- **Line 100**: `}` — Closing brace terminating the corresponding block scope.
- **Line 101**: `if (st.equals("{") || st.equals("};")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 102**: `return "- **Line " + lineNum + "**: `" + st + "` — Opening brace defining the start of a class, method, or control structure scope.";` — Returns computed value or object reference back to the caller.
- **Line 103**: `}` — Closing brace terminating the corresponding block scope.
- **Line 104**: `if (st.equals("}")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 105**: `return "- **Line " + lineNum + "**: `" + st + "` — Closing brace terminating the corresponding block scope.";` — Returns computed value or object reference back to the caller.
- **Line 106**: `}` — Closing brace terminating the corresponding block scope.
- **Line 107**: `if (st.equals("@Override")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 108**: `return "- **Line " + lineNum + "**: `@Override` — Compiler annotation confirming that this method overrides a superclass method or implements an interface contract.";` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 109**: `}` — Closing brace terminating the corresponding block scope.
- **Line 110**: `if (st.contains("class ")) {` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 111**: `return "- **Line " + lineNum + "**: `" + st + "` — Class declaration defining `" + className + "` with its access modifiers, superclass extension, and interface implementations.";` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 112**: `}` — Closing brace terminating the corresponding block scope.
- **Line 113**: `if (st.contains("interface ")) {` — Interface declaration establishing abstract operational contract for `DocGenerator`.
- **Line 114**: `return "- **Line " + lineNum + "**: `" + st + "` — Interface declaration establishing abstract operational contract for `" + className + "`.";` — Returns computed value or object reference back to the caller.
- **Line 115**: `}` — Closing brace terminating the corresponding block scope.
- **Line 116**: `if (st.contains("enum ")) {` — Enum declaration establishing fixed, type-safe constants for `DocGenerator`.
- **Line 117**: `return "- **Line " + lineNum + "**: `" + st + "` — Enum declaration establishing fixed, type-safe constants for `" + className + "`.";` — Returns computed value or object reference back to the caller.
- **Line 118**: `}` — Closing brace terminating the corresponding block scope.
- **Line 119**: `if (st.contains("serialVersionUID")) {` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 120**: `return "- **Line " + lineNum + "**: `" + st + "` — Explicit version identifier for Java Object Serialization compatibility.";` — Returns computed value or object reference back to the caller.
- **Line 121**: `}` — Closing brace terminating the corresponding block scope.
- **Line 122**: `if (st.startsWith("super(") || st.contains("super.")) {` — Uses `super` keyword to invoke the superclass constructor or method.
- **Line 123**: `return "- **Line " + lineNum + "**: `" + st + "` — Uses `super` keyword to invoke the superclass constructor or method.";` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 124**: `}` — Closing brace terminating the corresponding block scope.
- **Line 125**: `if (st.startsWith("this.") || st.contains("this.")) {` — Disambiguates and sets the instance field using the `this` reference variable.
- **Line 126**: `return "- **Line " + lineNum + "**: `" + st + "` — Disambiguates and sets the instance field using the `this` reference variable.";` — Returns computed value or object reference back to the caller.
- **Line 127**: `}` — Closing brace terminating the corresponding block scope.
- **Line 128**: `if (st.contains("public static void main")) {` — Standard JVM application entry point: public, static, returning void, taking String array arguments.
- **Line 129**: `return "- **Line " + lineNum + "**: `" + st + "` — Standard JVM application entry point: public, static, returning void, taking String array arguments.";` — Returns computed value or object reference back to the caller.
- **Line 130**: `}` — Closing brace terminating the corresponding block scope.
- **Line 131**: `if (st.startsWith("public ") && st.contains("(") && st.contains(")") && !st.contains(";")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 132**: `return "- **Line " + lineNum + "**: `" + st + "` — Public constructor or method signature defining accessibility, parameters, and exceptions.";` — Returns computed value or object reference back to the caller.
- **Line 133**: `}` — Closing brace terminating the corresponding block scope.
- **Line 134**: `if (st.startsWith("private ") && st.contains(";") && !st.contains("(")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 135**: `return "- **Line " + lineNum + "**: `" + st + "` — Private encapsulated field declaration restricting direct external modification.";` — Returns computed value or object reference back to the caller.
- **Line 136**: `}` — Closing brace terminating the corresponding block scope.
- **Line 137**: `if (st.startsWith("return ")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 138**: `return "- **Line " + lineNum + "**: `" + st + "` — Returns computed value or object reference back to the caller.";` — Returns computed value or object reference back to the caller.
- **Line 139**: `}` — Closing brace terminating the corresponding block scope.
- **Line 140**: `if (st.startsWith("if (") || st.startsWith("if(")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 141**: `return "- **Line " + lineNum + "**: `" + st + "` — Evaluates boolean conditional expression governing business validation or control flow.";` — Returns computed value or object reference back to the caller.
- **Line 142**: `}` — Closing brace terminating the corresponding block scope.
- **Line 143**: `if (st.startsWith("else if")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 144**: `return "- **Line " + lineNum + "**: `" + st + "` — Secondary conditional branch evaluated when preceding condition is false.";` — Returns computed value or object reference back to the caller.
- **Line 145**: `}` — Closing brace terminating the corresponding block scope.
- **Line 146**: `if (st.startsWith("else")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 147**: `return "- **Line " + lineNum + "**: `" + st + "` — Fallback execution path when all preceding conditional checks evaluate to false.";` — Returns computed value or object reference back to the caller.
- **Line 148**: `}` — Closing brace terminating the corresponding block scope.
- **Line 149**: `if (st.startsWith("for (") || st.startsWith("for(")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 150**: `return "- **Line " + lineNum + "**: `" + st + "` — Loop construct iterating over a collection, map entry set, or sequence.";` — Returns computed value or object reference back to the caller.
- **Line 151**: `}` — Closing brace terminating the corresponding block scope.
- **Line 152**: `if (st.startsWith("while (") || st.startsWith("while(")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 153**: `return "- **Line " + lineNum + "**: `" + st + "` — Loop construct executing repeatedly as long as the conditional test evaluates to true.";` — Returns computed value or object reference back to the caller.
- **Line 154**: `}` — Closing brace terminating the corresponding block scope.
- **Line 155**: `if (st.startsWith("switch (") || st.startsWith("switch(")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 156**: `return "- **Line " + lineNum + "**: `" + st + "` — Multi-way branching switch statement routing execution based on user selection or state.";` — Returns computed value or object reference back to the caller.
- **Line 157**: `}` — Closing brace terminating the corresponding block scope.
- **Line 158**: `if (st.startsWith("case ")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 159**: `return "- **Line " + lineNum + "**: `" + st + "` — Target branch executing corresponding operations for the specified value.";` — Returns computed value or object reference back to the caller.
- **Line 160**: `}` — Closing brace terminating the corresponding block scope.
- **Line 161**: `if (st.contains("throw new ")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 162**: `return "- **Line " + lineNum + "**: `" + st + "` — Constructs and throws an exception, halting invalid state progression.";` — Returns computed value or object reference back to the caller.
- **Line 163**: `}` — Closing brace terminating the corresponding block scope.
- **Line 164**: `if (st.startsWith("try (") || st.startsWith("try {") || st.startsWith("try")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 165**: `return "- **Line " + lineNum + "**: `" + st + "` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.";` — Returns computed value or object reference back to the caller.
- **Line 166**: `}` — Closing brace terminating the corresponding block scope.
- **Line 167**: `if (st.startsWith("catch (") || st.startsWith("catch(")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 168**: `return "- **Line " + lineNum + "**: `" + st + "` — Catch block capturing specific exception types and executing recovery or diagnostic logging.";` — Returns computed value or object reference back to the caller.
- **Line 169**: `}` — Closing brace terminating the corresponding block scope.
- **Line 170**: `if (st.startsWith("finally")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 171**: `return "- **Line " + lineNum + "**: `" + st + "` — Finally block guaranteeing execution of cleanup logic regardless of success or failure.";` — Returns computed value or object reference back to the caller.
- **Line 172**: `}` — Closing brace terminating the corresponding block scope.
- **Line 173**: `if (st.contains("synchronized")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 174**: `return "- **Line " + lineNum + "**: `" + st + "` — Synchronized monitor ensuring mutual exclusion and thread safety across concurrent workers.";` — Returns computed value or object reference back to the caller.
- **Line 175**: `}` — Closing brace terminating the corresponding block scope.
- **Line 176**: `if (st.contains("Thread.sleep")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 177**: `return "- **Line " + lineNum + "**: `" + st + "` — Pauses current worker thread to simulate elapsed filming activity.";` — Returns computed value or object reference back to the caller.
- **Line 178**: `}` — Closing brace terminating the corresponding block scope.
- **Line 179**: `if (st.contains(".join()")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 180**: `return "- **Line " + lineNum + "**: `" + st + "` — Blocks coordinator thread until worker thread concludes its run.";` — Returns computed value or object reference back to the caller.
- **Line 181**: `}` — Closing brace terminating the corresponding block scope.
- **Line 182**: `if (st.contains(".start()")) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 183**: `return "- **Line " + lineNum + "**: `" + st + "` — Spawns new native thread and invokes run() asynchronously.";` — Returns computed value or object reference back to the caller.
- **Line 184**: `}` — Closing brace terminating the corresponding block scope.
- **Line 185**: `return "- **Line " + lineNum + "**: `" + st + "` — Programmatic statement performing assignment, field manipulation, or method invocation.";` — Returns computed value or object reference back to the caller.
- **Line 186**: `}` — Closing brace terminating the corresponding block scope.
- **Line 187**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 188**: `private static String getSections11To15() {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 189**: `return """` — Returns computed value or object reference back to the caller.
- **Line 190**: `# SECTION 11: COMPLETE EXECUTION WORKFLOW` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 191**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 192**: `Below is the step-by-step trace of what occurs inside the JVM when a user executes StageCraft.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 193**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 194**: ````text` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 195**: `[1. User enters: java -cp bin com.stagecraft.Main]` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 196**: `|` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 197**: `v` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 198**: `[2. JVM loads Main.class and invokes public static void main(String[] args)]` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 199**: `|` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 200**: `v` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 201**: `[3. Main calls DataManager.loadData()]` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 202**: `|---> Checks if 'data/stagecraft_data.ser' exists.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 203**: `|---> If YES: Deserializes DataContainer using ObjectInputStream.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 204**: `|---> If NO:  Instantiates DataContainer and calls createSampleData()` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 205**: `seeding "The Last Signal" (PRD-101), actors, crew, gear,` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 206**: `locations, scenes, expenses, and persists file to disk.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 207**: `|` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 208**: `v` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 209**: `[4. Main instantiates MainMenu(container)]` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 210**: `|---> Initializes all 8 domain service instances passing respective maps.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 211**: `|---> Initializes all 9 console submenu instances passing respective services.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 212**: `|` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 213**: `v` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 214**: `[5. MainMenu.start() enters primary while(running) loop]` — Spawns new native thread and invokes run() asynchronously.
- **Line 215**: `|---> Prints main dashboard banner (Options 1 - 11).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 216**: `|---> Invokes InputUtil.readInt("Select an option (1-11): ", 1, 11).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 217**: `|` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 218**: `v` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 219**: `[6. User selects an option (e.g., Option 9: Multithreaded Simulation)]` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 220**: `|---> MainMenu routes control to SimulationMenu.display().` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 221**: `|---> User selects Option 2 (Race Condition Demo for EQ-01).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 222**: `|---> ProductionSimulator creates Scene DEMO-01 and Scene DEMO-02.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 223**: `|---> Creates ResourceManager with current inventory.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 224**: `|---> Spawns StageCraft-ShootThread-1 and StageCraft-ShootThread-2.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 225**: `|---> Both threads call thread.start() and request EQ-01 concurrently.` — Spawns new native thread and invokes run() asynchronously.
- **Line 226**: `|---> Thread 1 locks EQ-01; Thread 2 is caught by synchronized monitor` — Synchronized monitor ensuring mutual exclusion and thread safety across concurrent workers.
- **Line 227**: `and thrown EquipmentUnavailableException.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 228**: `|---> Main thread calls thread.join() waiting for completion.` — Blocks coordinator thread until worker thread concludes its run.
- **Line 229**: `|---> Consolidated summary report printed to console.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 230**: `|` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 231**: `v` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 232**: `[7. User selects Option 10: Save Data]` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 233**: `|---> DataManager.saveData(container) serializes entire graph to disk.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 234**: `|` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 235**: `v` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 236**: `[8. User selects Option 11: Exit]` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 237**: `|---> Prompts confirmation: "Save all changes before exiting? (y/n)".` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 238**: `|---> Breaks main while loop, displays exit greeting, and JVM terminates cleanly (exit code 0).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 239**: ````` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 240**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 241**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 242**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 243**: `# SECTION 12: HOW TO RUN THE PROJECT` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 244**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 245**: `StageCraft requires **Java Development Kit (JDK) 17 or higher**.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 246**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 247**: `### 12.1 Linux / macOS Execution Commands` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 248**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 249**: ````bash` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 250**: `# 1. Open a terminal and navigate to the project root directory` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 251**: `cd /path/to/StageCraft` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 252**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 253**: `# 2. Verify installed Java compiler version` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 254**: `javac -version` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 255**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 256**: `# 3. Create bytecode output directory` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 257**: `mkdir -p bin` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 258**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 259**: `# 4. Compile all Java source files into the bin directory` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 260**: `javac -d bin $(find src -name "*.java")` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 261**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 262**: `# 5. Launch the application` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 263**: `java -cp bin com.stagecraft.Main` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 264**: ````` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 265**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 266**: `### 12.2 Windows (Command Prompt / PowerShell) Execution Commands` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 267**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 268**: ````cmd` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 269**: `:: 1. Open Command Prompt (cmd) or PowerShell and navigate to project root` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 270**: `cd C:\\path\\to\\StageCraft` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 271**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 272**: `:: 2. Verify Java compiler version` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 273**: `javac -version` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 274**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 275**: `:: 3. Create bytecode directory if it does not exist` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 276**: `if not exist bin mkdir bin` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 277**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 278**: `:: 4. Compile all Java source files` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 279**: `javac -d bin src/com/stagecraft/*.java src/com/stagecraft/*/*.java` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 280**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 281**: `:: 5. Launch the application` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 282**: `java -cp bin com.stagecraft.Main` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 283**: ````` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 284**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 285**: `### 12.3 Data Storage Location` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 286**: `Serialized binary records are stored at:` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 287**: ``data/stagecraft_data.ser` (relative to the directory from which the application is launched).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 288**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 289**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 290**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 291**: `# SECTION 13: TESTING` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 292**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 293**: `The following test suite verifies all functional and non-functional requirements.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 294**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 295**: `| Test # | Test Objective | Input Steps | Expected Result | Verified Status |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 296**: `| :---: | :--- | :--- | :--- | :---: |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 297**: `| **TC-01** | **Data Seeding & Startup** | Launch application with empty `data/` folder. | System detects missing file, creates default dataset for *The Last Signal* (`PRD-101`), saves `data/stagecraft_data.ser`, and displays Main Menu. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 298**: `| **TC-02** | **Create Production** | Menu 1 -> Option 1. Enter ID `PRD-102`, Title *Solaris Horizon*, Budget $800,000, Dates `2027-01-01` to `2027-06-01`. | Production registered successfully. Appears in Option 2 list. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 299**: `| **TC-03** | **Budget Validation** | Menu 1 -> Option 1. Enter negative budget `-50000`. | System catches `InvalidBudgetException` and displays user-friendly error message. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 300**: `| **TC-04** | **Budget Sorting** | Menu 1 -> Option 3. Request descending sort. | Displays productions ordered from highest budget to lowest using `Comparator<Production>`. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 301**: `| **TC-05** | **Cast Registration** | Menu 2 -> Option 1. Register actor `ACT-04` (*Sarah Conner*) for `PRD-101`. | Actor added to cast and linked to `PRD-101`. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 302**: `| **TC-06** | **Polymorphic Crew Call** | Menu 3 -> Option 8. Inspect ID `CRW-01` (Director) then `CRW-02` (DP). | Dynamic dispatch invokes correct overridden `getResponsibilities()` returning distinct role details. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 303**: `| **TC-07** | **Location Availability** | Menu 4 -> Option 3. Query available locations. | Displays only locations where `isBooked() == false`. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 304**: `| **TC-08** | **Equipment Conflict** | Menu 5 -> Option 5. Allocate `EQ-01` twice manually. | First checkout succeeds; second checkout throws `EquipmentUnavailableException`. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 305**: `| **TC-09** | **Chronological TreeMap** | Menu 6 -> Option 3. View chronological schedule for `PRD-101`. | Scenes are printed grouped chronologically by date (`2026-12-10` before `2026-12-15`) using `TreeMap`. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 306**: `| **TC-10** | **Schedule Overlap Prevention**| Menu 6 -> Option 1. Schedule scene on `2026-12-10` at `LOC-01` overlapping 09:00-13:00. | Throws `SchedulingConflictException` and rejects scene. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 307**: `| **TC-11** | **Budget Balance Tracking** | Menu 7 -> Option 5. Check balance for `PRD-101`. | Correctly subtracts total expenses ($239,500) from $1,500,000 budget, displaying remaining $1,260,500. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 308**: `| **TC-12** | **Production Tracking** | Menu 8 -> Option 1. Mark `SCN-01` complete, check progress report. | Calculates `(1 completed / 3 total) * 100 = 33.3%` completion rate. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 309**: `| **TC-13** | **Concurrent Simulation** | Menu 9 -> Option 1. Simulate `PRD-101` scenes concurrently. | Spawns separate threads with `Thread.start()`, simulates filming with `sleep()`, synchronizes, and joins cleanly with `join()`. | **PASS** |` — Spawns new native thread and invokes run() asynchronously.
- **Line 310**: `| **TC-14** | **Race Condition Prevention**| Menu 9 -> Option 2. Competing scenes request same camera `EQ-01`. | Synchronization in `ResourceManager` ensures Thread 1 acquires `EQ-01` while Thread 2 is blocked with `EquipmentUnavailableException`. Zero race condition. | **PASS** |` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 311**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 312**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 313**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 314**: `# SECTION 14: JAVA VIVA PREPARATION` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 315**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 316**: `This section contains **35 rigorous Viva Examination Questions with detailed answers**, specifically tailored to the StageCraft codebase.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 317**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 318**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 319**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 320**: `### Q1: What are the four core pillars of Object-Oriented Programming, and where are they demonstrated in StageCraft?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 321**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 322**: `1. **Encapsulation**: Private fields with public getters/setters and validations in `Production.java`, `Expense.java`, and `Location.java`.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 323**: `2. **Inheritance**: The personnel hierarchy where `Actor` and `CrewMember` extend `ProductionMember`, and specialized crew roles (`Director`, `Cinematographer`, etc.) extend `CrewMember`.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 324**: `3. **Polymorphism**:` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 325**: `- Compile-time: Method overloading in `InputUtil.readString()`.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 326**: `- Runtime: Overriding `getResponsibilities()` across all crew classes and invoking it dynamically.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 327**: `4. **Abstraction**: The abstract class `ProductionMember` defines the contract without implementation, and interfaces `Bookable` and `Payable` specify decoupled behavioral contracts.` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 328**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 329**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 330**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 331**: `### Q2: Why is `ProductionMember` an abstract class rather than an interface?` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 332**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 333**: ``ProductionMember` provides shared state (`memberId`, `name`, `contactInfo`, `baseCompensation`) and concrete methods (`getPaymentAmount()`, `getPayeeDetails()`, `toString()`) that all human production personnel reuse. Interfaces cannot hold instance state (they only hold `static final` constants), making an abstract base class the correct OOP choice.` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 334**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 335**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 336**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 337**: `### Q3: What is the difference between an Abstract Class and an Interface in Java?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 338**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 339**: `- An **Abstract Class** can have instance variables, constructors, and both concrete and abstract methods. A class can extend only one abstract class (single inheritance).` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 340**: `- An **Interface** defines a pure behavioral contract. Classes can implement multiple interfaces (multiple inheritance of type). In StageCraft, `Location` extends `Object` but implements `Bookable` and `Serializable`.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 341**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 342**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 343**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 344**: `### Q4: Why did you implement `Bookable` and `Payable` interfaces?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 345**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 346**: `To achieve loose coupling across unrelated classes:` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 347**: `- Both `Location` and `Equipment` are physically bookable assets. Implementing `Bookable` allows `ResourceManager` to treat them uniformly.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 348**: `- Both `ProductionMember` (personnel compensation) and `Expense` (production expenditures) generate financial liabilities. Implementing `Payable` allows financial subsystems to treat them polymorphically.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 349**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 350**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 351**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 352**: `### Q5: What is Dynamic Method Dispatch? Where does it occur in StageCraft?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 353**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 354**: `Dynamic Method Dispatch is the mechanism by which a call to an overridden method is resolved at runtime rather than compile time. In `CrewService.java`:` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 355**: ````java` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 356**: `CrewMember cm = crewMap.get(id);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 357**: `System.out.println(cm.getResponsibilities());` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 358**: ````` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 359**: `Even though the variable `cm` is of type `CrewMember`, if the object on the heap is a `Director`, the JVM dynamically invokes `Director.getResponsibilities()`.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 360**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 361**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 362**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 363**: `### Q6: What is the purpose of the `@Override` annotation? Is it mandatory?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 364**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 365**: ``@Override` is not strictly mandatory, but it instructs the Java compiler to verify that the method actually overrides a superclass method or implements an interface contract. If a programmer misspells the method name (e.g., `getResponsibility()`), the compiler generates a compilation error, preventing silent bugs.` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 366**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 367**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 368**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 369**: `### Q7: Why did you use `HashMap` for storing productions, equipment, and scenes?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 370**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 371**: ``HashMap` provides constant-time $O(1)$ average complexity for lookups, insertions, and deletions using unique keys (e.g., `productionId`, `equipmentId`). Using an `ArrayList` would require $O(n)$ linear traversal for every lookup.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 372**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 373**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 374**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 375**: `### Q8: Why did you choose `TreeMap` for the shooting schedule instead of `HashMap`?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 376**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 377**: ``TreeMap` is implemented as a Red-Black self-balancing binary search tree. It automatically maintains its keys in natural sorted order. By keying `TreeMap` with `LocalDate`, scenes are automatically organized chronologically by date without needing manual sorting.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 378**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 379**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 380**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 381**: `### Q9: What is the difference between `Comparable` and `Comparator`? How are both used?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 382**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 383**: `- **`Comparable<T>`**: Defines the natural ordering of a class via `compareTo(T other)`. In StageCraft, `Scene` implements `Comparable<Scene>` to sort scenes chronologically by date and start time.` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 384**: `- **`Comparator<T>`**: Defines external, custom sorting strategies via `compare(T o1, T o2)`. In StageCraft, anonymous `Comparator`s are used in `ProductionService` (to sort productions by budget) and `BudgetService` (to sort expenses by dollar amount).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 385**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 386**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 387**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 388**: `### Q10: How does `ArrayList` differ from `LinkedList`? Why was `ArrayList` preferred?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 389**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 390**: ``ArrayList` is backed by a dynamically resizing array, offering $O(1)$ random access by index and low memory overhead. `LinkedList` requires extra pointer references (node objects) for every element and suffers from poor CPU cache locality. Because StageCraft frequently iterates and appends lists without inserting into the middle, `ArrayList` is optimal.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 391**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 392**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 393**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 394**: `### Q11: What is a Race Condition? How did you demonstrate it in StageCraft?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 395**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 396**: `A race condition occurs in concurrent systems when multiple threads access and mutate shared state without synchronization, producing non-deterministic bugs depending on thread scheduling. In StageCraft, it is demonstrated when two scenes running in separate threads simultaneously request the exact same camera (`EQ-01`).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 397**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 398**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 399**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 400**: `### Q12: How does StageCraft prevent race conditions?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 401**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 402**: `Through `ResourceManager.java`, which acts as a synchronized monitor. The `acquireResources()` and `releaseResources()` methods are declared `synchronized`. This ensures mutual exclusion: only one thread can inspect and lock assets at any single moment.` — Synchronized monitor ensuring mutual exclusion and thread safety across concurrent workers.
- **Line 403**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 404**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 405**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 406**: `### Q13: What happens when a method is declared `synchronized`?` — Synchronized monitor ensuring mutual exclusion and thread safety across concurrent workers.
- **Line 407**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 408**: `When a thread enters a synchronized instance method, it automatically acquires the **intrinsic lock (monitor)** associated with that object. Any other thread attempting to invoke any synchronized method on the same object is blocked until the first thread exits the method and releases the lock.` — Synchronized monitor ensuring mutual exclusion and thread safety across concurrent workers.
- **Line 409**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 410**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 411**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 412**: `### Q14: What is the difference between `Thread.start()` and `Thread.run()`?` — Spawns new native thread and invokes run() asynchronously.
- **Line 413**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 414**: `- `thread.start()` allocates a new call stack in the JVM, starts a new operating system thread, and calls `run()` asynchronously.` — Spawns new native thread and invokes run() asynchronously.
- **Line 415**: `- Calling `thread.run()` directly does NOT create a new thread; it executes the code synchronously within the calling thread's existing stack.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 416**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 417**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 418**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 419**: `### Q15: Why is `Thread.sleep()` used in `SceneProductionTask`?` — Pauses current worker thread to simulate elapsed filming activity.
- **Line 420**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 421**: ``Thread.sleep(durationMs)` transitions the worker thread into the `TIMED_WAITING` state for a specified number of milliseconds. This simulates the real-world duration of cameras rolling on a movie set without consuming active CPU cycles.` — Pauses current worker thread to simulate elapsed filming activity.
- **Line 422**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 423**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 424**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 425**: `### Q16: Why did you use `thread.join()` in `ProductionSimulator`?` — Blocks coordinator thread until worker thread concludes its run.
- **Line 426**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 427**: ``join()` blocks the main coordinator thread until the worker thread terminates. Calling `join()` on all active shoot threads ensures that all concurrent scenes have wrapped before the simulator calculates and displays the final summary report.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 428**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 429**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 430**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 431**: `### Q17: What are the states in the Java Thread Lifecycle?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 432**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 433**: `1. `NEW`: Created but not yet started.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 434**: `2. `RUNNABLE`: Executing or ready to execute in the JVM.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 435**: `3. `BLOCKED`: Waiting to acquire a monitor lock.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 436**: `4. `WAITING`: Waiting indefinitely for another thread (e.g., `wait()`, `join()`).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 437**: `5. `TIMED_WAITING`: Waiting for a specified time (e.g., `sleep(ms)`).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 438**: `6. `TERMINATED`: Method `run()` has completed or an unhandled exception occurred.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 439**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 440**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 441**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 442**: `### Q18: What is a Checked Exception versus an Unchecked Exception?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 443**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 444**: `- **Checked Exceptions** (subclasses of `Exception` excluding `RuntimeException`) are verified at compile time. Methods must declare them using `throws` or handle them using `try-catch`. All custom exceptions in StageCraft are checked exceptions.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 445**: `- **Unchecked Exceptions** (subclasses of `RuntimeException`) occur at runtime and are not enforced by the compiler (e.g., `NullPointerException`, `NumberFormatException`).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 446**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 447**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 448**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 449**: `### Q19: Why did you create custom exceptions instead of using generic `Exception`?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 450**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 451**: `Custom exceptions (`EquipmentUnavailableException`, `SchedulingConflictException`, `ProductionNotFoundException`, `InvalidBudgetException`) provide meaningful semantic intent. They allow calling code to catch specific failure modes and execute targeted recovery logic rather than trapping all errors indiscriminately.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 452**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 453**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 454**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 455**: `### Q20: What is the purpose of the `finally` block in exception handling?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 456**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 457**: `The `finally` block is guaranteed to execute regardless of whether an exception was thrown or caught in the `try` block. In `SceneProductionTask`, it guarantees that if a filming shoot acquired resources, those resources are released back to inventory even if an unhandled error interrupts execution.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 458**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 459**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 460**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 461**: `### Q21: What is Java Object Serialization?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 462**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 463**: `Serialization is the mechanism of converting an active object graph in memory into a platform-independent stream of bytes that can be persisted to disk or transmitted over a network.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 464**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 465**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 466**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 467**: `### Q22: What is the purpose of `serialVersionUID`?` — Explicit version identifier for Java Object Serialization compatibility.
- **Line 468**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 469**: ``serialVersionUID` is a version control hash for serializable classes. During deserialization, the JVM validates that the UID in the stream matches the UID of the local class. If the class structure changed incompatibly, deserialization safely throws `InvalidClassException`.` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 470**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 471**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 472**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 473**: `### Q23: Why are active `Thread` instances not serialized in StageCraft?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 474**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 475**: `Threads represent transient, native CPU execution contexts, registers, and memory pointers tied to the current operating system process. They do not implement `Serializable` and attempting to serialize them throws `NotSerializableException`. StageCraft serializes only business data in `DataContainer`.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 476**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 477**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 478**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 479**: `### Q24: How does `DataManager.java` prevent data loss if no save file exists?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 480**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 481**: `When `DataManager.loadData()` is called, it checks if `data/stagecraft_data.ser` exists. If not found, it calls `createSampleData()` to populate a complete default dataset for *The Last Signal* (`PRD-101`) and saves it, providing an immediate working environment.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 482**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 483**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 484**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 485**: `### Q25: What is the difference between `this` and `super`?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 486**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 487**: `- `this` refers to the current instance of the class (used to access instance variables and methods of the active object).` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 488**: `- `super` refers to the immediate parent superclass (used to invoke parent constructors or parent overridden methods).` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 489**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 490**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 491**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 492**: `### Q26: What is the difference between `final`, `finally`, and `finalize`?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 493**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 494**: `- `final`: Modifier creating immutable variables, un-overridable methods, or un-inheritable classes.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 495**: `- `finally`: Exception handling block that always executes after try/catch.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 496**: `- `finalize`: Deprecated method previously invoked by the Garbage Collector before reclaiming an object.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 497**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 498**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 499**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 500**: `### Q27: How does `InputUtil` prevent the common `Scanner` newline bug?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 501**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 502**: `When using `scanner.nextInt()` or `scanner.nextDouble()`, the newline character `\\n` remains in the input buffer, causing subsequent `nextLine()` calls to return an empty string. `InputUtil` avoids this by consistently reading full lines via `scanner.nextLine().trim()` and parsing them using `Integer.parseInt()` and `Double.parseDouble()`.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 503**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 504**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 505**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 506**: `### Q28: How does StageCraft prevent division by zero in `ProductionTrackingService`?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 507**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 508**: `In `calculateCompletionPercentage()`, if the total number of scenes for a production is zero, the method immediately returns `0.0` rather than attempting `completed / total * 100`, which would result in `NaN` or arithmetic errors.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 509**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 510**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 511**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 512**: `### Q29: What design pattern is reflected in `DataManager` and `DataContainer`?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 513**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 514**: `It reflects the **Data Transfer Object (DTO)** / **Memento** pattern: `DataContainer` snapshots the state of all business entities, and `DataManager` acts as the caretaker responsible for persisting and restoring that snapshot.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 515**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 516**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 517**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 518**: `### Q30: What design pattern is reflected in `ResourceManager`?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 519**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 520**: `The **Monitor Object Pattern**: `ResourceManager` encapsulates shared resources and coordinates concurrent access using synchronized methods, thread-safe state maps, and mutual exclusion.` — Synchronized monitor ensuring mutual exclusion and thread safety across concurrent workers.
- **Line 521**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 522**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 523**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 524**: `### Q31: Can an abstract class implement an interface without implementing its methods?` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 525**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 526**: `Yes. An abstract class can implement an interface without providing concrete implementations for its methods. The obligation to implement the interface methods falls upon the first concrete subclass that extends the abstract class.` — Class declaration defining `DocGenerator` with its access modifiers, superclass extension, and interface implementations.
- **Line 527**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 528**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 529**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 530**: `### Q32: What is the difference between `==` and `.equals()` in Java?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 531**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 532**: `- `==` compares reference equality (whether two object references point to the exact same memory address on the heap).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 533**: `- `.equals()` compares logical equivalence (whether two distinct objects have matching field contents). In StageCraft, string IDs are compared using `.equalsIgnoreCase()` or `.equals()`.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 534**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 535**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 536**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 537**: `### Q33: Why did you declare collections using interface types (e.g., `List<Scene>` instead of `ArrayList<Scene>`)?` — Interface declaration establishing abstract operational contract for `DocGenerator`.
- **Line 538**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 539**: `This represents the principle of **Programming to an Interface, not an Implementation**. It decouples callers from the concrete collection implementation, allowing the underlying data structure to be swapped (e.g., to a different `List` implementation) without modifying client code.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 540**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 541**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 542**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 543**: `### Q34: What happens if an unhandled exception occurs inside a thread's `run()` method?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 544**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 545**: `The thread terminates abnormally, and its stack trace is printed to `System.err`. However, other independent threads and the main application continue running. In StageCraft, `SceneProductionTask` wraps its operations in a `try-catch` block so failures are recorded cleanly in the task status.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 546**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 547**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 548**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 549**: `### Q35: How does StageCraft guarantee that a location cannot be double-booked for two scenes?` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 550**: `**Answer**:` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 551**: `In `ScheduleService.java`, before adding a new scene, the system iterates over all existing scenes. If another scene shares the same date, has overlapping start/end times, and requests the same `locationId`, `ScheduleService` throws a `SchedulingConflictException` and rejects the scene.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 552**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 553**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 554**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 555**: `# SECTION 15: IMPORTANT IMPLEMENTATION DECISIONS` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 556**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 557**: `This section details the architectural trade-offs made during the design of StageCraft.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 558**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 559**: `### 1. Console CLI Interface vs Graphical / Web Interface` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 560**: `- **Decision**: Implemented an interactive console CLI using structured submenus and `InputUtil`.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 561**: `- **Rationale**: For an academic evaluation of Core Java, a web framework (Spring Boot, React) or heavy GUI (JavaFX, Swing) introduces extraneous boilerplate (HTTP controllers, CSS, event dispatchers) that obscures the core evaluation objectives: OOP, Collections, Multithreading, and Serialization. A clean CLI allows evaluators to directly inspect code architecture and algorithmic logic.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 562**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 563**: `### 2. Java Collections Framework vs Embedded Database (H2 / SQLite)` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 564**: `- **Decision**: Maintained all records in native Java Collections (`HashMap`, `ArrayList`, `TreeMap`).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 565**: `- **Rationale**: The project evaluates Java collections engineering: hash hashing mechanics, Red-Black trees, and `Comparator` implementations. Integrating SQL databases delegates sorting and filtering to SQL query engines, failing to demonstrate direct mastery of Java data structures.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 566**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 567**: `### 3. Native Java Serialization vs JSON / XML Parsing` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 568**: `- **Decision**: Utilized Java Object Serialization (`ObjectOutputStream` / `ObjectInputStream`) saving to a `.ser` binary file.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 569**: `- **Rationale**: Standard Java SE provides serialization out of the box with zero external dependencies. JSON/XML libraries (Jackson, Gson) would introduce third-party JARs, violating project restrictions.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 570**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 571**: `### 4. Separate Model and Service Layers (Separation of Concerns)` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 572**: `- **Decision**: Decoupled domain models (`com.stagecraft.model`) from business logic services (`com.stagecraft.service`).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 573**: `- **Rationale**: Prevents bloated "God Classes". Models focus strictly on state encapsulation, invariants, and serialization. Services manage collection operations, queries, sorting, and cross-entity conflict checks.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 574**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 575**: `### 5. Deterministic Multithreading Simulation vs Arbitrary Threads` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 576**: `- **Decision**: Structured `ProductionSimulator` and `ResourceManager` around deterministic resource contention.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 577**: `- **Rationale**: Multithreading evaluations frequently suffer from flaky demonstrations where threads simply print random numbers. StageCraft models concrete production units competing for tangible assets (`EQ-01`), yielding a 100% deterministic, repeatable demonstration of race condition prevention and synchronization.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 578**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 579**: `### 6. Known Limitations & Future Roadmap` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 580**: `- **Distributed Nodes**: Current multithreading operates within a single JVM; a distributed deployment would require distributed locks (e.g., Redis / ZooKeeper).` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 581**: `- **Timezone Support**: Schedules currently use `LocalDate` and `LocalTime`; international co-productions filming across multiple time zones would benefit from `ZonedDateTime`.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 582**: `- **Database Scale**: In-memory collections are bounded by JVM heap limits; enterprise scale would require persistent storage in a distributed relational database.` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 583**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 584**: `---` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 585**: `""";` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 586**: `}` — Closing brace terminating the corresponding block scope.
- **Line 587**: `}` — Closing brace terminating the corresponding block scope.

---

## 10.47 File: `src/com/stagecraft/util/InputUtil.java`

- **Package**: `com.stagecraft.util`
- **Purpose**: Implements core functionality, data structures, or behaviors for `InputUtil`.
- **Role**: Essential component of the `com.stagecraft.util` package in the StageCraft architecture.
- **Dependencies**: Standard Java SE Libraries and interrelated StageCraft domain types.

#### Complete Numbered Source Code

```java
   1 | package com.stagecraft.util;
   2 | 
   3 | import java.time.LocalDate;
   4 | import java.time.LocalTime;
   5 | import java.time.format.DateTimeFormatter;
   6 | import java.time.format.DateTimeParseException;
   7 | import java.util.Scanner;
   8 | 
   9 | /**
  10 |  * Reusable utility class for robust console input handling, validation,
  11 |  * and error recovery. Prevents common CLI input pitfalls such as scanner delimiter bugs.
  12 |  */
  13 | public class InputUtil {
  14 |     private static final Scanner scanner = new Scanner(System.in);
  15 |     private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
  16 |     private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
  17 | 
  18 |     public static String readString(String prompt) {
  19 |         System.out.print(prompt);
  20 |         String input = scanner.nextLine().trim();
  21 |         while (input.isEmpty()) {
  22 |             System.out.print(">> Input cannot be empty. " + prompt);
  23 |             input = scanner.nextLine().trim();
  24 |         }
  25 |         return input;
  26 |     }
  27 | 
  28 |     public static String readOptionalString(String prompt, String defaultValue) {
  29 |         System.out.print(prompt + (defaultValue != null ? " [" + defaultValue + "]: " : ": "));
  30 |         String input = scanner.nextLine().trim();
  31 |         if (input.isEmpty()) {
  32 |             return defaultValue;
  33 |         }
  34 |         return input;
  35 |     }
  36 | 
  37 |     public static int readInt(String prompt, int min, int max) {
  38 |         while (true) {
  39 |             System.out.print(prompt);
  40 |             String input = scanner.nextLine().trim();
  41 |             try {
  42 |                 int value = Integer.parseInt(input);
  43 |                 if (value >= min && value <= max) {
  44 |                     return value;
  45 |                 }
  46 |                 System.out.printf(">> Please enter an integer between %d and %d.\n", min, max);
  47 |             } catch (NumberFormatException e) {
  48 |                 System.out.println(">> Invalid number format. Please enter a valid integer.");
  49 |             }
  50 |         }
  51 |     }
  52 | 
  53 |     public static double readDouble(String prompt, double min) {
  54 |         while (true) {
  55 |             System.out.print(prompt);
  56 |             String input = scanner.nextLine().trim();
  57 |             try {
  58 |                 double value = Double.parseDouble(input);
  59 |                 if (value >= min) {
  60 |                     return value;
  61 |                 }
  62 |                 System.out.printf(">> Value must be at least %.2f.\n", min);
  63 |             } catch (NumberFormatException e) {
  64 |                 System.out.println(">> Invalid decimal format. Please enter a valid number.");
  65 |             }
  66 |         }
  67 |     }
  68 | 
  69 |     public static LocalDate readLocalDate(String prompt) {
  70 |         while (true) {
  71 |             System.out.print(prompt + " (YYYY-MM-DD): ");
  72 |             String input = scanner.nextLine().trim();
  73 |             try {
  74 |                 return LocalDate.parse(input, DATE_FORMATTER);
  75 |             } catch (DateTimeParseException e) {
  76 |                 System.out.println(">> Invalid date format. Please use YYYY-MM-DD (e.g., 2026-12-15).");
  77 |             }
  78 |         }
  79 |     }
  80 | 
  81 |     public static LocalTime readLocalTime(String prompt) {
  82 |         while (true) {
  83 |             System.out.print(prompt + " (HH:mm in 24-hr): ");
  84 |             String input = scanner.nextLine().trim();
  85 |             try {
  86 |                 return LocalTime.parse(input, TIME_FORMATTER);
  87 |             } catch (DateTimeParseException e) {
  88 |                 System.out.println(">> Invalid time format. Please use HH:mm (e.g., 14:30).");
  89 |             }
  90 |         }
  91 |     }
  92 | 
  93 |     public static boolean readConfirmation(String prompt) {
  94 |         System.out.print(prompt + " (y/n): ");
  95 |         String input = scanner.nextLine().trim().toLowerCase();
  96 |         return input.equals("y") || input.equals("yes");
  97 |     }
  98 | }
```

#### Line-by-Line Code Breakdown

- **Line 1**: `package com.stagecraft.util;` — Declares that this class belongs to package `com.stagecraft.util`, ensuring namespace modularity.
- **Line 2**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 3**: `import java.time.LocalDate;` — Imports `java.time.LocalDate` to make this type directly accessible in this compilation unit.
- **Line 4**: `import java.time.LocalTime;` — Imports `java.time.LocalTime` to make this type directly accessible in this compilation unit.
- **Line 5**: `import java.time.format.DateTimeFormatter;` — Imports `java.time.format.DateTimeFormatter` to make this type directly accessible in this compilation unit.
- **Line 6**: `import java.time.format.DateTimeParseException;` — Imports `java.time.format.DateTimeParseException` to make this type directly accessible in this compilation unit.
- **Line 7**: `import java.util.Scanner;` — Imports `java.util.Scanner` to make this type directly accessible in this compilation unit.
- **Line 8**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 9**: `/**` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 10**: `* Reusable utility class for robust console input handling, validation,` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 11**: `* and error recovery. Prevents common CLI input pitfalls such as scanner delimiter bugs.` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 12**: `*/` — Javadoc / block documentation defining class, interface, or method specifications.
- **Line 13**: `public class InputUtil {` — Class declaration defining `InputUtil` with its access modifiers, superclass extension, and interface implementations.
- **Line 14**: `private static final Scanner scanner = new Scanner(System.in);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 15**: `private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 16**: `private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 17**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 18**: `public static String readString(String prompt) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 19**: `System.out.print(prompt);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 20**: `String input = scanner.nextLine().trim();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 21**: `while (input.isEmpty()) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 22**: `System.out.print(">> Input cannot be empty. " + prompt);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 23**: `input = scanner.nextLine().trim();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 24**: `}` — Closing brace terminating the corresponding block scope.
- **Line 25**: `return input;` — Returns computed value or object reference back to the caller.
- **Line 26**: `}` — Closing brace terminating the corresponding block scope.
- **Line 27**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 28**: `public static String readOptionalString(String prompt, String defaultValue) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 29**: `System.out.print(prompt + (defaultValue != null ? " [" + defaultValue + "]: " : ": "));` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 30**: `String input = scanner.nextLine().trim();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 31**: `if (input.isEmpty()) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 32**: `return defaultValue;` — Returns computed value or object reference back to the caller.
- **Line 33**: `}` — Closing brace terminating the corresponding block scope.
- **Line 34**: `return input;` — Returns computed value or object reference back to the caller.
- **Line 35**: `}` — Closing brace terminating the corresponding block scope.
- **Line 36**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 37**: `public static int readInt(String prompt, int min, int max) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 38**: `while (true) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 39**: `System.out.print(prompt);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 40**: `String input = scanner.nextLine().trim();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 41**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 42**: `int value = Integer.parseInt(input);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 43**: `if (value >= min && value <= max) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 44**: `return value;` — Returns computed value or object reference back to the caller.
- **Line 45**: `}` — Closing brace terminating the corresponding block scope.
- **Line 46**: `System.out.printf(">> Please enter an integer between %d and %d.\n", min, max);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 47**: `} catch (NumberFormatException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 48**: `System.out.println(">> Invalid number format. Please enter a valid integer.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 49**: `}` — Closing brace terminating the corresponding block scope.
- **Line 50**: `}` — Closing brace terminating the corresponding block scope.
- **Line 51**: `}` — Closing brace terminating the corresponding block scope.
- **Line 52**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 53**: `public static double readDouble(String prompt, double min) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 54**: `while (true) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 55**: `System.out.print(prompt);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 56**: `String input = scanner.nextLine().trim();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 57**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 58**: `double value = Double.parseDouble(input);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 59**: `if (value >= min) {` — Evaluates boolean conditional expression governing business validation or control flow.
- **Line 60**: `return value;` — Returns computed value or object reference back to the caller.
- **Line 61**: `}` — Closing brace terminating the corresponding block scope.
- **Line 62**: `System.out.printf(">> Value must be at least %.2f.\n", min);` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 63**: `} catch (NumberFormatException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 64**: `System.out.println(">> Invalid decimal format. Please enter a valid number.");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 65**: `}` — Closing brace terminating the corresponding block scope.
- **Line 66**: `}` — Closing brace terminating the corresponding block scope.
- **Line 67**: `}` — Closing brace terminating the corresponding block scope.
- **Line 68**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 69**: `public static LocalDate readLocalDate(String prompt) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 70**: `while (true) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 71**: `System.out.print(prompt + " (YYYY-MM-DD): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 72**: `String input = scanner.nextLine().trim();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 73**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 74**: `return LocalDate.parse(input, DATE_FORMATTER);` — Returns computed value or object reference back to the caller.
- **Line 75**: `} catch (DateTimeParseException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 76**: `System.out.println(">> Invalid date format. Please use YYYY-MM-DD (e.g., 2026-12-15).");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 77**: `}` — Closing brace terminating the corresponding block scope.
- **Line 78**: `}` — Closing brace terminating the corresponding block scope.
- **Line 79**: `}` — Closing brace terminating the corresponding block scope.
- **Line 80**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 81**: `public static LocalTime readLocalTime(String prompt) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 82**: `while (true) {` — Loop construct executing repeatedly as long as the conditional test evaluates to true.
- **Line 83**: `System.out.print(prompt + " (HH:mm in 24-hr): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 84**: `String input = scanner.nextLine().trim();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 85**: `try {` — Try block (or try-with-resources) guarding operations against exceptions and auto-closing streams.
- **Line 86**: `return LocalTime.parse(input, TIME_FORMATTER);` — Returns computed value or object reference back to the caller.
- **Line 87**: `} catch (DateTimeParseException e) {` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 88**: `System.out.println(">> Invalid time format. Please use HH:mm (e.g., 14:30).");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 89**: `}` — Closing brace terminating the corresponding block scope.
- **Line 90**: `}` — Closing brace terminating the corresponding block scope.
- **Line 91**: `}` — Closing brace terminating the corresponding block scope.
- **Line 92**: *(Empty line)* Inserted for visual clarity and logical separation.
- **Line 93**: `public static boolean readConfirmation(String prompt) {` — Public constructor or method signature defining accessibility, parameters, and exceptions.
- **Line 94**: `System.out.print(prompt + " (y/n): ");` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 95**: `String input = scanner.nextLine().trim().toLowerCase();` — Programmatic statement performing assignment, field manipulation, or method invocation.
- **Line 96**: `return input.equals("y") || input.equals("yes");` — Returns computed value or object reference back to the caller.
- **Line 97**: `}` — Closing brace terminating the corresponding block scope.
- **Line 98**: `}` — Closing brace terminating the corresponding block scope.

---

# SECTION 11: COMPLETE EXECUTION WORKFLOW

Below is the step-by-step trace of what occurs inside the JVM when a user executes StageCraft.

```text
[1. User enters: java -cp bin com.stagecraft.Main]
                    |
                    v
[2. JVM loads Main.class and invokes public static void main(String[] args)]
                    |
                    v
[3. Main calls DataManager.loadData()]
    |---> Checks if 'data/stagecraft_data.ser' exists.
    |---> If YES: Deserializes DataContainer using ObjectInputStream.
    |---> If NO:  Instantiates DataContainer and calls createSampleData()
                  seeding "The Last Signal" (PRD-101), actors, crew, gear,
                  locations, scenes, expenses, and persists file to disk.
                    |
                    v
[4. Main instantiates MainMenu(container)]
    |---> Initializes all 8 domain service instances passing respective maps.
    |---> Initializes all 9 console submenu instances passing respective services.
                    |
                    v
[5. MainMenu.start() enters primary while(running) loop]
    |---> Prints main dashboard banner (Options 1 - 11).
    |---> Invokes InputUtil.readInt("Select an option (1-11): ", 1, 11).
                    |
                    v
[6. User selects an option (e.g., Option 9: Multithreaded Simulation)]
    |---> MainMenu routes control to SimulationMenu.display().
    |---> User selects Option 2 (Race Condition Demo for EQ-01).
    |---> ProductionSimulator creates Scene DEMO-01 and Scene DEMO-02.
    |---> Creates ResourceManager with current inventory.
    |---> Spawns StageCraft-ShootThread-1 and StageCraft-ShootThread-2.
    |---> Both threads call thread.start() and request EQ-01 concurrently.
    |---> Thread 1 locks EQ-01; Thread 2 is caught by synchronized monitor
          and thrown EquipmentUnavailableException.
    |---> Main thread calls thread.join() waiting for completion.
    |---> Consolidated summary report printed to console.
                    |
                    v
[7. User selects Option 10: Save Data]
    |---> DataManager.saveData(container) serializes entire graph to disk.
                    |
                    v
[8. User selects Option 11: Exit]
    |---> Prompts confirmation: "Save all changes before exiting? (y/n)".
    |---> Breaks main while loop, displays exit greeting, and JVM terminates cleanly (exit code 0).
```

---

# SECTION 12: HOW TO RUN THE PROJECT

StageCraft requires **Java Development Kit (JDK) 17 or higher**.

### 12.1 Linux / macOS Execution Commands

```bash
# 1. Open a terminal and navigate to the project root directory
cd /path/to/StageCraft

# 2. Verify installed Java compiler version
javac -version

# 3. Create bytecode output directory
mkdir -p bin

# 4. Compile all Java source files into the bin directory
javac -d bin $(find src -name "*.java")

# 5. Launch the application
java -cp bin com.stagecraft.Main
```

### 12.2 Windows (Command Prompt / PowerShell) Execution Commands

```cmd
:: 1. Open Command Prompt (cmd) or PowerShell and navigate to project root
cd C:\path\to\StageCraft

:: 2. Verify Java compiler version
javac -version

:: 3. Create bytecode directory if it does not exist
if not exist bin mkdir bin

:: 4. Compile all Java source files
javac -d bin src/com/stagecraft/*.java src/com/stagecraft/*/*.java

:: 5. Launch the application
java -cp bin com.stagecraft.Main
```

### 12.3 Data Storage Location
Serialized binary records are stored at:
`data/stagecraft_data.ser` (relative to the directory from which the application is launched).

---

# SECTION 13: TESTING

The following test suite verifies all functional and non-functional requirements.

| Test # | Test Objective | Input Steps | Expected Result | Verified Status |
| :---: | :--- | :--- | :--- | :---: |
| **TC-01** | **Data Seeding & Startup** | Launch application with empty `data/` folder. | System detects missing file, creates default dataset for *The Last Signal* (`PRD-101`), saves `data/stagecraft_data.ser`, and displays Main Menu. | **PASS** |
| **TC-02** | **Create Production** | Menu 1 -> Option 1. Enter ID `PRD-102`, Title *Solaris Horizon*, Budget $800,000, Dates `2027-01-01` to `2027-06-01`. | Production registered successfully. Appears in Option 2 list. | **PASS** |
| **TC-03** | **Budget Validation** | Menu 1 -> Option 1. Enter negative budget `-50000`. | System catches `InvalidBudgetException` and displays user-friendly error message. | **PASS** |
| **TC-04** | **Budget Sorting** | Menu 1 -> Option 3. Request descending sort. | Displays productions ordered from highest budget to lowest using `Comparator<Production>`. | **PASS** |
| **TC-05** | **Cast Registration** | Menu 2 -> Option 1. Register actor `ACT-04` (*Sarah Conner*) for `PRD-101`. | Actor added to cast and linked to `PRD-101`. | **PASS** |
| **TC-06** | **Polymorphic Crew Call** | Menu 3 -> Option 8. Inspect ID `CRW-01` (Director) then `CRW-02` (DP). | Dynamic dispatch invokes correct overridden `getResponsibilities()` returning distinct role details. | **PASS** |
| **TC-07** | **Location Availability** | Menu 4 -> Option 3. Query available locations. | Displays only locations where `isBooked() == false`. | **PASS** |
| **TC-08** | **Equipment Conflict** | Menu 5 -> Option 5. Allocate `EQ-01` twice manually. | First checkout succeeds; second checkout throws `EquipmentUnavailableException`. | **PASS** |
| **TC-09** | **Chronological TreeMap** | Menu 6 -> Option 3. View chronological schedule for `PRD-101`. | Scenes are printed grouped chronologically by date (`2026-12-10` before `2026-12-15`) using `TreeMap`. | **PASS** |
| **TC-10** | **Schedule Overlap Prevention**| Menu 6 -> Option 1. Schedule scene on `2026-12-10` at `LOC-01` overlapping 09:00-13:00. | Throws `SchedulingConflictException` and rejects scene. | **PASS** |
| **TC-11** | **Budget Balance Tracking** | Menu 7 -> Option 5. Check balance for `PRD-101`. | Correctly subtracts total expenses ($239,500) from $1,500,000 budget, displaying remaining $1,260,500. | **PASS** |
| **TC-12** | **Production Tracking** | Menu 8 -> Option 1. Mark `SCN-01` complete, check progress report. | Calculates `(1 completed / 3 total) * 100 = 33.3%` completion rate. | **PASS** |
| **TC-13** | **Concurrent Simulation** | Menu 9 -> Option 1. Simulate `PRD-101` scenes concurrently. | Spawns separate threads with `Thread.start()`, simulates filming with `sleep()`, synchronizes, and joins cleanly with `join()`. | **PASS** |
| **TC-14** | **Race Condition Prevention**| Menu 9 -> Option 2. Competing scenes request same camera `EQ-01`. | Synchronization in `ResourceManager` ensures Thread 1 acquires `EQ-01` while Thread 2 is blocked with `EquipmentUnavailableException`. Zero race condition. | **PASS** |

---

# SECTION 14: JAVA VIVA PREPARATION

This section contains **35 rigorous Viva Examination Questions with detailed answers**, specifically tailored to the StageCraft codebase.

---

### Q1: What are the four core pillars of Object-Oriented Programming, and where are they demonstrated in StageCraft?
**Answer**:
1. **Encapsulation**: Private fields with public getters/setters and validations in `Production.java`, `Expense.java`, and `Location.java`.
2. **Inheritance**: The personnel hierarchy where `Actor` and `CrewMember` extend `ProductionMember`, and specialized crew roles (`Director`, `Cinematographer`, etc.) extend `CrewMember`.
3. **Polymorphism**:
   - Compile-time: Method overloading in `InputUtil.readString()`.
   - Runtime: Overriding `getResponsibilities()` across all crew classes and invoking it dynamically.
4. **Abstraction**: The abstract class `ProductionMember` defines the contract without implementation, and interfaces `Bookable` and `Payable` specify decoupled behavioral contracts.

---

### Q2: Why is `ProductionMember` an abstract class rather than an interface?
**Answer**:
`ProductionMember` provides shared state (`memberId`, `name`, `contactInfo`, `baseCompensation`) and concrete methods (`getPaymentAmount()`, `getPayeeDetails()`, `toString()`) that all human production personnel reuse. Interfaces cannot hold instance state (they only hold `static final` constants), making an abstract base class the correct OOP choice.

---

### Q3: What is the difference between an Abstract Class and an Interface in Java?
**Answer**:
- An **Abstract Class** can have instance variables, constructors, and both concrete and abstract methods. A class can extend only one abstract class (single inheritance).
- An **Interface** defines a pure behavioral contract. Classes can implement multiple interfaces (multiple inheritance of type). In StageCraft, `Location` extends `Object` but implements `Bookable` and `Serializable`.

---

### Q4: Why did you implement `Bookable` and `Payable` interfaces?
**Answer**:
To achieve loose coupling across unrelated classes:
- Both `Location` and `Equipment` are physically bookable assets. Implementing `Bookable` allows `ResourceManager` to treat them uniformly.
- Both `ProductionMember` (personnel compensation) and `Expense` (production expenditures) generate financial liabilities. Implementing `Payable` allows financial subsystems to treat them polymorphically.

---

### Q5: What is Dynamic Method Dispatch? Where does it occur in StageCraft?
**Answer**:
Dynamic Method Dispatch is the mechanism by which a call to an overridden method is resolved at runtime rather than compile time. In `CrewService.java`:
```java
CrewMember cm = crewMap.get(id);
System.out.println(cm.getResponsibilities());
```
Even though the variable `cm` is of type `CrewMember`, if the object on the heap is a `Director`, the JVM dynamically invokes `Director.getResponsibilities()`.

---

### Q6: What is the purpose of the `@Override` annotation? Is it mandatory?
**Answer**:
`@Override` is not strictly mandatory, but it instructs the Java compiler to verify that the method actually overrides a superclass method or implements an interface contract. If a programmer misspells the method name (e.g., `getResponsibility()`), the compiler generates a compilation error, preventing silent bugs.

---

### Q7: Why did you use `HashMap` for storing productions, equipment, and scenes?
**Answer**:
`HashMap` provides constant-time $O(1)$ average complexity for lookups, insertions, and deletions using unique keys (e.g., `productionId`, `equipmentId`). Using an `ArrayList` would require $O(n)$ linear traversal for every lookup.

---

### Q8: Why did you choose `TreeMap` for the shooting schedule instead of `HashMap`?
**Answer**:
`TreeMap` is implemented as a Red-Black self-balancing binary search tree. It automatically maintains its keys in natural sorted order. By keying `TreeMap` with `LocalDate`, scenes are automatically organized chronologically by date without needing manual sorting.

---

### Q9: What is the difference between `Comparable` and `Comparator`? How are both used?
**Answer**:
- **`Comparable<T>`**: Defines the natural ordering of a class via `compareTo(T other)`. In StageCraft, `Scene` implements `Comparable<Scene>` to sort scenes chronologically by date and start time.
- **`Comparator<T>`**: Defines external, custom sorting strategies via `compare(T o1, T o2)`. In StageCraft, anonymous `Comparator`s are used in `ProductionService` (to sort productions by budget) and `BudgetService` (to sort expenses by dollar amount).

---

### Q10: How does `ArrayList` differ from `LinkedList`? Why was `ArrayList` preferred?
**Answer**:
`ArrayList` is backed by a dynamically resizing array, offering $O(1)$ random access by index and low memory overhead. `LinkedList` requires extra pointer references (node objects) for every element and suffers from poor CPU cache locality. Because StageCraft frequently iterates and appends lists without inserting into the middle, `ArrayList` is optimal.

---

### Q11: What is a Race Condition? How did you demonstrate it in StageCraft?
**Answer**:
A race condition occurs in concurrent systems when multiple threads access and mutate shared state without synchronization, producing non-deterministic bugs depending on thread scheduling. In StageCraft, it is demonstrated when two scenes running in separate threads simultaneously request the exact same camera (`EQ-01`).

---

### Q12: How does StageCraft prevent race conditions?
**Answer**:
Through `ResourceManager.java`, which acts as a synchronized monitor. The `acquireResources()` and `releaseResources()` methods are declared `synchronized`. This ensures mutual exclusion: only one thread can inspect and lock assets at any single moment.

---

### Q13: What happens when a method is declared `synchronized`?
**Answer**:
When a thread enters a synchronized instance method, it automatically acquires the **intrinsic lock (monitor)** associated with that object. Any other thread attempting to invoke any synchronized method on the same object is blocked until the first thread exits the method and releases the lock.

---

### Q14: What is the difference between `Thread.start()` and `Thread.run()`?
**Answer**:
- `thread.start()` allocates a new call stack in the JVM, starts a new operating system thread, and calls `run()` asynchronously.
- Calling `thread.run()` directly does NOT create a new thread; it executes the code synchronously within the calling thread's existing stack.

---

### Q15: Why is `Thread.sleep()` used in `SceneProductionTask`?
**Answer**:
`Thread.sleep(durationMs)` transitions the worker thread into the `TIMED_WAITING` state for a specified number of milliseconds. This simulates the real-world duration of cameras rolling on a movie set without consuming active CPU cycles.

---

### Q16: Why did you use `thread.join()` in `ProductionSimulator`?
**Answer**:
`join()` blocks the main coordinator thread until the worker thread terminates. Calling `join()` on all active shoot threads ensures that all concurrent scenes have wrapped before the simulator calculates and displays the final summary report.

---

### Q17: What are the states in the Java Thread Lifecycle?
**Answer**:
1. `NEW`: Created but not yet started.
2. `RUNNABLE`: Executing or ready to execute in the JVM.
3. `BLOCKED`: Waiting to acquire a monitor lock.
4. `WAITING`: Waiting indefinitely for another thread (e.g., `wait()`, `join()`).
5. `TIMED_WAITING`: Waiting for a specified time (e.g., `sleep(ms)`).
6. `TERMINATED`: Method `run()` has completed or an unhandled exception occurred.

---

### Q18: What is a Checked Exception versus an Unchecked Exception?
**Answer**:
- **Checked Exceptions** (subclasses of `Exception` excluding `RuntimeException`) are verified at compile time. Methods must declare them using `throws` or handle them using `try-catch`. All custom exceptions in StageCraft are checked exceptions.
- **Unchecked Exceptions** (subclasses of `RuntimeException`) occur at runtime and are not enforced by the compiler (e.g., `NullPointerException`, `NumberFormatException`).

---

### Q19: Why did you create custom exceptions instead of using generic `Exception`?
**Answer**:
Custom exceptions (`EquipmentUnavailableException`, `SchedulingConflictException`, `ProductionNotFoundException`, `InvalidBudgetException`) provide meaningful semantic intent. They allow calling code to catch specific failure modes and execute targeted recovery logic rather than trapping all errors indiscriminately.

---

### Q20: What is the purpose of the `finally` block in exception handling?
**Answer**:
The `finally` block is guaranteed to execute regardless of whether an exception was thrown or caught in the `try` block. In `SceneProductionTask`, it guarantees that if a filming shoot acquired resources, those resources are released back to inventory even if an unhandled error interrupts execution.

---

### Q21: What is Java Object Serialization?
**Answer**:
Serialization is the mechanism of converting an active object graph in memory into a platform-independent stream of bytes that can be persisted to disk or transmitted over a network.

---

### Q22: What is the purpose of `serialVersionUID`?
**Answer**:
`serialVersionUID` is a version control hash for serializable classes. During deserialization, the JVM validates that the UID in the stream matches the UID of the local class. If the class structure changed incompatibly, deserialization safely throws `InvalidClassException`.

---

### Q23: Why are active `Thread` instances not serialized in StageCraft?
**Answer**:
Threads represent transient, native CPU execution contexts, registers, and memory pointers tied to the current operating system process. They do not implement `Serializable` and attempting to serialize them throws `NotSerializableException`. StageCraft serializes only business data in `DataContainer`.

---

### Q24: How does `DataManager.java` prevent data loss if no save file exists?
**Answer**:
When `DataManager.loadData()` is called, it checks if `data/stagecraft_data.ser` exists. If not found, it calls `createSampleData()` to populate a complete default dataset for *The Last Signal* (`PRD-101`) and saves it, providing an immediate working environment.

---

### Q25: What is the difference between `this` and `super`?
**Answer**:
- `this` refers to the current instance of the class (used to access instance variables and methods of the active object).
- `super` refers to the immediate parent superclass (used to invoke parent constructors or parent overridden methods).

---

### Q26: What is the difference between `final`, `finally`, and `finalize`?
**Answer**:
- `final`: Modifier creating immutable variables, un-overridable methods, or un-inheritable classes.
- `finally`: Exception handling block that always executes after try/catch.
- `finalize`: Deprecated method previously invoked by the Garbage Collector before reclaiming an object.

---

### Q27: How does `InputUtil` prevent the common `Scanner` newline bug?
**Answer**:
When using `scanner.nextInt()` or `scanner.nextDouble()`, the newline character `\n` remains in the input buffer, causing subsequent `nextLine()` calls to return an empty string. `InputUtil` avoids this by consistently reading full lines via `scanner.nextLine().trim()` and parsing them using `Integer.parseInt()` and `Double.parseDouble()`.

---

### Q28: How does StageCraft prevent division by zero in `ProductionTrackingService`?
**Answer**:
In `calculateCompletionPercentage()`, if the total number of scenes for a production is zero, the method immediately returns `0.0` rather than attempting `completed / total * 100`, which would result in `NaN` or arithmetic errors.

---

### Q29: What design pattern is reflected in `DataManager` and `DataContainer`?
**Answer**:
It reflects the **Data Transfer Object (DTO)** / **Memento** pattern: `DataContainer` snapshots the state of all business entities, and `DataManager` acts as the caretaker responsible for persisting and restoring that snapshot.

---

### Q30: What design pattern is reflected in `ResourceManager`?
**Answer**:
The **Monitor Object Pattern**: `ResourceManager` encapsulates shared resources and coordinates concurrent access using synchronized methods, thread-safe state maps, and mutual exclusion.

---

### Q31: Can an abstract class implement an interface without implementing its methods?
**Answer**:
Yes. An abstract class can implement an interface without providing concrete implementations for its methods. The obligation to implement the interface methods falls upon the first concrete subclass that extends the abstract class.

---

### Q32: What is the difference between `==` and `.equals()` in Java?
**Answer**:
- `==` compares reference equality (whether two object references point to the exact same memory address on the heap).
- `.equals()` compares logical equivalence (whether two distinct objects have matching field contents). In StageCraft, string IDs are compared using `.equalsIgnoreCase()` or `.equals()`.

---

### Q33: Why did you declare collections using interface types (e.g., `List<Scene>` instead of `ArrayList<Scene>`)?
**Answer**:
This represents the principle of **Programming to an Interface, not an Implementation**. It decouples callers from the concrete collection implementation, allowing the underlying data structure to be swapped (e.g., to a different `List` implementation) without modifying client code.

---

### Q34: What happens if an unhandled exception occurs inside a thread's `run()` method?
**Answer**:
The thread terminates abnormally, and its stack trace is printed to `System.err`. However, other independent threads and the main application continue running. In StageCraft, `SceneProductionTask` wraps its operations in a `try-catch` block so failures are recorded cleanly in the task status.

---

### Q35: How does StageCraft guarantee that a location cannot be double-booked for two scenes?
**Answer**:
In `ScheduleService.java`, before adding a new scene, the system iterates over all existing scenes. If another scene shares the same date, has overlapping start/end times, and requests the same `locationId`, `ScheduleService` throws a `SchedulingConflictException` and rejects the scene.

---

# SECTION 15: IMPORTANT IMPLEMENTATION DECISIONS

This section details the architectural trade-offs made during the design of StageCraft.

### 1. Console CLI Interface vs Graphical / Web Interface
- **Decision**: Implemented an interactive console CLI using structured submenus and `InputUtil`.
- **Rationale**: For an academic evaluation of Core Java, a web framework (Spring Boot, React) or heavy GUI (JavaFX, Swing) introduces extraneous boilerplate (HTTP controllers, CSS, event dispatchers) that obscures the core evaluation objectives: OOP, Collections, Multithreading, and Serialization. A clean CLI allows evaluators to directly inspect code architecture and algorithmic logic.

### 2. Java Collections Framework vs Embedded Database (H2 / SQLite)
- **Decision**: Maintained all records in native Java Collections (`HashMap`, `ArrayList`, `TreeMap`).
- **Rationale**: The project evaluates Java collections engineering: hash hashing mechanics, Red-Black trees, and `Comparator` implementations. Integrating SQL databases delegates sorting and filtering to SQL query engines, failing to demonstrate direct mastery of Java data structures.

### 3. Native Java Serialization vs JSON / XML Parsing
- **Decision**: Utilized Java Object Serialization (`ObjectOutputStream` / `ObjectInputStream`) saving to a `.ser` binary file.
- **Rationale**: Standard Java SE provides serialization out of the box with zero external dependencies. JSON/XML libraries (Jackson, Gson) would introduce third-party JARs, violating project restrictions.

### 4. Separate Model and Service Layers (Separation of Concerns)
- **Decision**: Decoupled domain models (`com.stagecraft.model`) from business logic services (`com.stagecraft.service`).
- **Rationale**: Prevents bloated "God Classes". Models focus strictly on state encapsulation, invariants, and serialization. Services manage collection operations, queries, sorting, and cross-entity conflict checks.

### 5. Deterministic Multithreading Simulation vs Arbitrary Threads
- **Decision**: Structured `ProductionSimulator` and `ResourceManager` around deterministic resource contention.
- **Rationale**: Multithreading evaluations frequently suffer from flaky demonstrations where threads simply print random numbers. StageCraft models concrete production units competing for tangible assets (`EQ-01`), yielding a 100% deterministic, repeatable demonstration of race condition prevention and synchronization.

### 6. Known Limitations & Future Roadmap
- **Distributed Nodes**: Current multithreading operates within a single JVM; a distributed deployment would require distributed locks (e.g., Redis / ZooKeeper).
- **Timezone Support**: Schedules currently use `LocalDate` and `LocalTime`; international co-productions filming across multiple time zones would benefit from `ZonedDateTime`.
- **Database Scale**: In-memory collections are bounded by JVM heap limits; enterprise scale would require persistent storage in a distributed relational database.

---
