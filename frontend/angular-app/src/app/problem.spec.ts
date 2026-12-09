import { HttpErrorResponse } from '@angular/common/http';

import { problemMessage } from './problem';

describe('problemMessage', () => {
  it('muestra el mensaje de cada campo', () => {
    const error = new HttpErrorResponse({ status: 400, error: { errors: { title: 'Escribe un título' } } });
    expect(problemMessage(error)).toBe('Escribe un título');
  });

  it('muestra el detalle de un error esperado', () => {
    const error = new HttpErrorResponse({ status: 404, error: { detail: 'No encontramos ese ticket.' } });
    expect(problemMessage(error)).toBe('No encontramos ese ticket.');
  });

  it('no muestra detalles internos de un error del servidor', () => {
    const error = new HttpErrorResponse({ status: 500, error: { detail: 'tabla usuarios' } });
    expect(problemMessage(error)).not.toContain('tabla');
  });
});
