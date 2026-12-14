import { useState, useEffect, useRef } from "react";
import { Tracker } from "../hooks/useTracker";
import { load, save, defaults } from "../services/storage";
import { day, entries, totals } from "../services/nutrition";
import { loadDatabase, request, nutrientFields } from "../services/api";

// npm run demo explicitly uses the isolated localStorage dataset.
const demo = import.meta.env.MODE === "demo";
export default function Provider({ children }) {
  const [data, setData] = useState(null);
  const [date, setDate] = useState(day);
  const [toast, notify] = useState("");
  const [error, setError] = useState("");
  const pending = useRef(false);
  useEffect(() => {
    async function start() {
      try {
        if (demo) {
          const initial = load();
          save(initial);
          setData(initial);
        } else
          setData({
            ...(await loadDatabase()),
            dark: localStorage.getItem("nt.theme") === "dark",
          });
      } catch (e) {
        setError(
          demo
            ? "Check your browser storage."
            : "Start the Java API and MySQL, then retry. " + e.message,
        );
      }
    }
    start();
    const timer = setInterval(() => setDate(day()), 15000);
    return () => clearInterval(timer);
  }, []);
  useEffect(() => {
    if (toast) {
      const timer = setTimeout(() => notify(""), 3200);
      return () => clearTimeout(timer);
    }
  }, [toast]);
  if (error)
    return (
      <main>
        <section className="card">
          <h1>{demo ? "Demo unavailable" : "Database unavailable"}</h1>
          <p>{error}</p>
          <button className="btn" onClick={() => window.location.reload()}>
            Retry
          </button>
        </section>
      </main>
    );
  if (!data)
    return (
      <div className="skeleton" role="status">
        Loading nutrition…
      </div>
    );

  // Local preferences and demo edits never write to MySQL.
  function update(patch, message) {
    const next = { ...data, ...patch };
    try {
      if (demo) save(next);
      else localStorage.setItem("nt.theme", next.dark ? "dark" : "light");
      setData(next);
      notify(message);
      return true;
    } catch {
      notify("Could not save. Check browser storage.");
      return false;
    }
  }

  // Wait for confirmation and reload server-assigned IDs before navigating.
  async function commit(path, method, fields, localPatch, message) {
    if (demo) return update(localPatch, message);
    if (pending.current) return false;
    pending.current = true;
    let saved = false;
    try {
      await request(path, method, fields);
      saved = true;
      const fresh = await loadDatabase();
      setData((old) => ({ ...fresh, dark: old.dark }));
      notify(message);
      return true;
    } catch (e) {
      if (saved) setError("Saved to MySQL. Reload to refresh your records.");
      else if (e.name === "TypeError" || e.name === "TimeoutError")
        setError(
          "Connection lost. Reload and check the record before retrying.",
        );
      else notify(e.message);
      return false;
    } finally {
      pending.current = false;
    }
  }
  function addFood(food) {
    return commit(
      "foods",
      "POST",
      { name: food.name, ...nutrientFields(food.values) },
      { foods: [food, ...data.foods] },
      "Food added",
    );
  }
  function setTargets(values) {
    return commit(
      "targets",
      "POST",
      { date, ...nutrientFields(values) },
      { targets: { ...data.targets, [date]: values } },
      "Targets saved",
    );
  }
  function logMeal(meal, editing) {
    const meals = editing
      ? data.meals.map((m) => (m.id === meal.id ? meal : m))
      : [meal, ...data.meals];
    return commit(
      editing ? "meals/" + meal.id : "meals",
      editing ? "PUT" : "POST",
      { name: meal.foodId, date, grams: meal.grams },
      { meals },
      editing ? "Record updated" : "Consumption saved",
    );
  }
  function removeMeal(row) {
    return commit(
      "meals/" + row.id,
      "DELETE",
      undefined,
      { meals: data.meals.filter((m) => m.id !== row.id) },
      "Record removed",
    );
  }
  const rows = entries(data, date);
  const target = data.targets[date] || defaults;
  return (
    <Tracker.Provider
      value={{
        demo,
        data,
        date,
        rows,
        target,
        total: totals(rows),
        update,
        notify,
        addFood,
        setTargets,
        logMeal,
        removeMeal,
      }}
    >
      <div className={data.dark ? "dark" : ""}>
        {children}
        {toast && (
          <div className="toast" role="status">
            {toast}
          </div>
        )}
      </div>
    </Tracker.Provider>
  );
}
