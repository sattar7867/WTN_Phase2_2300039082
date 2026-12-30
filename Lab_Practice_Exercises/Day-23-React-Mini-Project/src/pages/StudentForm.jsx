import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { createStudent, getStudent, updateStudent } from '../api.js';

const EMPTY = { studentName: '', department: 'CSE', email: '', marks: '' };

export default function StudentForm() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!id) { setForm(EMPTY); return; }
    getStudent(id).then(setForm).catch(() => setError('Student not found.'));
  }, [id]);

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const submit = (e) => {
    e.preventDefault();
    const body = { ...form, marks: Number(form.marks) };
    (id ? updateStudent(id, body) : createStudent(body))
      .then(() => navigate('/'))
      .catch(() => setError('Could not save the student.'));
  };

  return (
    <form onSubmit={submit}>
      <h1>{id ? 'Edit student' : 'Add student'}</h1>
      {error && <p className="error" role="alert">{error}</p>}
      <label>Name<input name="studentName" required value={form.studentName} onChange={change} /></label>
      <label>Department
        <select name="department" value={form.department} onChange={change}>
          <option>CSE</option><option>ECE</option><option>IT</option><option>MECH</option>
        </select>
      </label>
      <label>Email<input name="email" type="email" required value={form.email} onChange={change} /></label>
      <label>Marks<input name="marks" type="number" min="0" max="100" step="0.1" required value={form.marks} onChange={change} /></label>
      <button type="submit">Save student</button>
    </form>
  );
}
