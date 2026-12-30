import {
  AfterContentChecked, AfterContentInit, AfterViewChecked, AfterViewInit,
  Component, DoCheck, Input, OnChanges, OnDestroy, OnInit, SimpleChanges
} from '@angular/core';

@Component({
  selector: 'app-lifecycle-demo',
  standalone: true,
  template: `<p>Department Filter: <strong>{{ department }}</strong> | Loaded Records: {{ records.length }}</p>`
})
export class LifecycleDemoComponent implements OnChanges, OnInit, DoCheck, AfterContentInit,
    AfterContentChecked, AfterViewInit, AfterViewChecked, OnDestroy {
  @Input() department = 'CSE';
  records: string[] = [];

  ngOnChanges(changes: SimpleChanges): void {
    console.log('[ngOnChanges]', changes);
  }

  ngOnInit(): void {
    console.log('[ngOnInit] Loading student records...');
    this.records = ['Sattar Khan', 'Priya Reddy', 'Aarav Sharma'];
  }

  ngDoCheck(): void { console.log('[ngDoCheck]'); }
  ngAfterContentInit(): void { console.log('[ngAfterContentInit]'); }
  ngAfterContentChecked(): void { console.log('[ngAfterContentChecked]'); }
  ngAfterViewInit(): void { console.log('[ngAfterViewInit]'); }
  ngAfterViewChecked(): void { console.log('[ngAfterViewChecked]'); }

  ngOnDestroy(): void {
    console.log('[ngOnDestroy] Cleaning up component resources');
  }
}
