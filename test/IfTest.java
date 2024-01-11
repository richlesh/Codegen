public class IfTest {
	public static void main(String[] args) {
		final double f = 32.0;
		if (f < 64) {
			System.out.println("Less");
		}
		if (f < 64) {
			System.out.println("Less");
		} else {
			System.out.println("Equal or More");
		}
		if (f < 64) {
			System.out.println("Less");
		} else if (f > 64) {
			System.out.println("More");
		} else {
			System.out.println("Equal");
		}
	}
}
