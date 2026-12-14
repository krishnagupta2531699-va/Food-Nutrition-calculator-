import react from "@vitejs/plugin-react";
export default {
  plugins: [react()],
  server: { proxy: { "/api": "http://127.0.0.1:8080" } },
  build: {
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (/node_modules\/(react|react-dom|scheduler)\//.test(id))
            return "react-core";
          if (id.includes("node_modules/recharts/")) return "charts";
        },
      },
    },
  },
};
