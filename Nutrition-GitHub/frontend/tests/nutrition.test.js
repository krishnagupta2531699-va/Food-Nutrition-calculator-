import test from "node:test";
import assert from "node:assert/strict";
import {
  day,
  portion,
  totals,
  entries,
  buildCsv,
} from "../src/services/nutrition.js";

const rice = { id: 0, name: "Rice", values: [130, 2.7, 28, 0.3] };
const date = "2026-12-14";
const data = {
  foods: [rice],
  meals: [
    { date, foodId: 0, grams: 150 },
    { date, foodId: 0, grams: 50 },
    { date: "2026-12-13", foodId: 0, grams: 300 },
  ],
};
const rows = entries(data, date);
const target = [200, 100, 250, 65];

test("150 g of rice scales every nutrient", () => {
  assert.deepEqual(portion(rice, 150), [195, 4.05, 42, 0.45]);
});
test("only meals on the selected date contribute to daily totals", () => {
  assert.equal(rows.length, 2);
  assert.deepEqual(totals(rows), [260, 5.4, 56, 0.6]);
});
test("empty dates give four zero totals", () => {
  assert.deepEqual(totals(entries(data, "2026-12-12")), [0, 0, 0, 0]);
});
test("date changes handle leap days and year boundaries", () => {
  assert.equal(day(-1, new Date(2024, 2, 1)), "2024-02-29");
  assert.equal(day(1, new Date(2026, 11, 31)), "2027-01-01");
});
test("CSV retains percentages over 100", () => {
  const csv = buildCsv(date, rows, totals(rows), target);
  assert.ok(csv.includes('"Completed (%)","",130.00,5.40,22.40,0.92'));
});
test("CSV escapes embedded quotes and quotes names containing commas", () => {
  const row = { ...rows[0], food: { name: 'Rice, "brown"' } };
  assert.ok(
    buildCsv(date, [row], row.values, target).includes('"Rice, ""brown"""'),
  );
});
