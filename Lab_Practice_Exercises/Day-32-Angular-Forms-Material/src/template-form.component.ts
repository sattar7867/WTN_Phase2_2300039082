import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-template-form',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Quick Enquiry (Template-driven Form)</h2>
    <form #f="ngForm" (ngSubmit)="sent = name" style="display:grid;gap:8px;max-width:420px">
      <input name="name" [(ngModel)]="name" #n="ngModel" required minlength="2" placeholder="Your name" />
      @if (n.invalid && n.touched) { <small>Name required (min 2 chars)</small> }
      <button type="submit" [disabled]="f.invalid">Send enquiry</button>
    </form>
    @if (sent) { <p>Enquiry received from {{ sent }}.</p> }
  `
})
export class TemplateFormComponent {
  name = '';
  sent = '';
}
