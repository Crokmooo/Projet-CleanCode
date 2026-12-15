import { describe, expect, it } from "vitest";
import { frenchDate } from "@/domain/date";

describe("frenchDate", () => {
  it("affiche une date ISO au format jour/mois/année", () => {
    expect(frenchDate("2026-12-05")).toBe("05/12/2026");
  });
});
