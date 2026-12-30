import React, { createContext, useContext, useState } from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter, Link, Navigate, Route, Routes } from 'react-router-dom';

const AuthContext = createContext(null);

function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  return (
    <AuthContext.Provider value={{
      user,
      login: () => setUser({ name: 'Sattar Khan', role: 'STUDENT' }),
      logout: () => setUser(null)
    }}>
      {children}
    </AuthContext.Provider>
  );
}

function ProtectedRoute({ children }) {
  const { user } = useContext(AuthContext);
  return user ? children : <Navigate to="/" replace />;
}

function Layout() {
  const { user, login, logout } = useContext(AuthContext);
  return (
    <div style={{ fontFamily: 'sans-serif', maxWidth: 760, margin: '24px auto', padding: '0 16px' }}>
      <nav style={{ display: 'flex', gap: 12, alignItems: 'center', marginBottom: 20 }}>
        <Link to="/">Home</Link>
        <Link to="/student">Student Dashboard (Protected)</Link>
        <Link to="/courses">Courses</Link>
        <Link to="/about">About</Link>
        <span style={{ marginLeft: 'auto' }}>
          {user ? <button onClick={logout}>Logout ({user.name})</button> : <button onClick={login}>Login</button>}
        </span>
      </nav>
      <Routes>
        <Route path="/" element={<h2>Home — Click Login to unlock Student Dashboard</h2>} />
        <Route path="/student" element={<ProtectedRoute><h2>Protected Student Dashboard</h2></ProtectedRoute>} />
        <Route path="/courses" element={<h2>Courses: Java, Spring Boot, React, Angular</h2>} />
        <Route path="/about" element={<h2>About WTN Full Stack Lab</h2>} />
      </Routes>
    </div>
  );
}

ReactDOM.createRoot(document.getElementById('root')).render(
  <BrowserRouter><AuthProvider><Layout /></AuthProvider></BrowserRouter>
);
