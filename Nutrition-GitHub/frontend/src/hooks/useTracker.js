import { createContext, useContext } from "react";
export const Tracker = createContext(null);
export function useTracker() {
  return useContext(Tracker);
}
