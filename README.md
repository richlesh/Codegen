# Codegen
Program that converts a generic program description into specific programming languages.

To Create New Unit Test Sources
Comment out assert in CodegenGenericVisitorTest.runScripts()
Run All Unit tests in IntelliJ to create various .msrc (multi-source) files.
Copy .msrc files generated to src/test/resources if desired

Run Unit Test Multi-Sources
./split_and_run_msrc.pl py

Run Individual Unit tests
./runalltests.sh Example0