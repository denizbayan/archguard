# ArchGuard

A Java bytecode static code analyzer and architectural rule checker built with ASM.

## Current Starter Features (v0.1.0)
- **Bytecode Scanner**: Parses `.class` directories and `.jar` archives using ASM Tree API.
- **Basic Call Graph**: Extracts direct method-to-method calls and class-level dependencies.
- **Circular Dependency Detection**: Identifies class-level dependency cycles using Tarjan's SCC algorithm.
- **Basic Dead Code Detection**: Flags project-internal methods with zero incoming calls (excluding constructors and `main`).
- **CLI**: Supports text and JSON output (`--json`) with optional package filtering (`--package`).

## Planned Roadmap
- Control Flow Graph (CFG) construction per method (Basic Blocks & branch edges)
- Polymorphic Call Graph resolution (CHA / RTA)
- Summary-based Inter-procedural Taint Analysis (Source -> Sink tracking)
- Architectural layer rules via YAML/JSON config
- Incremental analysis with `.class` content hashing and method summary caching
- Git commit diff integration for architectural debt tracking
- Offline interactive graph visualizer (HTML/JS)

## Requirements
- Java 21+
- Maven 3.9+

## Build & Run

```bash
# Run tests
mvn test

# Build executable fat JAR
mvn package

# Analyze a compiled classes directory or JAR
java -jar target/archguard.jar target/classes
java -jar target/archguard.jar target/classes --json
java -jar target/archguard.jar path/to/app.jar --package com.example
```
