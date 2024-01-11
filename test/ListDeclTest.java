import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.pureprogrammer.Utils;

public class ListDeclTest {
	static List<Integer> a = Utils.listFromIntegers(new int[]{1, 2, 3});
	static List<Integer> b = a;
	static List<Integer> c = new ArrayList<>();
	static List<Integer> d = new ArrayList<>();
	static List<Integer> e = new ArrayList<>();

	static class Class1 {
		private List<Integer> a = new ArrayList<>();
		private List<Integer> b = new ArrayList<>();
		private List<Integer> c = new ArrayList<>();
		private List<Integer> d = new ArrayList<>();
		private List<Integer> e = new ArrayList<>();
		public Class1() {
			a = new ArrayList<Integer>();
			b = a;
			c = Utils.listFromIntegers(new int[]{1, 2, 3, 4});
			d = Utils.listFromIntegers(new int[]{1, 5, 9});
			e = new ArrayList<Integer>();
		}
	}
	public static void main(String[] args) {
		final List<Integer> ma = new ArrayList<>(Collections.nCopies(32, null));
		final List<Integer> mb = ma;
		final List<Integer> mc = Utils.listFromIntegers(new int[]{1, 2, 3, 4});
		final List<Integer> md = Utils.listFromIntegers(new int[]{1, 5, 9});
		final List<Integer> me = new ArrayList<>();
		System.out.println(String.valueOf(ma));
		System.out.println(mb);
		System.out.println(mc);
		System.out.println(md);
		System.out.println(me);
	}
}
