rm ./$1
g++ -std=c++20 $1.cpp -lfmt -o $1
./$1 > $1.cpp.out

rm ./Example.class
javac -Xlint -cp .:Utils.jar $1.java
java -ea -cp .:Utils.jar $1 > $1.java.out

node $1.js > $1.js.out

export PERL5LIB=.
perl $1.pl > $1.pl.out

python3 $1.py > $1.py.out

pushd Example_rs_proj
cargo run --bin $1 > ../$1.rs.out
popd

rm ./$1
swiftc $1.swift -I . -L . -lUtils
./$1 > $1.swift.out
