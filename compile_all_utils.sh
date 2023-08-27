clear
javac @java_sources.txt -d target
swiftc -emit-library -emit-module -parse-as-library Utils/Utils.swift
cp libUtils.dylib test
cp Utils.swift?* test
cp libUtils.dylib ../swift/examples
cp Utils.swift?* ../swift/examples
cp libUtils.dylib ../swift/projects
cp Utils.swift?* ../swift/projects
