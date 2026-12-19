import { defineConfig, devices } from "@playwright/test";
import { defineBddConfig } from "playwright-bdd";

const testDir = defineBddConfig({
  features: "features/*.feature",
  steps: ["steps/*.ts", "support/fixtures.ts"],
});

const mavenWrapper = process.platform === "win32" ? String.raw`.\mvnw.cmd` : "./mvnw";

export default defineConfig({
  testDir,
  workers: 1,
  reporter: [["list"], ["html", { open: "never" }]],
  use: {
    baseURL: "http://localhost:3000",
    trace: "retain-on-failure",
  },
  projects: [{ name: "chromium", use: devices["Desktop Chrome"] }],
  webServer: [
    {
      command: `${mavenWrapper} -q spring-boot:run`,
      cwd: "../back",
      url: "http://localhost:8080/metrics",
      reuseExistingServer: false,
      timeout: 180_000,
    },
    {
      command: "npm run dev",
      cwd: "../front",
      url: "http://localhost:3000/cards",
      reuseExistingServer: true,
      timeout: 120_000,
    },
  ],
});
