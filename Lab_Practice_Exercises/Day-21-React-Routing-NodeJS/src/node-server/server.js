const http = require('http');

const server = http.createServer((req, res) => {
  res.writeHead(200, { 'Content-Type': 'text/plain' });
  res.end('Hello from Basic Node.js HTTP Server (Day 21 Lab)!\n');
});

server.listen(3001, () => {
  console.log('Basic Node HTTP server running at http://localhost:3001');
});
