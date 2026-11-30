# Java Coding Practice

A list of Java coding problems I am practicing for coding interviews.

## Problems

| Problem | Description | Location |
|---|---|---|
| LRU Cache | A cache that stores key-value pairs and removes the least recently used entry when capacity is exceeded. | [LRU Cache](problems/LRUCache/) |

## How to Use

- Read the problem statement.
- Explain the approach before coding.
- Implement the solution without looking at the code.
- Review complexity and edge cases.

## Java Interview Checklist

- Clarify input, output, constraints, and edge cases.
- Explain the brute-force solution, then optimize.
- Track time and space complexity.
- Test with normal, boundary, and invalid inputs.

## Folder Structure

```text
coding_practice/
├── README.md
└── problems/
    └── LRUCache/
        ├── src/
        ├── test/
        └── README.md
```

New problems should follow the same pattern: place implementation code in `src/` and tests in `test/` within a dedicated problem folder.

javac -d out problems/src/*.java problems/test/*.java
java -cp out test.LRUCacheTest
