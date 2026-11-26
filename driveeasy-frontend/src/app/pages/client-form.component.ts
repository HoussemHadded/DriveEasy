import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '../api.service';

@Component({standalone:true,imports:[CommonModule,ReactiveFormsModule],template:`
<div class="page-head"><h1>{{id?'Modifier':'Ajouter'}} un client</h1></div>
<form class="card" [formGroup]="form" (ngSubmit)="save()" style="max-width760px">
<div class="grid grid-3">
<label>CIN<input formControlName="cin"></label><label>Nom<input formControlName="nom"></label><label>Prénom<input formControlName="prenom"></label>
<label>Date de naissance<input type="date" formControlName="dateNaissance"></label><label>Email<input type="email" formControlName="email"></label><label>Téléphone<input formControlName="telephone"></label>
<label>Adresse<input formControlName="adresse"></label><label>Numéro de permis<input formControlName="numeroPermis"></label><label>Expiration du permis<input type="date" formControlName="dateExpirationPermis"></label>
</div><p class="error" *ngIf="error">{{error}}</p><button class="btn" [disabled]="form.invalid" style="margin-top:16px">Enregistrer</button></form>`})
export class ClientFormComponent implements OnInit {
  fb=inject(FormBuilder);api=inject(ApiService);route=inject(ActivatedRoute);router=inject(Router);
  id=this.route.snapshot.paramMap.get('id');error='';
  form=this.fb.nonNullable.group({
    cin:['',[Validators.required,Validators.minLength(4)]],nom:['',Validators.required],prenom:['',Validators.required],
    dateNaissance:['',Validators.required],email:['',[Validators.required,Validators.email]],telephone:['',[Validators.required,Validators.pattern(/^[0-9+() .-]{6,20}$/)]],
    adresse:['',Validators.required],numeroPermis:['',Validators.required],dateExpirationPermis:['',Validators.required],
    categorieClient:['STANDARD']
  });
  ngOnInit(){if(this.id)this.api.client(this.id).subscribe({next:c=>this.form.patchValue(c),error:e=>this.error=e.error?.message||'Client introuvable'});}
  save(){const value=this.form.getRawValue();const req=this.id?this.api.updateClient(this.id,value):this.api.createClient(value);req.subscribe({next:()=>this.router.navigate(['/clients']),error:e=>this.error=e.error?.message||'Données invalides'});}
}
