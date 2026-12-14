import { describe, expect, it } from "vitest";
import { errorMessageOf } from "@/components/errorMessageOf";

describe("Message d'erreur affiché", () => {
  it("reprend le message d'une erreur", () => {
    expect(errorMessageOf(new Error("Fiche introuvable"))).toBe("Fiche introuvable");
  });

  it("donne un message générique pour une erreur inconnue", () => {
    expect(errorMessageOf("panne")).toBe("Une erreur inattendue est survenue");
  });
});
