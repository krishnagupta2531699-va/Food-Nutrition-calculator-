# 6. How to Run the Project
// commenye
The application requires three running services.

| Service | Port |
|---------|------|
| React Frontend | 5173 |
| Java Backend | 8080 |
| MySQL Server | 3306 |

## First-Time Setup

### Step 1 — Configure MySQL Database

Open MySQL Workbench and execute the database.sql file available in the project root directory.

If the database is already configured, skip this step.

Verify the database using:

```sql
USE nutrition_eval2;

SHOW TABLES;

SELECT * FROM foods;
SELECT * FROM meals;
SELECT * FROM targets;
```

### Step 2 — Open the Project

Open Visual Studio Code and select the following project folder:

```text
C:\Users\krish\Downloads\Nutrition-GitHub
```

### Step 3 — Compile the Java Backend

Open Terminal 1 in VS Code.

```powershell
cd C:\Users\krish\Downloads\Nutrition-GitHub
```

```powershell
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
```

### Step 4 — Run the Backend

```powershell
java -cp "out;lib/*" ApiServer
```

Enter your MySQL username and password when prompted.

Expected output:

```text
Connected to nutrition_eval2
NutriTrack API ready at http://127.0.0.1:8080/api/foods
```

Verify the backend by opening:

http://127.0.0.1:8080/api/foods

Keep this terminal running.

### Step 5 — Install Frontend Dependencies

Open Terminal 2 in VS Code.

```powershell
cd C:\Users\krish\Downloads\Nutrition-GitHub\frontend
```

```powershell
npm install
```

### Step 6 — Run the React Frontend

```powershell
npm run dev
```

### Step 7 — Open the Website

Open the following URL in your browser:

http://localhost:5173/

---

# 7. How to Run the Project Every Time

After completing the first-time setup, follow these steps whenever you want to run the project.

## Step 1 — Start MySQL

Ensure that MySQL Server is running on port 3306.

MySQL Workbench does not need to remain open.

## Step 2 — Start Backend (Terminal 1)

```powershell
cd C:\Users\krish\Downloads\Nutrition-GitHub
java -cp "out;lib/*" ApiServer
```

Enter your MySQL credentials if prompted.

If you have modified Java files, recompile before starting:

```powershell
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
java -cp "out;lib/*" ApiServer
```

## Step 3 — Start Frontend (Terminal 2)

```powershell
cd C:\Users\krish\Downloads\Nutrition-GitHub\frontend
npm run dev
```

## Step 4 — Open the Website

http://localhost:5173/

Keep both terminals running while using the application.

---

## Quick Health Check

Open a third terminal and execute:

```powershell
Test-NetConnection localhost -Port 3306 -InformationLevel Quiet
Test-NetConnection localhost -Port 8080 -InformationLevel Quiet
Test-NetConnection localhost -Port 5173 -InformationLevel Quiet
```

Expected output:

```text
True
True
True
```

### Verify REST APIs

| API | URL |
|-----|-----|
| Foods | http://127.0.0.1:8080/api/foods |
| Meals | http://127.0.0.1:8080/api/meals |
| Targets | http://127.0.0.1:8080/api/targets |
| Frontend | http://localhost:5173/ |

All three APIs should return JSON data or an empty array.

---

## Quick Command Reference

| Command | When Required |
|---------|---------------|
| `npm install` | First setup or dependency changes |
| `npm run dev` | Every time the frontend starts |
| `javac -encoding UTF-8 -cp "lib/*" -d out src/*.java` | First setup or after Java code changes |
| `java -cp "out;lib/*" ApiServer` | Every time the backend starts |
| `npm run build` | Creating a production frontend build |
| `npm test` | Running automated tests |

---

## How to Stop the Project

Press the following keyboard shortcut in both terminals:

```text
Ctrl + C
```

All successfully saved MySQL records will remain available after restarting the application.