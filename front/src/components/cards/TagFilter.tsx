"use client";

import { type FormEvent, useState } from "react";
import { Field } from "@/components/Field";
import { Button } from "@/components/ui/Button";
import { inputClassName } from "@/components/ui/inputClassName";
import { parseTags } from "@/domain/tag";

export function TagFilter({ onFilter }: { onFilter: (tags: string[]) => void }) {
  const [text, setText] = useState("");

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    onFilter(parseTags(text));
  }

  function showAllCards() {
    setText("");
    onFilter([]);
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-wrap items-end gap-2">
      <Field label="Filtrer par tags">
        {(id) => (
          <input
            id={id}
            value={text}
            onChange={(event) => setText(event.target.value)}
            placeholder="back, legacy"
            className={`w-56 ${inputClassName}`}
          />
        )}
      </Field>
      <Button type="submit">Filtrer</Button>
      <Button variant="ghost" onClick={showAllCards}>
        Toutes les fiches
      </Button>
    </form>
  );
}
