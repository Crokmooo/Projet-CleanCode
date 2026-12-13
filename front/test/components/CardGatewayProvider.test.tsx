import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { useCardGateway } from "@/components/CardGatewayProvider";
import { FakeCardGateway } from "../support/FakeCardGateway";
import { renderWithGateway } from "../support/renderWithGateway";

function GatewayProbe({ expected }: { expected: object }) {
  return <p>{useCardGateway() === expected ? "gateway injectée" : "autre gateway"}</p>;
}

describe("CardGatewayProvider", () => {
  it("donne aux composants la gateway injectée", () => {
    const gateway = new FakeCardGateway();

    renderWithGateway(<GatewayProbe expected={gateway} />, gateway);

    expect(screen.getByText("gateway injectée")).toBeInTheDocument();
  });

  it("refuse un composant rendu hors du fournisseur", () => {
    expect(() => render(<GatewayProbe expected={{}} />)).toThrow(/CardGatewayProvider/);
  });
});
