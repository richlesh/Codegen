public class TryCatchTest {
	static double testfunc(double i) throws IllegalArgumentException {
		if (i < 0.0) {
			throw new IllegalArgumentException("message");
		}
		return Math.sqrt(i);
	}
	public static void main(String[] args) {
		double i = 3.0;
		try {
			i = testfunc(i);
			System.out.println(i);
		} catch (IllegalArgumentException ex) {
			System.out.println("Invalid Argument Exception");
		} catch (RuntimeException ex) {
			System.out.println("Runtime Exception");
		} catch (Exception ex) {
			System.out.println("Basic Exception");
		}
	}
}
