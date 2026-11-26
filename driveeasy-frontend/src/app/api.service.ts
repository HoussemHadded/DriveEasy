import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  readonly base = 'http://localhost:8080/api';

  vehicles(params?: Record<string, string>) {
    let httpParams = new HttpParams();
    Object.entries(params ?? {}).forEach(([key, value]) => {
      if (value) httpParams = httpParams.set(key, value);
    });
    return this.http.get<any[]>(`${this.base}/vehicules`, { params: httpParams });
  }
  vehicle(id: string) { return this.http.get<any>(`${this.base}/vehicules/${id}`); }
  createVehicle(value: any) { return this.http.post<any>(`${this.base}/vehicules`, value); }
  updateVehicle(id: string, value: any) { return this.http.put<any>(`${this.base}/vehicules/${id}`, value); }
  deleteVehicle(id: string) { return this.http.delete<void>(`${this.base}/vehicules/${id}`); }
  availableVehicles(dateDebut: string, dateFin: string) {
    return this.http.get<any[]>(`${this.base}/vehicules/disponibles?dateDebut=${dateDebut}&dateFin=${dateFin}`);
  }

  clients(params?: Record<string, string>) {
    let httpParams = new HttpParams();
    Object.entries(params ?? {}).forEach(([key, value]) => { if (value) httpParams = httpParams.set(key, value); });
    return this.http.get<any[]>(`${this.base}/clients`, { params: httpParams });
  }
  client(id: string) { return this.http.get<any>(`${this.base}/clients/${id}`); }
  createClient(value: any) { return this.http.post<any>(`${this.base}/clients`, value); }
  updateClient(id: string, value: any) { return this.http.put<any>(`${this.base}/clients/${id}`, value); }
  deleteClient(id: string) { return this.http.delete<void>(`${this.base}/clients/${id}`); }
  eligibility(id: number) { return this.http.get<any>(`${this.base}/clients/${id}/eligibilite`); }

  rentals(params?: Record<string, string>) {
    let httpParams = new HttpParams();
    Object.entries(params ?? {}).forEach(([key, value]) => { if (value) httpParams = httpParams.set(key, value); });
    return this.http.get<any[]>(`${this.base}/locations`, { params: httpParams });
  }
  rental(id: string) { return this.http.get<any>(`${this.base}/locations/${id}`); }
  simulate(value: any) { return this.http.post<any>(`${this.base}/locations/simulation`, value); }
  createRental(value: any) { return this.http.post<any>(`${this.base}/locations`, value); }
  startRental(id: number, kmDepart: number) { return this.http.patch<any>(`${this.base}/locations/${id}/depart`, { kmDepart }); }
  returnRental(id: number, kmRetour: number, dateRetourEffectif: string) {
    return this.http.patch<any>(`${this.base}/locations/${id}/retour`, { kmRetour, dateRetourEffectif });
  }
  cancelRental(id: number) { return this.http.patch<any>(`${this.base}/locations/${id}/annulation`, {}); }
  reconcileLoyalty(id: number) { return this.http.post<any>(`${this.base}/locations/${id}/loyalty/reconciliation`, {}); }
  statistics() { return this.http.get<any>(`${this.base}/locations/statistiques`); }
}
