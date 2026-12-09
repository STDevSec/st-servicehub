import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { authInterceptor } from './auth.interceptor';
import { AuthService } from './auth.service';

describe('Sesión', () => {
  let api: HttpTestingController;
  let http: HttpClient;
  let auth: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting()],
    });
    api = TestBed.inject(HttpTestingController);
    http = TestBed.inject(HttpClient);
    auth = TestBed.inject(AuthService);
    vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);

    auth.login('lupita@example.com', 'x').subscribe();
    api.expectOne('/api/v1/auth/login').flush({ accessToken: 'abc', userId: 3, name: 'Doña Lupita', role: 'CUSTOMER' });
  });

  it('envía el token a nuestra API', () => {
    http.get('/api/v1/tickets').subscribe();
    expect(api.expectOne('/api/v1/tickets').request.headers.get('Authorization')).toBe('Bearer abc');
  });

  it('no envía el token a otros sitios', () => {
    http.get('https://example.com/').subscribe();
    expect(api.expectOne('https://example.com/').request.headers.has('Authorization')).toBe(false);
  });

  it('cierra la sesión cuando el token ya no sirve', () => {
    http.get('/api/v1/tickets').subscribe({ error: () => {} });
    api.expectOne('/api/v1/tickets').flush(null, { status: 401, statusText: 'Unauthorized' });
    expect(auth.session()).toBeNull();
  });

  it('una persona cliente no es personal de soporte', () => {
    expect(auth.isStaff()).toBe(false);
  });
});
