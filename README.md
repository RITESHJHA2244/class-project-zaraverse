# Zara Interpreter

This is a simple interpreter for a custom programming language called Zara. It is built using Java and includes a tokenizer, parser, and executor.

## Features
- **Variables**: Use `set` to create and update variables.
- **Arithmetic**: Supports basic math like `+`, `-`, `*`, and `/`.
- **Output**: Use `show` to print values or strings.
- **Conditions**: Use `when` for simple if-statements.
- **Loops**: Use `loop` to repeat commands.

## Example Code

### Basic Math and Variables (program1.txt)
```
set x = 10
set y = 5
set result = x + y
show result
```

### Strings and Printing (program2.txt)
```
set name = "Sitare"
show name
show "Hello from ZARA"
```

### If Statements (program3.txt)
```
set score = 90
when score > 50:
    show "You passed!"
```

### Loops (program4.txt)
```
set i = 1
loop 3:
    show i
    set i = i + 1
```

## How to Run

1. **Compile**:
   ```
   javac *.java
   ```

2. **Run**:
   ```
   java Main program1.txt
   ```

## Project Files
- **Main.java**: Starting point of the program.
- **Tokenizer.java**: Breaks the code into tokens.
- **Parser.java**: Understands the structure of the code.
- **Interpreter.java**: Runs the parsed code.
- **Environment.java**: Stores variable values.
