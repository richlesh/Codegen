package org.pureprogrammer;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.fail;

class CodegenPythonVisitorTest {
	protected CodegenPythonVisitor visitor;

	@org.junit.jupiter.api.BeforeAll
	static void setUpOnce() {
	}

	@org.junit.jupiter.api.AfterAll
	static void tearDownOnce() {
	}

	@org.junit.jupiter.api.BeforeEach
	void setUp() throws Exception {
		visitor = new CodegenPythonVisitor();
		visitor.readMacros("codegen_funcs.txt");
		visitor.initialize();
	}

	@org.junit.jupiter.api.AfterEach
	void tearDown() {
	}

	@Test
	void testScripts() {
		try {
			CodegenGenericLanguageVisitorTest.runScripts(visitor, "py");
		} catch (IOException ex) {
			fail("Can't load scripts:" + ex);
		}
	}
}
