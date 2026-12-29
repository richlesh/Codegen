utils_jar=$(ls ../lib/Utils-*.jar | sort -V | tail -1)
javadoc -cp ../lib/antlr-4.13.0-complete.jar:$utils_jar:classes -d javadoc src/main/java/org/pureprogrammer/*.java
