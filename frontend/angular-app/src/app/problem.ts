import { HttpErrorResponse } from '@angular/common/http';

/** Convierte un error de la API (Problem Details) en un mensaje para la persona usuaria. */
export function problemMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 429) {
      return 'Demasiados intentos. Espera un minuto.';
    }
    const fieldErrors = Object.values<string>(error.error?.errors ?? {});
    if (fieldErrors.length > 0) {
      return fieldErrors.join('. ');
    }
    if (error.status < 500 || error.status === 503) {
      return error.error?.detail ?? 'No pudimos completar la acción. Intenta de nuevo.';
    }
  }
  return 'Algo falló de nuestro lado. Intenta de nuevo.';
}
