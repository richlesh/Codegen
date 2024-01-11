#!/bin/bash
# filename lang [arg1] [arg2] [...]

src_path=src/test/resources/
dest_path=test/

if [[ ! -d $src_path ]]; then 
	echo Can\'t find source dir $src_path
	exit 1
fi

if [[ ! -d $dest_path ]]; then 
	echo Can\'t find output dir $dest_path
	exit 1
fi

#debug="--debug"
debug=""

classpath=../lib/antlr-4.13.0-complete.jar:../lib/Codegen.jar:../utils/Utils.jar

pushd $dest_path > /dev/null

if [[ $2 == "cpp" ]]; then
	echo ============================================================
	echo Codegen C++ $1
	echo ============================================================
	java -cp $classpath org.pureprogrammer.CodegenCPPVisitor --source="../$src_path/$1.src" --dest="$1.$2" $debug

elif [[ $2 == "java" ]]; then
	echo ============================================================
	echo Codegen Java $1
	echo ============================================================
	java -cp $classpath org.pureprogrammer.CodegenJavaVisitor --source="../$src_path/$1.src" --dest="$1.$2" $debug

elif [[ $2 == "js" ]]; then
	echo ============================================================
	echo Codegen Javascript $1
	echo ============================================================
	java -cp $classpath org.pureprogrammer.CodegenJavascriptVisitor --source="../$src_path/$1.src" --dest="$1.$2" $debug

elif [[ $2 == "pl" ]]; then
	echo ============================================================
	echo Codegen Perl $1
	echo ============================================================
	java -cp $classpath org.pureprogrammer.CodegenPerlVisitor --source="../$src_path/$1.src" --dest="$1.$2" $debug

elif [[ $2 == "py" ]]; then
	echo ============================================================
	echo Codegen Python $1
	echo ============================================================
	java -cp $classpath org.pureprogrammer.CodegenPythonVisitor --source="../$src_path/$1.src" --dest="$1.$2" $debug

elif [[ $2 == "rs" ]]; then
	echo ============================================================
	echo Codegen Rust $1
	echo ============================================================
	java -cp $classpath org.pureprogrammer.CodegenRustVisitor --source="../$src_path/$1.src" --dest="$1.$2" $debug

elif [[ $2 == "swift" ]]; then
	echo ============================================================
	echo Codegen Swift $1
	echo ============================================================
	java -cp $classpath org.pureprogrammer.CodegenSwiftVisitor --source="../$src_path/$1.src" --dest="$1.$2" $debug
fi

popd > /dev/null

