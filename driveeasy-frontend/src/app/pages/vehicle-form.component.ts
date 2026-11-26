import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '../api.service';
@Component({standalone:true,imports:[CommonModule,ReactiveFormsModule],template:`
<div class="page-head"><div><h1>{{id?'Modifier':'Ajouter'}} un véhicule</h1><p>Informations techniques et tarifaires</p></div></div>
<form class="card" [formGroup]="form" (ngSubmit)="save()" style="max-width760px">
<div class="grid grid-3"><label>Immatriculation<input formControlName="immatriculation"></label><label>Marque<input formControlName="marque"></label><label>Modèle<input formControlName="modele"></label><label>Année<input type="number" formControlName="annee"></label><label>Couleur<input formControlName="couleur"></label><label>Carburant<select formControlName="carburant"><option>ESSENCE</option><option>DIESEL</option><option>HYBRIDE</option><option>ELECTRIQUE</option></select></label><label>Boîte<select formControlName="boite"><option>MANUELLE</option><option>AUTOMATIQUE</option></select></label><label>Places<input type="number" formControlName="nbPlaces"></label><label>Kilométrage<input type="number" formControlName="kilometrage"></label><label>Prix journalier<input type="number" formControlName="prixJournalier"></label><label>Statut<select formControlName="statut"><option>DISPONIBLE</option><option>LOUE</option><option>MAINTENANCE</option></select></label><label>Image URL<input formControlName="imageUrl"></label></div>
<p class="error" *ngIf="error">{{error}}</p><button class="btn" [disabled]="form.invalid" style="margin-top:16px">Enregistrer</button></form>`})
export class VehicleFormComponent implements OnInit {fb=inject(FormBuilder);api=inject(ApiService);route=inject(ActivatedRoute);router=inject(Router);id=this.route.snapshot.paramMap.get('id');error='';
form=this.fb.nonNullable.group({immatriculation:['',Validators.required],marque:['',Validators.required],modele:['',Validators.required],annee:[2026,[Validators.required,Validators.min(1900)]],couleur:['',Validators.required],carburant:['ESSENCE',Validators.required],boite:['MANUELLE',Validators.required],nbPlaces:[5,[Validators.required,Validators.min(1)]],kilometrage:[0,[Validators.min(0)]],prixJournalier:[75,[Validators.required,Validators.min(0.01)]],statut:['DISPONIBLE',Validators.required],imageUrl:['']});
ngOnInit(){if(this.id)this.api.vehicle(this.id).subscribe(v=>this.form.patchValue(v));}
save(){const value=this.form.getRawValue();const req=this.id?this.api.updateVehicle(this.id,value):this.api.createVehicle(value);req.subscribe({next:()=>this.router.navigate(['/vehicules']),error:e=>this.error=e.error?.message||'Données invalides'});}
}
