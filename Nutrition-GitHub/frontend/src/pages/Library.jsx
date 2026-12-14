import { useState } from "react";
import { Link } from "react-router-dom";
import { Plus } from "lucide-react";
import { useTracker } from "../hooks/useTracker";
import { Photo } from "../components/Nutrition";
import { keys, units } from "../services/nutrition";
import "./Library.css";
export default function Library() {
  const { data } = useTracker();
  const [query, search] = useState(""),
    [order, sort] = useState("default");
  const foods = data.foods.filter((f) =>
    f.name.toLowerCase().includes(query.trim().toLowerCase()),
  );
  if (order === "name") foods.sort((a, b) => a.name.localeCompare(b.name));
  if (Number(order) >= 0)
    foods.sort((a, b) => b.values[order] - a.values[order]);
  return (
    <>
      <div className="row actions">
        <input
          type="search"
          aria-label="Search foods"
          placeholder="Search foods…"
          value={query}
          onChange={(e) => search(e.target.value)}
        />
        <select aria-label="Sort foods" onChange={(e) => sort(e.target.value)}>
          <option value="default">Default order</option>
          <option value="name">Name A–Z</option>
          {keys.map((k, i) => (
            <option key={k} value={i}>
              {k} ↓
            </option>
          ))}
        </select>
        <Link className="btn" to="/add">
          <Plus />
          Add food
        </Link>
      </div>
      {!foods.length && (
        <p>No matching foods. Try another name or add a food.</p>
      )}
      <div className="library">
        {foods.map((food) => (
          <article className="card" key={food.id}>
            <Photo food={food} />
            <h2>{food.name}</h2>
            <p>Per 100 g</p>
            {keys.map((k, i) => (
              <div className="row" key={k}>
                {k}
                <strong className="end">
                  {food.values[i]} {units[i]}
                </strong>
              </div>
            ))}
            <Link
              to={"/record?food=" + encodeURIComponent(food.id)}
              className="btn alt"
            >
              <Plus />
              Log food
            </Link>
          </article>
        ))}
      </div>
    </>
  );
}
