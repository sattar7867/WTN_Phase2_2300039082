import { Injectable } from '@angular/core';

export interface Student { id: number; name: string; department: string; email: string; marks: number; }

@Injectable({ providedIn: 'root' })
export class StudentService {
  private students: Student[] = [
    { id: 101, name: 'Sattar Khan', department: 'CSE', email: 'sattar@klu.edu', marks: 92 },
    { id: 102, name: 'Priya Reddy', department: 'ECE', email: 'priya@klu.edu', marks: 89 }
  ];

  getStudents(): Student[] { return [...this.students]; }
  getStudentById(id: number): Student | undefined { return this.students.find((s) => s.id === id); }
  addStudent(student: Student): void { this.students.push(student); }
  updateStudent(id: number, updated: Partial<Student>): void {
    this.students = this.students.map((s) => (s.id === id ? { ...s, ...updated } : s));
  }
  deleteStudent(id: number): void {
    this.students = this.students.filter((s) => s.id !== id);
  }
}
