import { useState } from "react";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  ResponsiveContainer,
  CartesianGrid,
  Tooltip,
  PieChart,
  Pie,
  Cell,
} from "recharts";
import {
  keys,
  units,
  colors,
  fmt,
  day,
  entries,
  totals,
} from "../services/nutrition";
import { useTracker } from "../hooks/useTracker";
import "./Charts.css";
const tip = {
  background: "var(--card)",
  color: "var(--ink)",
  borderRadius: 12,
  border: "1px solid var(--line)",
};
export function Week({ end }) {
  const { data } = useTracker();
  const [index, select] = useState(0);
  const days = Array.from({ length: 7 }, (_, i) => {
    const date = day(i - 6, new Date(end + "T12:00"));
    return {
      name: new Date(date + "T12:00").toLocaleDateString("en", {
        weekday: "short",
      }),
      value: totals(entries(data, date))[index],
    };
  });
  return (
    <section className="card">
      <div className="row">
        <h2>Weekly intake</h2>
        <select
          aria-label="Weekly nutrient"
          className="end"
          value={index}
          onChange={(e) => select(Number(e.target.value))}
        >
          {keys.map((k, i) => (
            <option key={k} value={i}>
              {k}
            </option>
          ))}
        </select>
      </div>
      <p>Last 7 days · {units[index]}</p>
      <ResponsiveContainer width="100%" height={205}>
        <BarChart
          data={days}
          margin={{ top: 10, right: 4, left: -12, bottom: 0 }}
        >
          <CartesianGrid
            vertical={false}
            stroke="var(--line)"
            strokeDasharray="4 4"
          />
          <XAxis dataKey="name" tickLine={false} axisLine={false} dy={6} />
          <YAxis
            axisLine={false}
            tickLine={false}
            width={62}
            tickFormatter={(v) => (v >= 10000 ? v / 1000 + "k" : v)}
          />
          <Tooltip
            cursor={{ fill: "var(--soft)" }}
            contentStyle={tip}
            itemStyle={{ color: "var(--ink)" }}
            formatter={(v) => [fmt(v) + " " + units[index], keys[index]]}
          />
          <Bar
            animationDuration={650}
            dataKey="value"
            radius={[7, 7, 2, 2]}
            maxBarSize={36}
          >
            {days.map((d, i) => (
              <Cell
                key={d.name}
                fill={colors[index]}
                fillOpacity={i === 6 ? 1 : 0.42}
              />
            ))}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </section>
  );
}
export function Macros() {
  const { total } = useTracker();
  // Macro energy uses the standard 4/4/9 kcal per gram estimate.
  const slices = keys.slice(1).map((name, i) => ({
    name,
    value: total[i + 1] * [4, 4, 9][i],
    fill: colors[i + 1],
  }));
  const sum = slices.reduce((s, r) => s + r.value, 0);
  return (
    <section className="card">
      <h2>Macro distribution</h2>
      <p>Share of energy from macros</p>
      {sum ? (
        <div className="donut">
          <div className="ring">
            <ResponsiveContainer width="100%" height={200}>
              <PieChart>
                <Pie
                  animationDuration={650}
                  data={slices}
                  dataKey="value"
                  innerRadius="67%"
                  outerRadius="94%"
                  stroke="none"
                  paddingAngle={3}
                  cornerRadius={5}
                />
                <Tooltip
                  contentStyle={tip}
                  itemStyle={{ color: "var(--ink)" }}
                  formatter={(v) => fmt(v) + " kcal"}
                />
              </PieChart>
            </ResponsiveContainer>
            <strong>
              {fmt(total[0])}
              <small>kcal logged</small>
            </strong>
          </div>
          <div className="legend">
            {slices.map((s, i) => (
              <div className="row" key={s.name}>
                <i style={{ background: s.fill }} />
                {s.name}
                <strong className="end">
                  {((100 * s.value) / sum).toFixed(1)}%
                </strong>
              </div>
            ))}
          </div>
        </div>
      ) : (
        <p>
          Log a food containing protein, carbs or fats to see the breakdown.
        </p>
      )}
    </section>
  );
}
