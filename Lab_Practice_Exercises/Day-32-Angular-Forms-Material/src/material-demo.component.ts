import { AfterViewInit, Component, inject, viewChild } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatToolbarModule } from '@angular/material/toolbar';

interface Row { name: string; department: string; marks: number; }

@Component({
  standalone: true,
  imports: [MatDialogModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>About this demo</h2>
    <mat-dialog-content>Sortable, paginated and filterable student table.</mat-dialog-content>
    <mat-dialog-actions><button mat-button mat-dialog-close>Close</button></mat-dialog-actions>
  `
})
export class AboutDialogComponent {}

@Component({
  selector: 'app-material-demo',
  standalone: true,
  imports: [MatToolbarModule, MatSidenavModule, MatTableModule, MatPaginatorModule, MatSortModule,
    MatFormFieldModule, MatInputModule, MatButtonModule, MatDialogModule],
  template: `
    <mat-toolbar>
      <button mat-button (click)="nav.toggle()">Menu</button>
      <span style="flex:1">Student Records</span>
      <button mat-button (click)="about()">About</button>
    </mat-toolbar>
    <mat-sidenav-container style="min-height:380px">
      <mat-sidenav #nav mode="side" style="width:160px;padding:16px">Students</mat-sidenav>
      <mat-sidenav-content style="padding:16px">
        <mat-form-field>
          <mat-label>Filter</mat-label>
          <input matInput (input)="filter($event)" />
        </mat-form-field>
        <table mat-table [dataSource]="data" matSort style="width:100%">
          <ng-container matColumnDef="name">
            <th mat-header-cell *matHeaderCellDef mat-sort-header>Name</th>
            <td mat-cell *matCellDef="let r">{{ r.name }}</td>
          </ng-container>
          <ng-container matColumnDef="department">
            <th mat-header-cell *matHeaderCellDef mat-sort-header>Department</th>
            <td mat-cell *matCellDef="let r">{{ r.department }}</td>
          </ng-container>
          <ng-container matColumnDef="marks">
            <th mat-header-cell *matHeaderCellDef mat-sort-header>Marks</th>
            <td mat-cell *matCellDef="let r">{{ r.marks }}</td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="columns"></tr>
          <tr mat-row *matRowDef="let row; columns: columns"></tr>
        </table>
        <mat-paginator [pageSize]="3" [pageSizeOptions]="[3, 5]" />
      </mat-sidenav-content>
    </mat-sidenav-container>
  `
})
export class MaterialDemoComponent implements AfterViewInit {
  private dialog = inject(MatDialog);
  private sort = viewChild.required(MatSort);
  private paginator = viewChild.required(MatPaginator);
  columns = ['name', 'department', 'marks'];
  data = new MatTableDataSource<Row>([
    { name: 'Sattar Khan', department: 'CSE', marks: 92 },
    { name: 'Priya Reddy', department: 'CSE', marks: 95 },
    { name: 'Aarav Sharma', department: 'ECE', marks: 84 },
    { name: 'Sneha Iyer', department: 'IT', marks: 88 }
  ]);

  ngAfterViewInit(): void {
    this.data.sort = this.sort();
    this.data.paginator = this.paginator();
  }
  filter(event: Event): void {
    this.data.filter = (event.target as HTMLInputElement).value.trim().toLowerCase();
  }
  about(): void { this.dialog.open(AboutDialogComponent); }
}
