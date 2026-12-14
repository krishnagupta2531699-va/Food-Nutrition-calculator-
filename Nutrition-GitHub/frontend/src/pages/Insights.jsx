import { useState } from "react";
import { Link } from "react-router-dom";
import { Download, Printer, Plus } from "lucide-react";
import { useTracker } from "../hooks/useTracker";
import {
  download,
  entries,
  day,
  totals,
  fmt,
  keys,
  units,
} from "../services/nutrition";
import { Metrics, Log } from "../components/Nutrition";
import { Week, Macros } from "../components/Charts";
import "./Insights.css";
export function Daily() {
  const { rows, date } = useTracker();
  return (
    <>
      <div className="row actions">
        <h1>{date}</h1>
        <Link className="btn end" to="/record">
          <Plus />
          Log food
        </Link>
        <Link className="btn alt" to="/report">
          Generate report
        </Link>
      </div>
      <Metrics />
      <Log rows={rows} editable />
    </>
  );
}
export function Comparison() {
  return (
    <>
      <div className="row actions">
        <h1>Today’s progress</h1>
        <Link className="btn end" to="/targets">
          Edit targets
        </Link>
      </div>
      <Metrics detail />
      <Macros />
    </>
  );
}
export function Report() {
  const { demo } = useTracker();
  const { date, total, target, rows, notify } = useTracker();
  return (
    <>
      <div>
        <h1>NutriTrack · Daily report</h1>
        <p>
          {date} · {demo ? "Local demo" : "MySQL"} · {rows.length} records
        </p>
      </div>
      <div className="row actions">
        <button
          className="btn"
          onClick={() => {
            download(date, rows, total, target);
            notify("CSV generated");
          }}
        >
          <Download />
          Download CSV
        </button>
        <button className="btn alt" onClick={() => window.print()}>
          <Printer />
          Print report
        </button>
      </div>
      <Metrics detail />
      <Log rows={rows} />
    </>
  );
}
export function Past() {
  const { data, date } = useTracker();
  const [selected, pick] = useState(() => day(-1));
  const rows = entries(data, selected);
  const week = Array.from({ length: 7 }, (_, i) =>
    entries(data, day(-i, new Date(selected + "T12:00"))),
  );
  return (
    <>
      <div className="row actions">
        <h1>Nutrition history</h1>
        <input
          aria-label="History date"
          type="date"
          max={date}
          min="1900-01-01"
          value={selected}
          onChange={(e) => {
            if (e.target.value && e.target.validity.valid) pick(e.target.value);
          }}
        />
      </div>
      <div className="pair">
        <Week end={selected} />
        <section className="card summary">
          <h2>Seven-day totals</h2>
          <p>
            Through {selected} · {week.filter((d) => d.length).length} days
            logged
          </p>
          {totals(week.flat()).map((v, i) => (
            <div key={i} className="row">
              {keys[i]}
              <strong className="end">
                {fmt(v)} {units[i]}
              </strong>
            </div>
          ))}
        </section>
      </div>
      <h2>Records for {selected}</h2>
      <Log rows={rows} />
    </>
  );
}
