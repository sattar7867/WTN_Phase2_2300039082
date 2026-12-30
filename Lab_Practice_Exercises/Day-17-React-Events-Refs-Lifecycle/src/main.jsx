import React, { useEffect, useRef, useState } from 'react';
import ReactDOM from 'react-dom/client';

class ClassLifecycleDemo extends React.Component {
  componentDidMount() { console.log('[Class] componentDidMount'); }
  componentDidUpdate(prevProps) {
    if (prevProps.count !== this.props.count) console.log('[Class] componentDidUpdate:', this.props.count);
  }
  componentWillUnmount() { console.log('[Class] componentWillUnmount'); }
  render() { return <p>Class Lifecycle Component Count: <strong>{this.props.count}</strong></p>; }
}

function HookLifecycleDemo({ count }) {
  useEffect(() => {
    console.log('[Hook] Mounted / updated count:', count);
    return () => console.log('[Hook] Cleanup before next run / unmount');
  }, [count]);
  return <p>useEffect Lifecycle Component Count: <strong>{count}</strong></p>;
}

function App() {
  const [name, setName] = useState('');
  const [submitted, setSubmitted] = useState('');
  const [count, setCount] = useState(0);
  const [showLifecycle, setShowLifecycle] = useState(true);
  const inputRef = useRef(null);
  const boxRef = useRef(null);

  const handleSubmit = (e) => {
    e.preventDefault();
    setSubmitted(inputRef.current?.value || name);
    if (boxRef.current) boxRef.current.style.background = '#ecfeff';
  };

  return (
    <div style={{ fontFamily: 'sans-serif', maxWidth: 720, margin: '24px auto', padding: '0 16px' }}>
      <h1>Day 17 – Events, Refs &amp; Lifecycle</h1>
      <form onSubmit={handleSubmit} style={{ marginBottom: 16 }}>
        <input ref={inputRef} value={name} onChange={(e) => setName(e.target.value)} placeholder="Enter student name" />{' '}
        <button type="button" onClick={() => inputRef.current?.focus()}>Focus Input</button>{' '}
        <button type="submit">Submit</button>
      </form>
      <div ref={boxRef} style={{ padding: 12, border: '1px solid #cbd5e1', borderRadius: 8, marginBottom: 16 }}>
        Submitted via useRef/onSubmit: <strong>{submitted || '—'}</strong>
      </div>

      <button onClick={() => setCount((c) => c + 1)}>Increment ({count})</button>{' '}
      <button onClick={() => setShowLifecycle((s) => !s)}>{showLifecycle ? 'Unmount' : 'Mount'} Demos</button>
      {showLifecycle && (
        <div style={{ marginTop: 12 }}>
          <ClassLifecycleDemo count={count} />
          <HookLifecycleDemo count={count} />
        </div>
      )}
    </div>
  );
}

ReactDOM.createRoot(document.getElementById('root')).render(<React.StrictMode><App /></React.StrictMode>);
