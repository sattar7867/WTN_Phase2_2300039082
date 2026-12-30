import React, { useState } from 'react';
import Header from './components/Header.jsx';
import Footer from './components/Footer.jsx';
import StudentList from './components/StudentList.jsx';
import StudentDetails from './components/StudentDetails.jsx';

const STUDENTS = [
  { studentId: 101, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav@example.com', marks: 91 },
  { studentId: 102, studentName: 'Priya Reddy', department: 'ECE', email: 'priya@example.com', marks: 87 },
  { studentId: 103, studentName: 'Rohan Patel', department: 'IT', email: 'rohan@example.com', marks: 76 },
  { studentId: 104, studentName: 'Sneha Iyer', department: 'CSE', email: 'sneha@example.com', marks: 95 },
  { studentId: 105, studentName: 'Kiran Nair', department: 'MECH', email: 'kiran@example.com', marks: 68 }
];

export default function App() {
  const [selected, setSelected] = useState(STUDENTS[0]);
  return (
    <div style={{ fontFamily: 'system-ui, sans-serif' }}>
      <Header />
      <main style={{ padding: 24 }}>
        <h2>Enrolled Students (5 Records)</h2>
        <StudentList students={STUDENTS} onSelect={setSelected} />
        <StudentDetails student={selected} />
      </main>
      <Footer />
    </div>
  );
}
