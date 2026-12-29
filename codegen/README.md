# Codegen 1.2.0

Codegen is a small, generic programming language and a translator that turns one
Codegen program into readable source code in seven languages:

| Target | Code | Generator class | Output |
|--------|------|-----------------|--------|
| C++ (C++20) | `cpp` | `org.pureprogrammer.CodegenCPPVisitor` | `.cpp` |
| Java | `java` | `org.pureprogrammer.CodegenJavaVisitor` | `.java` |
| JavaScript (Node.js) | `js` | `org.pureprogrammer.CodegenJavascriptVisitor` | `.js` |
| Perl 5 | `pl` | `org.pureprogrammer.CodegenPerlVisitor` | `.pl` |
| Python 3 | `py` | `org.pureprogrammer.CodegenPythonVisitor` | `.py` |
| Rust | `rs` | `org.pureprogrammer.CodegenRustVisitor` | `.rs` |
| Swift | `swift` | `org.pureprogrammer.CodegenSwiftVisitor` | `.swift` |

It is used to write the example programs on [Pure Programmer](https://pureprogrammer.org)
once and publish them in every language, so the versions stay consistent and can be
compared side by side. The generated code is meant to be read: it uses each language's
own idioms (classes, collections, exceptions, formatted output) rather than a common
runtime.

- [A first program](#a-first-program)
- [Language features](#language-features)
- [Requirements](#requirements)
- [Quick start](#quick-start)
- [Running the generator](#running-the-generator)
- [Helper scripts](#helper-scripts)
- [Pragmas](#pragmas)
- [The Utils support library](#the-utils-support-library)
- [Built-in functions](#built-in-functions)
- [Project layout](#project-layout)
- [How it works](#how-it-works)
- [Building from source](#building-from-source)
- [Testing](#testing)
- [Documentation](#documentation)
- [Related projects](#related-projects)
- [Version history](#version-history)
- [License](#license)

## A first program

```
BeginProgram: HelloWorld

BeginMain:
    PrintLine: "Hello, World!"
EndMain
EndProgram
```

Generated Python:

```python
#!/usr/bin/env python3;
# Begin Main
print("Hello, World!")
```

Generated Java:

```java
public class HelloWorld {

    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

The same program becomes `cout << "Hello, World!" << endl;` in C++,
`process.stdout.write(...)` in JavaScript, `print` in Perl, `println!` in Rust and `print` in Swift.

## Language features

The [Language Reference](docs/codegen.md) describes the language in full. In summary:

- **Program structure**: `BeginProgram:` / `EndProgram`, a `BeginMain:` block, and global
  variables, constants, functions, classes and enumerations between them
- **Types**: scalars (`bool`, `byte`, `char`, `short`, `int`, `long`, `double`, `string`,
  and more), optional types, lists `[T]`, maps `{K|V}`, tuples `«A|B|C»` and user-defined
  types
- **Declarations** with modifiers for constants, statics and finals; tuple unpacking
- **Operators**: arithmetic, numeric and string comparison, regular-expression match,
  logical, bitwise, string concatenation, ternary and casts
- **Output**: `Print:`, `PrintLine:` and formatted output with format specifications
- **Flow control**: `If` / `ElseIf` / `Else`, `Switch` / `Case`, `Break`, `Continue`
- **Loops**: ranges, C-style `for`, for-each, `While` and `Do` / `While`
- **Functions**: return values, void and static functions, async functions, in/out
  parameters, variadic arguments, and collections as arguments and results
- **Classes and enumerations**, with inheritance and interfaces
- **Exceptions**: throwing and catching, plus `Assert`, invariants and pre/postconditions
- **Input**: console input, command-line arguments and file I/O
- **Conditional compilation** with `BeginEval` on pragmas and the target language, and
  passthrough code for writing target-specific source directly
- **About 260 built-in functions** (math, strings, characters, collections, conversion,
  files, time and more) mapped to each language

## Requirements

Codegen is a Java program. To run the generator you need **Java 21 or later**.

To compile or run the generated code you need the tool chain for each target you use:

| Target | Needs |
|--------|-------|
| C++ | A C++20 compiler and the [`fmt`](https://github.com/fmtlib/fmt) library (linked with `-lfmt`) |
| Java | A JDK (`javac`, `java`) |
| JavaScript | Node.js. Programs that use `Utils` also need `npm install sprintf-js` in the output folder |
| Perl | Perl 5 |
| Python | Python 3. Programs that use `FRANGE` need `numpy` |
| Rust | `rustc` and `cargo`. The `test/rs_proj` project lists the crates the generated code uses |
| Swift | `swiftc`. Programs are built together with `Utils.swift` |

To build Codegen itself you need **Maven 3** as well.

## Quick start

This repository holds three modules (see the [top-level README](../README.md)); everything
below is run from this `codegen/` folder.

The generator ships prebuilt in `lib/`. Put a program in `src/test/resources/`, then
generate and run it from the project root:

```bash
./codegen.sh HelloWorld py           # src/test/resources/HelloWorld.src -> test/HelloWorld.py
./compile_and_run.sh HelloWorld py   # runs it and saves the output in test/output/

./runalltests.sh HelloWorld          # generate, compile and run in all seven languages
```

Command-line arguments for the program go after the language code:
`./compile_and_run.sh GuideArgs py Ann Bob`.

## Running the generator

Each target language has its own generator class. Run it with the jars in `lib/` on the
class path:

```bash
java -cp "lib/*" org.pureprogrammer.CodegenCPPVisitor --source=HelloWorld.src --dest=HelloWorld.cpp
```

| Option | Meaning |
|--------|---------|
| `--source=FILE` | The Codegen program to read. Without it the program is read from standard input. |
| `--dest=FILE` | The file to write (UTF-8). Without it the code is written to standard output. |
| `--verbose=N` | How much the generator reports while it works (default 2). |

Warnings, such as a feature the target language doesn't support, are printed to the
console with the source line number. For example, C++ has no `finally` blocks:

```
Warning on line 823: C++ doesn't support finally/defer blocks!
```

## Helper scripts

The scripts work on the folders described in [Project layout](#project-layout) and are run
from the project root.

| Script | What it does |
|--------|--------------|
| `codegen.sh NAME LANG` | Generates `test/NAME.LANG` from `src/test/resources/NAME.src` |
| `compile_and_run.sh NAME LANG [ARGS...]` | Compiles (if needed) and runs `test/NAME.LANG`, saving its output in `test/output/NAME.LANG.out` |
| `runalltests.sh NAME [ARGS...]` | Runs both of the above for all seven languages |
| `makeall.sh` | Builds the generator (`mvn package`) |
| `run_antlr.sh` | Regenerates the parser from the ANTLR grammars (see [Building from source](#building-from-source)) |
| `compile_all_utils.sh` | Builds the `Utils` libraries and copies them to `test/`, the unit-test folder and the Pure Programmer example folders |

`compile_and_run.sh` finds `rustc` and `swiftc` on your `PATH`. For C++ it adds the
Homebrew `fmt` locations (`/opt/homebrew`) when they exist; if your libraries live
somewhere else, adjust the `cppflags` line near the top of the script.

## Pragmas

Pragmas switch on generator features. Program-wide pragmas are normally placed before
`BeginProgram:`; since 1.2.0 they also work when written directly inside the program.

```
Pragma: UseUnicode
Pragma: UseCmdArgs
Pragma: UseUtils

BeginProgram: MyProgram
...
```

| Pragma | Effect |
|--------|--------|
| `UseUtils` | Include the `Utils` support library. Many built-in functions need it. |
| `UseCmdArgs` | Enable command-line arguments (`ARGC`, `program_arg()`). |
| `UseUnicode` | Enable Unicode output. C++ and Perl need it to print non-ASCII text; in C++ it switches strings to `wstring` and sets up a UTF-8 locale. |
| `DEBUG` | Generate assertions and `Debug:` statements. |
| `MainReturnsResult` | Rust only: `main` returns a `Result`, so errors can be propagated with `?`. |

A pragma can also have a value, such as `Pragma: MaxItems = 3`. Programs can test pragmas,
and the `language` pragma that holds the target code, with `BeginEval` to include code only
for some targets.

## The Utils support library

Some built-in functions, and features such as formatted output, need helper code that a
language's standard library doesn't provide. Each target has a `Utils` library in `utils/`:

| Target | File |
|--------|------|
| C++ | `Utils.hpp` |
| Java | `Utils-<version>.jar` (built from `Utils.java` and `Tuple.java` in `src/main/java`) |
| JavaScript | `Utils.js` |
| Perl | `Utils.pm` |
| Python | `Utils.py` |
| Rust | `utils.rs` |
| Swift | `Utils.swift`, compiled to `libUtils.dylib` and `Utils.swiftmodule` |

A program uses them with `Pragma: UseUtils`. Copy the file for your target next to the
generated code; `compile_all_utils.sh` builds them and keeps the copies in `test/` up to
date.

## Built-in functions

Built-in functions are defined in `src/main/resources/codegen_funcs.txt`. Each entry gives
the function's generic signature and how to write it in each language:

```
build_header(<string>) => <string>
    default: Utils.buildHeader({1})
    cpp:     Utils::buildHeader({1})
    pl:      Utils::buildHeader({1})
    rs:      utils::buildHeader({1})
```

`{1}`, `{2}`, ... are the call's arguments, `{0}` passes all of them in order, and
`default:` applies to languages without their own line. Types are written as in the
language: `<int>`, `[double]`, `{string|double}`, `«int|int|int»`. The
[Functions Reference](docs/function_ref.md) lists every function.

## Project layout

```
Codegen/
├── pom.xml                      Maven build (version, dependencies, jar packaging)
├── lib/                         Prebuilt generator and libraries
│   ├── Codegen-<version>.jar
│   ├── Utils-<version>.jar
│   └── antlr-4.13.0-complete.jar
├── src/main/grammar/            ANTLR grammars
│   ├── Codegen.g4               The Codegen language
│   └── Macrodef.g4              The built-in function definition format
├── src/main/java/org/pureprogrammer/
│   ├── CodegenGenericLanguageVisitor.java   Shared generator logic
│   ├── Codegen<Language>Visitor.java        One generator per target language
│   ├── CodegenParser.java, CodegenLexer.java, ...   Generated by ANTLR
│   ├── MacrodefFileVisitor.java             Reads codegen_funcs.txt
│   └── Utils.java, Tuple.java               Java Utils library
├── src/main/resources/
│   └── codegen_funcs.txt        Built-in function definitions
├── src/test/java/               JUnit tests
├── src/test/resources/          Example and test programs (.src)
├── test/                        Generated code, compiled programs and Utils copies
│   └── output/                  Output captured by compile_and_run.sh
├── utils/                       Utils libraries for each target
├── docs/                        Documentation (Markdown and HTML)
└── *.sh                         Helper scripts
```

## How it works

1. **Parsing.** The program is parsed with an [ANTLR 4](https://www.antlr.org) parser
   generated from `src/main/grammar/Codegen.g4`.
2. **Built-in functions.** `codegen_funcs.txt` is read with a second, smaller grammar
   (`Macrodef.g4`) into a table of per-language templates.
3. **Generation.** A visitor walks the parse tree and returns the target source as text.
   `CodegenGenericLanguageVisitor` holds everything the languages share: scopes and the
   symbol table, type tracking, name styles, pragmas, comments and formatting. Each
   `Codegen<Language>Visitor` overrides what differs, such as declarations, types,
   exceptions, output and the program's includes or imports.
4. **Assembly.** The includes, imports and namespaces collected along the way are sorted,
   de-duplicated and placed at the top of the file.

## Building from source

```bash
mvn package          # or ./makeall.sh
```

This compiles the generator, writes `lib/Codegen-<version>.jar` and rebuilds `Utils-<version>.jar`
in `lib/` and `utils/`. If the build picks up stale files from earlier builds, use
`mvn clean package`.

After changing a grammar, regenerate the parser and lexer first:

```bash
./run_antlr.sh       # writes CodegenParser.java etc. into src/main/java/org/pureprogrammer
```

## Testing

- **Unit tests.** `mvn test` runs the JUnit tests in `src/test/java`: one class per target
  language, the shared generator tests, and tests for `Utils` and `Tuple`.
- **Multi-source tests.** Each language's test translates the programs in
  `src/test/resources/UnitTestScripts.msrc` and compares the result with
  `src/test/resources/UnitTestScripts.<language>.msrc`.
  To regenerate the expected files, comment out the assertion in
  `CodegenGenericLanguageVisitorTest.runScripts()`, run the tests, and copy the new
  `.msrc` files into `src/test/resources`.
- **Running the generated tests.** `perl src/test/resources/split_and_run_msrc.pl py`, run
  from the project root, splits `UnitTestScripts.py.msrc` into programs in `test/` and runs
  them; use any language code in place of `py`.
- **End-to-end.** `./runalltests.sh Example0` generates, compiles and runs one program in
  all seven languages, so the outputs in `test/output/` can be compared.

## Documentation

| Document | Contents |
|----------|----------|
| [Programmer Guide](docs/programmer_guide.md) | A tutorial: from HelloWorld through types, control flow, functions, collections, classes, exceptions, input and files, handling language differences, and a worked example |
| [Language Reference](docs/codegen.md) | The complete language |
| [Functions Reference](docs/function_ref.md) | Every built-in function and its arguments |

HTML versions of these pages are in `docs/` and online at
[pureprogrammer.org/Codegen/docs](https://pureprogrammer.org/Codegen/docs/).

## Related projects

- **[CodegenIDE](https://pureprogrammer.org/CodegenIDE/docs/)**: a desktop editor for
  Codegen with syntax highlighting, side-by-side preview of the generated code, one-click
  generate, compile and run, and an AI assistant that knows the Codegen documentation.
- **[Pure Programmer](https://pureprogrammer.org)**: programming lessons whose examples are
  written in Codegen and published in all seven languages.

## Version history

- **1.2.0**
  - Program-wide pragmas (`UseUnicode`, `UseUtils`, `UseCmdArgs`, `MainReturnsResult`)
    now work when written inside `BeginProgram:`. Before, they took effect too late: in
    C++ a `UseUnicode` there left out `<clocale>`, `<codecvt>` and the `utf8loc` locale
    while `main()` still used it.
  - Updated documentation pages and Programmer Guide; removed the highlight.js syntax files
    (now kept with CodegenIDE).
- **1.1.0**: Programmer Guide, generator fixes, and syntax highlighting definitions.

## License

Codegen is licensed under the [GNU General Public License v3.0](LICENSE).

© Richard Lesh
