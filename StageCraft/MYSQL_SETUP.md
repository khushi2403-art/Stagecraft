# StageCraft — MySQL & JDBC Setup Guide (New Device)

Follow these steps to set up and run **StageCraft** with MySQL on a new device.

---

## 1. Copy the Complete `StageCraft` Folder

Ensure the following folders and files are included when copying or cloning the project:

- `bin/` — Precompiled Java 8 bytecode (`.class` files)
- `src/` — Java source files
- `lib/mysql-connector-j-8.4.0.jar` — MySQL Type-4 JDBC driver
- `sql/schema.sql` — Relational MySQL schema script

---

## 2. Install Prerequisites on the New Device

### A. Java (JRE or JDK 8 or newer)
Verify Java is installed:
```bash
java -version
```
*(Because `bin/` is compiled for Java 8, any Java 8, 11, 17, or 21 runtime works.)*

### B. MySQL Server 8.0+
1. Install **MySQL Community Server** (and optionally **MySQL Workbench**).
2. During installation, if you set the `root` password to **`root`**, StageCraft connects with **zero configuration changes**.
3. Make sure the MySQL service is **running** on `localhost:3306`:
   - **Windows:** Press `Win + R` → type `services.msc` → confirm `MySQL80` is **Running**.
   - **macOS:**
     ```bash
     brew services start mysql
     ```
   - **Linux:**
     ```bash
     sudo systemctl start mysql
     ```

---

## 3. Configure Database Credentials *(If password is NOT `root`)*

By default, [DatabaseConnection.java](src/com/stagecraft/storage/DatabaseConnection.java) connects with:
- **URL:** `jdbc:mysql://localhost:3306/stagecraft_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- **User:** `root`
- **Password:** `root`

If the new device uses a different MySQL username or password, set environment variables in your terminal before launching (no recompilation required):

- **Windows (PowerShell):**
  ```powershell
  $env:STAGECRAFT_DB_USER = "root"
  $env:STAGECRAFT_DB_PASSWORD = "your_mysql_password"
  ```
- **Windows (Command Prompt):**
  ```cmd
  set STAGECRAFT_DB_USER=root
  set STAGECRAFT_DB_PASSWORD=your_mysql_password
  ```
- **macOS / Linux:**
  ```bash
  export STAGECRAFT_DB_USER="root"
  export STAGECRAFT_DB_PASSWORD="your_mysql_password"
  ```

*(Alternatively, edit `DEFAULT_USER` / `DEFAULT_PASSWORD` in `src/com/stagecraft/storage/DatabaseConnection.java` and recompile.)*

---

## 4. Database & Table Setup

### Option A — Automatic Setup (Recommended)
You do **not** need to run any SQL commands manually. On first launch:
1. `DatabaseConnection` automatically creates `stagecraft_db` (`createDatabaseIfNotExist=true`).
2. `DataManager` automatically creates all 8 relational tables (`CREATE TABLE IF NOT EXISTS ...`) and seeds the initial sample data.

### Option B — Manual Setup (Optional)
If you want to create the database and tables manually first, open [sql/schema.sql](sql/schema.sql) in **MySQL Workbench** and execute it, or run from terminal:
```bash
mysql -u root -p < sql/schema.sql
```

---

## 5. Run StageCraft

Navigate into the `StageCraft` directory and run:

- **Windows (PowerShell / Command Prompt):**
  ```powershell
  cd path\to\StageCraft
  java -cp "bin;lib\*" com.stagecraft.Main
  ```
- **macOS / Linux:** *(uses `:` instead of `;`)*
  ```bash
  cd path/to/StageCraft
  java -cp "bin:lib/*" com.stagecraft.Main
  ```

### Recompiling (Only if you edit `.java` files)
- **Windows:**
  ```powershell
  javac --release 8 -cp "lib/*" -d bin src/com/stagecraft/*.java src/com/stagecraft/*/*.java
  ```
- **macOS / Linux:**
  ```bash
  javac --release 8 -cp "lib/*" -d bin $(find src -name "*.java")
  ```

---

## 6. Verify the MySQL Connection

1. Check the startup console output:
   - **First launch:** `>> [DataManager] MySQL database is empty. Seeding initial StageCraft records...` followed by `>> [DataManager] Data successfully saved to MySQL database.`
   - **Subsequent launches:** `>> [DataManager] Loaded records from MySQL database.`
2. *(Optional)* Inspect the data in MySQL CLI or MySQL Workbench:
   ```sql
   USE stagecraft_db;
   SHOW TABLES;
   SELECT * FROM productions;
   ```

---

## 7. Troubleshooting

| Console Message | Cause & Fix |
| :--- | :--- |
| `Communications link failure` | MySQL Server is stopped or not running on `localhost:3306`. Start the MySQL service (`MySQL80` on Windows). |
| `Access denied for user 'root'@'localhost'` | Password mismatch. Set `STAGECRAFT_DB_PASSWORD` to match that device's MySQL password. |
| `MySQL JDBC driver not found` | Ensure `lib/mysql-connector-j-8.4.0.jar` exists and you passed `-cp "bin;lib\*"` (Windows) or `-cp "bin:lib/*"` (macOS/Linux). |
| `Falling back to local serialized storage...` | StageCraft could not reach MySQL and automatically switched to `data/stagecraft_data.ser` so the app still runs. Fix the MySQL connection above and restart. |
