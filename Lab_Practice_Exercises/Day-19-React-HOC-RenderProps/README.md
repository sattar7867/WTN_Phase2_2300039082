# Day 19 – Higher Order Components and Render Props

## Exercises Covered
1. Higher Order Component `withLogger`.
2. Wrapped `StudentList` and `CourseList` with `withLogger`.
3. Render Props component (`DataProvider`).
4. Comparison between Normal Components, HOCs, and Render Props.

| Pattern | Reuse Mechanism | Pros | Cons |
|---------|-----------------|------|------|
| Normal Component | Props & composition | Simple, readable | Logic duplication across components |
| Higher Order Component (HOC) | Wraps a component & returns enhanced one | Easy cross-cutting logging/auth | Wrapper nesting & prop collisions |
| Render Props | Passes a function prop returning JSX | Explicit data flow, flexible UI | Can create nested callback JSX |

## Run
```bash
npm install
npm run dev
```

## Screenshots

![day19-console-log](screenshots/day19-console-log.png)

![day19-hoc-render-props](screenshots/day19-hoc-render-props.png)
