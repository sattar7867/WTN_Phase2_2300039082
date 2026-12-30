import { Component } from '@angular/core';
import { LifecycleDemoComponent } from './lifecycle-demo.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [LifecycleDemoComponent],
  template: `
    <h2>Angular Lifecycle Hooks</h2>
    <button (click)="toggleDept()">Change department</button>
    <button (click)="visible = !visible">{{ visible ? 'Destroy' : 'Create' }} child</button>
    @if (visible) { <app-lifecycle-demo [department]="department" /> }
    <p>Open the browser console to see the hook order.</p>
  `
})
export class AppComponent {
  department = 'CSE';
  visible = true;
  toggleDept(): void { this.department = this.department === 'CSE' ? 'ECE' : 'CSE'; }
}
