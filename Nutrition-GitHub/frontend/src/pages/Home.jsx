import { Link } from "react-router-dom";
import { Salad, Target, ChartColumn, ArrowRight } from "lucide-react";
import { useTracker } from "../hooks/useTracker";
import "./Home.css";
export function Home() {
  return (
    <>
      <section className="hero intro">
        <small>NUTRITRACK</small>
        <h1>
          Know what’s
          <br />
          on your plate.
        </h1>
        <p>
          Turn a portion in grams into calories, protein, carbs and fats. See
          how each meal fits your day.
        </p>
        <Link to="/" className="btn">
          Get started <ArrowRight />
        </Link>
      </section>
      <div className="benefits">
        {[
          [
            Salad,
            "Build your library",
            "Save foods once and reuse their nutrition values for any portion.",
            "library",
          ],
          [
            Target,
            "Set daily goals",
            "Check what’s left before you plan your next meal.",
            "targets",
          ],
          [
            ChartColumn,
            "Follow your progress",
            "Review seven days of meals and compare your intake.",
            "history",
          ],
        ].map(([Icon, title, desc, to]) => (
          <Link className="card" key={to} to={"/" + to}>
            <Icon />
            <h2>{title}</h2>
            <p>{desc}</p>
          </Link>
        ))}
      </div>
      <footer className="row actions">
        © {new Date().getFullYear()} NutriTrack · Food Nutrition Calculator
        <Link className="end" to="/about">
          About the project
        </Link>
      </footer>
    </>
  );
}
export function About() {
  const { data, update, demo } = useTracker();
  function clear() {
    if (
      confirm(
        "Remove all sample meals across all dates? Your own entries, foods and targets will stay.",
      )
    )
      update(
        { meals: data.meals.filter((m) => !m.sample) },
        "Sample meals removed",
      );
  }
  return (
    <article className="card about">
      <h1>About NutriTrack</h1>
      <p>
        NutriTrack calculates daily nutrition from food portions. For example,
        150 g of rice contains 130 × 150 ÷ 100 = 195 kcal. Each nutrient follows
        the same formula.
      </p>
      {demo ? (
        <>
          <h2>Browser demo</h2>
          <p>
            The six starter foods come from the Java calculator. The first week
            of meals and the targets are examples. This app saves changes only
            in localStorage on this browser and address. It never connects to
            MySQL. Anyone using this browser profile can see the records.
          </p>
          {data.meals.some((m) => m.sample) && (
            <button className="btn alt" onClick={clear}>
              Remove sample meals
            </button>
          )}
        </>
      ) : (
        <>
          <h2>MySQL mode</h2>
          <p>
            The local Java API uses JDBC to read and save foods, meals and daily
            targets in nutrition_eval2. Reload after external changes. Browser
            demo records stay separate. Only the theme preference is stored
            locally in this mode.
          </p>
        </>
      )}
      <h2>Inside the Java project</h2>
      <p>
        The console application uses Java classes to represent foods, portions
        and targets. JDBC reads and writes foods, meals and date-specific
        targets in MySQL.
      </p>
      <p>
        The Stream API adds nutrient values for comparisons. Multithreading lets
        ReportThread work on a snapshot of entries. File handling with
        FileWriter exports the daily CSV. The React version calculates totals in
        JavaScript and creates its own downloadable CSV.
      </p>
    </article>
  );
}
export function Missing() {
  return (
    <section className="card">
      <h1>404 · Page not found</h1>
      <p>This address doesn’t match a NutriTrack page.</p>
      <Link className="btn" to="/">
        Return to dashboard
      </Link>
    </section>
  );
}
