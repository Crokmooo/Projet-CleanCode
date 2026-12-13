import { describe, expect, it } from "vitest";
import { parseTags } from "@/domain/tag";

describe("Saisie des tags", () => {
  it.each([
    ["back", ["back"]],
    [" back , legacy ", ["back", "legacy"]],
    ["back,,  ,legacy", ["back", "legacy"]],
    ["back, back", ["back"]],
    ["", []],
  ])("lit « %s » comme %j", (text, tags) => {
    expect(parseTags(text)).toEqual(tags);
  });
});
