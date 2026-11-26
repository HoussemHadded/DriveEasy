import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../api.service';
@Component({standalone:true,imports:[CommonModule,FormsModule,RouterLink],template:`
<div class="page-head"><div><h1>Locations</h1><p>Suivi des réservations et retours</p></div><a class="btn" routerLink="/locations/new">Nouvelle location</a></div>
<div class="filters"><select [(ngModel)]="status" (change)="load()"><option value="">Tous statuts</option><option>RESERVEE</option><option>EN_COURS</option><option>TERMINEE</option><option>ANNULEE</option></select></div><p class="error" *ngIf="error">{{error}}</p><p *ngIf="success">{{success}}</p>
<div class="card"><table><thead><tr><th>Référence</th><th>Client</th><th>Véhicule</th><th>Période</th><th>Statut</th><th>Actions</th></tr></thead><tbody><tr *ngFor="let r of rentals"><td>#{{r.id}}</td><td>#{{r.clientId}}</td><td>#{{r.vehiculeId}}</td><td>{{r.dateDebut}} → {{r.dateFinPrevue}}</td><td><span class="badge">{{r.statut}}</span></td><td><div class="actions"><button *ngIf="r.statut==='RESERVEE'" class="btn success" (click)="start(r)">Départ</button><button *ngIf="r.statut==='EN_COURS'" class="btn" [routerLink]="['/locations',r.id,'retour']">Retour</button><button *ngIf="r.statut==='RESERVEE'" class="btn danger" (click)="cancel(r)">Annuler</button><button *ngIf="r.statut==='TERMINEE'&&!r.loyaltySynchronized" class="btn secondary" (click)="reconcile(r)">Réaligner fidélité</button></div></td></tr></tbody></table></div>`})
export class RentalsComponent implements OnInit {api=inject(ApiService);rentals:any[]=[];status='';error='';success='';ngOnInit(){this.load()}load(){this.api.rentals({statut:this.status}).subscribe({next:v=>this.rentals=v,error:e=>this.error=e.error?.message||'Erreur locations'});}
start(r:any){const raw=window.prompt('Kilométrage réel au départ');if(raw===null)return;const km=Number(raw);if(!Number.isFinite(km)||km<0){this.error='Le kilométrage de départ doit être positif.';return;}if(!confirm(`Confirmer le départ avec ${km} km ?`))return;this.api.startRental(r.id,km).subscribe({next:()=>{this.success='Départ enregistré.';this.load()},error:e=>this.error=e.error?.message||'Erreur départ'});}
cancel(r:any){if(!confirm('Confirmer l’annulation de cette réservation ?'))return;this.api.cancelRental(r.id).subscribe({next:()=>{this.success='Réservation annulée.';this.load()},error:e=>this.error=e.error?.message||'Erreur annulation'});}
reconcile(r:any){this.api.reconcileLoyalty(r.id).subscribe({next:()=>{this.success='Fidélité synchronisée.';this.load()},error:e=>this.error=e.error?.message||'Synchronisation fidélité impossible'});}
}
