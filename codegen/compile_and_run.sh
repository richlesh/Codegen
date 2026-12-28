#!/bin/bash
# filename lang [arg1] [arg2] [...]

dest_path=test/

if [[ ! -d $dest_path ]]; then 
	echo Can\'t find output dir $dest_path
	exit 1
fi

#debug="--debug"
debug=""

pushd $dest_path > /dev/null

classpath=$(ls ../utils/Utils-*.jar | sort -V | tail -1)

# Extra include/library paths for the fmt library when it comes from Homebrew
cppflags=""
if [[ -d /opt/homebrew/include/fmt ]]; then
	cppflags="-I/opt/homebrew/include -L/opt/homebrew/lib"
fi

if [[ $2 == "cpp" ]]; then
	echo ============================================================
	echo Compile and Run C++ $1
	echo ============================================================
	if [[ -e $1 ]]; then rm $1; fi
	echo -e "$ \x01g++ -std=c++20 $1.cpp -o $1 -lfmt\x01" > output/$1.$2.out
	g++ -std=c++20 -w $cppflags $1.cpp -o $1 -lfmt 2>&1 | tee -a output/$1.$2.out
#	g++ $1.cpp -o $1
	if [[ -e $1 ]]; then 
		echo -e "$ \x01./$1 $3 $4 $5 $6 $7 $8 $9\x01" >> output/$1.$2.out
		./$1 $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
	else
		echo Executable is missing! | tee -a output/$1.$2.out
	fi
	echo

elif [[ $2 == "java" ]]; then

	echo ============================================================
	echo Compile and Run Java $1
	echo ============================================================
	if [[ -e $1.class ]]; then rm $1.class; fi
	echo -e "$ \x01javac -Xlint $1.java\x01" > output/$1.$2.out
	javac -Xlint  -cp $classpath $1.java 2>&1 | tee -a output/$1.$2.out
	if [[ -e $1.class ]]; then
		echo -e "$ \x01java -ea $1 $3 $4 $5 $6 $7 $8 $9\x01" >> output/$1.$2.out
		java -ea -cp .:$classpath $1 $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
	else
		echo $1.class is missing! | tee -a output/$1.$2.out
	fi
	echo

elif [[ $2 == "js" ]]; then

	echo ============================================================
	echo Compile and Run Javascript $1
	echo ============================================================
	if [[ -e $1.js ]]; then
		echo -e "$ \x01node $1.js $3 $4 $5 $6 $7 $8 $9\x01" > output/$1.$2.out
		node $1.js $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
	else
		echo $1.js not found! | tee -a output/$1.$2.out
	fi
	echo

elif [[ $2 == "pl" ]]; then

	echo ============================================================
	echo Compile and Run Perl $1
	echo ============================================================
	if [[ -e $1.pl ]]; then
		echo -e "$ \x01perl $1.pl $3 $4 $5 $6 $7 $8 $9\x01" > output/$1.$2.out
		export PERL5LIB=.
		perl $1.pl $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
	else
		echo $1.pl not found! | tee -a output/$1.$2.out
	fi
	echo

elif [[ $2 == "py" ]]; then
#	PYTHONIOENCODING=UTF-8
	echo ============================================================
	echo Compile and Run Python $1
	echo ============================================================
	if [[ -e $1.py ]]; then
		echo -e "$ \x01python3 $1.py $3 $4 $5 $6 $7 $8 $9\x01" > output/$1.$2.out
		python3 $1.py $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
	else
		echo $1.py not found! | tee -a output/$1.$2.out
	fi
	echo

elif [[ $2 == "rs" ]]; then

	echo ============================================================
	echo Compile and Run Rust $1
	echo ============================================================
	if command -v rustc > /dev/null; then
		if [[ -e $1.rs ]]; then
			cp "$1.$2" rs_proj/src/bin
			echo -e "$ \x01rustc $1.rs\x01" > output/$1.$2.out
			if [[ -e "rs_proj/target/debug/$1" ]]; then rm "rs_proj/target/debug/$1"; fi
#			rustc $1.rs 2>&1 >> output/$1.$2.out
			pushd rs_proj > /dev/null
			sed -i .bak "s/name = \".*\"/name = \"$1\"/" Cargo.toml
			cargo build --bin $1 2>&1 | tee -a ../output/$1.$2.out 2>&1
			popd > /dev/null
			if [[ -e "rs_proj/target/debug/$1" ]]; then
				mv "rs_proj/target/debug/$1" .
				echo -e "$ \x01./$1 $3 $4 $5 $6 $7 $8 $9\x01" >> output/$1.$2.out
				./$1 $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
			fi
		else
			echo $1.rs not found! | tee -a output/$1.$2.out
		fi
	else
		echo No Rust Compiler!
	fi
	echo

elif [[ $2 == "swift" ]]; then

	echo ============================================================
	echo Compile and Run Swift $1
	echo ============================================================
	if command -v swiftc > /dev/null; then
		if [[ -e $1.swift ]]; then
			echo -e "$ \x01swiftc -parse-as-library $1.swift Utils.swift -o $1\x01" > output/$1.$2.out
			if [[ -e "$1" ]]; then rm $1; fi
				swiftc -parse-as-library $1.swift Utils.swift -o $1 2>&1 | tee -a output/$1.$2.out
			if [[ -e "$1" ]]; then
				echo -e "$ \x01./$1 $3 $4 $5 $6 $7 $8 $9\x01" >> output/$1.$2.out
				./$1 $3 $4 $5 $6 $7 $8 $9 2>&1 | tee -a output/$1.$2.out
			fi
		else
			echo $1.swift not found! | tee -a output/$1.$2.out
		fi
	else
		echo No Swift Compiler!
	fi
	echo

fi

popd > /dev/null

