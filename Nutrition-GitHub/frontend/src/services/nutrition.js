export const keys = ["Calories", "Protein", "Carbs", "Fats"];
export const units = ["kcal", "g", "g", "g"];
export const colors = ["#0aa67a", "#5984ed", "#eba52b", "#a478ed"];
export const fmt = (n) =>
  Number(n.toFixed(2)).toLocaleString("en-US", { maximumFractionDigits: 2 });
// Use local dates, including around midnight in India.
export function day(offset = 0, base = new Date()) {
  const date = new Date(base);
  date.setDate(date.getDate() + offset);
  return [
    date.getFullYear(),
    String(date.getMonth() + 1).padStart(2, "0"),
    String(date.getDate()).padStart(2, "0"),
  ].join("-");
}
export function portion(food, grams) {
  return food.values.map((value) => (value * grams) / 100);
}
export function totals(rows) {
  return keys.map((_, i) => rows.reduce((sum, row) => sum + row.values[i], 0));
}
export function entries(data, date) {
  return data.meals
    .filter((m) => m.date === date)
    .map((m) => {
      const food = data.foods.find((f) => f.id === m.foodId);
      return { ...m, food, values: portion(food, m.grams) };
    });
}
export function buildCsv(date, rows, total, target) {
  const lines = [
    [
      "Food",
      "Grams",
      "Calories (kcal)",
      "Protein (g)",
      "Carbs (g)",
      "Fats (g)",
    ],
    ...rows.map((r) => [r.food.name, r.grams, ...r.values]),
    ["TOTAL", "", ...total],
    ["TARGET", "", ...target],
    ["Completed (%)", "", ...total.map((v, i) => (100 * v) / target[i])],
  ];
  function cell(value) {
    if (typeof value === "number") return value.toFixed(2);
    const safe = /^[=+@-]/.test(value) ? "'" + value : value;
    return '"' + safe.replaceAll('"', '""') + '"';
  }
  const csv = lines.map((line) => line.map(cell).join(",")).join("\r\n");
  return csv;
}
export function download(date, rows, total, target) {
  const csv = buildCsv(date, rows, total, target);
  const link = document.createElement("a");
  link.href = URL.createObjectURL(
    new Blob(["\uFEFF" + csv], { type: "text/csv;charset=utf-8" }),
  );
  link.download = "nutrition_" + date + ".csv";
  link.click();
  setTimeout(() => URL.revokeObjectURL(link.href), 1000);
}
