export function messageErreur(err: any, parDefaut: string): string {
  if (err?.status === 0) {
    return "Le serveur ne répond pas. Vérifiez que le back-end est lancé (port 8081).";
  }
  return err?.error?.message || err?.error?.detail || (err instanceof Error ? err.message : '') || parDefaut;
}
