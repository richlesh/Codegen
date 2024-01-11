public class TryCatchTest {
	static double testfunc(double i) throws Exception {
		if (i < 0) {
			throw new Exception("message");
		}
		return Math.sqrt(i);
	}
	public static void main(String[] args) {
		double i = 3;
		try {
			i = testfunc(i);
			System.out.println(i);
		} catch (RuntimeException ex) {
			System.out.println("Runtime Exception");
		} catch (Exception ex) {
			System.out.println("Basic Exception");
		}
	}
}
