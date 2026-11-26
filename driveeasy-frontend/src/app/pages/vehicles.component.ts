import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../api.service';
@Component({standalone:true,imports:[CommonModule,FormsModule,RouterLink],template:`
<div class="page-head"><div><h1>Catalogue véhicules</h1><p>Gérez la flotte disponible</p></div><a class="btn" routerLink="/vehicules/new">Ajouter un véhicule</a></div>
<div class="filters"><select [(ngModel)]="fuel" (change)="load()"><option value="">Tous carburants</option><option>ESSENCE</option><option>DIESEL</option><option>HYBRIDE</option><option>ELECTRIQUE</option></select><input type="number" [(ngModel)]="price" placeholder="Prix maximum" (change)="load()"></div>
<p class="error" *ngIf="error">{{error}}</p><p *ngIf="success">{{success}}</p><div class="grid grid-3" *ngIf="vehicles.length"><article class="card vehicle-card" *ngFor="let v of vehicles"><img [src]="v.imageUrl || 'https://images.unsplash.com/photo-1494976388531-d1058494cdd8'" [alt]="v.marque"><h3>{{v.marque}} {{v.modele}}</h3><p>{{v.immatriculation}} · {{v.annee}}</p><p><span class="badge">{{v.statut}}</span> <strong>{{v.prixJournalier}} TND/j</strong></p><div class="actions"><a class="btn secondary" [routerLink]="['/vehicules',v.id,'edit']">Modifier</a><button class="btn danger" (click)="remove(v)">Supprimer</button></div></article></div><div class="empty" *ngIf="!vehicles.length&&!error">Aucun véhicule trouvé.</div>`})
export class VehiclesComponent implements OnInit {
  api=inject(ApiService); vehicles:any[]=[];fuel='';price='';error='';success='';
  ngOnInit(){this.load();}
  load(){this.api.vehicles({carburant:this.fuel,prixMax:this.price}).subscribe({next:v=>this.vehicles=v,error:e=>this.error=e.error?.message||'Impossible de charger les véhicules'});}
  remove(vehicle:any){
    if(!confirm(`Supprimer le véhicule ${vehicle.immatriculation} ?`)) return;
    this.api.deleteVehicle(vehicle.id).subscribe({next:()=>{this.success='Véhicule supprimé.';this.load()},error:e=>this.error=e.error?.message||'Suppression impossible'});}
}
