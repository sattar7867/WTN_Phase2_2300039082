import React from 'react';
import StudentCard from './StudentCard.jsx';

export default function StudentList({ students, onSelect }) {
  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))', gap: 16 }}>
      {students.map((s) => (
        <StudentCard key={s.studentId} student={s} onSelect={onSelect} />
      ))}
    </div>
  );
}
