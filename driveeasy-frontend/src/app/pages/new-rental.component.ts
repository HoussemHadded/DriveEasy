import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../api.service';
@Component({standalone:true,imports:[CommonModule,ReactiveFormsModule],template:`
<div class="page-head"><h1>Nouvelle location</h1></div><div class="stepper"><div [class.active]="step===1">1. Client et période</div><div [class.active]="step===2">2. Véhicule</div><div [class.active]="step===3">3. Confirmation</div></div>
<form class="card" [formGroup]="form" (ngSubmit)="next()">
<div *ngIf="step===1" class="grid grid-3"><label>Client<select formControlName="clientId"><option [ngValue]="null">Choisir</option><option *ngFor="let c of clients" [ngValue]="c.id">{{c.prenom}} {{c.nom}}</option></select></label><label>Début<input type="date" formControlName="dateDebut"></label><label>Fin<input type="date" formControlName="dateFinPrevue"></label></div>
<div *ngIf="step===2"><div class="grid grid-3"><article class="card" *ngFor="let v of vehicles"><h3>{{v.marque}} {{v.modele}}</h3><p>{{v.prixJournalier}} TND/j</p><button type="button" class="btn" (click)="choose(v)">Sélectionner</button></article></div></div>
<div *ngIf="step===3"><h3>Simulation</h3><p>Montant estimé : <strong>{{simulation?.montantTotal}} TND</strong></p></div>
<p class="error" *ngIf="error">{{error}}</p><div class="actions" style="margin-top:16px"><button *ngIf="step===1" class="btn" type="submit" [disabled]="form.invalid">Afficher les véhicules</button><button *ngIf="step===3" class="btn" type="button" (click)="confirm()">Confirmer la réservation</button></div></form>`})
export class NewRentalComponent {fb=inject(FormBuilder);api=inject(ApiService);router=inject(Router);step=1;clients:any[]=[];vehicles:any[]=[];simulation:any;error='';
form=this.fb.nonNullable.group({clientId:[null as number|null,Validators.required],dateDebut:['',Validators.required],dateFinPrevue:['',Validators.required],vehiculeId:[null as number|null,Validators.required]});
constructor(){this.api.clients().subscribe(v=>this.clients=v);}
next(){if(this.step!==1)return;const v=this.form.getRawValue();this.api.availableVehicles(v.dateDebut,v.dateFinPrevue).subscribe({next:vs=>{this.vehicles=vs;this.step=2},error:e=>this.error=e.error?.message||'Erreur de disponibilité'});}
choose(v:any){this.form.patchValue({vehiculeId:v.id});const value=this.form.getRawValue();this.api.simulate({clientId:value.clientId,vehiculeId:value.vehiculeId,dateDebut:value.dateDebut,dateFinPrevue:value.dateFinPrevue}).subscribe({next:s=>{this.simulation=s;this.step=3},error:e=>this.error=e.error?.message||'Erreur simulation'});}
confirm(){const v=this.form.getRawValue();this.api.createRental({clientId:v.clientId,vehiculeId:v.vehiculeId,dateDebut:v.dateDebut,dateFinPrevue:v.dateFinPrevue}).subscribe({next:()=>this.router.navigate(['/locations']),error:e=>this.error=e.error?.message||'Réservation impossible'});}
}
