#!/bin/bash

echo Building Java...
cp=../lib/antlr-4.13.0-complete.jar
srcpath=src/main/java
rsrcpath=src/main/resources

#javac -classpath $cp -sourcepath $srcpath -d classes $srcpath/org/pureprogrammer/*.java
#pushd classes
#jar cvf ../lib/Codegen.jar org/pureprogrammer/Codegen*.class org/pureprogrammer/Macrodef*.class -C ../$rsrcpath codegen_funcs.txt
#jar cvf ../utils/Utils-$version.jar org/pureprogrammer/Utils*.class org/pureprogrammer/Tuple*.class
#popd
#cp utils/Utils-$version.jar ../lib
mvn package
