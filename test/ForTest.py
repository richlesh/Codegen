#!/usr/bin/env python3;
import numpy

# Begin Main
i = 10
for i in range(0, 10 + 1) :
	print(str(i))
for j in range(0, 10, 2) :
	print(str(j))
for d in numpy.arange(0.0, 10.0) :
	print(str(d))
i = 0
while i < 10 :
	if (i == 5) :
		break
	print(str(i))
	i += 1
j = 10
while j > 0 :
	if (i == 5) :
		j -= 1
		continue
	print(str(j))
	j -= 1
