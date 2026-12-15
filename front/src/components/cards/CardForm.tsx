"use client";

import { type FormEvent, useState } from "react";
import { ErrorAlert } from "@/components/ErrorAlert";
import { Field } from "@/components/Field";
import { errorMessageOf } from "@/components/errorMessageOf";
import { useCardGateway } from "@/components/CardGatewayProvider";
import { Button } from "@/components/ui/Button";
import { inputClassName } from "@/components/ui/inputClassName";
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
    <form onSubmit={handleSubmit} aria-label="Nouvelle fiche" className="flex flex-col gap-5">
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Field label="Module">
          {(id) => (
            <input
              id={id}
              value={module}
              onChange={(event) => setModule(event.target.value)}
              placeholder="src/order/OrderService.ts"
              className={inputClassName}
            />
          )}
        </Field>
        <Field label="Métrique">
          {(id) => (
            <select
              id={id}
              value={metric ?? ""}
              onChange={(event) => setChosenMetric(event.target.value as MetricCode)}
              className={inputClassName}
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
              className={inputClassName}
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
              className={inputClassName}
            />
          )}
        </Field>
      </div>
      <ErrorAlert message={error} />
      <div className="flex justify-end">
        <Button type="submit" variant="primary" disabled={!metric}>
          Créer la fiche
        </Button>
      </div>
    </form>
  );
}
