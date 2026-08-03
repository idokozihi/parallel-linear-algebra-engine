# Parallel Linear Algebra Engine

![Java](https://img.shields.io/badge/Java-21-007396)
![Maven](https://img.shields.io/badge/build-Maven-C71A36)
![JUnit](https://img.shields.io/badge/tests-JUnit%205-25A162)
![Concurrency](https://img.shields.io/badge/focus-Concurrency-6A5ACD)

A concurrent linear algebra engine written in Java. The program parses nested matrix expressions from JSON, converts them into a computation tree, decomposes each operation into tasks, and executes those tasks using a custom fatigue-aware thread pool.

The project focuses on multithreading, synchronization, shared-memory access, task scheduling, and correctness under concurrent execution.

## Features

- Matrix addition
- Matrix multiplication
- Matrix transposition
- Matrix negation
- Nested expression evaluation
- Left-associative evaluation for operations with multiple operands
- Custom worker-thread pool
- Fatigue-aware task scheduling
- Shared matrix and vector abstractions
- Read/write locking for concurrent vector access
- JSON input and output
- Dimension validation and error handling
- Unit tests for the engine, shared-memory structures, and scheduling components

## Architecture

```mermaid
flowchart LR
    Input[JSON Input] --> Parser[InputParser]
    Parser --> Tree[Computation Tree]
    Tree --> Engine[LinearAlgebraEngine]

    Engine --> Tasks[Runnable Tasks]
    Tasks --> Executor[TiredExecutor]

    Executor --> W1[TiredThread 1]
    Executor --> W2[TiredThread 2]
    Executor --> WN[TiredThread N]

    W1 --> Shared[SharedMatrix / SharedVector]
    W2 --> Shared
    WN --> Shared

    Shared --> Result[Resolved Matrix]
    Result --> Output[JSON Output]
```

## How It Works

### 1. Parsing

The input file describes a matrix expression using JSON. Each expression becomes a `ComputationNode` in a computation tree.

A node may represent:

- A concrete matrix
- Addition
- Multiplication
- Transposition
- Negation

### 2. Resolving the Computation Tree

`LinearAlgebraEngine` repeatedly finds a resolvable node whose operands are already concrete matrices.

The engine then:

1. Loads the operands into shared matrices.
2. Validates matrix dimensions.
3. Creates vector-level or row-level tasks.
4. Submits the tasks to the custom executor.
5. Waits for the complete task batch.
6. Stores the result back in the computation tree.

This continues until the root node becomes a concrete matrix.

### 3. Concurrent Task Execution

`TiredExecutor` manages a fixed number of `TiredThread` workers.

Each worker tracks:

- CPU time spent executing tasks
- Idle time
- A hidden fatigue factor
- Total fatigue

Workers are ordered by current fatigue, so the least-fatigued available worker receives the next task.

Each worker receives tasks through a one-element handoff queue. Shutdown is performed using a poison-pill task.

### 4. Shared Memory

`SharedMatrix` organizes matrix data as `SharedVector` objects.

`SharedVector` protects concurrent access to its numeric data using read/write locking:

- Multiple readers may access a vector simultaneously.
- Writes require exclusive access.
- Tasks update shared results in place.

## Supported Input Format

### Addition

```json
{
  "operator": "+",
  "operands": [
    [
      [1, 2],
      [3, 4]
    ],
    [
      [5, 6],
      [7, 8]
    ]
  ]
}
```

### Nested Expression

```json
{
  "operator": "*",
  "operands": [
    {
      "operator": "+",
      "operands": [
        [
          [1, 2],
          [3, 4]
        ],
        [
          [5, 6],
          [7, 8]
        ]
      ]
    },
    [
      [1, 0],
      [0, 1]
    ]
  ]
}
```

### Output

Successful computations produce:

```json
{
  "result": [
    [6, 8],
    [10, 12]
  ]
}
```

Invalid operations produce an error object:

```json
{
  "error": "Illegal operation: dimensions mismatch"
}
```

## Project Structure

```text
.
├── Examples/                       # Example JSON inputs
├── scripts/
│   └── run_examples_and_compare.sh
├── src/
│   ├── main/java/
│   │   ├── memory/                 # SharedMatrix and SharedVector
│   │   ├── parser/                 # JSON parsing and computation tree
│   │   ├── scheduling/             # Executor and worker threads
│   │   └── spl/lae/                # Engine orchestration and main entry point
│   └── test/java/                  # JUnit tests
├── pom.xml
└── README.md
```

## Requirements

- Java 21
- Maven

Verify the installed versions:

```bash
java -version
mvn -version
```

## Build

Compile the project:

```bash
mvn compile
```

Run all tests:

```bash
mvn test
```

The current test suite contains 26 passing tests covering the main engine, shared matrices, shared vectors, the executor, and worker threads.

Package the executable JAR:

```bash
mvn package
```

The packaged application is created at:

```text
target/lga-1.0.jar
```

## Run

```bash
java -jar target/lga-1.0.jar <number-of-threads> <input-file> <output-file>
```

Example:

```bash
java -jar target/lga-1.0.jar 4 Examples/example1.json result.json
```

Arguments:

1. Number of worker threads
2. Path to the input JSON file
3. Path to the output JSON file

## Technologies

- Java 21
- Maven
- JUnit 5
- Jackson Databind
- Java threads
- `Runnable`
- `synchronized`, `wait`, and `notifyAll`
- Atomic variables
- Blocking queues
- Read/write locks
- JSON

## Key Concepts Demonstrated

- Parallel task decomposition
- Worker-thread lifecycle management
- Shared-memory synchronization
- Fine-grained locking
- Computation-tree evaluation
- Fairness-aware scheduling
- Graceful thread-pool shutdown
- Concurrent correctness testing

## Academic Context

Implemented independently as a Systems Programming course project at Ben-Gurion University, using a provided project skeleton.

The implementation work focused on the linear algebra engine, computation scheduling, shared-memory operations, synchronization, worker coordination, input/output handling, and unit testing.
