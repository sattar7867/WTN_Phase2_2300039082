import { useState } from 'react';
import StudentCard from './components/StudentCard.jsx';

const INITIAL_STUDENTS = [
  { id: 101, name: 'Sattar Khan', department: 'CSE', marks: 92 },
  { id: 102, name: 'Aarav Sharma', department: 'ECE', marks: 81 },
  { id: 103, name: 'Priya Reddy', department: 'CSE', marks: 95 },
  { id: 104, name: 'Karthik Nair', department: 'IT', marks: 76 },
  { id: 105, name: 'Sneha Rao', department: 'MECH', marks: 88 }
];

export default function App() {
  const [count, setCount] = useState(0);
  const [marks, setMarks] = useState({ java: 85, spring: 90, react: 88 });
  const [query, setQuery] = useState('');

  const total = Number(marks.java) + Number(marks.spring) + Number(marks.react);
  const average = (total / 3).toFixed(2);
  const result = average >= 40 ? 'PASS' : 'FAIL';

  const filtered = INITIAL_STUDENTS.filter((s) =>
    s.name.toLowerCase().includes(query.toLowerCase()) ||
    s.department.toLowerCase().includes(query.toLowerCase())
  );

  return (
    <div style={{ fontFamily: 'sans-serif', maxWidth: 820, margin: '24px auto', padding: '0 16px' }}>
      <h1>Day 16 – React Props &amp; State</h1>

      <section style={{ padding: 16, border: '1px solid #e2e8f0', borderRadius: 10, marginBottom: 16 }}>
        <h2>Counter (useState)</h2>
        <p style={{ fontSize: 24, fontWeight: 700 }}>{count}</p>
        <button onClick={() => setCount(count + 1)}>+1</button>{' '}
        <button onClick={() => setCount(count - 1)}>-1</button>{' '}
        <button onClick={() => setCount(0)}>Reset</button>
      </section>

      <section style={{ padding: 16, border: '1px solid #e2e8f0', borderRadius: 10, marginBottom: 16 }}>
        <h2>Marks Calculator</h2>
        <label>Java: <input type="number" value={marks.java} onChange={(e) => setMarks({ ...marks, java: e.target.value })} /></label>{' '}
        <label>Spring: <input type="number" value={marks.spring} onChange={(e) => setMarks({ ...marks, spring: e.target.value })} /></label>{' '}
        <label>React: <input type="number" value={marks.react} onChange={(e) => setMarks({ ...marks, react: e.target.value })} /></label>
        <p><strong>Total:</strong> {total} | <strong>Average:</strong> {average} | <strong>Result:</strong> {result}</p>
      </section>

      <section>
        <h2>Student Search (Props + State)</h2>
        <input
          placeholder="Search by name or department..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          style={{ width: '100%', padding: 8, marginBottom: 12 }}
        />
        <div style={{ display: 'grid', gap: 10 }}>
          {filtered.map((s) => <StudentCard key={s.id} {...s} />)}
        </div>
      </section>
    </div>
  );
}
