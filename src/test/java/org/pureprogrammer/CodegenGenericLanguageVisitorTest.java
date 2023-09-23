package org.pureprogrammer;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.RuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CodegenGenericLanguageVisitorTest {
    static CodegenGenericLanguageVisitor visitor;

    @org.junit.jupiter.api.BeforeAll
    static void setUpOnce() {
        visitor = new CodegenGenericLanguageVisitor();
        visitor.wrappers = Utils.map(new Object[][] {
                { "boolean", "Boolean" },
                { "byte", "Byte" },
                { "char", "Character" },
                { "short", "Short" },
                { "int", "Integer" },
                { "long", "Long" },
                { "float", "Float" },
                { "double", "Double" }
        });
        visitor.interfaces = Utils.map(new Object[][] {
                { "Byte", "Number" },
                { "Short", "Number" },
                { "Integer", "Number" },
                { "Long", "Number" },
                { "Float", "Number" },
                { "Double", "Number" },
                { "ArrayList", "List" },
                { "HashMap", "Map" }
        });
    }

    @org.junit.jupiter.api.AfterAll
    static void tearDownOnce() {
    }


    @org.junit.jupiter.api.BeforeEach
    void setUp() {
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
    }

    @Test
    void setVisitor() {
        CodegenGenericLanguageVisitor.setVisitor(visitor);
        assertEquals(visitor, CodegenGenericLanguageVisitor.getVisitor());
    }


    public static class TestInternal {
        private int i;
        public TestInternal() { i = 326; }
    }
    @org.junit.jupiter.api.Test
    void defaultToString() {
        TestInternal t = new TestInternal();
        assertTrue(CodegenGenericLanguageVisitor.defaultToString(t).matches("TestInternal@[A-Fa-f0-9]{1,8}"));
    }

    @org.junit.jupiter.api.Test
    void applyCamelCase() {
        assertEquals("one", CodegenGenericLanguageVisitor.applyCamelCase("one", false));
        assertEquals("One", CodegenGenericLanguageVisitor.applyCamelCase("one", true));
        assertEquals("one", CodegenGenericLanguageVisitor.applyCamelCase("ONE", false));
        assertEquals("One", CodegenGenericLanguageVisitor.applyCamelCase("ONE", true));
        assertEquals("oneTwo", CodegenGenericLanguageVisitor.applyCamelCase("one_two", false));
        assertEquals("OneTwo", CodegenGenericLanguageVisitor.applyCamelCase("one_two", true));
        assertEquals("oneTwo", CodegenGenericLanguageVisitor.applyCamelCase("ONE_TWO", false));
        assertEquals("OneTwo", CodegenGenericLanguageVisitor.applyCamelCase("ONE_TWO", true));
        assertEquals("oneTwoThree", CodegenGenericLanguageVisitor.applyCamelCase("one_two_three", false));
        assertEquals("OneTwoThree", CodegenGenericLanguageVisitor.applyCamelCase("one_two_three", true));
        assertEquals("oneTwoThree", CodegenGenericLanguageVisitor.applyCamelCase("ONE_TWO_THREE", false));
        assertEquals("OneTwoThree", CodegenGenericLanguageVisitor.applyCamelCase("ONE_TWO_THREE", true));
    }

    @org.junit.jupiter.api.Test
    void applyCodeStyle() {
        assertEquals("one", visitor.applyCodeStyle("one_v"));
        assertEquals("One", visitor.applyCodeStyle("one_C"));
        assertEquals("ONE", visitor.applyCodeStyle("one_E"));
        assertEquals("one", visitor.applyCodeStyle("one_T"));
        assertEquals("one", visitor.applyCodeStyle("one"));
        assertEquals("oneTwoThree", visitor.applyCodeStyle("one_two_three_v"));
        assertEquals("OneTwoThree", visitor.applyCodeStyle("one_two_three_C"));
        assertEquals("ONE_TWO_THREE", visitor.applyCodeStyle("one_two_three_E"));
        assertEquals("one_two_three", visitor.applyCodeStyle("one_two_three_T"));
        assertEquals("one_two_three", visitor.applyCodeStyle("one_two_three"));
        assertEquals("this_", visitor.applyCodeStyle("this_"));
        assertEquals("a_", visitor.applyCodeStyle("a_"));
    }

    @Test
    void getLanguageSpecificTypeName() {
        assertThrows(AssertionError.class, () -> {
            String s = visitor.getLanguageSpecificTypeName(null);
        });
        assertEquals("", visitor.getLanguageSpecificTypeName("\t  "));
        assertEquals("auto", visitor.getLanguageSpecificTypeName("auto"));
        assertEquals("STRING", visitor.getLanguageSpecificTypeName("string"));
        assertEquals("INT", visitor.getLanguageSpecificTypeName("<INT>"));
        assertEquals("ClassName", visitor.getLanguageSpecificTypeName("<CLASS_NAME_C>"));
    }
    @Test
    void getLiteral() {
        assertThrows(AssertionError.class, () -> {
            String s = visitor.getLiteral(null);
        });
        assertEquals(null, visitor.getLiteral(""));
        assertEquals("stdin", visitor.getLiteral("STDIN"));
        assertEquals("eof", visitor.getLiteral("EOF"));
        assertEquals("-1", visitor.getLiteral("string_not_found"));
    }

    @Test
    void getLiteralType() {
        assertThrows(AssertionError.class, () -> {
            CodegenGenericLanguageVisitor.TypeData s = visitor.getLiteralType(null);
        });
        assertEquals(CodegenGenericLanguageVisitor.undefinedType, visitor.getLiteralType(""));
        assertEquals(CodegenGenericLanguageVisitor.undefinedType, visitor.getLiteralType("STDIN"));
        assertEquals("TypeData(null, INT, <int>)", visitor.getLiteralType("EOF").toString());
        assertEquals("TypeData(null, INT, <int>)", visitor.getLiteralType("string_not_found").toString());
    }

    @Test
    void tempName() {
        assertEquals("" , visitor.tempName(null));
        assertEquals("_", visitor.tempName("_"));
        assertEquals("temp", visitor.tempName("temp"));
        assertEquals("temp", visitor.tempName("temp_"));
    }

    @Test
    void getReplacement() {
        assertEquals("" , visitor.getReplacement(null));
        assertEquals("_", visitor.getReplacement("_"));
        assertEquals("temp", visitor.getReplacement("temp"));
        assertEquals("temp", visitor.getReplacement("temp_"));
        assertEquals("this", visitor.getReplacement("this"));
        assertEquals("", visitor.getReplacement("this_"));
    }

    @Test
    void convertToWrappers() {
        assertThrows(AssertionError.class, () -> {
            String s = visitor.convertToWrappers(null);
        });
        assertEquals("", visitor.convertToWrappers(""));
        assertEquals("_", visitor.convertToWrappers("_"));
        assertEquals("Byte", visitor.convertToWrappers("byte"));
        assertEquals("String", visitor.convertToWrappers("String"));
        assertEquals("Boolean, Short", visitor.convertToWrappers("boolean, short"));
        assertEquals("Character, Long, Double", visitor.convertToWrappers("char, long, double"));
    }

    @Test
    void convertToInterface() {
        assertThrows(AssertionError.class, () -> {
            String s = visitor.convertToInterface(null);
        });
        assertEquals("", visitor.convertToInterface(""));
        assertEquals("_", visitor.convertToInterface("_"));
        assertEquals("Number", visitor.convertToInterface("byte"));
        assertEquals("String", visitor.convertToInterface("String"));
        assertEquals("Boolean, Number", visitor.convertToInterface("boolean, short"));
        assertEquals("Character, Number, Number", visitor.convertToInterface("char, long, double"));
    }

    @Test
    void composeReference() {
        assertEquals("abc", visitor.composeReference("abc"));
    }

    @Test
    void composeDereference() {
        assertEquals("abc", visitor.composeDereference("abc", CodegenGenericLanguageVisitor.undefinedType));
    }

    @Test
    void readMacros() {
        assertThrows(Exception.class, () -> {
            visitor.readMacros("bubba");
        });
        assertDoesNotThrow(() -> {
            visitor.readMacros("codegen_funcs.txt");
        });
    }

    public static RuleContext getParseTree(String program) {
        RuleContext rc = null;
        try {
            InputStream stream = new ByteArrayInputStream(program.getBytes(StandardCharsets.UTF_8));
            ParseTree tree = visitor.getParseTree(stream);
            program = visitor.visit(tree);
            Object o = tree.getPayload();
            assertTrue(o instanceof RuleContext);
            rc = (RuleContext) o;
        } catch (IOException ex) {
            fail("Can't parse program!");
        }
        return rc;
    }

    @Test
    void getLineNumber() {
        String program = "BeginComment:\n" +
                "This is a minimal program.\n" +
                "\n" +
                "Copyright © 2021 Richard Lesh.  All rights reserved.\n" +
                "EndComment\n" +
                "\n" +
                "Pragma: UseCmdArgs\n" +
                "Pragma: UseUnicode              # only used for C++\n" +
                "Pragma: UseUtils\n" +
                "\n" +
                "# Skip this\n" +
                "BeginProgram: Example\n" +
                "BeginMain:\n" +
                "EndMain\n" +
                "EndProgram\n";

        RuleContext rc = getParseTree(program);
        assertTrue(rc.getChild(0) instanceof CodegenParser.CommentBlockContext);
        assertTrue(rc.getChild(1) instanceof CodegenParser.BlankLineContext);
        assertTrue(rc.getChild(2) instanceof CodegenParser.PragmaContext);
        assertTrue(rc.getChild(3) instanceof CodegenParser.PragmaContext);
        assertTrue(rc.getChild(4) instanceof CodegenParser.PragmaContext);
        assertTrue(rc.getChild(5) instanceof CodegenParser.BlankLineContext);
        assertTrue(rc.getChild(6) instanceof CodegenParser.ProgramContext);
        assertEquals(1, ((ParserRuleContext)rc.getChild(0)).getStart().getLine());
        assertEquals(6, ((ParserRuleContext)rc.getChild(1)).getStart().getLine());
        assertEquals(7, ((ParserRuleContext)rc.getChild(2)).getStart().getLine());
    }

    @Test
    void precondition() {
        assertThrows(AssertionError.class, () -> {
            visitor.precondition(false, "Message");
        });
        assertDoesNotThrow(() -> {
            visitor.precondition(true, "Message");
        });
    }

    @Test
    void postcondition() {
        assertThrows(AssertionError.class, () -> {
            visitor.postcondition(false, "Message");
        });
        assertDoesNotThrow(() -> {
            visitor.postcondition(true, "Message");
        });
    }

    @Test
    void invariant() {
        assertThrows(AssertionError.class, () -> {
            visitor.invariant(false, "Message");
        });
        assertDoesNotThrow(() -> {
            visitor.invariant(true, "Message");
        });
    }

    @Test
    void assertion() {
        assertThrows(AssertionError.class, () -> {
            visitor.assertion(false, "Message");
        });
        assertDoesNotThrow(() -> {
            visitor.assertion(true, "Message");
        });
    }

    @Test
    void getAnyType() {
        String program = "BeginProgram: Example\n" +
                "ListDecl: [<int16>] constGlobalInt16List := 1, 2, 3\n" +
                "EndProgram\n";

        RuleContext rc = getParseTree(program);
        CodegenParser.ProgramContext programContext = (CodegenParser.ProgramContext)rc.getChild(0);
        CodegenParser.ListDeclStatContext listDeclStatContext = (CodegenParser.ListDeclStatContext)programContext.getChild(3);
        CodegenParser.ListDeclContext listDeclContext = (CodegenParser.ListDeclContext)listDeclStatContext.getChild(1);
        CodegenParser.ListTypeContext listTypeContext = (CodegenParser.ListTypeContext)listDeclContext.getChild(0);
        CodegenParser.AnyTypeContext anyTypeContext = (CodegenParser.AnyTypeContext)listTypeContext.getChild(1);
//        assertTrue(rc.getChild(0).getChildCount() == 6);
//        System.out.println(rc.getChild(0).getChild(3).getClass().getSimpleName());
        assertTrue(visitor.getAnyType(anyTypeContext) instanceof CodegenParser.ScalarTypeContext);
    }

    @Test
    void setNodeType() {
        String program = "BeginProgram: Example\n" +
                "ScalarDecl: <int16> x = 2\n" +
                "Assign: x = 3\n" +
                "Assign: x = x * 2.0\n" +
                "Assign: x = x + 3L\n" +
                "Assign: x = x - 4\n" +
                "ScalarDecl: <stringg> s = \"Hello\"\n" +
                "Assign: s = s &&& \"world\"\n" +
                "EndProgram\n";

        RuleContext rc = getParseTree(program);
        CodegenParser.ProgramContext programContext = (CodegenParser.ProgramContext)rc.getChild(0);
        // ScalarDecl
        CodegenParser.ScalarDeclStatContext scalarDeclStatContext = (CodegenParser.ScalarDeclStatContext)programContext.getChild(3);
        CodegenParser.ScalarDeclContext scalarDeclContext = (CodegenParser.ScalarDeclContext)scalarDeclStatContext.getChild(1);
        CodegenParser.ScalarTypeContext scalarType = (CodegenParser.ScalarTypeContext)scalarDeclContext.getChild(0);
        assertEquals("<int16>", visitor.getNodeType(scalarType).getGenericTypeName());
        // Assign: x = 3
        CodegenParser.AssignStatContext assignStatContext = (CodegenParser.AssignStatContext)programContext.getChild(4);
        CodegenParser.AssignExprContext assignExprContext = (CodegenParser.AssignExprContext)assignStatContext.getChild(1);
        assertEquals("<int16>", visitor.getNodeType(assignExprContext.getChild(0)).getGenericTypeName());
        assertEquals("<int>", visitor.getNodeType(assignExprContext.getChild(2)).getGenericTypeName());
        // Assign: x = x * 2.0
        assignStatContext = (CodegenParser.AssignStatContext)programContext.getChild(5);
        assignExprContext = (CodegenParser.AssignExprContext)assignStatContext.getChild(1);
        assertEquals("<int16>", visitor.getNodeType(assignExprContext.getChild(0)).getGenericTypeName());
        assertEquals("<double>", visitor.getNodeType(assignExprContext.getChild(2)).getGenericTypeName());
        // Assign: x = x + 3L
        assignStatContext = (CodegenParser.AssignStatContext)programContext.getChild(6);
        assignExprContext = (CodegenParser.AssignExprContext)assignStatContext.getChild(1);
        assertEquals("<int16>", visitor.getNodeType(assignExprContext.getChild(0)).getGenericTypeName());
        assertEquals("<long>", visitor.getNodeType(assignExprContext.getChild(2)).getGenericTypeName());
        // Assign: x = x - 4L
        assignStatContext = (CodegenParser.AssignStatContext)programContext.getChild(7);
        assignExprContext = (CodegenParser.AssignExprContext)assignStatContext.getChild(1);
        assertEquals("<int16>", visitor.getNodeType(assignExprContext.getChild(0)).getGenericTypeName());
        assertEquals("<int>", visitor.getNodeType(assignExprContext.getChild(2)).getGenericTypeName());
    }

    @Test
    void setPragma() {
        String program = "BeginProgram: Example\n" +
                "Pragma: PRAGMA1\n" +
                "Pragma: Pragma2 = 2\n" +
                "Pragma: PRAGMA3 = 3\n" +
                "EndProgram\n";

        RuleContext rc = getParseTree(program);
        assertEquals("1", visitor.getPragma("PRAGMA1"));
        assertEquals("2", visitor.getPragma("pragma2"));
        assertEquals("3", visitor.getPragma("pragma3"));
    }

    @Test
    void removePrefix() {
        assertEquals("World", CodegenGenericLanguageVisitor.removePrefix("HelloWorld", "Hello"));
        assertEquals("bye", CodegenGenericLanguageVisitor.removePrefix("Goodbye", "Good"));
        assertEquals("Aloha", CodegenGenericLanguageVisitor.removePrefix("Aloha", "Good"));
    }

    @Test
    void baseName() {
        assertEquals("abc", visitor.baseName("<abc>"));
        assertEquals("def", visitor.baseName("[def]"));
        assertEquals("ghi", visitor.baseName("{ghi}"));
        assertEquals("jkl", visitor.baseName("«jkl»"));
        assertEquals("mno", visitor.baseName("≤mno≥"));
        assertEquals("mno", visitor.baseName("[≤mno≥]"));
    }

    @Test
    void simplifyConstantArithmetic() {
        assertEquals("3", visitor.simplifyConstantArithmetic("1 + 2"));
        assertEquals("-1", visitor.simplifyConstantArithmetic("1 - 2"));
        assertEquals("12", visitor.simplifyConstantArithmetic("3 * 4"));
        assertEquals("3", visitor.simplifyConstantArithmetic("6 / 2"));
        assertEquals("26", visitor.simplifyConstantArithmetic("5 * 4 + 3 * 2"));
        assertEquals("-5", visitor.simplifyConstantArithmetic("5 - 4 * 3 + 2"));
        assertEquals("10", visitor.simplifyConstantArithmetic("(5 - 3) * (3 + 2)"));
        assertEquals("2", visitor.simplifyConstantArithmetic("(5 - 3) * (3 + 2) / (2 + 3) * 5 / (1 + 4)"));
        assertEquals("3", visitor.simplifyConstantArithmetic("((1 - 3 * 3) * -2) / -((1 + 1) * 4) + (1 + 4)"));
    }

    @Test
    void newScope() {
    }

    @Test
    void testNewScope() {
    }

    @Test
    void testNewScope1() {
    }

    @Test
    void deleteScope() {
    }

    @Test
    void getScope() {
    }

    @Test
    void testGetScope() {
    }

    @Test
    void getGlobalScope() {
    }

    @Test
    void getTopUserTypeDefScope() {
    }

    @Test
    void isGlobalScope() {
    }

    @Test
    void isClassDefScope() {
    }

    @Test
    void isEnumDefScope() {
    }

    @Test
    void addLocalSymbol() {
    }

    @Test
    void testAddLocalSymbol() {
    }

    @Test
    void testAddLocalSymbol1() {
    }

    @Test
    void getLocalSymbol() {
    }

    @Test
    void getSymbolInfo() {
    }

    @Test
    void testGetSymbolInfo() {
    }

    @Test
    void getSymbolScope() {
    }

    @Test
    void getSymbolInfoByFullyQualifiedName() {
    }

    @Test
    void getFullyQualifiedName() {
    }

    @Test
    void testGetFullyQualifiedName() {
    }

    @Test
    void getTypeDefinition() {
    }

    @Test
    void preamble() {
    }

    @Test
    void setDebugModePreambleInfo() {
    }

    @Test
    void defaultResult() {
    }

    @Test
    void aggregateResult() {
    }

    @Test
    void isBlank() {
    }

    @Test
    void adjustIndentLevel() {
    }

    @Test
    void incrIndentLevel() {
    }

    @Test
    void decrIndentLevel() {
    }

    @Test
    void simpleStatement() {
    }

    @Test
    void testSimpleStatement() {
    }

    @Test
    void simpleListElement() {
    }

    @Test
    void simpleStatementWithBlock() {
    }

    @Test
    void simpleBlock() {
    }

    @Test
    void appendBlockBegin() {
    }

    @Test
    void appendBlockEnd() {
    }

    @Test
    void appendStatementEnd() {
    }

    @Test
    void appendBlockStatementEnd() {
    }

    @Test
    void checkForStdRequires() {
    }

    @Test
    void decorateMember() {
    }

    @Test
    void testDecorateMember() {
    }

    @Test
    void visitFile() {
    }

    @Test
    void visitSharedCommentBlock() {
    }

    @Test
    void visitSharedCommentStat() {
    }

    @Test
    void visitPragma() {
    }

    @Test
    void composeVarDecl() {
    }

    @Test
    void visitScalarDeclStat() {
    }

    @Test
    void visitClassScalarDeclStat() {
    }

    @Test
    void visitListDeclStat() {
    }

    @Test
    void visitClassListDeclStat() {
    }

    @Test
    void visitListDecl2Stat() {
    }

    @Test
    void visitClassListDecl2Stat() {
    }

    @Test
    void visitListDecl3Stat() {
    }

    @Test
    void visitMapDeclStat() {
    }

    @Test
    void visitClassMapDeclStat() {
    }

    @Test
    void visitMapDecl2Stat() {
    }

    @Test
    void visitTupleDeclStat() {
    }

    @Test
    void visitClassTupleDeclStat() {
    }

    @Test
    void visitTupleDecl2Stat() {
    }

    @Test
    void visitUserTypeDeclStat() {
    }

    @Test
    void visitClassUserTypeDeclStat() {
    }

    @Test
    void visitScalarInit() {
    }

    @Test
    void visitScalarDecl() {
    }

    @Test
    void visitListDecl() {
    }

    @Test
    void visitListDecl2() {
    }

    @Test
    void visitListDecl3() {
    }

    @Test
    void visitMapDecl() {
    }

    @Test
    void visitMapDecl2() {
    }

    @Test
    void visitTupleDecl() {
    }

    @Test
    void visitTupleDecl2() {
    }

    @Test
    void visitUnpackTupleStat() {
    }

    @Test
    void visitUserTypeDecl() {
    }

    @Test
    void visitProgram() {
    }

    @Test
    void visitArgDeclClause() {
    }

    @Test
    void visitSharedFunctionDef() {
    }

    @Test
    void visitReturn() {
    }

    @Test
    void visitMainBlock() {
    }

    @Test
    void visitBlock() {
    }

    @Test
    void visitSharedClassDef() {
    }

    @Test
    void visitSharedEnumDef() {
    }

    @Test
    void visitPublic() {
    }

    @Test
    void visitPrivate() {
    }

    @Test
    void visitProtected() {
    }

    @Test
    void isPublic() {
    }

    @Test
    void isProtected() {
    }

    @Test
    void isPrivate() {
    }

    @Test
    void visitNewObject() {
    }

    @Test
    void visitDeleteObject() {
    }

    @Test
    void visitExpressionStat() {
    }

    @Test
    void visitAssignStat() {
    }

    @Test
    void visitPrintStat() {
    }

    @Test
    void visitPrintLineStat() {
    }

    @Test
    void visitIf() {
    }

    @Test
    void visitIfClause() {
    }

    @Test
    void visitElseIfClause() {
    }

    @Test
    void visitElseClause() {
    }

    @Test
    void visitEval() {
    }

    @Test
    void visitClassEval() {
    }

    @Test
    void visitIfEvalClause() {
    }

    @Test
    void visitElseIfEvalClause() {
    }

    @Test
    void visitElseEvalClause() {
    }

    @Test
    void visitEvalPragmaTrue() {
    }

    @Test
    void visitEvalPragmaFalse() {
    }

    @Test
    void visitEvalPragmaBoolean() {
    }

    @Test
    void visitEvalPragmaIntEq() {
    }

    @Test
    void visitEvalPragmaStrEq() {
    }

    @Test
    void visitEvalPragmaRegex() {
    }

    @Test
    void visitWhile() {
    }

    @Test
    void visitDoWhile() {
    }

    @Test
    void visitForeachType() {
    }

    @Test
    void visitRange() {
    }

    @Test
    void visitDoForRange() {
    }

    @Test
    void visitDoFor() {
    }

    @Test
    void visitForexpr() {
    }

    @Test
    void visitDoFor2() {
    }

    @Test
    void visitForexpr2() {
    }

    @Test
    void visitDoForEach() {
    }

    @Test
    void visitBreak() {
    }

    @Test
    void visitContinue() {
    }

    @Test
    void visitSwitch() {
    }

    @Test
    void visitCaseClause() {
    }

    @Test
    void visitDefaultClause() {
    }

    @Test
    void convertSwitchToIfElse() {
    }

    @Test
    void stringCaseClause() {
    }

    @Test
    void stringDefaultClause() {
    }

    @Test
    void visitTryCatch() {
    }

    @Test
    void visitCatchClause() {
    }

    @Test
    void visitFinallyClause() {
    }

    @Test
    void visitCanThrow() {
    }

    @Test
    void visitThrow() {
    }

    @Test
    void visitAssertion() {
    }

    @Test
    void visitInvariant() {
    }

    @Test
    void visitPrecondition() {
    }

    @Test
    void visitPostcondition() {
    }

    @Test
    void visitDebug() {
    }

    @Test
    void visitBlankLine() {
    }

    @Test
    void visitClassBlankLine() {
    }

    @Test
    void visitVariable() {
    }

    @Test
    void visitObject() {
    }

    @Test
    void visitObjectMemberAccess() {
    }

    @Test
    void visitMemberAccess() {
    }

    @Test
    void visitObjectMethodAccess() {
    }

    @Test
    void visitMethodAccess() {
    }

    @Test
    void visitStaticMemberAccess() {
    }

    @Test
    void visitStaticMethodAccess() {
    }

    @Test
    void findMacroDef() {
    }

    @Test
    void substituteMacro() {
    }

    @Test
    void processFunctionCall() {
    }

    @Test
    void visitFunctionCall() {
    }

    @Test
    void visitListSubscript() {
    }

    @Test
    void visitMapLookup() {
    }

    @Test
    void visitTupleSubscript() {
    }

    @Test
    void visitList2Subscript() {
    }

    @Test
    void visitMap2Lookup() {
    }

    @Test
    void visitTuple2Subscript() {
    }

    @Test
    void visitExprList() {
    }

    @Test
    void visitExpr0List() {
    }

    @Test
    void visitMapExprList() {
    }

    @Test
    void visitMapItem() {
    }

    @Test
    void visitAssignExpr() {
    }

    @Test
    void visitVariableLValue() {
    }

    @Test
    void visitObjectRefLValue() {
    }

    @Test
    void visitStaticMemberAccessLValue() {
    }

    @Test
    void visitFormat() {
    }

    @Test
    void visitStringCast() {
    }

    @Test
    void visitCharCast() {
    }

    @Test
    void visitByteCast() {
    }

    @Test
    void visitShortCast() {
    }

    @Test
    void visitIntegerCast() {
    }

    @Test
    void visitLongCast() {
    }

    @Test
    void visitInt16Cast() {
    }

    @Test
    void visitInt32Cast() {
    }

    @Test
    void visitInt64Cast() {
    }

    @Test
    void visitDoubleCast() {
    }

    @Test
    void visitIsNull() {
    }

    @Test
    void visitListSize() {
    }

    @Test
    void visitMapSize() {
    }

    @Test
    void visitMapKeys() {
    }

    @Test
    void visitMapKeysAsList() {
    }

    @Test
    void visitObjectRefRValue() {
    }

    @Test
    void visitStaticMemberAccessRValue() {
    }

    @Test
    void visitStaticMethodAccessRValue() {
    }

    @Test
    void visitFunctionCallRValue() {
    }

    @Test
    void visitListSubscriptRValue() {
    }

    @Test
    void visitMapLookupRValue() {
    }

    @Test
    void visitTupleSubscriptRValue() {
    }

    @Test
    void visitList2SubscriptRValue() {
    }

    @Test
    void visitMap2LookupRValue() {
    }

    @Test
    void visitTuple2SubscriptRValue() {
    }

    @Test
    void visitVariableRValue() {
    }

    @Test
    void removeParens() {
    }

    @Test
    void visitExponentiation() {
    }

    @Test
    void visitUnaryOps() {
    }

    @Test
    void visitMultOps() {
    }

    @Test
    void visitAddOps() {
    }

    @Test
    void concatExprArrayAsString() {
    }

    @Test
    void visitStringCat() {
    }

    @Test
    void visitBitShiftOps() {
    }

    @Test
    void visitComparisonOps() {
    }

    @Test
    void visitEquivalenceOps() {
    }

    @Test
    void visitStringCompOps() {
    }

    @Test
    void visitStringEquivOps() {
    }

    @Test
    void visitBitwiseAnd() {
    }

    @Test
    void visitBitwiseOr() {
    }

    @Test
    void visitBitwiseXor() {
    }

    @Test
    void visitLogicalAnd() {
    }

    @Test
    void visitLogicalOr() {
    }

    @Test
    void visitTernary() {
    }

    @Test
    void visitFloat() {
    }

    @Test
    void visitInteger() {
    }

    @Test
    void visitHexInteger() {
    }

    @Test
    void escapeQuotes() {
    }

    @Test
    void escapeSingleQuotes() {
    }

    @Test
    void processEscapes() {
    }

    @Test
    void visitChar() {
    }

    @Test
    void visitString() {
    }

    @Test
    void visitBacktick_String() {
    }

    @Test
    void escapeRegex() {
    }

    @Test
    void visitRegex() {
    }

    @Test
    void visitBoolean() {
    }

    @Test
    void visitStatementPassthrough() {
    }

    @Test
    void visitPassthrough() {
    }

    @Test
    void visitClassPassthrough() {
    }

    @Test
    void visitParenthesis() {
    }

    @Test
    void visitScalarType() {
    }

    @Test
    void visitListType() {
    }

    @Test
    void visitMapType() {
    }

    @Test
    void visitTupleType() {
    }

    @Test
    void visitUserType() {
    }

    @Test
    void visitAnyType() {
    }

    @Test
    void genericMain() {
    }

    @Test
    void getSubtypeFromString() {
    }

    @Test
    void getSubtypeCountFromString() {
    }
}