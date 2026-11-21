import { Observable } from 'rxjs';

// Ouvre un document dans un nouvel onglet (PDF, image) ou le télécharge.
export function ouvrirDocument(source: Observable<Blob>, nom: string, surErreur: (message: string) => void): void {
  const fenetre = window.open('', '_blank');
  source.subscribe({
    next: (blob) => {
      const url = URL.createObjectURL(blob);
      if (fenetre) {
        fenetre.location.href = url;
      } else {
        const lien = document.createElement('a');
        lien.href = url;
        lien.download = nom;
        lien.click();
      }
      setTimeout(() => URL.revokeObjectURL(url), 60000);
    },
    error: (err) => {
      fenetre?.close();
      surErreur(err?.status === 404
        ? 'Fichier introuvable : le prestataire doit redéposer ce document.'
        : "Impossible d'ouvrir le document.");
    }
  });
}