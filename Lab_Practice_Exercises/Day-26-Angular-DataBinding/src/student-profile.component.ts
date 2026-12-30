import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-student-profile',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div style="max-width:480px;margin:20px auto;font-family:sans-serif;">
      <h2>Student Profile ({{ student.rollNo }})</h2>
      <img [src]="avatarUrl" width="72" height="72" alt="Avatar" />
      <p><strong>Name:</strong> {{ student.name }} | <strong>Dept:</strong> {{ student.dept }}</p>
      <label>Edit Bio: <input [(ngModel)]="student.bio" /></label>
      <p>{{ student.bio }}</p>
      <button [disabled]="isLocked" (click)="incrementViews()">Track View ({{ views }})</button>
    </div>
  `
})
export class StudentProfileComponent {
  student = { rollNo: '2300039082', name: 'Sattar Khan', dept: 'CSE', bio: 'Java Full Stack Learner' };
  avatarUrl = 'data:image/svg+xml,' + encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" width="72" height="72"><circle cx="36" cy="36" r="36" fill="#134e4a"/><text x="36" y="45" font-size="26" fill="#fff" text-anchor="middle">NS</text></svg>');
  isLocked = false;
  views = 0;

  incrementViews(): void {
    this.views++;
  }
}
