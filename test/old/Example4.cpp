/******************************************************************************
 * This program tests classes.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#undef NDEBUG

#include "Utils.hpp"
#include <fmt/format.h>
#include <iostream>
#include <map>
#include <memory>
#include <string>
#include <tuple>
#include <unordered_map>
#include <vector>

using namespace Utils;
using namespace std;

class Temperature {
private:
/******************************************************************************
 * Internal representation for Temperature is in Celsius
 *****************************************************************************/
	double temperatureInCelsius;
	static constexpr double CELSIUS_TO_KELVIN = 273.15;
	static constexpr double FAHRENHEIT_TO_RANKINE = 459.67;

private:
	int privateInt;
	static int privateStaticInt;
	static constexpr int privateStaticFinalInt = 4;
protected:
	int protectedInt;
	static int protectedStaticInt;
	static int const protectedStaticFinalInt;
public:
	int publicInt;
	static int publicStaticInt;
	static int const publicStaticFinalInt;

public:
	static double const KELVIN_TO_RANKINE;

	static double ratioROverK() noexcept {
		return KELVIN_TO_RANKINE;
	}

// Constructor
	Temperature(double tempInCelsius) noexcept {
		this->temperatureInCelsius = tempInCelsius;
		privateInt = 5;
		protectedInt = 6;
		publicInt = 7;
	}

// Celsius getter
	double getCelsius() noexcept {
		return this->temperatureInCelsius;
	}

// Celsius setter
	void setCelsius(double temperatureInCelsius) noexcept {
		this->temperatureInCelsius = temperatureInCelsius;
	}

// Kelvin getter
	double getKelvin() noexcept {
		return getCelsius() + CELSIUS_TO_KELVIN;
	}

// Kelvin setter
	void setKelvin(double k) noexcept {
		setCelsius(k - Temperature::CELSIUS_TO_KELVIN);
	}

// Rankine getter
	double getRankine() noexcept {
		return getKelvin() * KELVIN_TO_RANKINE;
	}

// Rankine setter
	void setRankine(double r) noexcept {
		setKelvin(r / ratioROverK());
	}

// Fahrenheit getter
	double getFahrenheit() noexcept {
		return this->getRankine() - FAHRENHEIT_TO_RANKINE;
	}

// Fahrenheit setter
	void setFahrenheit(double f) noexcept {
		setRankine(f + FAHRENHEIT_TO_RANKINE);
	}

};
int Temperature::privateStaticInt = 2;
int Temperature::protectedStaticInt = 2;
const int Temperature::protectedStaticFinalInt = 4;
int Temperature::publicStaticInt = 2;
const int Temperature::publicStaticFinalInt = 4;
const double Temperature::KELVIN_TO_RANKINE = 1.8;

class Stack {
private:
	vector<int> stack = {};
	static const vector<int> classStack;

public:
	Stack() noexcept {
		stack = {};
	}

	void push(int i) noexcept {
		Utils::push(stack, i);
	}

	int pop() noexcept {
		return Utils::pop(stack);
	}

	int peek() noexcept {
		return Utils::peek(stack);
	}

	unsigned int size() noexcept {
		return stack.size();
	}

	static unsigned int classSize() noexcept {
		return classStack.size();
	}

	void setStack(unsigned int i, int v) noexcept {
		if (stack.size() > i) {
			stack[i] = v;
		}
	}

	int getStack(unsigned int i) noexcept {
		if (stack.size() > i) {
			return stack[i];
		} else {
			return 0;
		}
	}
};
const vector<int> Stack::classStack = {};

class Dictionary {
private:
	unordered_map<string, string> dictionary = {};
	static const unordered_map<string, string> publicDictionary;

public:
	Dictionary() noexcept {
		dictionary = {};
	}

	void add(string name, string phone) noexcept {
		dictionary[name] = phone;
	}

	string find(string name) noexcept {
		return dictionary.at(name);
	}
};
const unordered_map<string, string> Dictionary::publicDictionary = {};

enum class Rank {
	Private,
	Captain,
	General
};
string to_string(Rank e ) {
	static const map<int, string> m = {
		{0, "Private"},
		{1, "Captain"},
		{2, "General"}
	};
	return m.at(static_cast<int>(e));
}
ostream &operator<<(ostream& os, Rank e ) {
	return os << to_string(e);
}

class NameAndRank {
private:
	tuple<string, Rank> data;
	static const tuple<string, Rank> staticData;
	Rank rank;
	shared_ptr<Dictionary> dict;

public:
	NameAndRank(string name, Rank const rank) noexcept {
		shared_ptr<Dictionary> d(new Dictionary());
		d->add(name, "555-5555");
		data = make_tuple(name, rank);
		this->rank = rank;
		dict = d;
	}

	tuple<string, Rank> get() noexcept {
		return data;
	}

	Rank getRank() noexcept {
		return rank;
	}

	string toString() noexcept {
		string result = "";
		switch (std::get<1>(data)) {
			case Rank::Private:
				result = "Private ";
				break;
			case Rank::Captain:
				result = "Captain ";
				break;
			case Rank::General:
				result = "General ";
				break;
		}
		return result + std::get<0>(data);
	}
};
const tuple<string, Rank> NameAndRank::staticData = make_tuple("Bubba", Rank::General);

enum class Color {
	red,
	green,
	blue
};
string to_string(Color e ) {
	static const map<int, string> m = {
		{0, "red"},
		{1, "green"},
		{2, "blue"}
	};
	return m.at(static_cast<int>(e));
}
ostream &operator<<(ostream& os, Color e ) {
	return os << to_string(e);
}

string passColorFunction(Color const c) noexcept {
	string result = "";
	switch (c) {
		case Color::red:
			result = "red";
			break;
		case Color::green:
			result = "green";
			break;
		case Color::blue:
			result = "blue";
			break;
	}
	return result;
}

Color returnColorFunction(int i) noexcept {
	Color result;
	switch (i) {
		case 10:
			result = Color::green;
			break;
		case 20:
			result = Color::blue;
			break;
		default:
			result = Color::red;
			break;
	}
	return result;
}

int main(int argc, char **argv) {
	shared_ptr<Temperature> t(new Temperature(0.0));

	t->setFahrenheit(-40.0);
	cout << fmt::format("Celcius: {0}", t->getCelsius()) << endl;
	cout << fmt::format("Kelvin: {0}", t->getKelvin()) << endl;
	cout << fmt::format("Fahrenheit: {0}", t->getFahrenheit()) << endl;
	cout << fmt::format("Rankine: {0}", t->getRankine()) << endl;
	cout << fmt::format("KELVIN_TO_RANKINE: {0}", Temperature::KELVIN_TO_RANKINE) << endl;
	cout << fmt::format("Rankine/Kelvin: {0}", Temperature::ratioROverK()) << endl;
	cout << endl;

	shared_ptr<Stack> stack(new Stack());
	stack->push(1);
	stack->push(2);
	stack->push(3);
	cout << stack->pop() << endl;
	cout << stack->pop() << endl;
	cout << stack->pop() << endl;

	shared_ptr<Dictionary> dict(new Dictionary());
	dict->add("Rich", "555-5555");
	cout << dict->find("Rich") << endl;

	shared_ptr<NameAndRank> nar(new NameAndRank("Rich", Rank::General));
	tuple<string, Rank> narTuple = nar->get();
	cout << nar->toString() << endl;

	Color c = Color::red;
	if (c == Color::red) {
		cout << "RED" << endl;
	}

	c = Color::blue;
	if (c == Color::red) {
		cout << "RED" << endl;
	} else if (c == Color::green) {
		cout << "GREEN" << endl;
	} else if (c == Color::blue) {
		cout << "BLUE" << endl;
	}

	cout << passColorFunction(c) << endl;
	cout << passColorFunction(Color::green) << endl;
	cout << to_string(returnColorFunction(10)) << endl;
	cout << to_string(returnColorFunction(5)) << endl;
	return 0;
}

