import { render } from "@testing-library/react";
import type { ReactElement } from "react";
import { CardGatewayProvider } from "@/components/CardGatewayProvider";
import type { CardGateway } from "@/ports/CardGateway";

export function renderWithGateway(ui: ReactElement, gateway: CardGateway) {
  return render(<CardGatewayProvider gateway={gateway}>{ui}</CardGatewayProvider>);
}
