#undef NDEBUG

#include <iostream>
#include <map>
#include <string>

using namespace std;

enum class ColorRedGreenBlue {
	RED_GREEN,
	GREEN_BLUE,
	BLUE_GREEN,
	RED = 10,
	GREEN,
	BLUE
};
string to_string(ColorRedGreenBlue e ) {
	static const map<int, string> m = {
		{0, "RED_GREEN"},
		{1, "GREEN_BLUE"},
		{2, "BLUE_GREEN"},
		{10, "RED"},
		{11, "GREEN"},
		{12, "BLUE"}
	};
	return m.at(static_cast<int>(e));
}
ostream &operator<<(ostream& os, ColorRedGreenBlue e ) {
	return os << to_string(e);
}
enum class DaysOfWeek {
	MONDAY = 0,
	TUESDAY,
	WEDNESDAY,
	THURSDAY,
	FRIDAY,
	SATURDAY,
	SUNDAY
};
string to_string(DaysOfWeek e ) {
	static const map<int, string> m = {
		{0, "MONDAY"},
		{1, "TUESDAY"},
		{2, "WEDNESDAY"},
		{3, "THURSDAY"},
		{4, "FRIDAY"},
		{5, "SATURDAY"},
		{6, "SUNDAY"}
	};
	return m.at(static_cast<int>(e));
}
ostream &operator<<(ostream& os, DaysOfWeek e ) {
	return os << to_string(e);
}
int main(int argc, char **argv) {
	cout << to_string(ColorRedGreenBlue::GREEN_BLUE) << endl;
	int value = static_cast<int>(ColorRedGreenBlue::GREEN_BLUE);
	cout << value << endl;
	cout << to_string(ColorRedGreenBlue::BLUE) << endl;
	value = static_cast<int>(ColorRedGreenBlue::BLUE);
	cout << value << endl;
	cout << to_string(DaysOfWeek::TUESDAY) << endl;
	value = static_cast<int>(DaysOfWeek::THURSDAY);
	cout << value << endl;
	DaysOfWeek const dow = DaysOfWeek::WEDNESDAY;
	cout << to_string(dow) << endl;
	value = static_cast<int>(dow);
	cout << value << endl;
	ColorRedGreenBlue const color = static_cast<ColorRedGreenBlue>(12);
	cout << to_string(color) << endl;
	value = static_cast<int>(color);
	cout << value << endl;
	DaysOfWeek const dow2 = static_cast<DaysOfWeek>(3);
	cout << to_string(dow2) << endl;
	value = static_cast<int>(dow2);
	cout << value << endl;
	bool b = dow == dow2;
	cout << (b ? "TRUE" : "FALSE") << endl;
	b = dow == DaysOfWeek::WEDNESDAY;
	cout << (b ? "TRUE" : "FALSE") << endl;
	return 0;
}
