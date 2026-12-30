import React from 'react';
export default function StudentCard({ student, onSelect }) {
  return (
    <div
      onClick={() => onSelect?.(student)}
      style={{ border: '1px solid #cbd5e1', borderRadius: 8, padding: 14, cursor: 'pointer', background: '#fff' }}
    >
      <h3 style={{ margin: '0 0 6px' }}>{student.studentName}</h3>
      <p style={{ margin: 2 }}><strong>ID:</strong> {student.studentId}</p>
      <p style={{ margin: 2 }}><strong>Department:</strong> {student.department}</p>
      <p style={{ margin: 2 }}><strong>Marks:</strong> {student.marks}</p>
    </div>
  );
}
