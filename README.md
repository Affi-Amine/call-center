# Call Center Management System (CCMS)

A Java Swing application for managing call center operations with admin and agent views, live metrics, and a demo mode.

## Prerequisites
- Java 17 (OpenJDK 17+)
- Bash (for running provided scripts)
- MySQL (optional; required for full data persistence beyond demo mode)

## Clone the Repository
```bash
git clone https://github.com/Affi-Amine/call-center.git
cd call-center
```

## Project Structure
- `src/` — Java source code (MVC style: `model`, `service`, `view`)
- `lib/` — Third-party JARs used by the app (already included)
- `build/` — Compiled classes output (ignored by git)
- `database/` — Sample schemas (`schema.sql`, `schema.mysql`)
- `compile.sh` — Compile the Java sources
- `run-demo.sh` — Launch the demo application

## Quick Start (Demo Mode)
This mode runs without a local database setup, using bundled assets.
```bash
bash run-demo.sh
```
You should see the advanced UI demo start with the following credentials:
- Admin: `admin` / `admin`
- Agent: `john.doe` / `password`

## Build from Source
```bash
bash compile.sh
```
If compilation succeeds, you can run the demo as above.

## Full Setup (MySQL)
1. Install MySQL and create a database (e.g., `ccms`).
2. Import a schema:
   ```bash
   mysql -u <user> -p ccms < database/schema.mysql
   # or use database/schema.sql depending on your environment
   ```
3. Configure database connection in the app (ensure the MySQL Connector/J in `lib/` is available):
   - Check your DAO implementations under `src/com/ccms/model/dao/impl/`
   - Update any configuration under `src/com/ccms/config/database` (if required in your environment) to point to your MySQL instance
4. Rebuild and run:
   ```bash
   bash compile.sh
   bash run-demo.sh
   ```

## Troubleshooting
- Ensure Java 17 is in your PATH: `java -version`
- If you see classpath issues, confirm `lib/` JARs exist as committed
- On macOS, if scripts fail, ensure they’re executable: `chmod +x compile.sh run-demo.sh`

## License
This project is provided as-is for demonstration and internal use.