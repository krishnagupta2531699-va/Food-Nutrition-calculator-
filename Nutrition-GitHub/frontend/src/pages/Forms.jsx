import { useState } from "react";
import { Link, useSearchParams, useNavigate } from "react-router-dom";
import { useTracker } from "../hooks/useTracker";
import { keys, units, portion, fmt } from "../services/nutrition";
import { Photo } from "../components/Nutrition";
import "./Forms.css";
function Values({ target }) {
  return (
    <div className="fields">
      {keys.map((name, i) => (
        <label key={name}>
          {name} ({units[i]})
          <input
            required
            name={name}
            type="number"
            step=".01"
            min={target ? 0.01 : 0}
            max={target ? 100000 : i === 0 ? 1000 : 100}
            defaultValue={target?.[i]}
            placeholder="0"
          />
        </label>
      ))}
    </div>
  );
}
function readValues(form) {
  return keys.map((k) => Number(form.get(k)));
}
export function Add() {
  const { data, addFood, notify } = useTracker();
  const navigate = useNavigate();
  async function submit(e) {
    e.preventDefault();
    const form = new FormData(e.currentTarget);
    const name = form.get("name").trim().replace(/\s+/g, " ");
    if (!name) return notify("Enter a food name");
    if (data.foods.some((f) => f.name.toLowerCase() === name.toLowerCase()))
      return notify("This food already exists");
    const food = { id: data.foods.length, name, values: readValues(form) };
    if (await addFood(food)) navigate("/library");
  }
  return (
    <form className="card" onSubmit={submit}>
      <h1>Add a food</h1>
      <p>Enter the nutrition information per 100 grams.</p>
      <label>
        Food name
        <input required name="name" maxLength="80" placeholder="e.g. Oats" />
      </label>
      <Values />
      <button className="btn">Save food</button>
    </form>
  );
}
export function Targets() {
  const { date, target, setTargets } = useTracker();
  const navigate = useNavigate();
  async function save(e) {
    e.preventDefault();
    const values = readValues(new FormData(e.currentTarget));
    if (await setTargets(values)) navigate("/comparison");
  }
  return (
    <form key={date} className="card" onSubmit={save}>
      <h1>Daily nutrition targets</h1>
      <p>Goals for {date}. Each new day starts with example targets.</p>
      <Values target={target} />
      <button className="btn">Save targets</button>
    </form>
  );
}
export function Record() {
  const { rows, data, date, logMeal, demo } = useTracker();
  const [params] = useSearchParams();
  const edit = rows.find((r) => r.id === params.get("edit"));
  const initial = data.foods.find((f) => String(f.id) === params.get("food"));
  const [id, choose] = useState(
    edit?.foodId ?? initial?.id ?? data.foods[0]?.id,
  );
  const [grams, setGrams] = useState(edit?.grams ?? 100);
  const navigate = useNavigate();
  if (params.has("edit") && !edit)
    return (
      <Link to="/daily">Record unavailable. Return to daily consumption</Link>
    );
  const food = data.foods.find((f) => f.id === id);
  if (!food) return <Link to="/add">Add a food to start logging meals</Link>;
  const preview = portion(
    food,
    grams > 0 && grams <= 100000 ? Number(grams) : 0,
  );
  async function save(e) {
    e.preventDefault();
    const meal = {
      id: edit?.id ?? String(Date.now()),
      foodId: id,
      grams: Number(grams),
      date,
    };
    if (await logMeal(meal, Boolean(edit))) navigate("/daily");
  }
  return (
    <div className="pair">
      <form className="card" onSubmit={save}>
        <h1>{edit ? "Edit record" : "Log food"}</h1>
        <p>Daily consumption · {date}</p>
        <label>
          Food
          <select
            value={id}
            onChange={(e) =>
              choose(demo ? Number(e.target.value) : e.target.value)
            }
          >
            {data.foods.map((f) => (
              <option value={f.id} key={f.id}>
                {f.name}
              </option>
            ))}
          </select>
        </label>
        <Link to="/add">Add a new food</Link>
        <label>
          Quantity (g)
          <input
            type="number"
            min=".01"
            max="100000"
            step=".01"
            required
            value={grams}
            onChange={(e) => setGrams(e.target.value)}
          />
        </label>
        <div className="row actions">
          <button className="btn">
            {edit ? "Save changes" : "Save consumption"}
          </button>
          <Link to="/daily">Cancel</Link>
        </div>
      </form>
      <section className="card preview" aria-live="polite">
        <Photo food={food} />
        <h2>{food.name}</h2>
        <p>Live nutrition preview</p>
        {preview.map((v, i) => (
          <div className="row" key={i}>
            {keys[i]}
            <strong className="end">
              {fmt(v)} {units[i]}
            </strong>
          </div>
        ))}
      </section>
    </div>
  );
}
