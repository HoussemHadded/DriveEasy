import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../api.service';
@Component({standalone:true,imports:[CommonModule,FormsModule,RouterLink],template:`
<div class="page-head"><div><h1>Clients</h1><p>Gestion des profils et catégories</p></div><a class="btn" routerLink="/clients/new">Ajouter un client</a></div>
<div class="filters"><input [(ngModel)]="search" (input)="load()" placeholder="Nom, CIN ou email"></div>
<p class="error" *ngIf="error">{{error}}</p>
<div class="card"><table><thead><tr><th>Client</th><th>CIN</th><th>Email</th><th>Permis</th><th>Catégorie</th><th></th></tr></thead><tbody><tr *ngFor="let c of clients"><td>{{c.prenom}} {{c.nom}}</td><td>{{c.cin}}</td><td>{{c.email}}</td><td>{{c.numeroPermis}}</td><td><span class="badge" [ngClass]="c.categorieClient">{{c.categorieClient}}</span></td><td><div class="actions"><a class="btn secondary" [routerLink]="['/clients',c.id]">Détails</a><a class="btn secondary" [routerLink]="['/clients',c.id,'edit']">Modifier</a><button class="btn danger" (click)="remove(c)">Supprimer</button></div></td></tr></tbody></table><div class="empty" *ngIf="!clients.length">Aucun client trouvé.</div></div>`})
export class ClientsComponent implements OnInit {api=inject(ApiService);clients:any[]=[];search='';error='';ngOnInit(){this.load()}load(){this.api.clients({name:this.search,cin:this.search,email:this.search}).subscribe({next:v=>this.clients=v,error:e=>this.error=e.error?.message||'Erreur clients'});}
remove(client:any){if(!confirm(`Supprimer ${client.prenom} ${client.nom} ?`))return;this.api.deleteClient(client.id).subscribe({next:()=>this.load(),error:e=>this.error=e.error?.message||'Suppression impossible'});}
}
