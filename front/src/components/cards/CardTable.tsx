import type { Card } from "@/domain/card";
import { frenchDate } from "@/domain/date";
import { levelLabel } from "@/domain/level";
import { comparisonSymbol, type Metric, withUnit } from "@/domain/metric";

interface CardTableProps {
  cards: Card[];
  metrics: Metric[];
}

export function CardTable({ cards, metrics }: CardTableProps) {
  if (cards.length === 0) {
    return <p>Aucune fiche.</p>;
  }
  return (
    <table className="w-full border-collapse text-left">
      <thead>
        <tr className="border-b">
          <th className="py-2">Module</th>
          <th>Métrique</th>
          <th>Seuil</th>
          <th>Tags</th>
          <th>Niveau</th>
          <th>Dernière revue</th>
        </tr>
      </thead>
      <tbody>
        {cards.map((card) => (
          <CardRow key={card.id} card={card} metric={metrics.find((metric) => metric.code === card.metric)} />
        ))}
      </tbody>
    </table>
  );
}

function CardRow({ card, metric }: { card: Card; metric?: Metric }) {
  return (
    <tr className="border-b">
      <td className="py-2 font-mono">{card.module}</td>
      <td>{metric?.label ?? card.metric}</td>
      <td>{metric ? `${comparisonSymbol(metric.comparison)} ${withUnit(card.threshold, metric.unit)}` : card.threshold}</td>
      <td>{card.tags.join(", ")}</td>
      <td>{levelLabel(card.level)}</td>
      <td>{card.lastReviewDate ? frenchDate(card.lastReviewDate) : "Jamais revue"}</td>
    </tr>
  );
}
