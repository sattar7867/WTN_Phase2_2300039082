import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-student-reactive-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <form [formGroup]="form" (ngSubmit)="submit()" style="display:grid;gap:8px;max-width:420px;">
      <h2>Student Registration (Reactive Form)</h2>
      <input formControlName="name" placeholder="Student Name" />
      <small *ngIf="form.get('name')?.invalid && form.get('name')?.touched">Name required (min 2 chars)</small>

      <input formControlName="email" placeholder="Email" />
      <small *ngIf="form.get('email')?.invalid && form.get('email')?.touched">Enter a valid email</small>

      <input formControlName="rollNo" placeholder="Roll Number (10 digits)" />
      <small *ngIf="form.get('rollNo')?.invalid && form.get('rollNo')?.touched">Must be 10 digits</small>

      <input type="number" formControlName="marks" placeholder="Marks (0 - 100)" />
      <small *ngIf="form.get('marks')?.invalid && form.get('marks')?.touched">Marks must be 0 to 100</small>

      <button type="submit" [disabled]="form.invalid">Submit Student</button>
    </form>
  `
})
export class StudentReactiveFormComponent {
  private fb = inject(FormBuilder);
  form = this.fb.group({
    name: ['', [Validators.required, Validators.minLength(2)]],
    email: ['', [Validators.required, Validators.email]],
    rollNo: ['', [Validators.required, Validators.pattern(/^[0-9]{10}$/)]],
    marks: [0, [Validators.required, Validators.min(0), Validators.max(100)]]
  });

  submit(): void {
    if (this.form.valid) {
      console.log('Submitting student payload to Spring Boot API:', this.form.value);
    }
  }
}
