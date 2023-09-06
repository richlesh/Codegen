#!/usr/bin/env python3;
###############################################################################
# This program tests basic language features.
# 
# Supply a command line argument of "assertion", "invariant", "precondition"
# or "postcondition" to test assertions with messages.  Use "assert" to test
# assertion without message.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

import Utils
import math
import numpy
import subprocess
import sys

global_bool_const_k = True
global_byte_const_k = 0x7f
global_char_const_k = "a"
global_short_const_k = 32767
global_int16_const_k = 0x7fff
global_int_const_k = 2147483647
global_int32_const_k = 0x7fffffff
global_long_const_k = 9223372036854775807
global_int64_const_k = 0x7fffffff
global_double_const_k = 3.141593
global_string_const_k = "Hello, World!"
global_getbyte_t_const_k = 65
global_codepoint_t_const_k = 65536

def bubba_func(a, b, c, d) :
	return a + b + str(c) + str(d)

def thrower1() :
	raise ValueError("Test Throw 1")

def thrower2() :
	raise RuntimeError("Test Throw 2")

# One line comment

# Begin Main
print("Debug Test")
Utils.debug(global_bool_const_k, "Should see this debug statement.")
Utils.debug(not global_bool_const_k, "Should not see this debug statement.")
Utils.debug(True, "Should see this debug statement also.")
Utils.debug(True, str(123) + str(456) + str(768) + " Concat debug.")

print("UseUnicode Test")
print("Unicode")

print("Utils Test")
print("Utils")

print("Language Pragma eq Test")
sourceLang = "Source Language: "
print(sourceLang + "py")

print("Language Pragma Regex Test")
print(sourceLang + "py or rs")

print("UseCmdArgs Integer Test")
print("UseCmdArgs == 1")

print("UseCmdArgs Test")
print("Program: " + sys.argv[0])
print("ARGC: " + str((len(sys.argv) - 1)))

if (len(sys.argv) >= 2) :
	print("Command Arg 1: " + sys.argv[1])
	assert sys.argv[1] != "assertion", "Assertion bummer"
	assert sys.argv[1] != "invariant", "Invariant bummer"
	assert sys.argv[1] != "precondition", "Precondition bummer"
	assert sys.argv[1] != "postcondition", "Postcondition bummer"
	assert sys.argv[1] != "assert", "sys.argv[1] != \"assert\""

if (len(sys.argv) >= 3) :
	print("Command Arg 2: " + sys.argv[2])

a = "C-3PO"
b = 32
c = 3.1415
d = True
e = "e"

print(str(global_bool_const_k))
print(str(global_byte_const_k))
print(str(global_char_const_k))
print(str(global_short_const_k))
print(str(global_int16_const_k))
print(str(global_int_const_k))
print(str(global_int32_const_k))
print(str(global_long_const_k))
print(str(global_int64_const_k))
print(str(global_double_const_k))
print(global_string_const_k)
print(str(global_getbyte_t_const_k))
print(str(global_codepoint_t_const_k))

print(a)
print(str(b))
print(str(c))
print(str(d))
print(str(e))

a = "Goodbye"
b = 128
c = 1.23
d = False
e = "f"

print(a)
print(str(b))
print(str(c))
print(str(d))
print(str(e))

print("Hello, world " + a, end="")
print(str("-"), end="")
print(str(b))
b = 326
print("Hello, world " + a + str("-") + str(b))
print("Hello, \x52\u00ed\u00E7\u0125 \u263A😎 \U0001F648\U0001F649\U0001F64a")
print(str("\"") + str("\t") + str("'") + str("\n"), end="")
print("'\t\"\t$fred[$x]\t@barney\t$wilma{$x}\t%betty\n", end="")

four = 4
b = 2 + Utils.ipow(b, 3) * four
print(str(b))
assert b == 138583906, "b == 138583906"
print(str(Utils.ipow(2, 50)))
assert Utils.ipow(2, 50) == 1125899906842624, "Utils.ipow(2, 50) == 1125899906842624"
c = math.pow((2.0 / 5.0), 4.0)
print(str(math.trunc(c * 10000.0)))
assert math.trunc(c * 10000.0) == 256, "math.trunc(c * 10000.0) == 256"
d = False if a == "C-3PO" else True
assert d, "d"
a = a + " R2-D2 " + str(42)
print(a)
assert a == "Goodbye R2-D2 42", "a == \"Goodbye R2-D2 42\""
d = True if a == "R2-D2" else False
assert not d, "not d"
d = not d
assert d, "d"
print("b: " + str(b) + " = 0x" + Utils.toHex(b))
b = Utils.complement32(b)
print("~b: " + str(b) + " = 0x" + Utils.toHex(b))
assert b == -138583907, "b == -138583907"
b = Utils.complement32(b)
print("~~b: " + str(b) + " = 0x" + Utils.toHex(b))
assert b == 138583906, "b == 138583906"
b = -b
c = -c
assert math.trunc(c * 10000.0) == -256, "math.trunc(c * 10000.0) == -256"
assert not (b > 16), "not (b > 16)"
assert b < 16, "b < 16"
assert not (b >= 16), "not (b >= 16)"
assert b <= 16, "b <= 16"
assert not (b == 16), "not (b == 16)"
assert b != 16, "b != 16"
assert not (a > "abc"), "not (a > \"abc\")"
assert a < "abc", "a < \"abc\""
assert not (a >= "abc"), "not (a >= \"abc\")"
assert a <= "abc", "a <= \"abc\""
assert not (a == "abc"), "not (a == \"abc\")"
assert (a != "abc"), "(a != \"abc\")"
assert e < "g", "e < \"g\""
assert "h" > e, "\"h\" > e"
assert e == "f", "e == \"f\""

print("Test Hex Constants")
b = 0x12345678
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 305419896, "b == 305419896"
b = -(0x12345678)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == -305419896, "b == -305419896"
b = Utils.convertToSigned32(0xFEDCBA98)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == -19088744, "b == -19088744"
b = -(Utils.convertToSigned32(0xFEDCBA98))
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 19088744, "b == 19088744"
b = 0xFFFFFFF
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 268435455, "b == 268435455"
b = -(0xFFFFFFF)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == -268435455, "b == -268435455"
b = Utils.convertToSigned32(0x80000000)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == -2147483648, "b == -2147483648"
b = Utils.convertToSigned32(0xFFFFFFFF)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == -1, "b == -1"
b = -(Utils.convertToSigned32(0xFFFFFFFF))
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 1, "b == 1"

print("Test Bit Shift Operators")
INITIAL = 0x12345678
b = INITIAL
print("Initial: " + str(b) + " = 0x" + Utils.toHex(b))
b = Utils.lshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 591751040, "b == 591751040"
b = INITIAL
b = Utils.arshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 19088743, "b == 19088743"
b = INITIAL
b = Utils.rshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 19088743, "b == 19088743"

b = -INITIAL
print("Initial: " + str(b) + " = 0x" + Utils.toHex(b))
b = Utils.lshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == -591751040, "b == -591751040"
b = -INITIAL
b = Utils.arshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == -19088744, "b == -19088744"
b = -INITIAL
b = Utils.rshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 249346712, "b == 249346712"

b = 0xA123456
print("Initial: " + str(b) + " = 0x" + Utils.toHex(b))
b = Utils.lshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == -1591524000, "b == -1591524000"
b = 0xA123456
b = Utils.arshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 10560325, "b == 10560325"
b = 0xA123456
b = Utils.rshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 10560325, "b == 10560325"

print("Test Bit Shift Assignment Operators")
b = INITIAL
print("Initial: " + str(b) + " = 0x" + Utils.toHex(b))
b = Utils.lshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 0x23456780, "b == 0x23456780"
b = INITIAL
b = Utils.arshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 0x01234567, "b == 0x01234567"
b = INITIAL
b = Utils.rshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 0x01234567, "b == 0x01234567"

b = -INITIAL
print("Initial: " + str(b) + " = 0x" + Utils.toHex(b))
b = Utils.lshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == Utils.convertToSigned32(0xDCBA9880), "b == Utils.convertToSigned32(0xDCBA9880)"
b = -INITIAL
b = Utils.arshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == -19088744, "b == -19088744"
b = -INITIAL
b = Utils.rshift32(b, 4)
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 0xEDCBA98, "b == 0xEDCBA98"

print("Bitwise AND")
b = INITIAL
b = Utils.bitwiseAnd32(b, Utils.convertToSigned32(0xAAAA5555))
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 35673168, "b == 35673168"
print("Bitwise OR")
b = INITIAL
b = Utils.bitwiseOr32(b, Utils.convertToSigned32(0xAAAA5555))
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == Utils.convertToSigned32(0xBABE577D), "b == Utils.convertToSigned32(0xBABE577D)"
print("Bitwise XOR")
b = INITIAL
b = Utils.bitwiseXOr32(b, Utils.convertToSigned32(0xAAAA5555))
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == Utils.convertToSigned32(0xB89E032D), "b == Utils.convertToSigned32(0xB89E032D)"
b = Utils.bitwiseXOr32(-1431677611, Utils.convertToSigned32(0xAAAA5555))
print(str(b) + " = 0x" + Utils.toHex(b))
assert b == 0, "b == 0"

print("Arithmetic and Logic Test")
b = 16846864
print("b: " + str(b))
print("c: " + str(c))
print("d: " + str(d))
d = c > 3.0 and b > 16
print(str(d))
assert not d, "not d"
d = c > 3.0 or b > 16
print(str(d))
assert d, "d"
print(str(3.0 + int(7.0 / 5.0)))
assert 3.0 + int(7.0 / 5.0) == 4.0, "3.0 + int(7.0 / 5.0) == 4.0"
print(str(3.0 + int(b / 5)))
assert 3.0 + int(b / 5) == 3369375.0, "3.0 + int(b / 5) == 3369375.0"
print(str(2 / 5))
assert 2 / 5 == 0.4, "2 / 5 == 0.4"
print(str(b / 32))
assert b / 32 == 526464.5, "b / 32 == 526464.5"
print(str(math.trunc(c / 0.0001)))
assert math.trunc(c / 0.0001) == -256, "math.trunc(c / 0.0001) == -256"
print(str(math.trunc(1.0 / c * 10000.0 - 0.5)))
assert math.trunc(1.0 / c * 10000.0 - 0.5) == -390625, "math.trunc(1.0 / c * 10000.0 - 0.5) == -390625"

print("If Statement Test")
b = 42
if (b > 10) :
	result = 1
elif (b > 0) :
	result = 2
elif (b > -10) :
	result = 3
else :
	result = 4
print(str(result))
assert result == 1, "result == 1"

b = 5
if (b > 10) :
	result = 1
elif (b > 0) :
	result = 2
elif (b > -10) :
	result = 3
else :
	result = 4
print(str(result))
assert result == 2, "result == 2"

b = -5
if (b > 10) :
	result = 1
elif (b > 0) :
	result = 2
elif (b > -10) :
	result = 3
else :
	result = 4
print(str(result))
assert result == 3, "result == 3"

b = -15
if (b > 10) :
	result = 1
elif (b > 0) :
	result = 2
elif (b > -10) :
	result = 3
else :
	result = 4
print(str(result))
assert result == 4, "result == 4"

result = 0
c = 0.0
d = False
if (c >= 0.0) :
	result = 1
	if (d) :
		result += 1
else :
	result = -1
print(str(result))
assert result == 1, "result == 1"

result = 0
c = 0.0
d = True
if (c >= 0.0) :
	result = 1
	if (d) :
		result += 1
else :
	result = -1
print(str(result))
assert result == 2, "result == 2"

result = 0
c = -1.0
d = False
if (c >= 0.0) :
	result = 1
	if (d) :
		result += 1
else :
	result = -1
print(str(result))
assert result == -1, "result == -1"

print("While Statement Test")
b = 0
while (b < 10) :
	print(str(b))
	if (b % 2 == 1) :
		print("odd")
	b += 1
assert b == 10, "b == 10"

while True :
	print(str(b))
	b -= 1
	if not(b > 0) : break
assert b == 0, "b == 0"

print("For Statement Test")
last_value = 0
for b in range(1, 5 + 1) :
	print(str(b))
	last_value = b
assert last_value == 5, "last_value == 5"

last_value = 0
for b in range(1, 5) :
	print(str(b))
	last_value = b
assert last_value == 4, "last_value == 4"

for i in range(5, 1 + -1, -1) :
	print(str(i))
	last_value = i
assert last_value == 1, "last_value == 1"

for i in range(5, 1, -1) :
	print(str(i))
	last_value = i
assert last_value == 2, "last_value == 2"

for i in range(1, 5 + 2, 2) :
	print(str(i))
	last_value = i
assert last_value == 5, "last_value == 5"

for i in range(1, 9, 2) :
	print(str(i))
	last_value = i
assert last_value == 7, "last_value == 7"

last_double = 0.0
for c in numpy.arange(1.0, 5.0) :
	print(str(c))
	last_double = c
assert last_double == 4.0, "last_double == 4.0"

for c in numpy.arange(1.0, 7.0, 2.0) :
	print(str(c))
	last_double = c
assert last_double == 5.0, "last_double == 5.0"

for x in numpy.arange(5.0, 2.0, -1.0) :
	print(str(x))
	last_double = x
assert last_double == 3.0, "last_double == 3.0"

for x in numpy.arange(5.0, 0.0, -2.0) :
	print(str(x))
	last_double = x
assert last_double == 1.0, "last_double == 1.0"

print("ForEach Statement Test")
loop_str = "Hello"
lastChar = " "
for ch in loop_str :
	print(str(ch))
	lastChar = ch
print("lastChar: " + str(lastChar))
assert lastChar == "o", "lastChar == \"o\""

loop_str = "Hello, world! 🥰🇺🇸"
for ch in loop_str :
	print(str(ch))

for ch in loop_str :
	print(str(ch))

print("Test Result: Hello, \x52\u00ed\u00E7\u01253.141593326")
a = "Hello, "
print(bubba_func(a, "\x52\u00ed\u00E7\u0125", global_double_const_k, 326))

print("Test Result: Same as above but one letter per row.")
loop_str = bubba_func(a, "\x52\u00ed\u00E7\u0125", global_double_const_k, 326)
for ch in loop_str :
	print(str(ch))

print("Test Result: Alphabet one letter per row.")
for ch in "abcdefghijklmnopqrstuvwxyz" :
	print(str(ch))

print("Switch Statement Test")
f = 1
for case in Utils.switch (f) :
	if case(1) :
		result = 1
		break
	if case(2) : pass
	if case(3) :
		result = 2
		break
	if case(4) : pass
	if case(5) : pass
	if case(6) :
		result = 4
		break
	if case() :
		result = 0
		break
print(str(result))
assert result == 1, "result == 1"

f = 2
for case in Utils.switch (f) :
	if case(1) :
		result = 1
		break
	if case(2) : pass
	if case(3) :
		result = 2
		break
	if case(4) : pass
	if case(5) : pass
	if case(6) :
		result = 4
		break
	if case() :
		result = 0
		break
print(str(result))
assert result == 2, "result == 2"

f = 3
for case in Utils.switch (f) :
	if case(1) :
		result = 1
		break
	if case(2) : pass
	if case(3) :
		result = 2
		break
	if case(4) : pass
	if case(5) : pass
	if case(6) :
		result = 4
		break
	if case() :
		result = 0
		break
print(str(result))
assert result == 2, "result == 2"

f = 4
for case in Utils.switch (f) :
	if case(1) :
		result = 1
		break
	if case(2) : pass
	if case(3) :
		result = 2
		break
	if case(4) : pass
	if case(5) : pass
	if case(6) :
		result = 4
		break
	if case() :
		result = 0
		break
print(str(result))
assert result == 4, "result == 4"

f = 5
for case in Utils.switch (f) :
	if case(1) :
		result = 1
		break
	if case(2) : pass
	if case(3) :
		result = 2
		break
	if case(4) : pass
	if case(5) : pass
	if case(6) :
		result = 4
		break
	if case() :
		result = 0
		break
print(str(result))
assert result == 4, "result == 4"

f = 6
for case in Utils.switch (f) :
	if case(1) :
		result = 1
		break
	if case(2) : pass
	if case(3) :
		result = 2
		break
	if case(4) : pass
	if case(5) : pass
	if case(6) :
		result = 4
		break
	if case() :
		result = 0
		break
print(str(result))
assert result == 4, "result == 4"

f = 7
for case in Utils.switch (f) :
	if case(1) :
		result = 1
		break
	if case(2) : pass
	if case(3) :
		result = 2
		break
	if case(4) : pass
	if case(5) : pass
	if case(6) :
		result = 4
		break
	if case() :
		result = 0
		break
print(str(result))
assert result == 0, "result == 0"

ch = "b"
for case in Utils.switch (ch) :
	if case("a") :
		result = 1
		break
	if case("b") : pass
	if case("c") :
		result = 2
		break
	if case("d") : pass
	if case("e") : pass
	if case("f") :
		result = 4
		break
	if case() :
		result = 0
		break
print(str(result))
assert result == 2, "result == 2"

ch = "f"
for case in Utils.switch (ch) :
	if case("a") :
		result = 1
		break
	if case("b") : pass
	if case("c") :
		result = 2
		break
	if case("d") : pass
	if case("e") : pass
	if case("f") :
		result = 4
		break
	if case() :
		result = 0
		break
print(str(result))
assert result == 4, "result == 4"

s = "bubba"
for case in Utils.switch (s) :
	if case("not bubba") :
		result = 1
		break
	if case("mamma") : pass
	if case("daddy") :
		result = 2
		break
	if case("bro") : pass
	if case("sis") : pass
	if case("bubba") :
		result = 3
		break
	if case() :
		result = 0
		break
print(str(result))
assert result == 3, "result == 3"

print("Passthrough Statement Test")
print("Passthrough code")

print("Exec Expression Test")
exec_value = subprocess.run("date -u".split(), stdout=subprocess.PIPE).stdout.decode('utf-8')
print("Date: " + exec_value)
exec_value = subprocess.run("bash test.sh".split(), stdout=subprocess.PIPE).stdout.decode('utf-8')
print("Source Files: " + exec_value)

try :
	print("Try 1")
	thrower1()
except ValueError as ex :
	print("Caught " + str(ex))
except Exception as ex :
	print("CatchAll" + str(ex))
print("End Try 1")

try :
	print("Try 2")
	thrower2()
except ValueError as ex :
	print("Caught " + str(ex))
except Exception as ex :
	print("CatchAll " + str(ex))
print("End Try 2")

try :
	print("Try 3")
	thrower2()
except ValueError as ex :
	print("Caught " + str(ex))
except Exception as ex :
	print("Catch...")
finally :
	print("This is not universally supported.")
print("End Try 3")


