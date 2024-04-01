clear

cp utils/Utils.hpp ../cpp/examples
cp utils/Utils.hpp ../cpp/projects
cp utils/Utils.hpp test
cp utils/Utils.hpp Codegen/src/test/Resources/UnitTestScripts

javac -Xlint @java_sources.txt -d classes
pushd classes
jar cvf ../utils/Utils.jar org/pureprogrammer/Utils*.class org/pureprogrammer/Tuple*.class
popd
cp utils/Utils.jar ../java/examples
cp utils/Utils.jar ../java/projects
cp utils/Utils.jar test
cp utils/Utils.jar lib
cp utils/Utils.jar src/test/Resources/UnitTestScripts

cp utils/Utils.js ../js/examples
cp utils/Utils.js ../js/projects
cp utils/Utils.js test
cp utils/Utils.js src/test/Resources/UnitTestScripts

cp utils/Utils.pm ../pl/examples
cp utils/Utils.pm ../pl/projects
cp utils/Utils.pm test
cp utils/Utils.pm src/test/Resources/UnitTestScripts

cp utils/Utils.py ../py/examples
cp utils/Utils.py ../py/projects
cp utils/Utils.py test
cp utils/Utils.py src/test/Resources/UnitTestScripts

cp utils/utils.rs ../rs/examples/rs_proj/src/bin/
cp utils/utils.rs ../rs/projects/rs_proj/src/bin/
cp utils/utils.rs test/rs_proj/src/bin/

swiftc -emit-library -emit-module -parse-as-library Utils/Utils.swift
cp libUtils.dylib test
cp Utils.swift?* test
cp libUtils.dylib ../swift/examples
cp Utils.swift?* ../swift/examples
cp libUtils.dylib ../swift/projects
cp Utils.swift?* ../swift/projects
cp libUtils.dylib test
cp Utils.swift?* test
cp libUtils.dylib src/test/Resources/UnitTestScripts
cp Utils.swift?* src/test/Resources/UnitTestScripts
mv libUtils.dylib utils
mv Utils.swift?* utils