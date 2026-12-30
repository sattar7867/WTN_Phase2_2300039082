import React, { useRef, useState } from 'react';
import ReactDOM from 'react-dom/client';

function ControlledRegistrationForm({ onSave }) {
  const [form, setForm] = useState({
    studentName: '', rollNumber: '', email: '', department: 'CSE', gender: 'Male'
  });
  const [errors, setErrors] = useState({});

  const validate = () => {
    const e = {};
    if (!form.studentName.trim()) e.studentName = 'Student name is required';
    if (!/^[0-9]{10}$/.test(form.rollNumber)) e.rollNumber = 'Roll number must be 10 digits';
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) e.email = 'Valid email is required';
    setErrors(e);
    return Object.keys(e).length === 0;
  };

  const handleSubmit = (ev) => {
    ev.preventDefault();
    if (validate()) onSave({ ...form, mode: 'Controlled' });
  };

  return (
    <form onSubmit={handleSubmit} style={{ display: 'grid', gap: 8, maxWidth: 420 }}>
      <h3>Controlled Registration Form</h3>
      <input placeholder="Student Name" value={form.studentName} onChange={(e) => setForm({ ...form, studentName: e.target.value })} />
      {errors.studentName && <span style={{ color: 'red', fontSize: 12 }}>{errors.studentName}</span>}
      <input placeholder="Roll Number (10 digits)" value={form.rollNumber} onChange={(e) => setForm({ ...form, rollNumber: e.target.value })} />
      {errors.rollNumber && <span style={{ color: 'red', fontSize: 12 }}>{errors.rollNumber}</span>}
      <input placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
      {errors.email && <span style={{ color: 'red', fontSize: 12 }}>{errors.email}</span>}
      <select value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })}>
        <option>CSE</option><option>ECE</option><option>IT</option><option>MECH</option>
      </select>
      <div>
        <label><input type="radio" name="gender" checked={form.gender === 'Male'} onChange={() => setForm({ ...form, gender: 'Male' })} /> Male</label>{' '}
        <label><input type="radio" name="gender" checked={form.gender === 'Female'} onChange={() => setForm({ ...form, gender: 'Female' })} /> Female</label>
      </div>
      <button type="submit">Register (Controlled)</button>
    </form>
  );
}

function UncontrolledNoteForm({ onSave }) {
  const nameRef = useRef();
  const rollRef = useRef();
  const handleSubmit = (e) => {
    e.preventDefault();
    onSave({ studentName: nameRef.current.value, rollNumber: rollRef.current.value, mode: 'Uncontrolled' });
  };
  return (
    <form onSubmit={handleSubmit} style={{ display: 'grid', gap: 8, maxWidth: 420, marginTop: 20 }}>
      <h3>Uncontrolled Form (useRef)</h3>
      <input ref={nameRef} required placeholder="Student Name" />
      <input ref={rollRef} required placeholder="Roll Number" />
      <button type="submit">Submit (Uncontrolled)</button>
    </form>
  );
}

function App() {
  const [submitted, setSubmitted] = useState(null);
  return (
    <div style={{ fontFamily: 'sans-serif', maxWidth: 720, margin: '24px auto', padding: '0 16px' }}>
      <h1>Day 18 – Composable Components &amp; Forms</h1>
      <ControlledRegistrationForm onSave={setSubmitted} />
      <UncontrolledNoteForm onSave={setSubmitted} />
      {submitted && (
        <pre style={{ background: '#f1f5f9', padding: 12, borderRadius: 8, marginTop: 16 }}>
          {JSON.stringify(submitted, null, 2)}
        </pre>
      )}
    </div>
  );
}

ReactDOM.createRoot(document.getElementById('root')).render(<React.StrictMode><App /></React.StrictMode>);
