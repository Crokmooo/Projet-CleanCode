export function parseTags(text: string): string[] {
  const tags = text.split(",").map((tag) => tag.trim()).filter((tag) => tag.length > 0);
  return [...new Set(tags)];
}
