import { Component, inject } from '@angular/core';
import { Student, StudentService } from './student.service';

@Component({
  selector: 'app-root',
  standalone: true,
  template: `
    <h2>Student Service (Dependency Injection)</h2>
    <button (click)="add()">Add student</button>
    <ul>
      @for (s of students; track s.id) {
        <li>
          {{ s.id }} - {{ s.name }} ({{ s.department }}), marks {{ s.marks }}
          <button (click)="raise(s)">+1 mark</button>
          <button (click)="remove(s.id)">Delete</button>
        </li>
      } @empty { <li>No students.</li> }
    </ul>
  `
})
export class AppComponent {
  private service = inject(StudentService);
  students = this.service.getStudents();

  add(): void {
    const id = Math.max(100, ...this.students.map((s) => s.id)) + 1;
    this.service.addStudent({ id, name: `Student ${id}`, department: 'IT', email: `s${id}@klu.edu`, marks: 75 });
    this.refresh();
  }
  raise(s: Student): void {
    this.service.updateStudent(s.id, { marks: Math.min(100, s.marks + 1) });
    this.refresh();
  }
  remove(id: number): void {
    this.service.deleteStudent(id);
    this.refresh();
  }
  private refresh(): void { this.students = this.service.getStudents(); }
}
