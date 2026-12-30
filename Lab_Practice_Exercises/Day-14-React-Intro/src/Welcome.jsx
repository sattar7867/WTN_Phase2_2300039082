import React from 'react';

export default function Welcome() {
  const student = {
    name: 'Aarav Sharma',
    id: '2300031001',
    department: 'Computer Science & Engineering',
    email: 'aarav.sharma@example.com',
    marks: 91
  };

  return (
    <section style={{ padding: 20, border: '1px solid #cbd5e1', borderRadius: 10, maxWidth: 420 }}>
      <h2>Welcome, {student.name}!</h2>
      <p><strong>ID:</strong> {student.id}</p>
      <p><strong>Department:</strong> {student.department}</p>
      <p><strong>Email:</strong> {student.email}</p>
      <p><strong>Marks:</strong> {student.marks}/100</p>
    </section>
  );
}
