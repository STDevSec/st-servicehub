import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from './auth.service';

// Los guards solo deciden qué pantalla se muestra. Los permisos los revisa el backend.

export const loggedInGuard: CanActivateFn = () =>
  inject(AuthService).session() ? true : inject(Router).createUrlTree(['/login']);

export const staffGuard: CanActivateFn = () =>
  inject(AuthService).isStaff() ? true : inject(Router).createUrlTree(['/tickets']);
