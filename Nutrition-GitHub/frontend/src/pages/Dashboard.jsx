import { Link } from "react-router-dom";
import { Plus, Target } from "lucide-react";
import { Metrics, Log } from "../components/Nutrition";
import { Week, Macros } from "../components/Charts";
import { useTracker } from "../hooks/useTracker";
import "./Dashboard.css";
export default function Dashboard() {
  const { rows, date } = useTracker();
  return (
    <>
      <section className="hero">
        <h1>Today’s nutrition</h1>
        <p>Track your meals and stay on top of your goals.</p>
        <div className="row actions">
          <Link className="btn" to="/record">
            <Plus />
            Log food
          </Link>
          <Link className="btn alt" to="/targets">
            <Target />
            Set targets
          </Link>
        </div>
      </section>
      <Metrics />
      <div className="charts">
        <Week end={date} />
        <Macros />
      </div>
      <Log rows={rows} recent />
    </>
  );
}
