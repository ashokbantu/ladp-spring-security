import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { WelcomeComponent } from './welcome.component';
import { AuthService } from '../../services/auth.service';

describe('WelcomeComponent', () => {
  let fixture: ComponentFixture<WelcomeComponent>;
  let component: WelcomeComponent;
  let httpMock: HttpTestingController;
  const authService = {
    logout: vi.fn(() => of(void 0)),
    clearSession: vi.fn()
  } as unknown as AuthService;
  const router = { navigateByUrl: vi.fn() } as unknown as Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WelcomeComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: authService },
        { provide: Router, useValue: router }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(WelcomeComponent);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('loads welcome data on init', () => {
    fixture.detectChanges();

    const req = httpMock.expectOne('/api/welcome');
    req.flush({ username: 'u', roles: ['ROLE_USER'], message: 'Welcome' });

    expect(component.data()?.username).toBe('u');
  });

  it('logs out and redirects', () => {
    component.logout();
    expect(authService.clearSession).toHaveBeenCalled();
    expect(router.navigateByUrl).toHaveBeenCalledWith('/login');
  });
});
