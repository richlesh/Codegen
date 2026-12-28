#!/bin/bash
# Run CodegenIDE
# Usage: ide/run.sh [codegen-source-file.src]

ROOT="$(cd "$(dirname "$0")/.." && pwd)"

# Build the IDE (and the aichat module it uses); the Codegen jars in
# codegen/lib are used as they are.
(cd "$ROOT" && mvn -q package -DskipTests -pl ide -am 2>/dev/null)

java -Dcodegen.classpath="$ROOT/codegen/lib/*" -jar "$ROOT/ide/target/CodegenIDE-1.5.0.jar" "$@"
