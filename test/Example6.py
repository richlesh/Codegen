#!/usr/bin/env python3;
###############################################################################
# This program demonstrates regular expressions.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

import Utils
import re

# Begin Main
s = "Four score and seven years ago..."
reggie = re.compile(r'S.*E', re.IGNORECASE)
print("Match 1: " + str(Utils.defined(reggie.search(s))))
print("Match 2: " + str(Utils.defined(re.compile(r'\bs.*e\b').search(s))))
print("Match 3: " + str(Utils.defined(re.compile(r'S...E', re.IGNORECASE).search(s))))
print("Match 4: " + str(Utils.defined(re.compile(r'b.d').search(s))))

subgroups = []
reggie = re.compile(r'(\w+)\s*(\w+)')
subgroups = Utils.findFirst(reggie, s)
print("Find First (with subgroups): " + Utils.listToString(subgroups))
subgroups = Utils.findFirst(re.compile(r'(\w+)\s*(\w+)'), s)
print("Find First (with subgroups): " + Utils.listToString(subgroups))

matches = []
reggie = re.compile(r'[ABC]', re.IGNORECASE)
matches = reggie.findall(s)
print("Find All: (matches only)" + Utils.listToString(matches))
matches = re.compile(r'\w+').findall(s)
print("Find All: (matches only)" + Utils.listToString(matches))

reggie = re.compile(r'\.')
print("Replace First 1: " + reggie.sub("!", s, 1))
print("Replace First 2: " + re.compile(r'\b...\b').sub("???", s, 1))
print("Replace First 3: " + re.compile(r'A.O', re.IGNORECASE).sub("???", s, 1))
print("Replace First 4: " + re.compile(r'(\w+) (\w+)').sub("\\2 \\1", s, 1))

reggie = re.compile(r'\.')
print("Replace All 1: " + reggie.sub("?", s))
print("Replace All 2: " + re.compile(r'(\w+) (\w+)').sub("\\2 \\1", s))

reggie = re.compile(r' ')
print("Split 1: " + Utils.listToString(reggie.split(s)))
print("Split 2: " + Utils.listToString(re.compile(r'[eo]').split(s)))
print("Split 3: " + Utils.listToString(re.compile(r'\s').split(s)))
print("Split 4: " + Utils.listToString(re.compile(r'\W+').split(s)))

