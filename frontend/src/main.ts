import { Component, signal } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';

interface Beneficiary { id: string; name: string; firstName: string; rib: string; }
interface Transfer { id: string; beneficiaryId: string; amount: number; status: string; }

@Component({
  selector: 'bank-app',
  imports: [FormsModule],
  template: `
    <main>
      <h1>Virements bancaires</h1>
      <button type="button" (click)="refresh()">Actualiser les listes</button>
      <p role="status">{{ notice() }}</p>
      <section>
        <h2>Bénéficiaires</h2>
        <form (ngSubmit)="createBeneficiary()">
          <label>Nom <input name="name" [(ngModel)]="beneficiary.name" required></label>
          <label>Prénom <input name="firstName" [(ngModel)]="beneficiary.firstName" required></label>
          <label>RIB <input name="rib" [(ngModel)]="beneficiary.rib" pattern="[0-9]{24}" required></label>
          <label>Type <select name="kind" [(ngModel)]="beneficiary.type"><option value="PHYSICAL">Physique</option><option value="LEGAL">Morale</option></select></label>
          <button>Ajouter</button>
        </form>
        <ul>@for (entry of beneficiaries(); track entry.id) { <li>{{ entry.firstName }} {{ entry.name }} · {{ entry.rib }}</li> }</ul>
      </section>
      <section>
        <h2>Virements</h2>
        <form (ngSubmit)="createTransfer()">
          <label>Bénéficiaire <select name="beneficiaryId" [(ngModel)]="transfer.beneficiaryId" required>
            <option value="">Choisir</option>
            @for (entry of beneficiaries(); track entry.id) { <option [value]="entry.id">{{ entry.firstName }} {{ entry.name }}</option> }
          </select></label>
          <label>RIB débité <input name="sourceRib" [(ngModel)]="transfer.sourceRib" required></label>
          <label>Montant (DH) <input type="number" min="100.01" step="0.01" name="amount" [(ngModel)]="transfer.amount" required></label>
          <label>Description <input name="description" [(ngModel)]="transfer.description"></label>
          <label>Date <input type="date" name="date" [(ngModel)]="transfer.date" required></label>
          <label>Type <select name="type" [(ngModel)]="transfer.type"><option value="NORMAL">Normal</option><option value="INSTANT">Instantané</option></select></label>
          <button>Créer</button>
        </form>
        <ul>@for (entry of transfers(); track entry.id) {
          <li>{{ entry.amount }} DH · {{ entry.status }}
          @if (entry.status === 'PENDING') {
            <button (click)="update(entry.id, 'EXECUTED')">Exécuter</button>
            <button (click)="update(entry.id, 'REJECTED')">Rejeter</button>
            <button (click)="update(entry.id, 'CANCELED')">Annuler</button>
          }</li>
        }</ul>
      </section>
      <section>
        <h2>Assistant</h2>
        <form (ngSubmit)="chat()"><label>Question <input name="message" [(ngModel)]="message" required></label><button>Envoyer</button></form>
        <pre aria-live="polite">{{ answer() }}</pre>
      </section>
    </main>
  `
})
class BankApp {
  readonly beneficiaries = signal<Beneficiary[]>([]);
  readonly transfers = signal<Transfer[]>([]);
  readonly notice = signal('');
  readonly answer = signal('');
  beneficiary = { name: '', firstName: '', rib: '', type: 'PHYSICAL' };
  transfer = { beneficiaryId: '', sourceRib: '', amount: 101, description: '', date: '', type: 'NORMAL' };
  message = '';

  constructor() { void this.refresh(); }

  async refresh() {
    await this.run(async () => {
      const [beneficiaries, transfers] = await Promise.all([
        this.request('/api/beneficiaries'), this.request('/api/transfers')
      ]);
      this.beneficiaries.set(beneficiaries);
      this.transfers.set(transfers);
      this.notice.set('Listes actualisées.');
    });
  }

  createBeneficiary() { return this.submit('/api/beneficiaries', 'POST', this.beneficiary); }
  createTransfer() { return this.submit('/api/transfers', 'POST', this.transfer); }
  update(id: string, status: string) { return this.submit('/api/transfers/' + id + '/status', 'PATCH', { status }); }

  private submit(path: string, method: string, body: object) {
    return this.run(async () => {
      await this.request(path, method, body);
      this.notice.set('Commande acceptée. Actualise après la mise à jour de la projection.');
    });
  }

  chat() {
    return this.run(async () => {
      const result = await this.request('/api/chat', 'POST', { message: this.message });
      this.answer.set(result.answer);
    });
  }

  private async run(action: () => Promise<void>) {
    try { await action(); }
    catch (error) { this.notice.set(error instanceof Error ? error.message : 'Erreur réseau'); }
  }

  private async request(path: string, method = 'GET', body?: object) {
    const response = await fetch(path, { method, ...(body && {
      headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
    }) });
    if (!response.ok) throw new Error('Erreur HTTP ' + response.status + ' sur ' + path);
    const text = await response.text();
    return text ? JSON.parse(text) : undefined;
  }
}

void bootstrapApplication(BankApp);
