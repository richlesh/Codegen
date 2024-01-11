#!/usr/bin/env python3;
i, j = 32, -64

# Begin Main
f, h = 32.0, -128.0
s = "Hello"
print(str(i) + str(j), end="")
print(str(f) + str(h))
print(s)
print(str(i) + s + str(f), end="")
print()
print(s + str(h) + str(j), end="")
print()
i = 64
j = 128
print(str(i) + str(j) + "Goodbye")
print("Goodbye" + str(h) + str(f))
