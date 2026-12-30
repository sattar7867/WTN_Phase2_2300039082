import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { getStudent } from '../api.js';

export default function StudentDetail() {
  const { id } = useParams();
  const [student, setStudent] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    getStudent(id).then(setStudent).catch(() => setError('Student not found.'));
  }, [id]);

  if (error) return <p className="error">{error}</p>;
  if (!student) return <p>Loading...</p>;
  return (
    <>
      <h1>{student.studentName}</h1>
      <p>Department: {student.department}</p>
      <p>Email: {student.email}</p>
      <p>Marks: {student.marks} ({student.marks >= 40 ? 'Pass' : 'Fail'})</p>
      <Link to={`/edit/${id}`}>Edit student</Link>
    </>
  );
}
