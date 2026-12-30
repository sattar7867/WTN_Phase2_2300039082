import React, { useEffect } from 'react';
import ReactDOM from 'react-dom/client';

function withLogger(WrappedComponent, label) {
  return function Enhanced(props) {
    useEffect(() => {
      console.log(`[withLogger] Mounted ${label} with props:`, props);
    }, [props]);
    return (
      <div style={{ border: '1px dashed #6366f1', borderRadius: 8, padding: 12, marginBottom: 12 }}>
        <small style={{ color: '#4f46e5' }}>Wrapped with withLogger({label})</small>
        <WrappedComponent {...props} />
      </div>
    );
  };
}

const StudentList = ({ items }) => <ul>{items.map((s) => <li key={s}>{s}</li>)}</ul>;
const CourseList = ({ items }) => <ul>{items.map((c) => <li key={c}>{c}</li>)}</ul>;

const LoggedStudentList = withLogger(StudentList, 'StudentList');
const LoggedCourseList = withLogger(CourseList, 'CourseList');

function DataProvider({ items, render }) {
  return <div style={{ border: '1px solid #cbd5e1', borderRadius: 8, padding: 12 }}>{render(items)}</div>;
}

function App() {
  return (
    <div style={{ fontFamily: 'sans-serif', maxWidth: 700, margin: '24px auto', padding: '0 16px' }}>
      <h1>Day 19 – HOC &amp; Render Props</h1>
      <LoggedStudentList items={['Sattar Khan', 'Priya Reddy', 'Aarav Sharma']} />
      <LoggedCourseList items={['Spring Boot Microservices', 'React JS', 'Angular']} />
      <h3>Render Props Example</h3>
      <DataProvider
        items={['Kafka', 'Eureka', 'API Gateway']}
        render={(list) => <ol>{list.map((t) => <li key={t}>{t}</li>)}</ol>}
      />
    </div>
  );
}

ReactDOM.createRoot(document.getElementById('root')).render(<React.StrictMode><App /></React.StrictMode>);
