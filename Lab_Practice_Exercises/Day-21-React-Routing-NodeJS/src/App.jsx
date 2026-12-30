import React from 'react';
import { BrowserRouter, Link, Outlet, Route, Routes, useParams } from 'react-router-dom';

function StudentsLayout() {
  return (
    <div>
      <h2>Students Section (Nested Routing)</h2>
      <p>
        <Link to="101">Student 101</Link> | <Link to="102">Student 102</Link> | <Link to="103">Student 103</Link>
      </p>
      <Outlet />
    </div>
  );
}

function StudentDetail() {
  const { id } = useParams();
  return <p>Showing dynamic profile for <strong>Student ID: {id}</strong></p>;
}

export default function App() {
  return (
    <BrowserRouter>
      <nav><Link to="/">Home</Link> | <Link to="/students">Students</Link></nav>
      <Routes>
        <Route path="/" element={<h1>Day 21 – Nested &amp; Dynamic Routing</h1>} />
        <Route path="/students" element={<StudentsLayout />}>
          <Route path=":id" element={<StudentDetail />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}
