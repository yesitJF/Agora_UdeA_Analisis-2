import { defineConfig } from "@playwright/test"

if (!/^http:\/\/127\.0\.0\.1:\d+$/.test(process.env.VITE_API_URL ?? "") || !process.env.QA_ARCHIVOS) {
  throw new Error("Ejecuta el perfil Maven aceptacion para crear los datos y el backend temporal.")
}

export default defineConfig({
  testDir: "./e2e",
  workers: 1,
  retries: 0,
  use: { baseURL: "http://127.0.0.1:4177", screenshot: "only-on-failure" },
  outputDir: "../backend/target/aceptacion/resultados",
  reporter: [
    ["list"],
    ["html", { outputFolder: "../backend/target/aceptacion/html", open: "never" }],
    ["junit", { outputFile: "../backend/target/aceptacion/playwright.xml" }],
  ],
  webServer: {
    command: "node node_modules/vite/bin/vite.js --host 127.0.0.1 --port 4177 --strictPort",
    url: "http://127.0.0.1:4177",
    reuseExistingServer: false,
  },
})
