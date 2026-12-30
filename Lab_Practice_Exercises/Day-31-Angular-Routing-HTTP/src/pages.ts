import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Student, StudentApiService } from './student-api.service';

@Component({
  standalone: true,
  template: `<h3>Home</h3><p>Angular routing with a Spring Boot REST API.</p>`
})
export class HomeComponent {}

@Component({
  standalone: true,
  imports: [RouterLink],
  template: `
    <h3>Students</h3>
    @if (loading()) { <p>Loading...</p> }
    @if (error()) { <p role="alert">{{ error() }}</p> }
    <table cellpadding="6">
      <tr><th>ID</th><th>Name</th><th>Department</th><th>Marks</th></tr>
      @for (s of students(); track s.studentId) {
        <tr>
          <td>{{ s.studentId }}</td>
          <td><a [routerLink]="['/students', s.studentId]">{{ s.studentName }}</a></td>
          <td>{{ s.department }}</td>
          <td>{{ s.marks }}</td>
        </tr>
      }
    </table>
  `
})
export class StudentListComponent implements OnInit {
  private api = inject(StudentApiService);
  students = signal<Student[]>([]);
  loading = signal(true);
  error = signal('');

  ngOnInit(): void {
    this.api.getAll().subscribe({
      next: (data) => { this.students.set(data); this.loading.set(false); },
      error: (e: Error) => { this.error.set(e.message); this.loading.set(false); }
    });
  }
}

@Component({
  standalone: true,
  imports: [RouterLink],
  template: `
    @if (student(); as s) {
      <h3>{{ s.studentName }}</h3>
      <p>Department: {{ s.department }}<br />Email: {{ s.email }}<br />Marks: {{ s.marks }}</p>
    } @else { <p>{{ message() }}</p> }
    <a routerLink="/students">Back to students</a>
  `
})
export class StudentDetailComponent implements OnInit {
  private api = inject(StudentApiService);
  private route = inject(ActivatedRoute);
  student = signal<Student | null>(null);
  message = signal('Loading...');

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.api.getById(id).subscribe({
      next: (s) => this.student.set(s),
      error: () => this.message.set('Student not found.')
    });
  }
}

@Component({
  standalone: true,
  imports: [FormsModule],
  template: `
    <h3>Add student</h3>
    <form #f="ngForm" (ngSubmit)="save()" style="display:grid;gap:8px;max-width:320px">
      <input name="studentName" [(ngModel)]="model.studentName" placeholder="Name" required />
      <input name="department" [(ngModel)]="model.department" placeholder="Department" required />
      <input name="email" type="email" [(ngModel)]="model.email" placeholder="Email" required email />
      <input name="marks" type="number" [(ngModel)]="model.marks" min="0" max="100" required />
      <button [disabled]="f.invalid">Save student</button>
    </form>
    @if (error()) { <p role="alert">{{ error() }}</p> }
  `
})
export class AddStudentComponent {
  private api = inject(StudentApiService);
  private router = inject(Router);
  model: Student = { studentName: '', department: '', email: '', marks: 0 };
  error = signal('');

  save(): void {
    this.api.create(this.model).subscribe({
      next: () => this.router.navigate(['/students']),
      error: () => this.error.set('Could not save the student.')
    });
  }
}
