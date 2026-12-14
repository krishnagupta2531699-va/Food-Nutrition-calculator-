import { day } from "./nutrition";
const key = "nutritrack.v1";
export const defaults = [2000, 100, 250, 65];
// Values from Main.addSampleFoods, per 100 grams.
function demo() {
  const foods = [
    ["Rice", 130, 2.7, 28, 0.3],
    ["Chapati", 297, 9.8, 46, 7.5],
    ["Dal", 116, 9, 20, 0.4],
    ["Egg", 155, 13, 1.1, 11],
    ["Banana", 89, 1.1, 23, 0.3],
    ["Paneer", 265, 18, 1.2, 20],
  ].map(([name, ...values], id) => ({ id, name, values }));
  const meals = [];
  // Sample portions only. Every displayed nutrient is calculated.
  const portions = [
    [200, 100, 180, 100, 120, 110],
    [300, 150, 240, 100, 150, 160],
    [250, 110, 220, 150, 110, 100],
    [300, 140, 260, 150, 180, 170],
    [240, 120, 180, 100, 150, 130],
    [250, 170, 220, 110, 200, 160],
    [230, 110, 200, 100, 140, 120],
  ];
  portions.forEach((amounts, index) =>
    amounts.forEach((grams, foodId) =>
      meals.unshift({
        id: String(meals.length),
        foodId,
        grams,
        date: day(index - 6),
        sample: true,
      }),
    ),
  );
  return { foods, meals, targets: {}, dark: false };
}
// Replace these storage operations with API requests when a REST service exists.
export function load() {
  const saved = localStorage.getItem(key);
  return saved ? JSON.parse(saved) : demo();
}
export function save(data) {
  localStorage.setItem(key, JSON.stringify(data));
}
