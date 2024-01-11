public class SwitchTest {
	public static void main(String[] args) {
		int i = 10;
		final String c = "A";
		final String s = "Hello";
		switch (i) {
			case 1:
				++i;
				break;
			case 2:
				i += 2;
				break;
		}
		switch (c) {
			case "A":
			case "B":
			case "C":
				++i;
				break;
			case "D":
			case "E":
			case "F":
				i += 2;
				break;
			default:
				i += 3;
				break;
		}
		switch (s) {
			case "Hello":
				++i;
				break;
			case "Goodbye":
			case "Adios":
				i += 2;
				break;
			default:
				i += 3;
				break;
		}
	}
}
