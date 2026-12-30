import React from 'react';
import { NavLink, Route, Routes } from 'react-router-dom';
import StudentList from './pages/StudentList.jsx';
import StudentForm from './pages/StudentForm.jsx';
import StudentDetail from './pages/StudentDetail.jsx';

export default function App() {
  return (
    <>
      <header>
        <strong>Student Management</strong>
        <nav>
          <NavLink to="/" end>Students</NavLink>
          <NavLink to="/add">Add student</NavLink>
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<StudentList />} />
          <Route path="/add" element={<StudentForm />} />
          <Route path="/edit/:id" element={<StudentForm />} />
          <Route path="/students/:id" element={<StudentDetail />} />
          <Route path="*" element={<p>Page not found.</p>} />
        </Routes>
      </main>
    </>
  );
}
