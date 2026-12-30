export default function StudentCard({ id, name, department, marks }) {
  return (
    <div style={{ border: '1px solid #cbd5e1', borderRadius: 10, padding: '12px 16px', background: '#fff' }}>
      <h3 style={{ margin: '0 0 6px' }}>{name}</h3>
      <p style={{ margin: 0, fontSize: 14 }}><strong>ID:</strong> {id} | <strong>Dept:</strong> {department}</p>
      <p style={{ margin: '4px 0 0', fontSize: 14 }}><strong>Marks:</strong> {marks} / 100</p>
    </div>
  );
}
