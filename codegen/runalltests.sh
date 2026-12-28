#!/bin/bash

for x in cpp java js pl py rs swift; do
	./codegen.sh $1 $x $2 $3 $4 $5 $6 $7 $8 $9
	./compile_and_run.sh $1 $x $2 $3 $4 $5 $6 $7 $8 $9
done
