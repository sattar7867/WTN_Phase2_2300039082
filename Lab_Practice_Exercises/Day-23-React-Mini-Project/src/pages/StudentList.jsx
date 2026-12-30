import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { deleteStudent, listStudents } from '../api.js';

export default function StudentList() {
  const [students, setStudents] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = useCallback(() => {
    listStudents()
      .then((data) => { setStudents(data); setError(''); })
      .catch(() => setError('Could not load students. Is the backend running on port 8080?'))
      .finally(() => setLoading(false));
  }, []);

  useEffect(load, [load]);

  const remove = (s) => {
    if (!window.confirm(`Delete ${s.studentName}?`)) return;
    deleteStudent(s.studentId).then(load).catch(() => setError('Could not delete the student.'));
  };

  const term = search.toLowerCase();
  const visible = students.filter((s) =>
    `${s.studentName} ${s.department}`.toLowerCase().includes(term));
  const average = visible.length
    ? (visible.reduce((sum, s) => sum + s.marks, 0) / visible.length).toFixed(1)
    : '-';

  return (
    <>
      <h1>Students</h1>
      {error && <p className="error" role="alert">{error}</p>}
      <input aria-label="Search" placeholder="Search by name or department" value={search}
             onChange={(e) => setSearch(e.target.value)} />
      <p>{visible.length} shown, average marks {average}</p>
      {loading ? <p>Loading...</p> : (
        <table>
          <thead><tr><th>ID</th><th>Name</th><th>Department</th><th>Marks</th><th>Actions</th></tr></thead>
          <tbody>
            {visible.map((s) => (
              <tr key={s.studentId}>
                <td>{s.studentId}</td>
                <td><Link to={`/students/${s.studentId}`}>{s.studentName}</Link></td>
                <td>{s.department}</td>
                <td>{s.marks}</td>
                <td><Link to={`/edit/${s.studentId}`}>Edit</Link> <button onClick={() => remove(s)}>Delete</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  );
}
