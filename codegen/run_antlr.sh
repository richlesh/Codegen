#/bin/zsh

export CLASSPATH=.:../lib/antlr-4.13.0-complete.jar
# antlr4 Codegen.g4 -no-listener -visitor
java -Xmx500M org.antlr.v4.Tool src/main/grammar/Codegen.g4 -no-listener -visitor
java -Xmx500M org.antlr.v4.Tool src/main/grammar/Macrodef.g4 -no-listener -visitor
#javac ./org/pureprogrammer/*.java
mv src/main/grammar/*.java src/main/java/org/pureprogrammer
