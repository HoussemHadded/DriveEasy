import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from '../api.service';

@Component({ standalone:true, imports:[CommonModule], template:`
<div class="page-head"><div><h1>Tableau de bord</h1><p>Vue générale de votre flotte</p></div><button class="btn secondary" (click)="refresh()">Actualiser</button></div>
<p class="error" *ngIf="error">{{error}}</p>
<div class="grid grid-4">
  <div class="card stat">Véhicules disponibles<strong>{{available}}</strong></div>
  <div class="card stat">Véhicules loués<strong>{{rented}}</strong></div>
  <div class="card stat">Locations actives<strong>{{active}}</strong></div>
  <div class="card stat">Chiffre d'affaires<strong>{{revenue}} TND</strong></div>
</div>
<div class="grid grid-3" style="margin-top:16px">
  <div class="card"><h3>Occupation</h3><strong>{{occupancy}}%</strong></div>
  <div class="card"><h3>Véhicule populaire</h3><strong>#{{mostRented || '—'}}</strong></div>
  <div class="card"><h3>Maintenance</h3><strong>{{maintenance}}</strong></div>
</div>
<div class="grid grid-4" style="margin-top:16px">
  <div class="card stat">Total véhicules<strong>{{totalVehicles}}</strong></div>
  <div class="card stat">Clients<strong>{{totalClients}}</strong></div>
  <div class="card stat">Réservations<strong>{{reservations}}</strong></div>
  <div class="card stat">Terminées<strong>{{completed}}</strong></div>
</div>
<div class="grid grid-3" style="margin-top:16px">
  <div class="card stat">Annulées<strong>{{cancelled}}</strong></div>
  <div class="card stat">Pénalités<strong>{{penalties}} TND</strong></div>
  <div class="card stat">Occupation<strong>{{occupancy}}%</strong></div>
</div>`})
export class DashboardComponent implements OnInit {
  api=inject(ApiService); available=0;rented=0;maintenance=0;active=0;revenue='0';occupancy=0;mostRented:any=null;totalVehicles=0;totalClients=0;reservations=0;completed=0;cancelled=0;penalties='0';error='';
  ngOnInit(){this.refresh();}
  refresh(){
    this.error='';
    this.api.vehicles().subscribe({next:v=>{this.totalVehicles=v.length;this.available=v.filter(x=>x.statut==='DISPONIBLE').length;this.rented=v.filter(x=>x.statut==='LOUE').length;this.maintenance=v.filter(x=>x.statut==='MAINTENANCE').length;this.occupancy=v.length?Math.round(this.rented/v.length*100):0},error:e=>this.error=e.error?.message||'Véhicules indisponibles'});
    this.api.clients().subscribe({next:c=>this.totalClients=c.length,error:e=>this.error=e.error?.message||'Clients indisponibles'});
    this.api.statistics().subscribe({next:s=>{this.revenue=Number(s.revenue??0).toFixed(3);this.active=s.activeRentals??0;this.reservations=s.reservations??0;this.completed=s.completedRentals??0;this.cancelled=s.cancelledRentals??0;this.penalties=Number(s.penalties??0).toFixed(3);this.mostRented=s.mostRentedVehicleId},error:e=>this.error=e.error?.message||'Statistiques indisponibles'});
  }
}
