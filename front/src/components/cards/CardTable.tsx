import { LevelBadge } from "@/components/LevelBadge";
import type { Card } from "@/domain/card";
import { frenchDate } from "@/domain/date";
import { comparisonSymbol, type Metric, withUnit } from "@/domain/metric";

const COLUMNS = ["Module", "Métrique", "Seuil", "Tags", "Niveau", "Dernière revue"];

interface CardTableProps {
  cards: Card[];
  metrics: Metric[];
}

export function CardTable({ cards, metrics }: CardTableProps) {
  if (cards.length === 0) {
    return <p className="text-sm text-zinc-500">Aucune fiche.</p>;
  }
  return (
    <div className="overflow-x-auto rounded-lg border border-zinc-200">
      <table className="w-full text-left text-sm">
        <thead>
          <tr className="text-zinc-500">
            {COLUMNS.map((column) => (
              <th key={column} className="whitespace-nowrap px-4 py-3 font-medium">
                {column}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {cards.map((card) => (
            <CardRow key={card.id} card={card} metric={metrics.find((metric) => metric.code === card.metric)} />
          ))}
        </tbody>
      </table>
    </div>
  );
}

function CardRow({ card, metric }: { card: Card; metric?: Metric }) {
  return (
    <tr className="border-t border-zinc-200">
      <td className="px-4 py-3.5 font-mono text-[13px] font-medium">{card.module}</td>
      <td className="px-4 py-3.5">{metric?.label ?? card.metric}</td>
      <td className="whitespace-nowrap px-4 py-3.5">
        {metric ? `${comparisonSymbol(metric.comparison)} ${withUnit(card.threshold, metric.unit)}` : card.threshold}
      </td>
      <td className="px-4 py-3.5">
        <div className="flex gap-1">
          {card.tags.map((tag) => (
            <span key={tag} className="rounded-full border border-zinc-200 px-2 py-0.5 text-xs">
              {tag}
            </span>
          ))}
        </div>
      </td>
      <td className="px-4 py-3.5">
        <LevelBadge level={card.level} />
      </td>
      <td className={`whitespace-nowrap px-4 py-3.5 ${card.lastReviewDate ? "" : "text-zinc-500"}`}>
        {card.lastReviewDate ? frenchDate(card.lastReviewDate) : "Jamais revue"}
      </td>
    </tr>
  );
}
