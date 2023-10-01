#!/bin/bash
# filename lang [arg1] [arg2] [...]

if [[ ! -d "src/test/Resources" ]]; then 
	echo Can\'t find source dir src/test/Resources
	exit 1
fi

if [[ ! -d "test" ]]; then 
	echo Can\'t find output dir test
	exit 1
fi

#debug="--debug"
debug=""

classpath=../lib/antlr-4.13.0-complete.jar:../lib/Codegen.jar:../utils/Utils.jar

pushd test > /dev/null

if [[ $2 == "cpp" ]]; then
	echo ============================================================
	echo C++ $1
	echo ============================================================
	if [[ -e $1 ]]; then rm $1; fi
	java -cp $classpath org.pureprogrammer.CodegenCPPVisitor --source="../src/test/Resources/$1.src" --dest="$1.$2" $debug > output/$1.$2.out
	echo -e "$ \x01g++ -std=c++20 $1.cpp -o $1 -lfmt\x01" >> output/$1.$2.out
	g++ -std=c++20 -w $1.cpp -o $1 -lfmt 2>&1 | tee -a output/$1.$2.out
#	g++ $1.cpp -o $1
	if [[ -e $1 ]]; then 
		echo -e "$ \x01./$1 $3 $4 $5 $6 $7 $8 $9\x01" >> output/$1.$2.out
		./$1 $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
	else
		echo Executable is missing!
	fi
	echo

elif [[ $2 == "java" ]]; then

	echo ============================================================
	echo Java $1
	echo ============================================================
	if [[ -e $1.class ]]; then rm $1.class; fi
	java -cp $classpath org.pureprogrammer.CodegenJavaVisitor --source="../src/test/Resources/$1.src" --dest="$1.$2" $debug > output/$1.$2.out
	echo -e "$ \x01javac -Xlint $1.java\x01" >> output/$1.$2.out
	javac -Xlint  -cp $classpath $1.java 2>&1 | tee -a output/$1.$2.out
	if [[ -e $1.class ]]; then
		echo -e "$ \x01java -ea $1 $3 $4 $5 $6 $7 $8 $9\x01" >> output/$1.$2.out
		java -ea -cp .:$classpath $1 $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
	else
		echo $1.class is missing!
	fi
	echo

elif [[ $2 == "js" ]]; then

	echo ============================================================
	echo Javascript $1
	echo ============================================================
	java -cp $classpath org.pureprogrammer.CodegenJavascriptVisitor --source="../src/test/Resources/$1.src" --dest="$1.$2" $debug > output/$1.$2.out
	if [[ -e $1.js ]]; then
		echo -e "$ \x01node $1.js $3 $4 $5 $6 $7 $8 $9\x01" >> output/$1.$2.out
		node $1.js $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
	else
		echo $1.js not found! | tee -a output/$1.$2.out
	fi
	echo

elif [[ $2 == "pl" ]]; then

	echo ============================================================
	echo Perl $1
	echo ============================================================
	java -cp $classpath org.pureprogrammer.CodegenPerlVisitor --source="../src/test/Resources/$1.src" --dest="$1.$2" $debug > output/$1.$2.out
	if [[ -e $1.pl ]]; then
		echo -e "$ \x01perl $1.pl $3 $4 $5 $6 $7 $8 $9\x01" >> output/$1.$2.out
		export PERL5LIB=.
		perl $1.pl $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
	else
		echo $1.pl not found! | tee -a output/$1.$2.out
	fi
	echo

elif [[ $2 == "py" ]]; then
#	PYTHONIOENCODING=UTF-8
	echo ============================================================
	echo Python $1
	echo ============================================================
	java -cp $classpath org.pureprogrammer.CodegenPythonVisitor --source="../src/test/Resources/$1.src" --dest="$1.$2" $debug > output/$1.$2.out
	if [[ -e $1.py ]]; then
		echo -e "$ \x01python3 $1.py $3 $4 $5 $6 $7 $8 $9\x01" >> output/$1.$2.out
		python3 $1.py $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
	else
		echo $1.py not found! | tee -a output/$1.$2.out
	fi
	echo

elif [[ $2 == "rs" ]]; then

	echo ============================================================
	echo Rust $1
	echo ============================================================
	if [[ -e /opt/local/bin/rustc ]]; then
		java -cp $classpath org.pureprogrammer.CodegenRustVisitor --source="../src/test/Resources/$1.src" --dest="$1.$2" $debug > output/$1.$2.out
		if [[ -e $1.swift ]]; then
			cp "$1.$2" Example_rs_proj/src/bin
			echo -e "$ \x01rustc $1.rs\x01" >> output/$1.$2.out
			if [[ -e "$1" ]]; then rm $1; fi
			rustc $1.rs 2>&1 | tee -a output/$1.$2.out
			pushd Example_rs_proj
			cargo build --bin $1 > ../output/$1.$2.out
			if [[ -e "target/debug/$1" ]]; then
				echo -e "$ \x01./$1 $3 $4 $5 $6 $7 $8 $9\x01" >> ../output/$1.$2.out
				target/debug/$1 $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a ../output/$1.$2.out
			fi
			popd
		else
			echo Executable is missing!
		fi
	else
		echo No Rust Compiler!
	fi
	echo

elif [[ $2 == "swift" ]]; then

	echo ============================================================
	echo Swift $1
	echo ============================================================
	if [[ -e /usr/bin/swiftc ]]; then
		java -cp $classpath org.pureprogrammer.CodegenSwiftVisitor --source="../src/test/Resources/$1.src" --dest="$1.$2" $debug > output/$1.$2.out
		if [[ -e $1.swift ]]; then
			echo -e "$ \x01swiftc $1.swift -I . -L . -lUtils\x01" >> output/$1.$2.out
			if [[ -e "$1" ]]; then rm $1; fi
				swiftc $1.swift -I . -L . -lUtils  2>&1 | tee -a output/$1.$2.out
			if [[ -e "$1" ]]; then
				echo -e "$ \x01./$1 $3 $4 $5 $6 $7 $8 $9\x01" >> output/$1.$2.out
				./$1 $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
			fi
		else
			echo $1.swift not found!
		fi
	else
		echo No Swift Compiler!
	fi
	echo

fi

popd > /dev/null

