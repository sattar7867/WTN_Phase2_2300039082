import React from 'react';
export default function StudentDetails({ student }) {
  if (!student) return <p>Click a student card to view full details.</p>;
  return (
    <section style={{ marginTop: 20, padding: 16, borderRadius: 8, background: '#eff6ff', border: '1px solid #bfdbfe' }}>
      <h2>Student Details: {student.studentName}</h2>
      <p><strong>ID:</strong> {student.studentId}</p>
      <p><strong>Department:</strong> {student.department}</p>
      <p><strong>Email:</strong> {student.email}</p>
      <p><strong>Marks:</strong> {student.marks}/100 ({student.marks >= 40 ? 'Pass' : 'Fail'})</p>
    </section>
  );
}
