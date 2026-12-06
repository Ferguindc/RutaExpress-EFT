import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { MsalService } from '@azure/msal-angular';
import { of } from 'rxjs';
import { App } from './app';
import { AuthService } from './services/auth.service';

it('inicializa MSAL y muestra la vista del router', async () => {
  const initialize = vi.fn().mockResolvedValue(undefined);
  TestBed.configureTestingModule({
    imports: [App],
    providers: [
      provideRouter([]),
      { provide: AuthService, useValue: { isLoggedIn: () => false } },
      { provide: MsalService, useValue: { instance: { initialize }, handleRedirectObservable: () => of(null) } }
    ]
  });
  const fixture = TestBed.createComponent(App);
  fixture.detectChanges();
  await fixture.whenStable();
  expect(initialize).toHaveBeenCalledOnce();
  expect(fixture.nativeElement.querySelector('router-outlet')).toBeTruthy();
});
