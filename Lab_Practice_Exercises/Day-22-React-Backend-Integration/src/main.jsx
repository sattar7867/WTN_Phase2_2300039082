import React, { useEffect, useState } from 'react';
import ReactDOM from 'react-dom/client';
import axios from 'axios';

const API = 'http://localhost:8080/students';

function App() {
  const [students, setStudents] = useState([]);
  const [search, setSearch] = useState('');
  const [form, setForm] = useState({ studentName: '', department: '', email: '', marks: '' });
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true); setError('');
    try {
      const { data } = await axios.get(API);
      setStudents(Array.isArray(data) ? data : data.content || []);
    } catch (e) {
      setError('Could not connect to Spring Boot backend at ' + API);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingId) {
        await axios.put(`${API}/${editingId}`, { ...form, marks: Number(form.marks) });
      } else {
        await axios.post(API, { ...form, marks: Number(form.marks) });
      }
      setForm({ studentName: '', department: '', email: '', marks: '' });
      setEditingId(null);
      load();
    } catch {
      setError('Failed to save student record.');
    }
  };

  const handleDelete = async (id) => {
    try {
      await axios.delete(`${API}/${id}`);
      load();
    } catch {
      setError('Failed to delete student record.');
    }
  };

  const visible = students.filter((s) =>
    (s.studentName || '').toLowerCase().includes(search.toLowerCase()) ||
    (s.department || '').toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div style={{ fontFamily: 'sans-serif', maxWidth: 820, margin: '24px auto', padding: '0 16px' }}>
      <h1>Day 22 – React Student CRUD (Axios + Spring Boot)</h1>
      {error && <p style={{ color: 'red' }}>{error}</p>}
      <form onSubmit={handleSubmit} style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginBottom: 16 }}>
        <input required placeholder="Name" value={form.studentName} onChange={(e) => setForm({ ...form, studentName: e.target.value })} />
        <input required placeholder="Dept" value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} />
        <input required type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
        <input required type="number" min="0" max="100" placeholder="Marks" value={form.marks} onChange={(e) => setForm({ ...form, marks: e.target.value })} />
        <button type="submit">{editingId ? 'Update' : 'Add'}</button>
      </form>
      <input placeholder="Search students..." value={search} onChange={(e) => setSearch(e.target.value)} style={{ marginBottom: 12, width: '100%', padding: 6 }} />
      {loading ? <p>Loading...</p> : (
        <table border="1" cellPadding="8" style={{ width: '100%', borderCollapse: 'collapse' }}>
          <thead><tr><th>ID</th><th>Name</th><th>Dept</th><th>Email</th><th>Marks</th><th>Actions</th></tr></thead>
          <tbody>
            {visible.map((s) => (
              <tr key={s.studentId}>
                <td>{s.studentId}</td><td>{s.studentName}</td><td>{s.department}</td><td>{s.email}</td><td>{s.marks}</td>
                <td>
                  <button onClick={() => { setEditingId(s.studentId); setForm(s); }}>Edit</button>{' '}
                  <button onClick={() => handleDelete(s.studentId)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

ReactDOM.createRoot(document.getElementById('root')).render(<React.StrictMode><App /></React.StrictMode>);
