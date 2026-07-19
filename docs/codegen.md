<link rel="stylesheet" href="styles.css">

# Codegen Language Reference

Codegen is a generic programming language designed to be transpiled into multiple target languages including C++, Java, JavaScript, Perl, Python, Rust, and Swift. Programs are written in `.src` files using a keyword-prefixed syntax that maps to common programming constructs across all supported targets.

---

## Table of Contents

- [Program Structure](#program-structure)
- [Pragmas](#pragmas)
- [Comments](#comments)
- [Data Types](#data-types)
- [Variable Declarations](#variable-declarations)
- [Operators](#operators)
- [Output](#output)
- [Control Flow](#control-flow)
- [Loops](#loops)
- [Functions](#functions)
- [Classes](#classes)
- [Enumerations](#enumerations)
- [Exception Handling](#exception-handling)
- [Conditional Compilation](#conditional-compilation)
- [Built-in Functions](#built-in-functions)
- [Passthrough](#passthrough)

---

## Program Structure

Every Codegen program has a standard structure:

```
BeginProgram: ProgramName

BeginMain:
    ... statements ...
EndMain
EndProgram
```

Global declarations (variables, functions, classes, enums) can appear between `BeginProgram:` and `BeginMain:`.

### Example

```
BeginProgram: HelloWorld

BeginMain:
    PrintLine: "Hello, World!"
EndMain
EndProgram
```

---

## Pragmas

Pragmas configure compiler behavior and are placed at the top of the file, before `BeginProgram:`.

```
Pragma: Name
Pragma: Name = Value
```

### Common Pragmas

| Pragma | Description |
|--------|-------------|
| `UseUnicode` | Enable Unicode/codepoint support |
| `UseCmdArgs` | Enable command-line argument handling |
| `UseUtils` | Include utility functions |

### Example

```
Pragma: UseUnicode
Pragma: UseCmdArgs
Pragma: UseUtils

BeginProgram: MyProgram
...
```

---

## Comments

### Single-line Comment

Single line comments are passed through to the transpiled code.

```
Comment: This is a single-line comment
```

### Block Comment

Block comments are passed through to the transpiled code.

```
BeginComment:
This is a multi-line comment.
It can span several lines.
EndComment
```

### Codegen Comments

Lines beginning with `#` (at column 0) are treated as Codegen source comments and are skipped.  They do not get put in the transpiled code.  These comments can also be placed at the end of code lines.

```
# This is a single-line comment that gets discarded
expr # inline comment
```

---

## Data Types

### Scalar Types

Scalar types are denoted with angle brackets:

| Syntax | Description |
|--------|-------------|
| `<int>` | Integer |
| `<long>` | Long integer |
| `<double>` | Double-precision floating point |
| `<float>` | Floating point |
| `<string>` | String |
| `<char>` | Character |
| `<char*>` | Character pointer / mutable string reference |
| `<bool>` | Boolean |
| `<byte>` | Byte |
| `<short>` | Short integer |
| `<codepoint_t>` | Unicode codepoint |
| `<ifilehandle>` | Input file handle |
| `<ofilehandle>` | Output file handle |
| `<io_exception>` | I/O exception type |

### Optional Types

Append `?` to make any type optional (nullable):

```
<int>?        // optional int
<string>?     // optional string
≤Complex≥?    // optional user type
```

Use `!` to force-unwrap an optional value:

```
variable!
```

### List Types

Lists use square bracket notation:

```
[<int>]          // list of int
[<string>]       // list of string
[[<int>]?]       // list of optional lists of int (nested)
```

### Map Types

Maps use curly brace notation with key and value types separated by `|`:

```
{<string>|<string>}    // map from string to string
{<int>|<double>}       // map from int to double
```

### Tuple Types

Tuples use angle-quote notation (`«»`) with types separated by `|`:

```
«<string>|<int>»             // tuple of string and int
«<int>|<double>|<string>»    // tuple of int, double, and string
```

### User-Defined Types

User types use the `≤≥` delimiters:

```
≤Complex≥       // user type Complex
≤CompassPoint≥  // user type CompassPoint
```

---

## Variable Declarations

### Scalar Variables

```
ScalarDecl: <type> name = value
ScalarDecl: const <type> name = value
ScalarDecl: final <type> name = value
ScalarDecl: static <type> name = value
```

Multiple variables can be declared in one statement:

```
ScalarDecl: <int> x = 0, y = 1, z = 2
```

### Modifiers

| Modifier | Description |
|----------|-------------|
| `const` / `final` | Immutable variable |
| `static` | Static (class-level or global) |
| `auto` | Auto-inferred type (used in loops) |

### List Variables

Lists can be declared in various ways.  The first form creates an empty expandable list.  The second form creates a list initialized with values.  The third form is used to assign one list to another.  The final form declares a fixed size list.

```
ListDecl: [<type>] name                        // empty list
ListDecl: [<type>] name := val1, val2, val3    // initialized list
ListDecl: [<type>] name = expr                 // assign from expression
ListDecl: [<type>] name[size]                  // sized list
```

### Map Variables

Maps can be declared in various ways.  The first form declares an empty map.  The second creates a map that is pre-initialized with values.  The final form is for assigning one map to another.

```
MapDecl: {<keyType>|<valueType>} name               // empty map
MapDecl: {<keyType>|<valueType>} name := k1=>v1, k2=>v2   // initialized map
MapDecl: {<keyType>|<valueType>} name = expr         // assign from expression
```

### Tuple Variables

Tuples are immutable so they must be intialized with values or with another tuple.

```
TupleDecl: «<type1>|<type2>» name := val1, val2
TupleDecl: «<type1>|<type2>|<type3>» name = expr
```

### User Type Variables

User defined variable types must be initialized with a value/args that would be passed to the constructor.  The `new` form creates a dynamically allocated object.

```
UserTypeDecl: ≤TypeName≥ name = new TypeName(args)
UserTypeDecl: const ≤TypeName≥ name = value
```

### Tuple Unpacking

```
UnpackTuple: tupleExpr -> var1, var2, var3
```

---

## Operators

### Assignment

```
Assign: variable = expr
Assign: variable += expr
Assign: variable -= expr
Assign: variable *= expr
Assign: variable /= expr
Assign: variable %= expr
Assign: variable <<= expr
Assign: variable >>= expr
Assign: variable &= expr
Assign: variable |= expr
Assign: variable ^= expr
Assign: variable &&&= expr    // string concatenation assignment
```

### Arithmetic Operators

| Operator | Description |
|----------|-------------|
| `+` | Addition |
| `-` | Subtraction |
| `*` | Multiplication |
| `/` | Division |
| `//` | Integer division |
| `%` | Modulus |
| `**` | Exponentiation |

### Comparison Operators (Numeric)

| Operator | Description |
|----------|-------------|
| `==` | Equal to |
| `!=` | Not equal to |
| `<` | Less than |
| `>` | Greater than |
| `<=` | Less than or equal |
| `>=` | Greater than or equal |

### Comparison Operators (String)

| Operator | Description |
|----------|-------------|
| `eq` | String equal |
| `ne` | String not equal |
| `lt` | String less than |
| `gt` | String greater than |
| `le` | String less than or equal |
| `ge` | String greater than or equal |

### Regular Expression Operators

| Operator | Description |
|----------|-------------|
| `=~` | Matches regex |
| `!~` | Does not match regex |

### Logical Operators

| Operator | Description |
|----------|-------------|
| `&&` | Logical AND |
| `\|\|` | Logical OR |
| `!` | Logical NOT |

### Bitwise Operators

| Operator | Description |
|----------|-------------|
| `&` | Bitwise AND |
| `\|` | Bitwise OR |
| `^` | Bitwise XOR |
| `~` | Bitwise NOT |
| `<<` | Left shift |
| `>>` | Arithmetic right shift |
| `>>>` | Logical right shift |

### String Concatenation

The `&&&` operator concatenates strings:

```
ScalarDecl: <string> full = first &&& " " &&& last
```

### Ternary Operator

```
condition ? trueExpr : falseExpr
```

---

## Output

### Print (no newline)

```
Print: expr
Print: expr1, expr2, expr3
```

### PrintLine (with newline)

```
PrintLine: expr
PrintLine: expr1, expr2, expr3
PrintLine:                        // prints just a newline
```

### Formatted Output

Use the `format()` function with positional format specifiers:

```
PrintLine: format("{0:d} + {1:d} = {2:d}", a, b, a + b)
PrintLine: format("{0:s} is {1:.2f}", name, value)
```

Format specifiers follow the pattern `{index:format}`:
- `d` — integer
- `f` — floating point
- `.Nf` — floating point with N decimal places
- `s` — string
- `c` — character
- `x` — hexadecimal

---

## Control Flow

### If / ElseIf / Else

```
BeginIf: condition
    ... statements ...
ElseIf: condition
    ... statements ...
Else:
    ... statements ...
EndIf
```

### Switch / Case

```
BeginSwitch: expr
    Case: value1
        ... statements ...
    Case: value2, value3
        ... statements ...
    Default:
        ... statements ...
EndSwitch
```

### Break and Continue

```
Break:
Continue:
```

---

## Loops

### For Loop with Range

```
BeginFor: auto i in XRANGE(start, end)
    ... statements ...
EndFor

BeginFor: <int> i in IRANGE(start, end)
    ... statements ...
EndFor

BeginFor: <int> i in IRANGE(start, end, step)
    ... statements ...
EndFor
```

**Range functions:**
- `XRANGE(start, end)` — exclusive of end (like Python's `range`)
- `XRANGE(start, end, step)` — exclusive of end with step
- `IRANGE(start, end)` — inclusive of end
- `IRANGE(start, end, step)` — inclusive with step
- `FRANGE(start, end, step)` — floating-point range

### C-style For Loop

```
BeginFor: initExpr; condExpr; incrExpr
    ... statements ...
EndFor
```

### For-Each Loop

```
BeginForEach: auto item in collection
    ... statements ...
EndForEach
```

### While Loop

```
BeginWhile: condition
    ... statements ...
EndWhile
```

### Do-While Loop

```
BeginDoWhile:
    ... statements ...
EndDoWhile: condition
```

---

## Functions

### Function Definition

```
BeginFunction: returnType functionName(argType1 arg1, argType2 arg2)
    ... statements ...
    Return: value
EndFunction
```

### Void Functions

```
BeginFunction: void doSomething(<int> x)
    PrintLine: x
EndFunction
```

### Static Functions

```
BeginFunction: static void helper(<int> n)
    ... statements ...
EndFunction
```

### Async Functions

```
BeginFunction: async void readFile(<string> path) throws <io_exception>
    ... statements ...
EndFunction
```

### Function Calls

```
Statement: functionName(arg1, arg2)
Expression: functionName(arg1, arg2)
```

### Functions Returning Collections

```
BeginFunction: [<string>] reverseList([<string>] x)
    ListDecl: [<string>] y
    ...
    Return: y
EndFunction
```

### Inout Parameters

Use `inout` for pass-by-reference parameters:

```
BeginFunction: void swap(inout <int> a, inout <int> b)
    ...
EndFunction
```

### Variadic Arguments

```
BeginFunction: void printAll(<string> first, ...)
    ...
EndFunction
```

---

## Classes

### Class Definition

```
BeginClass: ClassName
Private:
    ScalarDecl: <type> field1
    ScalarDecl: <type> field2

Public:
    BeginFunction: void __INIT(<type> param1, <type> param2)
        Assign: field1 = param1
        Assign: field2 = param2
    EndFunction

    BeginFunction: <type> methodName()
        Return: field1
    EndFunction
EndClass
```

### Key Features

- **Constructor:** Named `__INIT`
- **Access modifiers:** `Public:`, `Private:`, `Protected:`
- **Inheritance:** `BeginClass: Child extends Parent`
- **Interfaces:** `BeginClass: MyClass implements Interface1, Interface2`
- **`this` keyword:** Reference the current object

### Object Creation and Method Calls

```
UserTypeDecl: ≤ClassName≥ obj = new ClassName(arg1, arg2)
Statement: obj.methodName()
ScalarDecl: <type> result = obj.methodName()
PrintLine: obj.toString()
```

### Method Chaining

```
PrintLine: a.add(b).toString()
```

---

## Enumerations

### Enum Definition

```
BeginEnum: EnumName := VALUE1, VALUE2, VALUE3
```

### Enum with Explicit Values

```
BeginEnum: Color := RED = 1, GREEN = 2, YELLOW = 3, BLUE = 4
```

### Enum Usage

```
UserTypeDecl: ≤EnumName≥ var = EnumName::VALUE1
```

### Static Enum Access

```
CompassPoint::NORTH
Color::RED
```

### Enum Utility Functions

| Function | Description |
|----------|-------------|
| `enumToString(e)` | Convert enum value to string |
| `enumToInt(e)` | Convert enum value to integer |
| `intToEnum("EnumName", n)` | Convert integer to enum value |

---

## Exception Handling

### Try / Catch

```
BeginTry:
    CanThrow: riskyOperation()
Catch: <exception_type> variableName
    ... handle error ...
Catch: ...
    ... catch-all handler ...
EndTry
```

### Throwing Exceptions

```
Throw: <io_exception> : "Error message"
```

### Finally / Defer

```
BeginTry:
    BeginFinally:
        ... cleanup code ...
    EndFinally
    CanThrow: riskyOperation()
Catch: <io_exception> ex
    PrintLine: exception_msg(ex)
EndTry
```

### Functions That Throw

```
BeginFunction: void readFile(<string> path) throws <io_exception>
    ...
EndFunction
```

### CanThrow Statement

Use `CanThrow:` to mark expressions that may throw exceptions:

```
CanThrow: await readTextFile(filespec)
CanThrow: result = dangerousFunction()
```

---

## Conditional Compilation

The `BeginEval` / `EndEval` construct allows language-specific code paths. This is essential because target languages sometimes require different approaches for the same operation.

```
BeginEval: language =~ m/py|swift/
    ... Python/Swift specific code ...
ElseIfEval: language =~ m/cpp|java/
    ... C++/Java specific code ...
ElseEval:
    ... default code for other languages ...
EndEval
```

### Eval Expressions

| Expression | Description |
|------------|-------------|
| `language =~ m/pattern/` | Language matches regex |
| `language !~ m/pattern/` | Language doesn't match regex |
| `pragma_name` | Pragma is defined/true |
| `!pragma_name` | Pragma is not defined/false |
| `pragma == value` | Pragma equals integer value |
| `pragma eq "value"` | Pragma equals string value |
| `true` / `false` | Boolean literals |

### Language Codes

| Code | Language |
|------|----------|
| `cpp` | C++ |
| `java` | Java |
| `js` | JavaScript |
| `pl` | Perl |
| `py` | Python |
| `rs` | Rust |
| `swift` | Swift |

---

## Built-in Functions

### Type Casting

| Function | Description |
|----------|-------------|
| `string(expr)` | Convert to string |
| `int(expr)` | Convert to int |
| `long(expr)` | Convert to long |
| `double(expr)` | Convert to double |
| `char(expr)` | Convert to char |
| `byte(expr)` | Convert to byte |
| `short(expr)` | Convert to short |
| `int16(expr)` | Convert to 16-bit int |
| `int32(expr)` | Convert to 32-bit int |
| `int64(expr)` | Convert to 64-bit int |

### Null Check

| Function | Description |
|----------|-------------|
| `isNull(expr)` | Check if value is null |

### Collection Functions

| Function | Description |
|----------|-------------|
| `listsize(list)` | Get list size |
| `mapsize(map)` | Get map size |
| `mapkeys(map)` | Get map keys |
| `mapkeysAsList(map)` | Get map keys as a list |
| `push(list, value)` | Append to list |
| `isEmptyMap(map)` | Check if map is empty |
| `mapContains(map, key)` | Check if map contains key |
| `mapRemove(map, key)` | Remove key from map |
| `listToString(list)` | Convert list to string |
| `mapToString(map)` | Convert map to string |
| `tupleToString(tuple)` | Convert tuple to string |
| `tuple(v1, v2, ...)` | Create a tuple |

### String Functions

| Function | Description |
|----------|-------------|
| `strlen(str)` | Get string length |
| `find(str, substr)` | Find substring position |
| `char_at(str, index)` | Get character at index |
| `codepoint_at(str, index)` | Get codepoint at index |
| `tolower(c)` | Convert to lowercase |
| `toupper(c)` | Convert to uppercase |
| `format(fmt, ...)` | Formatted string |

### Conversion Functions

| Function | Description |
|----------|-------------|
| `stoi_w_default(str, default)` | String to int with default |
| `stol_w_default(str, default)` | String to long with default |
| `stod_w_default(str, default)` | String to double with default |
| `Double(x)` | Cast to double |

### Math Functions

| Function | Description |
|----------|-------------|
| `sqrt(x)` | Square root |
| `pow(x, y)` | Power |
| `exp(x)` | Exponential |
| `log(x)` | Natural logarithm |
| `sin(x)` | Sine |
| `cos(x)` | Cosine |
| `atan(x)` | Arctangent |
| `abs(x)` | Absolute value |
| `max(a, b)` | Maximum |
| `min(a, b)` | Minimum |
| `sgn(x)` | Sign function |
| `pi()` | Pi constant |

### I/O Functions

| Function | Description |
|----------|-------------|
| `openFileRead(path)` | Open file for reading |
| `close(handle)` | Close file handle |
| `getcodepoint(var, handle)` | Read a codepoint |
| `putcodepoint(cp)` | Write a codepoint |
| `utf8mode(handle)` | Set UTF-8 mode |
| `isBad(handle)` | Check if file handle is invalid |

### Program Functions

| Function | Description |
|----------|-------------|
| `program_arg(n)` | Get command-line argument n |
| `program_args_equal(n)` | Check if arg count equals n |
| `program_args_not_equal(n)` | Check if arg count doesn't equal n |
| `exit(code)` | Exit program with code |
| `toOwned(expr)` | Create an owned copy of value |
| `global(var)` | Declare access to global variable |

### Constants

| Constant | Description |
|----------|-------------|
| `PROGRAM_NAME` | Program name |
| `ARGC` | Argument count |
| `EOF` | End of file marker |
| `STRING_NOT_FOUND` | String search not-found sentinel |

---

## Passthrough

Passthrough allows embedding target-language-specific code directly:

```
Statement: @@@target_language_code@@@
```

This is typically used within `BeginEval` blocks for language-specific operations.

---

## Subscript Access

### List Subscript

```
list[index]
```

### Map Lookup

```
map{key}
```

### Tuple Subscript

Tuples use 1-based indexing with angle quotes:

```
tuple«1»    // first element
tuple«2»    // second element
```

---

## Object Instantiation

```
new ClassName(arg1, arg2)
new List [<type>](args)
new Map {<keyType>|<valueType>}(entries)
```

---

## Static Members

Static members and methods are accessed with the `::` operator:

```
ClassName::MEMBER
ClassName::methodName(args)
```

---

## Assertions and Contracts

| Statement | Description |
|-----------|-------------|
| `Assertion: expr` | Runtime assertion |
| `Assertion: expr : "message"` | Assertion with message |
| `Precondition: expr : "message"` | Function precondition |
| `Postcondition: expr : "message"` | Function postcondition |
| `Invariant: expr : "message"` | Loop/class invariant |

### Example

```
BeginFunction: ≤Complex≥ recip()
    ScalarDecl: final <double> magSquared = real * real + imaginary * imaginary
    Precondition: magSquared != 0. : "Can't compute reciprocal of 0+0i"
    Return: new Complex(real / magSquared, -imaginary / magSquared)
EndFunction
```

---

## Blocks

Group statements in a block:

```
BeginBlock:
    ... statements ...
EndBlock
```

---

## Debug Statement

```
Debug: expr
Debug: condition : expr1, expr2
```

---

## Delete Statement

```
Delete: object
```

---

## Complete Example

```
BeginComment:
This program demonstrates the Chromatic Scale using
math and list operations.

Copyright © 2017 Richard Lesh.  All rights reserved.
EndComment

Pragma: UseUtils

BeginProgram: ChromaticScale

ScalarDecl: const <double> A0_frequency = 27.5
ListDecl: [<string>] chromatic_scale := "A","A#","B","C","C#","D","D#","E","F","F#","G","G#"
ScalarDecl: const <string> output_fmt = "{0:s}{1:d} = {2:.4f} Hz"

BeginMain:
    ScalarDecl: <int> octave = 4
    BeginIf: program_args_equal(1)
        Assign: octave = stoi_w_default(program_arg(1), 0)
    EndIf

    ScalarDecl: const <double> half_step = pow(2.0, 1.0/12.0)
    ScalarDecl: <double> frequency = A0_frequency
    BeginIf: octave > 0
        Assign: frequency *= pow(2.0, Double(octave))
    EndIf
    BeginFor: <int> i in XRANGE(0, 12)
        BeginIf: chromatic_scale[i] eq "C"
            Assign: octave += 1
        EndIf
        PrintLine: format(output_fmt, chromatic_scale[i], octave, frequency)
        Assign: frequency *= half_step
    EndFor
    PrintLine: format(output_fmt, chromatic_scale[0], octave, frequency)
EndMain
EndProgram
```

---

## Code Generation

To generate target language source from a `.src` file:

```bash
./codegen.sh ProgramName cpp|java|js|pl|py|rs|swift
```

To compile and run the generated code:

```bash
./compile_and_run.sh ProgramName cpp|java|js|pl|py|rs|swift
```

©2026 Richard Lesh.  All rights reserved.

[Codegen](https://pureprogrammer.org/Codegen/docs) | [CodgenIDE](https://glowingcat.com/CodegenIDE) | [Pure Programmer](https://pureprogrammer.org)    | [Glowing Cat Software](https://glowingcat.com)