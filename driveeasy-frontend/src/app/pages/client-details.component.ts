import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { ApiService } from '../api.service';
@Component({standalone:true,imports:[CommonModule],template:`
<div class="page-head"><h1>Détails client</h1></div><p class="error" *ngIf="error">{{error}}</p>
<div class="grid grid-3" *ngIf="client"><div class="card"><h2>{{client.prenom}} {{client.nom}}</h2><p>CIN : {{client.cin}}</p><p>Email : {{client.email}}</p><p>Téléphone : {{client.telephone}}</p></div><div class="card"><h3>Permis</h3><p>{{client.numeroPermis}}</p><p>Expire le {{client.dateExpirationPermis}}</p></div><div class="card"><h3>Éligibilité</h3><p><span class="badge" [ngClass]="client.categorieClient">{{client.categorieClient}}</span></p><strong>{{eligibility?.reason}}</strong></div></div>`})
export class ClientDetailsComponent implements OnInit {api=inject(ApiService);route=inject(ActivatedRoute);client:any;eligibility:any;error='';ngOnInit(){const id=this.route.snapshot.paramMap.get('id')!;this.api.client(id).subscribe({next:v=>this.client=v,error:e=>this.error=e.error?.message||'Client introuvable'});this.api.eligibility(Number(id)).subscribe(v=>this.eligibility=v);}}
