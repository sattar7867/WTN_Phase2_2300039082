// Day 24 - TypeScript Basics: Variables, Types, Arrays, Functions, Loops, Conditions
let studentName: string = "Sattar Khan";
let rollNo: number = 2300039082;
let isEnrolled: boolean = true;
let marks: number[] = [88, 92, 85, 90, 95];

function calculateAverage(scores: number[]): number {
  let sum: number = 0;
  for (const score of scores) {
    sum += score;
  }
  return scores.length ? sum / scores.length : 0;
}

const avg: number = calculateAverage(marks);
const grade: string = avg >= 90 ? "A+" : avg >= 75 ? "A" : avg >= 60 ? "B" : "C";

console.log(`Student: ${studentName} (${rollNo})`);
console.log(`Enrolled: ${isEnrolled}`);
console.log(`Average: ${avg.toFixed(2)} | Grade: ${grade}`);
