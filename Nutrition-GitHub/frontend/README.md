# NutriTrack — Food Nutrition Calculator

NutriTrack is a full-stack nutrition tracking application that allows users to manage food items, record daily food consumption, calculate nutritional intake, set daily nutrition targets, analyse historical records and generate nutrition reports.

The application uses React.js for the frontend, Core Java for the backend and MySQL for database management.

---

## 1. Technology Stack
//hiiiii
### Frontend

| Technology | Purpose |
|------------|---------|
| React.js | User interface development |
| Vite | Development server and build tool |
| JavaScript | Application logic |
| JSX | Component structure |
| HTML5 | Web page structure |
| CSS3 | Styling and responsive design |
| React Router DOM | Page navigation |
| Recharts | Interactive nutrition charts |
| Lucide React | Icons |
| Fetch API | Backend communication |
| Context API | Global state management |

### Backend

| Technology | Purpose |
|------------|---------|
| Core Java | Backend development |
| Java HttpServer | HTTP server creation |
| REST APIs | Frontend and backend communication |
| JDBC | Database connectivity |
| MySQL Connector/J | JDBC driver |
| PreparedStatement | Parameterized SQL queries |
| ResultSet | Retrieving database records |
| JSON | API responses |

### Database

- Database Management System: MySQL
- Database Name: nutrition_eval2
- Port: 3306

### Database Tables

| Table | Description |
|-------|-------------|
| foods | Stores food items and nutritional values |
| meals | Stores daily food consumption records |
| targets | Stores daily nutrition targets |

---

## 2. Features

- Modern and responsive user interface
- Light and dark mode
- Interactive dashboard
- Collapsible sidebar
- Add new food items
- Search and sort food items
- Record food consumption
- Live nutrition calculation
- Edit and delete consumption records
- Set daily nutrition targets
- Compare nutritional intake with targets
- Daily nutrition reports
- Weekly nutrition charts
- Historical nutrition records
- CSV report download
- Printable reports
- Form validation
- Toast notifications
- Loading screens
- MySQL database integration
- REST API integration

---

## 3. Project Architecture

The application follows a three-tier architecture.

```mermaid
flowchart TD
    A[User] --> B[React Frontend]
    B -->|Fetch API| C[Java HttpServer]
    C --> D[REST API Handlers]
    D --> E[JDBC]
    E --> F[(MySQL Database)]
    F -->|ResultSet| E
    E --> D
    D -->|JSON Response| B
```

### Presentation Layer

React.js handles the user interface, forms, navigation, charts, nutrition calculations and user interactions.

### Application Layer

Core Java and HttpServer handle HTTP requests, input validation, database operations and API responses.

### Data Layer

MySQL stores food details, consumption records and daily nutrition targets permanently.

---

## 4. Project Structure

```text
Nutrition-Github/
│
├── frontend/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── context/
│   │   │   └── Provider.jsx
│   │   ├── hooks/
│   │   │   └── useTracker.js
│   │   ├── pages/
│   │   │   ├── Dashboard.jsx
│   │   │   ├── Forms.jsx
│   │   │   ├── Home.jsx
│   │   │   ├── Insights.jsx
│   │   │   └── Library.jsx
│   │   ├── services/
│   │   │   ├── api.js
│   │   │   ├── nutrition.js
│   │   │   └── storage.js
│   │   ├── styles/
│   │   ├── App.jsx
│   │   └── main.jsx
│   │
│   ├── tests/
│   ├── package.json
│   ├── package-lock.json
│   ├── vite.config.js
│   └── index.html
│
├── src/
│   ├── Main.java
│   ├── ApiServer.java
│   ├── Database.java
│   ├── Food.java
│   ├── FoodEntry.java
│   ├── FoodManager.java
│   ├── NutritionCalculator.java
│   ├── NutritionExtras.java
│   ├── Evaluation2Features.java
│   ├── ReportThread.java
│   ├── Target.java
│   └── InvalidQuantityException.java
│
├── lib/
│   └── mysql-connector-j-26.10.0.jar
│
├── out/
├── database.sql
├── run.bat
└── README.md
```

---

## 5. Prerequisites

Install the following software before running the project.

- Java Development Kit (JDK 17 or 21)
- Node.js 22.12+ or 24 LTS
- npm
- MySQL Server
- MySQL Workbench (recommended)
- Visual Studio Code (recommended)
- MySQL Connector/J (included in the lib folder)

### Verify installation

Open a terminal and execute:

```powershell
java -version
javac -version
node -v
npm -v
```

---

# 6. How to Run the Project

The application requires three running services.

| Service | Port |
|---------|------|
| React Frontend | 5173 |
| Java Backend | 8080 |
| MySQL Server | 3306 |

## First-Time Setup

### Step 1 — Configure MySQL Database

Open MySQL Workbench.

Execute the existing database.sql file available in the project root directory.

Verify the database using:

```sql
SHOW DATABASES;

USE nutrition_eval2;

SHOW TABLES;
```

Check the database tables:

```sql
SELECT * FROM foods;

SELECT * FROM meals;

SELECT * FROM targets;
```

If the database is already configured, skip this step.

### Step 2 — Open the Project

Open the Nutrition-Github folder in Visual Studio Code.

Example project location:

```text
D:\NutriTrack-Tested\Nutrition-Github
```

Replace this path with your actual project location if required.

### Step 3 — Compile the Java Backend

Open Terminal 1 in VS Code.

```powershell
cd D:\NutriTrack-Tested\Nutrition-Github
```

Compile the Java source files:

```powershell
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
```

The compiled Java class files will be generated inside the out folder.

### Step 4 — Run the Java Backend

```powershell
java -cp "out;lib/*" ApiServer
```

Enter your MySQL username and password when prompted.

The default username is usually root.

Expected output:

```text
Connected to nutrition_eval2

NutriTrack API ready at http://127.0.0.1:8080/api/foods
```

Verify the backend by opening:

http://127.0.0.1:8080/api/foods

The browser should display food records in JSON format.

Keep this terminal running.

### Step 5 — Install Frontend Dependencies

Open Terminal 2 in VS Code.

```powershell
cd D:\NutriTrack-Tested\Nutrition-Github\frontend
```

Install dependencies:

```powershell
npm install
```

### Step 6 — Run the React Frontend

```powershell
npm run dev
```

Expected output:

```text
VITE ready

Local: http://localhost:5173/
```

### Step 7 — Open the Website

Open the following URL in your browser:

http://localhost:5173/

If Vite selects another port, use the Local address displayed in the terminal.

---

# 7. How to Run the Project Every Time

After completing the first-time setup, use the following commands whenever you want to start the application.

## Step 1 — Start MySQL

Ensure that the MySQL Server service is running.

MySQL Workbench does not need to remain open.

## Step 2 — Start Backend (Terminal 1)

```powershell
cd D:\NutriTrack-Tested\Nutrition-Github
```

```powershell
java -cp "out;lib/*" ApiServer
```

Enter your MySQL username and password if prompted.

## Step 3 — Start Frontend (Terminal 2)

```powershell
cd D:\NutriTrack-Tested\Nutrition-Github\frontend
```

```powershell
npm run dev
```

## Step 4 — Open Website

http://localhost:5173/

Keep both terminals running while using the application.

### Quick Command Reference

| Command | When Required |
|---------|---------------|
| npm install | First setup or dependency changes |
| npm run dev | Every time the frontend starts |
| javac -encoding UTF-8 -cp "lib/*" -d out src/*.java | First setup or after Java code changes |
| java -cp "out;lib/*" ApiServer | Every time the backend starts |
| npm run build | Creating a production frontend build |
| npm test | Running automated tests |

### How to Stop the Project

Press the following keyboard shortcut in both terminals:

```text
Ctrl + C
```

All successfully saved MySQL records will remain available after restarting the application.

---

## 8. Database Credentials

The Java backend supports environment variables for database credentials.

Optional PowerShell configuration:

```powershell
$env:DB_USER="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
```

Start the backend from the same terminal:

```powershell
java -cp "out;lib/*" ApiServer
```

Alternatively, enter the credentials interactively when the backend starts.

### Security Guidelines

- Never hardcode database passwords inside React components.
- Never commit actual database passwords to GitHub.
- Keep database credentials on the Java backend.
- Use PreparedStatement for parameterized SQL queries.
- Keep the application accessible only on a trusted local machine.

---

## 9. REST API Endpoints

The backend uses Java's built-in HttpServer to expose REST APIs.

Base URL:

```text
http://127.0.0.1:8080
```

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/foods | Retrieve all food items |
| POST | /api/foods | Add a new food item |
| GET | /api/meals | Retrieve consumption records |
| POST | /api/meals | Record food consumption |
| PUT | /api/meals/{id} | Update a consumption record |
| DELETE | /api/meals/{id} | Delete a consumption record |
| GET | /api/targets | Retrieve nutrition targets |
| POST | /api/targets | Insert or update nutrition targets |

### Retrieve Records by Date

```text
GET /api/meals?date=2026-12-14
```

```text
GET /api/targets?date=2026-12-14
```

### Example JSON Response

```json
[
  {
    "name": "Apple",
    "calories": 52,
    "protein": 0.3,
    "carbs": 14,
    "fats": 0.2
  }
]
```

### HTTP Methods

| Method | Purpose |
|--------|---------|
| GET | Retrieve data |
| POST | Insert or submit data |
| PUT | Update existing data |
| DELETE | Remove existing data |

### HTTP Status Codes

| Status Code | Meaning |
|-------------|---------|
| 200 | Successful request |
| 201 | Resource created successfully |
| 400 | Invalid input |
| 403 | Forbidden request |
| 404 | Record not found |
| 409 | Duplicate or conflicting record |
| 500 | Internal server or database error |

---

## 10. Frontend and Backend Communication

The React frontend communicates with the Java backend using the Fetch API.

The Vite development server forwards requests beginning with /api to the Java backend.

### Vite Proxy Configuration

```javascript
server: {
  proxy: {
    "/api": "http://127.0.0.1:8080"
  }
}
```

### Example GET Request

```javascript
const response = await fetch("/api/foods");

const data = await response.json();

console.log(data);
```

### Example POST Request

```javascript
const response = await fetch("/api/foods", {
  method: "POST",

  headers: {
    "X-NutriTrack": "1"
  },

  body: new URLSearchParams({
    name: "Apple",
    calories: 52,
    protein: 0.3,
    carbs: 14,
    fats: 0.2
  })
});

const result = await response.json();

console.log(result);
```

The backend accepts URL-encoded form data for write operations and returns JSON responses.

---

## 11. Nutrition Calculation

All food nutritional values are stored per 100 grams.

### Formula

```text
Nutrient Consumed = (Nutrient per 100g × Quantity) / 100
```

### Example

Suppose 100 grams of Rice contains:

| Nutrient | Value |
|----------|-------|
| Calories | 130 kcal |
| Protein | 2.7 g |
| Carbohydrates | 28 g |
| Fats | 0.3 g |

If the user consumes 150 grams of Rice:

```text
Calories = (130 × 150) / 100
         = 195 kcal

Protein = (2.7 × 150) / 100
        = 4.05 g

Carbohydrates = (28 × 150) / 100
              = 42 g

Fats = (0.3 × 150) / 100
     = 0.45 g
```

### Target Completion Formula

```text
Percentage = (Consumed / Target) × 100
```

### Remaining Nutrition

```text
Remaining = Target - Consumed
```

When consumption exceeds the target, the application displays the exceeded amount.

### Macronutrient Energy Distribution

| Nutrient | Energy per Gram |
|----------|-----------------|
| Protein | 4 kcal |
| Carbohydrates | 4 kcal |
| Fats | 9 kcal |

The macronutrient chart estimates energy distribution using these values. Total calories are calculated using the calorie values stored in the food database.

---

## 12. Java Concepts Implemented

The project demonstrates multiple Core Java concepts across the web backend and original console application.

| Concept | Implementation |
|---------|----------------|
| Classes and Objects | Food, FoodEntry, Target |
| Encapsulation | Private fields and getter methods |
| Collections Framework | ArrayList, HashMap |
| Exception Handling | try-catch blocks |
| Custom Exceptions | InvalidQuantityException |
| JDBC | Database connectivity |
| PreparedStatement | Parameterized SQL queries |
| ResultSet | Reading database records |
| Stream API | Nutrition aggregation |
| Multithreading | ReportThread |
| Runnable Interface | Background report generation |
| File Handling | CSV file generation |
| Lambda Expressions | Functional operations |
| Try-with-resources | Automatic resource management |
| HttpServer | REST API creation |

The original console application demonstrates Stream API, multithreading and Java file handling. The web application generates its downloadable CSV reports using JavaScript.

---

## 13. React Concepts Implemented

### React Hooks

| Hook | Purpose |
|------|---------|
| useState | Manage component state |
| useEffect | Fetch data and handle side effects |
| useContext | Access shared application data |
| useRef | Prevent duplicate pending requests |
| useNavigate | Programmatic page navigation |
| useSearchParams | Read URL parameters |

### Other React Concepts

- Functional components
- Reusable components
- Props
- Conditional rendering
- Event handling
- Controlled inputs
- Form handling
- Context API
- React Router
- API integration
- Asynchronous programming
- Loading and error states

---

## 14. How the Code Works

### main.jsx

Initializes the React application and wraps it with BrowserRouter and Provider.

### App.jsx

Handles application routing, navigation, sidebar, theme switching and the custom 404 page.

### context/Provider.jsx

Manages shared application state, loads database records through REST APIs, handles updates and calculates daily nutrition totals.

### hooks/useTracker.js

Provides a custom React hook that allows components to access shared application data using useContext.

### services/api.js

Handles HTTP requests between the React frontend and Java backend using Fetch API and asynchronous functions.

### services/nutrition.js

Handles nutrition calculations, portion calculations, daily totals, date filtering and CSV report generation.

### services/storage.js

Provides default nutrition targets and optional browser-based demonstration data.

### ApiServer.java

Creates the Java HTTP server, handles REST API requests, validates input, executes database operations and returns JSON responses.

### Database.java

Provides JDBC database operations for the original Java console application.

### Food.java

Represents a food item and its nutritional information.

### FoodEntry.java

Represents a consumed food item and calculates nutrition based on the consumed quantity.

### NutritionCalculator.java

Manages food consumption entries and calculates nutritional totals in the console application.

### NutritionExtras.java

Provides additional functionality including Stream API calculations, target comparison and CSV export.

### ReportThread.java

Generates nutrition summaries in a separate thread using the Runnable interface.

### Target.java

Stores daily nutrition targets.

### InvalidQuantityException.java

Handles invalid food consumption quantities through a custom exception.

---

## 15. Application Execution Flow

### Adding a Food Item

1. User enters food details in the React form.
2. React validates the input.
3. The form calls the API service.
4. A POST request is sent to /api/foods.
5. Java HttpServer receives the request.
6. ApiServer.java extracts and validates the submitted values.
7. JDBC executes an INSERT query.
8. MySQL saves the food item.
9. Java returns a JSON response.
10. React refreshes the food library.

### Recording Food Consumption

1. User selects a food item.
2. User enters the quantity in grams.
3. React calculates the nutritional preview.
4. User clicks Save Consumption.
5. A POST request is sent to /api/meals.
6. Java validates the request.
7. JDBC inserts the consumption record into MySQL.
8. React retrieves the updated records.
9. Dashboard totals and charts are recalculated.

### Updating Food Consumption

1. User selects an existing consumption record.
2. User modifies the quantity or food.
3. React sends a PUT request containing the meal ID.
4. Java executes an UPDATE query.
5. MySQL updates the selected record.
6. React refreshes the displayed information.

### Deleting Food Consumption

1. User clicks the delete button.
2. A confirmation dialog appears.
3. React sends a DELETE request.
4. Java executes a DELETE query using the meal ID.
5. MySQL removes the consumption record.
6. React recalculates the nutritional totals.

---

## 16. Database Verification

The following SQL queries can be executed in MySQL Workbench to verify application functionality.

### Display All Foods

```sql
USE nutrition_eval2;

SELECT * FROM foods;
```

### Display All Consumption Records

```sql
SELECT * FROM meals;
```

### Display Nutrition Targets

```sql
SELECT * FROM targets;
```

### Display Today's Consumption

```sql
SELECT *
FROM meals
WHERE meal_date = CURDATE();
```

### Display Consumption with Nutritional Information

```sql
SELECT
    m.id,
    m.meal_date,
    m.food_name,
    m.grams,
    (f.calories * m.grams) / 100 AS calories,
    (f.protein * m.grams) / 100 AS protein,
    (f.carbs * m.grams) / 100 AS carbs,
    (f.fats * m.grams) / 100 AS fats
FROM meals m
JOIN foods f
ON m.food_name = f.name;
```

### Calculate Daily Nutrition Totals

```sql
SELECT
    m.meal_date,
    SUM(f.calories * m.grams / 100) AS total_calories,
    SUM(f.protein * m.grams / 100) AS total_protein,
    SUM(f.carbs * m.grams / 100) AS total_carbs,
    SUM(f.fats * m.grams / 100) AS total_fats
FROM meals m
JOIN foods f
ON m.food_name = f.name
GROUP BY m.meal_date
ORDER BY m.meal_date DESC;
```

---

## 17. Input Validation

The application includes the following validation rules.

- Food names cannot be empty.
- Food names cannot exceed 80 characters.
- Duplicate food names are rejected.
- Nutritional values cannot be negative.
- Food calories cannot exceed 1,000 kcal per 100 grams.
- Individual food macronutrients cannot exceed 100 grams per 100 grams.
- Consumption quantities must be greater than zero.
- Nutrition targets must be greater than zero.
- Invalid numeric inputs are rejected.
- Database errors are handled using exception handling.
- Confirmation is required before deleting consumption records.

---

## 18. Five-Minute Viva Demonstration

### Step 1 — Dashboard

Demonstrate the dashboard, nutritional totals, progress bars, weekly charts, sidebar and light/dark mode.

### Step 2 — Food Library

Search for an existing food item and demonstrate sorting functionality.

### Step 3 — Add Food

Add a new food item and verify it in MySQL Workbench.

### Step 4 — Record Consumption

Select Rice and enter 150 grams.

Expected results:

- Calories: 195 kcal
- Protein: 4.05 g
- Carbohydrates: 42 g
- Fats: 0.45 g

### Step 5 — Update Consumption

Edit the Rice quantity from 150 grams to 200 grams.

The updated calorie value should be 260 kcal.

Verify the updated record in MySQL Workbench.

### Step 6 — Nutrition Targets

Set daily nutrition targets.

Example:

| Nutrient | Target |
|----------|--------|
| Calories | 2200 kcal |
| Protein | 120 g |
| Carbohydrates | 250 g |
| Fats | 70 g |

Open Target Comparison and demonstrate the progress bars.

### Step 7 — Nutrition History

Select a previous date containing consumption records and demonstrate the weekly nutrition charts.

### Step 8 — Generate Report

Open Nutrition Report and demonstrate CSV downloading and printing.

### Step 9 — Delete Consumption

Delete a test consumption record and verify its removal from the meals table.

### Step 10 — Data Persistence

Refresh the website and demonstrate that saved MySQL records remain available.

---

## 19. Automated Testing

Open a terminal inside the frontend directory.

```powershell
cd frontend
```

Run automated tests:

```powershell
npm test
```

The included test suite verifies:

- Nutrition portion calculations
- Daily record filtering
- Empty consumption records
- Calendar date boundaries
- Target percentages exceeding 100%
- CSV formatting and escaping

### Production Build

```powershell
npm run build
```

### Preview Production Build

```powershell
npm run preview
```

The production frontend build is generated inside the dist folder.

A deployed version requires a running Java backend, MySQL database, API proxy configuration and BrowserRouter route fallback.

---

## 20. Common Errors and Solutions

### Error: Could not read package.json

Ensure that the terminal is inside the frontend folder.

```powershell
cd frontend
npm install
npm run dev
```

### Error: No suitable driver found

Ensure that MySQL Connector/J is available inside the lib folder.

Run the Java server using:

```powershell
java -cp "out;lib/*" ApiServer
```

### Error: Could not find or load main class ApiServer

Recompile the Java files.

```powershell
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
```

### Error: Access denied for user

Verify your MySQL username and password.

### Error: Unknown database nutrition_eval2

Execute the database.sql file in MySQL Workbench.

### Error: Communications link failure

Ensure that the MySQL Server is running on port 3306.

### Error: Address already in use

Stop the previously running Java backend using Ctrl+C before restarting it.

### Error: Database unavailable

Ensure that:

- MySQL Server is running.
- Java HttpServer is running on port 8080.
- Database credentials are correct.
- Vite proxy configuration is correct.
- The database tables exist.

### Frontend changes are not visible

Save all modified files and restart the frontend.

```powershell
npm run dev
```

### Backend changes are not visible

Stop the backend, recompile and restart it.

```powershell
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
java -cp "out;lib/*" ApiServer
```

---

## 21. Future Enhancements

- User authentication and authorization
- Individual user profiles
- Personalized nutrition recommendations
- BMI and BMR calculator
- Water intake tracking
- Meal categorization
- Food image uploads
- Barcode scanning
- Monthly and yearly nutrition analysis
- Cloud database integration
- Mobile application development

---

## 22. Conclusion

NutriTrack is a full-stack Food Nutrition Calculator developed using React.js, Core Java, JDBC and MySQL.

The project demonstrates practical implementation of Object-Oriented Programming, database connectivity, REST API development, CRUD operations, exception handling, React Hooks, data visualization and client-server communication.

It provides an interactive platform for tracking food consumption, monitoring nutritional intake, managing daily nutrition targets and generating detailed nutrition reports.