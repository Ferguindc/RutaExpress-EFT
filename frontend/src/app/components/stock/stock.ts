import { Component, inject } from '@angular/core';
import { AsyncPipe } from '@angular/common';
import { catchError, of } from 'rxjs';
import { ApiService } from '../../services/api.service';

@Component({
  standalone: true,
  imports: [AsyncPipe],
  template: `
    <h2>Capacidad de despacho</h2>
    @if (error) {
      <p role="alert">{{ error }}</p>
    } @else if (rows$ | async; as rows) {
      <table>
        <thead><tr><th>Servicio</th><th>Cupos disponibles</th></tr></thead>
        <tbody>
          @for (row of rows; track row.id) {
            <tr><td>{{ row.nombre }}</td><td>{{ row.capacidadDisponible }}</td></tr>
          } @empty {
            <tr><td colspan="2">Sin registros.</td></tr>
          }
        </tbody>
      </table>
    } @else {
      <p>Cargando…</p>
    }
  `
})
export class StockComponent {
  error = '';
  readonly rows$ = inject(ApiService).getCatalogo().pipe(
    catchError(() => {
      this.error = 'No se pudieron cargar los datos.';
      return of([]);
    })
  );
}
