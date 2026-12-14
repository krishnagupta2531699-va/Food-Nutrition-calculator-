import { Routes, Route, Link, NavLink, useLocation } from "react-router-dom";
import { useState, useEffect } from "react";
import {
  House,
  LayoutDashboard,
  Salad,
  PlusCircle,
  NotebookPen,
  Utensils,
  Target,
  ChartNoAxesColumn,
  FileText,
  History,
  Info,
  Leaf,
  Menu,
  PanelLeft,
  Moon,
  Sun,
  CalendarDays,
  X,
} from "lucide-react";
import { useTracker } from "./hooks/useTracker";
import Dashboard from "./pages/Dashboard";
import Library from "./pages/Library";
import { Add, Targets, Record } from "./pages/Forms";
import { Daily, Comparison, Report, Past } from "./pages/Insights";
import { Home, About, Missing } from "./pages/Home";
import "./styles/navigation.css";
const pages = [
  ["home", "Home", House, Home],
  ["", "Dashboard", LayoutDashboard, Dashboard],
  ["library", "Food Library", Salad, Library],
  ["add", "Add Food", PlusCircle, Add],
  ["record", "Record Consumption", NotebookPen, Record],
  ["daily", "Daily Consumption", Utensils, Daily],
  ["targets", "Nutrition Targets", Target, Targets],
  ["comparison", "Target Comparison", ChartNoAxesColumn, Comparison],
  ["report", "Nutrition Report", FileText, Report],
  ["history", "Nutrition History", History, Past],
  ["about", "About", Info, About],
];
export default function App() {
  const { data, update, date, demo } = useTracker();
  const [small, collapse] = useState(false),
    [open, show] = useState(false);
  const location = useLocation();
  useEffect(() => {
    show(false);
    window.scrollTo(0, 0);
  }, [location]);
  const title =
    pages.find((p) => "/" + p[0] === location.pathname)?.[1] ||
    "Page unavailable";
  return (
    <div
      className={"shell " + (small ? "small " : "") + (open ? "open" : "")}
      onKeyDown={(e) => {
        if (e.key === "Escape") show(false);
      }}
    >
      {open && (
        <button
          className="shade"
          aria-label="Close menu"
          onClick={() => show(false)}
        />
      )}
      <aside>
        <div className="row">
          <Link className="brand" to="/home">
            <b>
              <Leaf />
            </b>
            <span>NutriTrack</span>
          </Link>
          <button
            className="icon mobile"
            aria-label="Close"
            onClick={() => show(false)}
          >
            <X />
          </button>
        </div>
        <nav>
          {pages.map(([path, label, Icon], i) => (
            <div key={path}>
              {[0, 2, 6, 10].includes(i) && (
                <small>
                  {
                    {
                      0: "Overview",
                      2: "Food tracking",
                      6: "Goals & insights",
                      10: "Project",
                    }[i]
                  }
                </small>
              )}
              <NavLink end title={label} to={"/" + path}>
                <Icon />
                <span>{label}</span>
              </NavLink>
            </div>
          ))}
        </nav>
        <Link to="/about" className="profile">
          <b>NT</b>
          <span>
            {demo ? "Demo mode" : "MySQL"}
            <small>{demo ? "Local storage only" : "nutrition_eval2"}</small>
          </span>
        </Link>
      </aside>
      <div className="workspace">
        <header>
          <button
            className="icon desktop"
            aria-label="Toggle sidebar"
            onClick={() => collapse(!small)}
          >
            <PanelLeft />
          </button>
          <button
            className="icon mobile"
            aria-label="Menu"
            onClick={() => show(true)}
          >
            <Menu />
          </button>
          <strong>{title}</strong>
          <Link to="/history" className="date">
            <CalendarDays />
            {new Date(date + "T12:00").toLocaleDateString("en-US", {
              weekday: "short",
              month: "short",
              day: "numeric",
              year: "numeric",
            })}
          </Link>
          <button
            className="icon theme"
            aria-label="Toggle theme"
            onClick={() => update({ dark: !data.dark }, "")}
          >
            {data.dark ? <Sun /> : <Moon />}
          </button>
          <Link to="/about" className="badge">
            {demo ? "Demo mode" : "MySQL"}
          </Link>
        </header>
        <main key={location.key}>
          <Routes>
            {pages.map(([path, , , Page]) => (
              <Route key={path} path={"/" + path} element={<Page />} />
            ))}
            <Route path="*" element={<Missing />} />
          </Routes>
        </main>
      </div>
    </div>
  );
}
