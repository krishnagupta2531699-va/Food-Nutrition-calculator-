-- Run this entire script once in MySQL Workbench before starting Evaluation 2.
CREATE DATABASE IF NOT EXISTS nutrition_eval2;
USE nutrition_eval2;

CREATE TABLE IF NOT EXISTS foods (
    name VARCHAR(80) PRIMARY KEY,
    calories DOUBLE NOT NULL,
    protein DOUBLE NOT NULL,
    carbs DOUBLE NOT NULL,
    fats DOUBLE NOT NULL
);

CREATE TABLE IF NOT EXISTS meals (
    id INT AUTO_INCREMENT PRIMARY KEY,
    meal_date DATE NOT NULL,
    food_name VARCHAR(80) NOT NULL,
    grams DOUBLE NOT NULL,
    FOREIGN KEY (food_name) REFERENCES foods(name)
);

CREATE TABLE IF NOT EXISTS targets (
    target_date DATE PRIMARY KEY,
    calories DOUBLE NOT NULL,
    protein DOUBLE NOT NULL,
    carbs DOUBLE NOT NULL,
    fats DOUBLE NOT NULL
);

-- Optional: check saved data after running the Java program.
-- SELECT * FROM foods;
-- SELECT * FROM meals;
-- SELECT * FROM targets;
