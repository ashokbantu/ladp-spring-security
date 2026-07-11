import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { authGuard } from './auth.guard';
import { AuthService } from '../services/auth.service';
import { vi } from 'vitest';

describe('authGuard', () => {
  it('allows when authenticated', () => {
    const authService = { isAuthenticated: () => true } as unknown as AuthService;
    const router = { createUrlTree: vi.fn() } as unknown as Router;

    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: authService },
        { provide: Router, useValue: router }
      ]
    });

    const result = TestBed.runInInjectionContext(() => authGuard({} as never, {} as never));
    expect(result).toBe(true);
  });

  it('redirects when unauthenticated', () => {
    const authService = { isAuthenticated: () => false } as unknown as AuthService;
    const tree = {} as never;
    const router = { createUrlTree: vi.fn().mockReturnValue(tree) } as unknown as Router;

    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: authService },
        { provide: Router, useValue: router }
      ]
    });

    const result = TestBed.runInInjectionContext(() => authGuard({} as never, {} as never));
    expect(result).toBe(tree);
  });
});
