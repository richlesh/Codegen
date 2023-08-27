/******************************************************************************
 * This program tests classes.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#include "Utils.hpp"
#include <fmt/format.h>
#include <iostream>
#include <memory>
#include <string>
#include <tuple>
#include <unordered_map>
#include <vector>

using namespace std;

class Temperature {
private:
/******************************************************************************
 * Internal representation for Temperature is in Celsius
 *****************************************************************************/
	double temperatureInCelsius = 0.0;
	static constexpr double CELSIUS_TO_KELVIN = 273.15;
	static constexpr double FAHRENHEIT_TO_RANKINE = 459.67;

public:
	static double const KELVIN_TO_RANKINE;

	static double ratioROverK() noexcept {
		return KELVIN_TO_RANKINE;
	}

// Constructor
	Temperature(double tempInCelsius) noexcept {
		temperatureInCelsius = tempInCelsius;
	}

// Celsius getter
	double getCelsius() noexcept {
		return temperatureInCelsius;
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

private:
	int privateInt = 1;
	static int privateStaticInt;
	static constexpr int privateStaticFinalInt = 4;
protected:
	int protectedInt = 1;
	static int protectedStaticInt;
	static int const protectedStaticFinalInt;
public:
	int publicInt = 1;
	static int publicStaticInt;
	static int const publicStaticFinalInt;
};
const double Temperature::KELVIN_TO_RANKINE = 1.8;
int Temperature::privateStaticInt = 2;
int Temperature::protectedStaticInt = 2;
const int Temperature::protectedStaticFinalInt = 4;
int Temperature::publicStaticInt = 2;
const int Temperature::publicStaticFinalInt = 4;

class Stack {
private:
	vector<int> stack = {};
	static vector<int> classStack;

public:
	Stack() noexcept {
		stack = {};
	}

	void push(int i) noexcept {
		Utils::push(stack, i);
		Utils::push(classStack, i);
	}

	int pop() noexcept {
		Utils::pop(classStack);
		return Utils::pop(stack);
	}

	int size() noexcept {
		return stack.size();
	}

	static int classSize() noexcept {
		return classStack.size();
	}

	void setStack(int i, int v) noexcept {
		if ((stack.size() > i)) {
			stack[i] = v;
		}
	}

	int getStack(int i) noexcept {
		if ((stack.size() > i)) {
			return stack[i];
		} else {
			return 0;
		}
	}
};
vector<int> Stack::classStack = {};

class Dictionary {
private:
	unordered_map<string, string> dictionary = {};
	static unordered_map<string, string> publicDictionary;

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
unordered_map<string, string> Dictionary::publicDictionary = {};

enum class Rank {
	Private,
	Captain,
	General
};

class NameAndRank {
private:
	tuple<string, Rank> data;
	static tuple<string, Rank> staticData;
	Rank rank;
	shared_ptr<Dictionary> dict;

public:
	NameAndRank(string name, Rank const rank) noexcept {
		data = make_tuple(name, rank);
		staticData = data;
		this->rank = rank;
		dict = shared_ptr<Dictionary>(new Dictionary());
		dict->add(name, "555-5555");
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
tuple<string, Rank> NameAndRank::staticData;

enum class Color {
	red,
	green,
	blue
};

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
	shared_ptr<Temperature> t(new Temperature(0.));

	t->setFahrenheit(-40.);
	cout << fmt::format("Celcius: {0:.2f}", t->getCelsius()) << endl;
	cout << fmt::format("Kelvin: {0:.2f}", t->getKelvin()) << endl;
	cout << fmt::format("Fahrenheit: {0:.2f}", t->getFahrenheit()) << endl;
	cout << fmt::format("Rankine: {0:.2f}", t->getRankine()) << endl;
	cout << fmt::format("KELVIN_TO_RANKINE: {0:.2f}", Temperature::KELVIN_TO_RANKINE) << endl;
	cout << fmt::format("Rankine/Kelvin: {0:.2f}", Temperature::ratioROverK()) << endl;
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
	cout << Utils::enum_to_string(returnColorFunction(10)) << endl;
	cout << Utils::enum_to_string(returnColorFunction(5)) << endl;
	return 0;
}

