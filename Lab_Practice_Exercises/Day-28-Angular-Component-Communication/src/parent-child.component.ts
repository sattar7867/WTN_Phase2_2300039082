import { Component, EventEmitter, Input, Output } from '@angular/core';

export interface StudentInfo { id: number; name: string; department: string; marks: number; }

@Component({
  selector: 'app-student-card',
  standalone: true,
  template: `
    <div style="border:1px solid #cbd5e1;border-radius:8px;padding:10px;margin-bottom:8px;">
      <h4>{{ student.name }} ({{ student.department }})</h4>
      <p>ID: {{ student.id }} | Marks: {{ student.marks }}</p>
      <button (click)="selected.emit(student)">Select Student</button>
    </div>
  `
})
export class StudentCardComponent {
  @Input({ required: true }) student!: StudentInfo;
  @Output() selected = new EventEmitter<StudentInfo>();
}

@Component({
  selector: 'app-parent-students',
  standalone: true,
  imports: [StudentCardComponent],
  template: `
    <h2>Parent / Child Communication</h2>
    @if (selectedStudent) { <p>Selected: <strong>{{ selectedStudent.name }}</strong></p> }
    @for (s of students; track s.id) {
      <app-student-card [student]="s" (selected)="onSelect($event)" />
    }
  `
})
export class ParentStudentsComponent {
  students: StudentInfo[] = [
    { id: 101, name: 'Sattar Khan', department: 'CSE', marks: 92 },
    { id: 102, name: 'Priya Reddy', department: 'CSE', marks: 95 }
  ];
  selectedStudent?: StudentInfo;
  onSelect(student: StudentInfo): void { this.selectedStudent = student; }
}
