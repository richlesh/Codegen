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
	static string s, t = "hello", u = "bye";
};
string Class1::s;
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
<<<<<<<<<<<<<<<<<<<<
