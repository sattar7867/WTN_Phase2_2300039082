import axios from 'axios';

// Spring Boot API from Day-01 (or Day-02)
const api = axios.create({ baseURL: 'http://localhost:8080/students' });

export const listStudents = () => api.get('').then((r) => r.data);
export const getStudent = (id) => api.get(`/${id}`).then((r) => r.data);
export const createStudent = (s) => api.post('', s);
export const updateStudent = (id, s) => api.put(`/${id}`, s);
export const deleteStudent = (id) => api.delete(`/${id}`);
