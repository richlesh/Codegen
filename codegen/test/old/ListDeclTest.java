import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.pureprogrammer.Utils;

public class ListDeclTest {
	static final List<Integer> SA = Utils.listFromIntegers(new int[]{1, 2, 3});
	static final List<Integer> SB = SA;
	static final List<Integer> SC = Utils.listFromIntegers(new int[]{1, 4, 9});
	static final List<Integer> SD = new ArrayList<>(Collections.nCopies(10, null));
	static final List<Integer> SE = new ArrayList<>();

	static class Class1 {
		private List<Integer> ma = new ArrayList<>();
		private List<Integer> mb = new ArrayList<>();
		private List<Integer> mc = new ArrayList<>();
		public Class1() {
			ma = new ArrayList<Integer>();
			mb = Utils.listFromIntegers(new int[]{1, 2, 3, 4});
			mc = Utils.listFromIntegers(new int[]{1, 5, 9});
		}
	}
	public static void main(String[] args) {
		List<Integer> a = new ArrayList<>(Collections.nCopies(16, null));
		a.add(10);
		a.add(20);
		a.add(30);
		a.remove(a.size() - 1);
		List<Integer> b = new ArrayList<>(a);
		final List<Integer> c = Utils.listFromIntegers(new int[]{1, 2, 3, 4});
		final List<Integer> d = Utils.listFromIntegers(new int[]{1, 4, 9, 16});
		final List<Integer> e = new ArrayList<>();
		List<Integer> f = a;

		b.set(0, 1);
		b.set(1, 2);
		f.set(0, 3);
		System.out.println(Utils.listToString(SA));
		System.out.println(Utils.listToString(SB));
		System.out.println(Utils.listToString(SC));
		System.out.println(Utils.listToString(SD));
		System.out.println(Utils.listToString(SE));

		System.out.println(Utils.listToString(a));
		System.out.println(Utils.listToString(b));
		System.out.println(Utils.listToString(c));
		System.out.println(Utils.listToString(d));
		System.out.println(Utils.listToString(e));
		System.out.println(Utils.listToString(f));
	}
}
