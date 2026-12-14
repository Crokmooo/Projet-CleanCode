"use client";

import { type FormEvent, useState } from "react";
import { Field } from "@/components/Field";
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
    <form onSubmit={handleSubmit} className="flex items-end gap-2">
      <Field label="Filtrer par tags">
        {(id) => (
          <input
            id={id}
            value={text}
            onChange={(event) => setText(event.target.value)}
            placeholder="back, legacy"
            className="rounded border px-2 py-1"
          />
        )}
      </Field>
      <button type="submit" className="rounded border px-3 py-1">
        Filtrer
      </button>
      <button type="button" onClick={showAllCards} className="rounded border px-3 py-1">
        Toutes les fiches
      </button>
    </form>
  );
}
