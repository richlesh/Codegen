#undef NDEBUG

#include "Utils.hpp"
#include <clocale>
#include <codecvt>
#include <iostream>
#include <map>
#include <memory>
#include <string>

std::locale utf8loc(std::locale(), new std::codecvt_utf8<wchar_t>);
using namespace Utils;
using namespace std;

static int const AN_INT_CONST = 3;
int func1AndFunc2(int anInt, bool aBool) noexcept {
	return aBool ? anInt : 0;
}
enum class ColorRedGreenBlue {
	RED_GREEN,
	GREEN_BLUE,
	BLUE_GREEN,
	RED = 10,
	GREEN,
	BLUE
};
wstring to_wstring(ColorRedGreenBlue e ) {
	static const map<int, wstring> m = {
		{0, L"RED_GREEN"},
		{1, L"GREEN_BLUE"},
		{2, L"BLUE_GREEN"},
		{10, L"RED"},
		{11, L"GREEN"},
		{12, L"BLUE"}
	};
	return m.at(static_cast<int>(e));
}
wostream &operator<<(wostream& os, ColorRedGreenBlue e ) {
	return os << to_wstring(e);
}
class ClassOneTwo {
public:
	wstring aStringMember;
private:
	int anIntMember;
	static constexpr int aClassMember = 326;
public:
	ClassOneTwo(int xArg, wstring sArg) noexcept {
		anIntMember = xArg;
		this->aStringMember = sArg;
	}
	int getInt() noexcept {
		return anIntMember;
	}
	wstring getString() noexcept {
		return aStringMember;
	}
};
int main(int argc, char **argv) {
	setlocale(LC_ALL, "en_US.UTF-8");
	wcout.imbue(utf8loc);
	wcin.imbue(utf8loc);

	int abcDef = func1AndFunc2(326, true);
	wcout << abcDef << endl;
	abcDef = func1AndFunc2(326, false);
	wcout << abcDef << endl;
	abcDef = AN_INT_CONST;
	wcout << abcDef << endl;
	shared_ptr<ClassOneTwo> const anObject(new ClassOneTwo(3, L"Hello"));
	int const anInt = anObject->getInt();
	wstring const aString = anObject->getString();
	ColorRedGreenBlue const colorRedGreenBlue = ColorRedGreenBlue::GREEN_BLUE;
	wcout << abcDef << endl;
	wcout << anInt << endl;
	wcout << aString << endl;
	wcout << to_wstring(colorRedGreenBlue) << endl;
	wcout << static_cast<int>(ColorRedGreenBlue::BLUE) << endl;
	return 0;
}
