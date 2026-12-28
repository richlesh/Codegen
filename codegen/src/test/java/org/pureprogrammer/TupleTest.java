package org.pureprogrammer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TupleTest {

	@Test
	void testTuple2() {
		Tuple.T2<String, Integer> t2 = Tuple.makeTuple("Hello", 326);
		assertEquals("Hello", t2.first());
		assertEquals(326, t2.second());
		assertEquals("<\"Hello\", 326>", t2.toString());
	}

	@Test
	void testTuple3() {
		Tuple.T3<Double, String, Integer> t3 = Tuple.makeTuple(3.1415,"Hello", 326);
		assertEquals(3.1415, t3.first());
		assertEquals("Hello", t3.second());
		assertEquals(326, t3.third());
		assertEquals("<3.1415, \"Hello\", 326>", t3.toString());
	}

	@Test
	void testTuple4() {
		Tuple.T4<Object, Double, String, Integer> t4 = Tuple.makeTuple(null,3.1415,"Hello", 326);
		assertNull(t4.first());
		assertEquals(3.1415, t4.second());
		assertEquals("Hello", t4.third());
		assertEquals(326, t4.fourth());
		assertEquals("<null, 3.1415, \"Hello\", 326>", t4.toString());
	}
}