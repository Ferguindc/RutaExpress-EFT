import { Component, inject } from '@angular/core';
import { AsyncPipe } from '@angular/common';
import { catchError, of } from 'rxjs';
import { ApiService } from '../../services/api.service';

@Component({
  standalone: true,
  imports: [AsyncPipe],
  template: `
    <h2>Pedidos</h2>
    @if (error) {
      <p role="alert">{{ error }}</p>
    } @else if (rows$ | async; as rows) {
      <table>
        <thead><tr><th>Seguimiento</th><th>Destino</th><th>Estado</th></tr></thead>
        <tbody>
          @for (row of rows; track row.id) {
            <tr><td>{{ row.codigoSeguimiento }}</td><td>{{ row.direccionDestino }}</td><td>{{ row.estado }}</td></tr>
          } @empty {
            <tr><td colspan="3">Sin registros.</td></tr>
          }
        </tbody>
      </table>
    } @else {
      <p>Cargando…</p>
    }
  `
})
export class PedidosComponent {
  error = '';
  readonly rows$ = inject(ApiService).obtenerShipments().pipe(
    catchError(() => {
      this.error = 'No se pudieron cargar los datos.';
      return of([]);
    })
  );
}
