# Codegen

Tools for the Codegen programming language, in one Maven multi-module project.

| Module | What it is |
|--------|------------|
| [`codegen/`](codegen/README.md) | The Codegen compiler: generates C++, Java, JavaScript, Perl, Python, Rust, Swift and CPUSim64 code from `.src` programs. Includes the test programs, the `Utils` libraries and the language documentation. |
| [`ide/`](ide/README.md) | CodegenIDE, the desktop editor for Codegen, with an AI assistant that works with many LLM vendors and with Kiro CLI (releases and installers are published from this repository). |
| `lib/` | Prebuilt jars (Codegen, Utils, ANTLR) used by the IDE and the command-line scripts. |
| `aichat/` | The reusable AI chat panel used by the IDE. A git submodule of [richlesh/AIChat](https://github.com/richlesh/AIChat), also used by other projects. |

## Getting started

```bash
git clone --recurse-submodules https://github.com/richlesh/Codegen.git
cd Codegen
mvn clean package -pl ide -am      # build the IDE
ide/run.sh                         # start it
cd codegen && ./codegen.sh Example0 java    # generate code from the command line
```

`mvn test -pl codegen` runs the Codegen unit tests.

## License

GPL-3.0-or-later. See [codegen/LICENSE](codegen/LICENSE) and [ide/LICENSE](ide/LICENSE).
