const http = require('http');
const fs = require('fs');
const path = require('path');

const students = [
  { studentId: 101, studentName: 'Sattar Khan', department: 'CSE', email: 'sattar@klu.edu', marks: 92 },
  { studentId: 102, studentName: 'Priya Reddy', department: 'CSE', email: 'priya@klu.edu', marks: 95 },
  { studentId: 103, studentName: 'Aarav Sharma', department: 'ECE', email: 'aarav@klu.edu', marks: 84 }
];

const server = http.createServer((req, res) => {
  if (req.url === '/students') {
    const buffer = Buffer.from(JSON.stringify(students, null, 2));
    res.writeHead(200, { 'Content-Type': 'application/json' });
    res.end(buffer);
    return;
  }
  if (req.url === '/readme') {
    const stream = fs.createReadStream(path.join(__dirname, '..', '..', 'README.md'));
    res.writeHead(200, { 'Content-Type': 'text/plain' });
    stream.pipe(res);
    return;
  }
  res.writeHead(404, { 'Content-Type': 'application/json' });
  res.end(JSON.stringify({ message: 'Try GET /students or GET /readme' }));
});

server.listen(4000, () => {
  console.log('Student JSON server running at http://localhost:4000/students');
});
