clear

cp utils/Utils.hpp ../cpp/examples
cp utils/Utils.hpp ../cpp/projects

javac @java_sources.txt -d classes
pushd classes
jar cvf ../utils/Utils.jar org/pureprogrammer/Utils*.class org/pureprogrammer/Tuple*.class
popd
cp utils/Utils.jar ../java/examples
cp utils/Utils.jar ../java/projects

cp utils/Utils.js ../js/examples
cp utils/Utils.js ../js/projects

cp utils/Utils.pm ../pl/examples
cp utils/Utils.pm ../pl/projects

cp utils/Utils.py ../py/examples
cp utils/Utils.py ../py/projects

cp utils/utils.rs ../rs/examples
cp utils/utils.rs ../rs/projects

swiftc -emit-library -emit-module -parse-as-library Utils/Utils.swift
cp libUtils.dylib test
cp Utils.swift?* test
cp libUtils.dylib ../swift/examples
cp Utils.swift?* ../swift/examples
cp libUtils.dylib ../swift/projects
cp Utils.swift?* ../swift/projects
mv libUtils.dylib utils
mv Utils.swift?* utils