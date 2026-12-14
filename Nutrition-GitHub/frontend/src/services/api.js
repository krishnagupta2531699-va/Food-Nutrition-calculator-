// The Vite proxy forwards /api to the local Java server. No password enters React.
export async function request(path, method = "GET", fields) {
  const response = await fetch("/api/" + path, {
    method,
    headers: { "X-NutriTrack": "1" },
    body: fields ? new URLSearchParams(fields) : undefined,
    signal: AbortSignal.timeout(20000),
  });
  const result = await response.json().catch(() => null);
  if (!response.ok || !result)
    throw new Error(
      result?.error || "Check that ApiServer is running on port 8080.",
    );
  return result;
}
function values(row) {
  return [row.calories, row.protein, row.carbs, row.fats];
}
export function nutrientFields([calories, protein, carbs, fats]) {
  return { calories, protein, carbs, fats };
}
export async function loadDatabase() {
  const meals = await request("meals");
  const foods = await request("foods");
  const targets = await request("targets");
  // MySQL uses food names as primary keys and assigns an ID to each meal.
  return {
    foods: foods.map((f) => ({ id: f.name, name: f.name, values: values(f) })),
    meals: meals.map((m) => ({
      id: String(m.id),
      date: m.date,
      foodId: m.name,
      grams: m.grams,
    })),
    targets: Object.fromEntries(targets.map((t) => [t.date, values(t)])),
  };
}
