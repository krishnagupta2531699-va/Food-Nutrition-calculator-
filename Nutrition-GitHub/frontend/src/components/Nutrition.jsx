import { Link } from "react-router-dom";
import {
  Flame,
  Beef,
  Wheat,
  Droplet,
  Pencil,
  Trash2,
  Salad,
  ArrowRight,
} from "lucide-react";
import { keys, fmt, units, colors, totals } from "../services/nutrition";
import { useTracker } from "../hooks/useTracker";
import "./Nutrition.css";
export function Photo({ food }) {
  const photo = ["rice", "chapati", "dal", "egg", "banana", "paneer"].indexOf(
    food.name.toLowerCase(),
  );
  return photo >= 0 ? (
    <div
      role="img"
      aria-label={food.name}
      className="photo"
      style={{
        backgroundPosition:
          (photo % 2) * 100 + "% " + Math.floor(photo / 2) * 50 + "%",
      }}
    />
  ) : (
    <div className="photo custom">
      <Salad size={36} />
    </div>
  );
}
export function Metrics({ detail = false }) {
  const { total, target } = useTracker();
  return (
    <div className={"metrics " + (detail ? "detail" : "")}>
      {keys.map((name, i) => {
        const Icon = [Flame, Beef, Wheat, Droplet][i];
        const percent = (total[i] * 100) / target[i],
          left = target[i] - total[i];
        return (
          <article
            className="card metric"
            key={name}
            style={{ "--accent": colors[i] }}
          >
            <div className="row">
              <b>
                <Icon />
              </b>
              {name}
              <em>{fmt(Math.round(percent * 10) / 10)}%</em>
            </div>
            <div className="number">
              {fmt(total[i])}{" "}
              <span>
                / {fmt(target[i])} {units[i]}
              </span>
            </div>
            <div className="track">
              <div style={{ width: Math.min(100, percent) + "%" }} />
            </div>
            {detail && (
              <p>
                {Math.abs(left) < 0.005
                  ? "Target reached"
                  : fmt(Math.abs(left)) +
                    " " +
                    units[i] +
                    (left < 0 ? " over target" : " remaining")}
              </p>
            )}
          </article>
        );
      })}
    </div>
  );
}
export function Log({ rows, recent = false, editable = false }) {
  const { removeMeal } = useTracker();
  function remove(row) {
    if (
      window.confirm(
        "Remove " + row.food.name + " (" + row.grams + " g) from the log?",
      )
    )
      removeMeal(row);
  }
  return (
    <section className="card log">
      <div className="row">
        <h2>{recent ? "Recent consumption" : "Food log"}</h2>
        {recent && (
          <Link className="end" to="/daily">
            View all <ArrowRight />
          </Link>
        )}
      </div>
      {!rows.length ? (
        <p>No foods recorded for this date.</p>
      ) : (
        <div className="scroll">
          <table>
            <thead>
              <tr>
                {["Food", "Quantity", ...keys].map((k) => (
                  <th key={k}>{k}</th>
                ))}
                {editable && <th>Actions</th>}
              </tr>
            </thead>
            <tbody>
              {(recent ? rows.slice(0, 4) : rows).map((r) => (
                <tr key={r.id}>
                  <td>
                    <div className="row">
                      <Photo food={r.food} />
                      {r.food.name}
                      {r.sample && <small>Sample</small>}
                    </div>
                  </td>
                  <td>{r.grams} g</td>
                  {r.values.map((v, i) => (
                    <td key={i}>
                      {fmt(v)} {units[i]}
                    </td>
                  ))}
                  {editable && (
                    <td>
                      <div className="row">
                        <Link
                          aria-label={"Edit " + r.food.name}
                          to={"/record?edit=" + r.id}
                        >
                          <Pencil />
                        </Link>
                        <button
                          className="icon danger"
                          aria-label={"Remove " + r.food.name}
                          onClick={() => remove(r)}
                        >
                          <Trash2 />
                        </button>
                      </div>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
            {!recent && (
              <tfoot>
                <tr>
                  <td>Total</td>
                  <td>{fmt(rows.reduce((s, r) => s + r.grams, 0))} g</td>
                  {totals(rows).map((v, i) => (
                    <td key={i}>
                      {fmt(v)} {units[i]}
                    </td>
                  ))}
                  {editable && <td />}
                </tr>
              </tfoot>
            )}
          </table>
        </div>
      )}
    </section>
  );
}
