import { TestBed } from '@angular/core/testing';
import { LoginComponent } from './login';
import { AuthService } from '../../services/auth.service';

describe('LoginComponent', () => {
  it('inicia el login cuando se pulsa el botón', () => {
    const login = vi.fn();
    TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        { provide: AuthService, useValue: { currentAccount: () => null, login } },
      ]
    });
    const fixture = TestBed.createComponent(LoginComponent);
    fixture.detectChanges();
    fixture.nativeElement.querySelector('button').click();
    expect(login).toHaveBeenCalledOnce();
  });
});
