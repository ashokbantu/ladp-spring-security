import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { LoginComponent } from './login.component';
import { AuthService } from '../../services/auth.service';
import { AuthResponse } from '../../models/auth.model';

describe('LoginComponent', () => {
  let fixture: ComponentFixture<LoginComponent>;
  let component: LoginComponent;
  let authService: Pick<AuthService, 'login'>;
  let router: Pick<Router, 'navigateByUrl'>;

  beforeEach(async () => {
    authService = { login: vi.fn() };
    router = { navigateByUrl: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        { provide: AuthService, useValue: authService },
        { provide: Router, useValue: router }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
  });

  it('navigates to welcome on successful login', () => {
    vi.mocked(authService.login).mockReturnValue(of({
      accessToken: 'a',
      refreshToken: 'r',
      tokenType: 'Bearer',
      expiresInMs: 1000,
      username: 'u',
      roles: []
    } as AuthResponse));
    component.form.setValue({ username: 'u', password: 'p' });

    component.submit();

    expect(router.navigateByUrl).toHaveBeenCalledWith('/welcome');
  });

  it('shows invalid credentials error on 401', () => {
    vi.mocked(authService.login).mockReturnValue(throwError(() => ({ status: 401 })));
    component.form.setValue({ username: 'u', password: 'bad' });

    component.submit();

    expect(component.errorMessage()).toBe('Invalid username or password');
  });
});
