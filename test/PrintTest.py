#!/usr/bin/env python3;
i = 32
j = -64

# Begin Main
b = True
B = False
f = 32.0
h = -128.0
s = "Hello"
print(("TRUE" if b else "FALSE") + " " + ("TRUE" if B else "FALSE"))
print(str(i) + " " + str(j), end="")
print(str(f) + " " + str(h))
print(s)
print(str(i) + " " + s + " " + str(f), end="")
print()
print(s + " " + str(h) + " " + str(j), end="")
print()
print(str(i) + " " + str(j) + " " + "Goodbye")
print("Goodbye" + " " + str(h) + " " + str(f))
