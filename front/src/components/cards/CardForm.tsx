"use client";

import { type FormEvent, useState } from "react";
import { ErrorAlert } from "@/components/ErrorAlert";
import { Field } from "@/components/Field";
import { errorMessageOf } from "@/components/errorMessageOf";
import { useCardGateway } from "@/components/CardGatewayProvider";
import type { Metric, MetricCode } from "@/domain/metric";
import { parseTags } from "@/domain/tag";

interface CardFormProps {
  metrics: Metric[];
  onCreated: () => void;
}

export function CardForm({ metrics, onCreated }: CardFormProps) {
  const gateway = useCardGateway();
  const [module, setModule] = useState("");
  const [chosenMetric, setChosenMetric] = useState<MetricCode | "">("");
  const [threshold, setThreshold] = useState("");
  const [tags, setTags] = useState("");
  const [error, setError] = useState<string | null>(null);
  const metric = chosenMetric || metrics[0]?.code;

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!metric) {
      return;
    }
    try {
      await gateway.createCard({ module, metric, threshold: Number(threshold), tags: parseTags(tags) });
      setError(null);
      setModule("");
      setThreshold("");
      setTags("");
      onCreated();
    } catch (creationError) {
      setError(errorMessageOf(creationError));
    }
  }

  return (
    <form onSubmit={handleSubmit} aria-label="Nouvelle fiche" className="flex flex-col gap-3">
      <Field label="Module">
        {(id) => (
          <input
            id={id}
            value={module}
            onChange={(event) => setModule(event.target.value)}
            placeholder="src/order/OrderService.ts"
            className="rounded border px-2 py-1"
          />
        )}
      </Field>
      <Field label="Métrique">
        {(id) => (
          <select
            id={id}
            value={metric ?? ""}
            onChange={(event) => setChosenMetric(event.target.value as MetricCode)}
            className="rounded border px-2 py-1"
          >
            {metrics.map((option) => (
              <option key={option.code} value={option.code}>
                {option.label}
              </option>
            ))}
          </select>
        )}
      </Field>
      <Field label="Seuil">
        {(id) => (
          <input
            id={id}
            type="number"
            step="any"
            value={threshold}
            onChange={(event) => setThreshold(event.target.value)}
            className="rounded border px-2 py-1"
          />
        )}
      </Field>
      <Field label="Tags">
        {(id) => (
          <input
            id={id}
            value={tags}
            onChange={(event) => setTags(event.target.value)}
            placeholder="back, domain"
            className="rounded border px-2 py-1"
          />
        )}
      </Field>
      <ErrorAlert message={error} />
      <button type="submit" disabled={!metric} className="self-start rounded bg-blue-700 px-4 py-2 text-white disabled:opacity-50">
        Créer la fiche
      </button>
    </form>
  );
}
