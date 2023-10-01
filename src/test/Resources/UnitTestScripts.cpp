<<<<<<<<<<<<<<<<<<<< File
<<<<<<<<<<<<<<<<<<<< Comments
// This is a comment
/******************************************************************************
 * This is a
 * multi-line
 * comment
 *****************************************************************************/
<<<<<<<<<<<<<<<<<<<< ScalarDecl
static int i = 32, j = -64, k;
class Class1 {
public:
	static string const s, t = "hello", u = "bye";
};
const string Class1::s;
int main(int argc, char **argv) {
	double f = 32.0, g, h = -128.0;
	return 0;
}
<<<<<<<<<<<<<<<<<<<< ListDecl
#include <vector>

static vector<int> a(32);
static vector<int> b = a;
static vector<int> c = {1, 2, 3, 4};
static vector<int> d = {1, 5, 9};
static vector<int> e = {};

class Class1 {
	vector<int> a = new Array[32];
	vector<int> b = a;
	vector<int> c = {1, 2, 3, 4};
	vector<int> d = {1, 5, 9};
	vector<int> e = {};
};
int main(int argc, char **argv) {
	vector<int> a(32);
	vector<int> b = a;
	vector<int> c = {1, 2, 3, 4};
	vector<int> d = {1, 5, 9};
	vector<int> e = {};
	return 0;
}
<<<<<<<<<<<<<<<<<<<< MapDecl
#include <unordered_map>

static unordered_map<string, int> a = {};
static unordered_map<string, int> b = a;
static unordered_map<string, int> c = {
	{"a", 1},
	{"b", 2},
	{"c", 3}
};
static unordered_map<string, int> d = {
	{"a", 1},
	{"b", 5},
	{"c", 9}
};

class Class1 {
	unordered_map<string, int> a = {};
	unordered_map<string, int> b = a;
	unordered_map<string, int> c = {
		{"a", 1},
		{"b", 2},
		{"c", 3}
	};
	unordered_map<string, int> d = {
		{"a", 1},
		{"b", 5},
		{"c", 9}
	};
};
int main(int argc, char **argv) {
	unordered_map<string, int> a = {};
	unordered_map<string, int> b = a;
	unordered_map<string, int> c = {
		{"a", 1},
		{"b", 2},
		{"c", 3}
	};
	unordered_map<string, int> d = {
		{"a", 1},
		{"b", 5},
		{"c", 9}
	};
	return 0;
}
<<<<<<<<<<<<<<<<<<<< TupleDecl
#include <tuple>

static tuple<int, double, string> c = make_tuple(1, 3.1415, "hello");
static tuple<int, double, string> d = make_tuple(1, 3.1415, "hello");

class Class1 {
	tuple<int, double, string> c = make_tuple(1, 3.1415, "hello");
	tuple<int, double, string> d = make_tuple(1, 3.1415, "hello");
};
int main(int argc, char **argv) {
	tuple<int, double, string> c = make_tuple(1, 3.1415, "hello");
	tuple<int, double, string> d = make_tuple(1, 3.1415, "hello");
	int a;
	double b;
	string s;
	tie(a, b, s) = c;
	return 0;
}
<<<<<<<<<<<<<<<<<<<< ClassDecl
#include <memory>

class Class1 {
public:
	enum class Color {
		RED,
		GREEN,
		BLUE
	};
protected:
// comment 1
	string s;
/******************************************************************************
 * 		line 1
 * 		line 2
 * 		line 3
 *****************************************************************************/
private:
	int i = 326;
	Class1(int x, string s) noexcept {
		i = x;
		this->s = s;
	}
	int getInt() noexcept {
		return i;
	}
	string getString() noexcept {
		return s;
	}
};
int main(int argc, char **argv) {
	shared_ptr<Class1> o(new Class1(3, "Hello"));
	int a = o->getInt();
	string s = o->getString();
	delete o;
	return 0;
}
<<<<<<<<<<<<<<<<<<<< FuncDecl
int Func1(int a, bool b) noexcept {
	return b ? a : 0;
}
int main(int argc, char **argv) {
	int a = Func1(326, true);
	a = Func1(326, false);
	return 0;
}
<<<<<<<<<<<<<<<<<<<< Case
#include <memory>

static int const AN_INT_CONST = 3;
int func1AndFunc2(int anInt, bool aBool) noexcept {
	return aBool ? anInt : 0;
}
enum class ColorRedGreenBlue {
	RED_GREEN,
	GREEN_BLUE,
	BLUE_GREEN
};
class ClassOneTwo {
public:
	string aStringMember;
private:
	int anIntMember = 326;
	ClassOneTwo(int xArg, string sArg) noexcept {
		anIntMember = xArg;
		this->s = sArg;
	}
	int getInt() noexcept {
		return anIntMember;
	}
	string getString() noexcept {
		return aStringMember;
	}
};
int main(int argc, char **argv) {
	int abcDef = func1AndFunc2(326, true);
	abcDef = func1AndFunc2(326, false);
	abcDef = AN_INT_CONST;
	shared_ptr<ClassOneTwo> anObject(new ClassOneTwo(3, "Hello"));
	int anInt = anObject->getInt();
	string aString = anObject->getString();
	delete anObject;
	ColorRedGreenBlue colorRedGreenBlue = ColorRedGreenBlue->GREEN_BLUE;
	return 0;
}
<<<<<<<<<<<<<<<<<<<< Print
static int i = 32, j = -64;
int main(int argc, char **argv) {
	double f = 32.0, h = -128.0;
	string s = "Hello";
	cout << i << j;
	cout << f << h << endl;
	cout << s << endl;
	cout << i << s << f;
	cout << endl;
	cout << s << h << j;
	cout << endl;
	i = 64;
	j = 128;
	cout << i << j << "Goodbye" << endl;
	cout << "Goodbye" << h << f << endl;
	return 0;
}
<<<<<<<<<<<<<<<<<<<< If
int main(int argc, char **argv) {
	double f = 32.0;
	if (f < 64) {
		cout << "Less" << endl;
	}
	if (f < 64) {
		cout << "Less" << endl;
	} else {
		cout << "Equal or More" << endl;
	}
	if (f < 64) {
		cout << "Less" << endl;
	} else if (f > 64) {
		cout << "More" << endl;
	} else {
		cout << "Equal" << endl;
	}
	return 0;
}
<<<<<<<<<<<<<<<<<<<< Eval
int main(int argc, char **argv) {
	cout << "True" << endl;
	cout << "2" << endl;
	cout << "2" << endl;
	cout << "!2" << endl;
	cout << "3" << endl;
	return 0;
}
<<<<<<<<<<<<<<<<<<<< While
int main(int argc, char **argv) {
	int i = 10;
	while (i > 0) {
		cout << i << endl;
		--i;
	}
	do {
		cout << i << endl;
		++i;
	} while (i < 10);
	return 0;
}
<<<<<<<<<<<<<<<<<<<< For
int main(int argc, char **argv) {
	int i = 10;
	for (i = 0; i <= 10; ++i) {
		cout << i << endl;
	}
	for (long j = 0; j < 10; j += 2) {
		cout << j << endl;
	}
	for (double d = 0.0; d < 10.0; ++d) {
		cout << d << endl;
	}
	for (i = 0; i < 10; ++i) {
		cout << i << endl;
		if (i == 5) {
			break;
		}
	}
	for (long j = 10; j > 0; --j) {
		cout << j << endl;
		if (i == 5) {
			continue;
		}
	}
	return 0;
}
<<<<<<<<<<<<<<<<<<<< ForEach
#include <vector>

int main(int argc, char **argv) {
	int i = 10;
	vector<int> v = {1, 2, 3, 4};
	string s = "Hello";
	for (i : v) {
		cout << i << endl;
	}
	for (auto i : v) {
		cout << i << endl;
	}
	for (auto c : s) {
		cout << c << endl;
	}
	return 0;
}
<<<<<<<<<<<<<<<<<<<< Switch
int main(int argc, char **argv) {
	int i = 10;
	char c = 'A';
	string s = "Hello";
	switch (i) {
		case 1:
			++i;
			break;
		case 2:
			i += 2;
			break;
	}
	switch (c) {
		case 'A':
		case 'B':
		case 'C':
			++i;
			break;
		case 'D':
		case 'E':
		case 'F':
			i += 2;
			break;
		default:
			i += 3;
			break;
	}
	if (s == "Hello") {
		++i;
	} else if (s == "Goodbye" || s == "Adios") {
		i += 2;
	} else {
		i += 3;
	}
	return 0;
}
<<<<<<<<<<<<<<<<<<<< TryCatch
#include <cmath>

int func(int i) {
	if (i < 0) {
		throw exception();
	}
	return sqrt(i);
}
int main(int argc, char **argv) {
	int i = 3;
	try {
		i = func(i);
		cout << i << endl;
	} catch (runtime_error ex) {
		cout << "Runtime Exception" << endl;
	} catch (exception ex) {
		cout << "Runtime Exception" << endl;
	}
	return 0;
}
<<<<<<<<<<<<<<<<<<<< Asssertions
#define NDEBUG

#include "Utils.hpp"
#include <cmath>

int func(int i) noexcept {
	precondition(i >= 0, "Sqrt arg must be non-negative!");
	int j;
	j = sqrt(i);
	postcondition(j >= 0, "Sqrt result must be non-negative!");
	return j;
}
int main(int argc, char **argv) {
	int i = 3;
	invariant(i == 3, "i == 3");
	i = func(i);
	assertion(i <= 3, "i <= 3");
	cout << i << endl;
	return 0;
}
<<<<<<<<<<<<<<<<<<<<
