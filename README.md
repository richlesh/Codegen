# Codegen
Program that converts a generic program description into specific programming languages.

To generate Antlr4 classes
./run_antlr.sh

To build codegen
./makeall.sh

To compile all the utils classes
./compile_all_utils.sh

To generate a language specific source from codegen source in src/test/resources output to test
./codegen.sh Example0 cpp|java|js|pl|py|rs|swift

To compile and run a test in test
./compile_and_run.sh Example0 cpp|java|js|pl|py|rs|swift


To Create New Unit Test Sources
Comment out assert in CodegenGenericVisitorTest.runScripts()
Run All Unit tests in IntelliJ to create various .msrc (multi-source) files.
Copy .msrc files generated to src/test/resources if desired

Run Unit Test Multi-Sources
./split_and_run_msrc.pl py

Run Individual Unit tests in all languages
./runalltests.sh Example0
