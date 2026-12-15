import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { MainNav } from "@/components/MainNav";

vi.mock("next/navigation", () => ({ usePathname: () => "/session" }));

describe("MainNav", () => {
  it("signale la page courante", () => {
    render(<MainNav />);

    expect(screen.getByRole("link", { name: "Session de revue" })).toHaveAttribute("aria-current", "page");
    expect(screen.getByRole("link", { name: "Fiches" })).not.toHaveAttribute("aria-current");
  });
});
