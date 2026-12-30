import { Component } from '@angular/core';
import { MaterialDemoComponent } from './material-demo.component';
import { StudentReactiveFormComponent } from './student-reactive-form.component';
import { TemplateFormComponent } from './template-form.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [StudentReactiveFormComponent, TemplateFormComponent, MaterialDemoComponent],
  template: `<app-student-reactive-form /><app-template-form /><app-material-demo />`
})
export class AppComponent {}
