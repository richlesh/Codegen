public class SwitchTest {
	static void Func1(int i) {
		switch (i) {
			case 1:
				System.out.println(1);
				break;
			case 2:
				System.out.println(2);
				break;
		}
	}
	static void Func2(String c) {
		switch (c) {
			case "A":
			case "B":
			case "C":
				System.out.println("ABC");
				break;
			case "D":
			case "E":
			case "F":
				System.out.println("DEF");
				break;
			default:
				System.out.println("Default");
				break;
		}
	}
	static void Func3(String s) {
		switch (s) {
			case "Hello":
				System.out.println("Hello");
				break;
			case "Goodbye":
			case "Adios":
				System.out.println("Chao");
				break;
			default:
				System.out.println("Default");
				break;
		}
	}
	public static void main(String[] args) {
		int i = 1;
		Func1(i);
		i = 2;
		Func1(i);
		String c = "A";
		Func2(c);
		c = "B";
		Func2(c);
		c = "C";
		Func2(c);
		Func2("D");
		Func2("E");
		Func2("F");
		Func2("G");
		String s = "Hello";
		Func3(s);
		s = "Adios";
		Func3(s);
		Func3("Nothing");
	}
}
