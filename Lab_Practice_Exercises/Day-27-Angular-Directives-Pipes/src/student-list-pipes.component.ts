import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-student-list-pipes',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div>
      <h2>Students (Filter &amp; Pipes)</h2>
      <select [(ngModel)]="selectedDept">
        <option value="">All</option>
        <option value="CSE">CSE</option>
        <option value="ECE">ECE</option>
      </select>

      @if (filteredStudents.length === 0) {
        <p>No students found.</p>
      } @else {
        <ul>
          @for (s of filteredStudents; track s.id) {
            <li [ngClass]="{ 'high-score': s.marks >= 90 }" [ngStyle]="{ color: s.marks >= 40 ? 'green' : 'red' }">
              {{ s.name | uppercase }} ({{ s.email | lowercase }}) — {{ s.marks | number:'1.1-1' }} |
              Fee: {{ s.fee | currency:'INR' }} | Joined: {{ s.joined | date:'mediumDate' }}
              @switch (s.department) {
                @case ('CSE') { <strong>[Computing]</strong> }
                @default { <span>[Engineering]</span> }
              }
            </li>
          }
        </ul>
      }

      <h3>Traditional directives</h3>
      <p *ngIf="filteredStudents.length === 0; else list">No students found.</p>
      <ng-template #list>
        <ul>
          <li *ngFor="let s of filteredStudents" [ngSwitch]="s.department">
            {{ s.name }}
            <strong *ngSwitchCase="'CSE'">[Computing]</strong>
            <span *ngSwitchDefault>[Engineering]</span>
          </li>
        </ul>
      </ng-template>
    </div>
  `
})
export class StudentListPipesComponent {
  selectedDept = '';
  students = [
    { id: 1, name: 'Sattar Khan', email: 'SATTAR@KLU.EDU', department: 'CSE', marks: 92.5, fee: 45000, joined: new Date(2026, 0, 15) },
    { id: 2, name: 'Aarav Sharma', email: 'AARAV@KLU.EDU', department: 'ECE', marks: 81.0, fee: 42000, joined: new Date(2026, 1, 10) }
  ];

  get filteredStudents() {
    return this.selectedDept
      ? this.students.filter((s) => s.department === this.selectedDept)
      : this.students;
  }
}
