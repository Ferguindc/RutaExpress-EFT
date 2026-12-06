import { TestBed } from '@angular/core/testing';
import { HomeComponent } from './home';
import { AuthService } from '../../services/auth.service';
import { ApiService } from '../../services/api.service';

describe('HomeComponent', () => {
  it('inicia el login cuando se pulsa el botón', () => {
    const login = vi.fn();
    TestBed.configureTestingModule({
      imports: [HomeComponent],
      providers: [
        { provide: AuthService, useValue: { currentAccount: () => null, login } },
        { provide: ApiService, useValue: {} },
      ]
    });
    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();
    fixture.nativeElement.querySelector('button').click();
    expect(login).toHaveBeenCalledOnce();
  });
});
