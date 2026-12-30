// Day 24 - Classes, Inheritance, Interfaces & Array of Student Objects
interface Evaluatable {
  getResult(): string;
}

class Student implements Evaluatable {
  constructor(
    public id: number,
    public name: string,
    public department: string,
    public marks: number
  ) {}

  getDetails(): string {
    return `[#${this.id}] ${this.name} (${this.department}) - Marks: ${this.marks}`;
  }

  getResult(): string {
    return this.marks >= 40 ? "PASS" : "FAIL";
  }
}

class GraduateStudent extends Student {
  constructor(
    id: number,
    name: string,
    department: string,
    marks: number,
    public projectTitle: string
  ) {
    super(id, name, department, marks);
  }

  override getDetails(): string {
    return `${super.getDetails()} | Project: ${this.projectTitle}`;
  }
}

const students: Student[] = [
  new Student(101, "Aarav Sharma", "ECE", 82),
  new Student(102, "Priya Reddy", "CSE", 95),
  new GraduateStudent(103, "Sattar Khan", "CSE", 93, "EventHub Microservices")
];

for (const s of students) {
  console.log(`${s.getDetails()} => ${s.getResult()}`);
}
