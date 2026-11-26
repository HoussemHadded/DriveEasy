import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '../api.service';
@Component({standalone:true,imports:[CommonModule,ReactiveFormsModule],template:`
<div class="page-head"><h1>Retour du véhicule</h1></div><form class="card" [formGroup]="form" (ngSubmit)="save()" style="max-width500px"><label>Kilométrage retour<input type="number" formControlName="kmRetour"></label><label>Date effective<input type="date" formControlName="dateRetourEffectif"></label><p class="error" *ngIf="error">{{error}}</p><button class="btn" [disabled]="form.invalid" style="margin-top:12px">Enregistrer le retour</button></form>
<div class="card" *ngIf="summary" style="max-width500px;margin-top16px"><h2>Résumé</h2><p>Pénalité : {{summary.penalite}} TND</p><p>Total : {{summary.montantTotal}} TND</p><p *ngIf="!summary.loyaltySynchronized" class="error">Le retour est enregistré, mais la fidélité du client doit être réconciliée depuis la liste des locations.</p><p *ngIf="summary.loyaltySynchronized">Fidélité client synchronisée.</p><button class="btn secondary" (click)="print()">Imprimer</button></div>`})
export class ReturnComponent implements OnInit {fb=inject(FormBuilder);api=inject(ApiService);route=inject(ActivatedRoute);router=inject(Router);form=this.fb.nonNullable.group({kmRetour:[0,[Validators.required,Validators.min(0)]],dateRetourEffectif:[new Date().toISOString().slice(0,10),Validators.required]});summary:any;error='';ngOnInit(){}
save(){const id=Number(this.route.snapshot.paramMap.get('id'));const v=this.form.getRawValue();this.api.returnRental(id,v.kmRetour,v.dateRetourEffectif).subscribe({next:r=>{this.summary=r},error:e=>this.error=e.error?.message||'Erreur retour'});}
print(){window.print();}
}
