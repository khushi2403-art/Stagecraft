# STAGECRAFT: Film & Production Management System (Role-Based Access Control Edition)

StageCraft is a console-based **Film & Production Management System** built in Core Java (Java 8+ / 17+ compatible). It features a **Role-Based Login & Access Control (RBAC) System** layered cleanly over all core and CE4 production modules, demonstrating OOP (Abstraction, Inheritance, Polymorphism, Encapsulation, Interfaces), Java Collections (`HashMap`, `TreeMap`, `PriorityQueue`, `ArrayList`, `EnumSet`), Stream API & Lambdas, Multithreading & Synchronization, SHA-256 Password Hashing, Custom Exceptions, MySQL JDBC + Serialization Persistence, and CSV File I/O.

---

## Role-Based Login & Access Control Architecture

### 1. Authentication Portal (`LoginMenu`, `AuthService`, `PasswordUtil`)
- **Welcome Screen**:
  1. `Login` — authenticates username & salted SHA-256 password hash, identifies role, establishes `SessionContext`, and opens the role's personalized dashboard.
  2. `Register New Account` — validates unique usernames, hashes passwords with SHA-256 (`MessageDigest`), assigns one of the 7 roles, and optionally links an Actor/Crew Member ID.
  3. `View Pre-Seeded Role Accounts` — displays demo accounts for instant testing.
  4. `Exit` — prompts to save data and exits cleanly.
- **Logout**: Every role dashboard includes a `Logout` option that clears `SessionContext` and returns to the welcome login screen.

### 2. Pre-Seeded Demo Accounts (Password for all: `pass123`)

| Username | Password | Role | Linked Profile ID | Permitted Dashboard Modules |
| :--- | :--- | :--- | :--- | :--- |
| `producer` | `pass123` | **Producer** | Studio-Wide | Manage/view productions, budgets, expenses, profit & financial analytics, call sheets, progress, executive reports, CSV export/import, simulation |
| `director` | `pass123` | **Director** | `CRW-01` (Atlee Kumar) | View assigned productions, manage shooting schedules, scene priorities, upcoming/delayed scenes, read-only cast & audition shortlists, call sheets, crew & tasks |
| `equipmgr` | `pass123` | **Equipment Manager** | Studio-Wide | View/add/update equipment, allocate/release (blocks damaged/under-maintenance), update condition, log repairs & costs, maintenance history & due alerts |
| `castingmgr` | `pass123` | **Casting Manager** | Studio-Wide | Register audition candidates, assign roles, record scores & feedback, shortlist, accept/reject, view shortlisted actors, manage actor records |
| `crewmgr` | `pass123` | **Crew Manager** | Studio-Wide | View/add/update crew details, create/assign tasks, set priorities & deadlines, update task status, view pending/completed/overdue tasks |
| `crew` | `pass123` | **Crew Member** | `CRW-02` (G. K. Vishnu) | View own assigned tasks, priorities & deadlines, update own task status (blocked from modifying other crew members' tasks), view schedule & call sheets |
| `actor` | `pass123` | **Actor** | `ACT-01` (Shah Rukh Khan) | View assigned production & role, assigned scenes, shooting dates & reporting times, daily call sheets, and set instructions |

### 3. Multi-Layer Permission Enforcement (`AccessControlManager`)
- **Role-Permission Mapping (`Role` + `Permission`)**: Each role owns an immutable `Set<Permission>`.
- **Runtime Guard Checks (`UnauthorizedAccessException`)**: Every dashboard action calls `executeWithPermission(...)` which invokes `AccessControlManager.requirePermission(...)`. Each dashboard also includes a **"Test Access Control"** option that intentionally attempts a restricted action so evaluators can verify `UnauthorizedAccessException` enforcement live.
- **Row-Level Data Ownership**: `AccessControlManager.requireTaskAccess(task)` prevents a `CREW_MEMBER` from viewing or updating tasks assigned to another crew member's ID, and `ActorDashboard` scopes production/scene/call-sheet views strictly to the actor's own linked profile.

---

## Compile & Run Instructions

### Windows (PowerShell / Command Prompt)
```powershell
cd StageCraft
javac -cp "lib/*" -d bin src/com/stagecraft/*.java src/com/stagecraft/*/*.java src/com/stagecraft/*/*/*.java
java -cp "bin;lib/*" com.stagecraft.Main
```

### macOS / Linux
```bash
cd StageCraft
javac -cp "lib/*" -d bin $(find src -name "*.java")
java -cp "bin:lib/*" com.stagecraft.Main
```

---

## Persistence Notes
- **MySQL (JDBC)**: `DataManager` automatically creates/upgrades all 12 tables (including `users` in `sql/schema.sql`) and seeds sample data + demo accounts on first launch.
- **Offline Serialization Fallback**: If MySQL is not running, StageCraft seamlessly saves/loads from `data/stagecraft_data.ser`.
