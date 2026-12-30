import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, throwError } from 'rxjs';

export interface Student {
  studentId?: number;
  studentName: string;
  department: string;
  email: string;
  marks: number;
}

@Injectable({ providedIn: 'root' })
export class StudentApiService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080/students';

  getAll(): Observable<Student[]> {
    return this.http.get<Student[]>(this.baseUrl).pipe(
      catchError((err) => throwError(() => new Error('Failed to load students: ' + err.message)))
    );
  }

  getById(id: number): Observable<Student> { return this.http.get<Student>(`${this.baseUrl}/${id}`); }
  create(student: Student): Observable<Student> { return this.http.post<Student>(this.baseUrl, student); }
  update(id: number, student: Student): Observable<Student> { return this.http.put<Student>(`${this.baseUrl}/${id}`, student); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.baseUrl}/${id}`); }
}
