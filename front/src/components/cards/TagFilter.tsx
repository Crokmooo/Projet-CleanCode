"use client";

import { type FormEvent, useState } from "react";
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
      <label className="flex flex-col">
        Filtrer par tags
        <input
          value={text}
          onChange={(event) => setText(event.target.value)}
          placeholder="back, legacy"
          className="rounded border px-2 py-1"
        />
      </label>
      <button type="submit" className="rounded border px-3 py-1">
        Filtrer
      </button>
      <button type="button" onClick={showAllCards} className="rounded border px-3 py-1">
        Toutes les fiches
      </button>
    </form>
  );
}
