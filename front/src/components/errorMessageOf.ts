export function errorMessageOf(error: unknown): string {
  return error instanceof Error ? error.message : "Une erreur inattendue est survenue";
}
