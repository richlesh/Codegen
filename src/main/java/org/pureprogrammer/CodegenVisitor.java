// Generated from src/main/grammar/Codegen.g4 by ANTLR 4.13.0

    package org.pureprogrammer;

import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link CodegenParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface CodegenVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link CodegenParser#file}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFile(CodegenParser.FileContext ctx);
	/**
	 * Visit a parse tree produced by the {@code CommentBlock}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCommentBlock(CodegenParser.CommentBlockContext ctx);
	/**
	 * Visit a parse tree produced by the {@code CommentStat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCommentStat(CodegenParser.CommentStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Pragma}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPragma(CodegenParser.PragmaContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ScalarDeclStat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitScalarDeclStat(CodegenParser.ScalarDeclStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ListDecl2Stat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListDecl2Stat(CodegenParser.ListDecl2StatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ListDeclStat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListDeclStat(CodegenParser.ListDeclStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ListDecl3Stat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListDecl3Stat(CodegenParser.ListDecl3StatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code MapDecl2Stat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMapDecl2Stat(CodegenParser.MapDecl2StatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code MapDeclStat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMapDeclStat(CodegenParser.MapDeclStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code TupleDecl2Stat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTupleDecl2Stat(CodegenParser.TupleDecl2StatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code TupleDeclStat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTupleDeclStat(CodegenParser.TupleDeclStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code UnpackTupleStat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUnpackTupleStat(CodegenParser.UnpackTupleStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code UserTypeDeclStat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUserTypeDeclStat(CodegenParser.UserTypeDeclStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code FunctionDef}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionDef(CodegenParser.FunctionDefContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassDef}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassDef(CodegenParser.ClassDefContext ctx);
	/**
	 * Visit a parse tree produced by the {@code EnumDef}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEnumDef(CodegenParser.EnumDefContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Program}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgram(CodegenParser.ProgramContext ctx);
	/**
	 * Visit a parse tree produced by the {@code MainBlock}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMainBlock(CodegenParser.MainBlockContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Block}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBlock(CodegenParser.BlockContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ExpressionStat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExpressionStat(CodegenParser.ExpressionStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code AssignStat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAssignStat(CodegenParser.AssignStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code PrintStat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrintStat(CodegenParser.PrintStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code PrintLineStat}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrintLineStat(CodegenParser.PrintLineStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code If}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIf(CodegenParser.IfContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Eval}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEval(CodegenParser.EvalContext ctx);
	/**
	 * Visit a parse tree produced by the {@code While}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWhile(CodegenParser.WhileContext ctx);
	/**
	 * Visit a parse tree produced by the {@code DoWhile}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDoWhile(CodegenParser.DoWhileContext ctx);
	/**
	 * Visit a parse tree produced by the {@code DoForRange}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDoForRange(CodegenParser.DoForRangeContext ctx);
	/**
	 * Visit a parse tree produced by the {@code DoFor}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDoFor(CodegenParser.DoForContext ctx);
	/**
	 * Visit a parse tree produced by the {@code DoFor2}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDoFor2(CodegenParser.DoFor2Context ctx);
	/**
	 * Visit a parse tree produced by the {@code DoForEach}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDoForEach(CodegenParser.DoForEachContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Switch}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSwitch(CodegenParser.SwitchContext ctx);
	/**
	 * Visit a parse tree produced by the {@code TryCatch}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTryCatch(CodegenParser.TryCatchContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Return}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReturn(CodegenParser.ReturnContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Break}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBreak(CodegenParser.BreakContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Continue}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitContinue(CodegenParser.ContinueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code CanThrow}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCanThrow(CodegenParser.CanThrowContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Throw}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitThrow(CodegenParser.ThrowContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Assertion}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAssertion(CodegenParser.AssertionContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Invariant}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInvariant(CodegenParser.InvariantContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Precondition}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrecondition(CodegenParser.PreconditionContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Postcondition}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPostcondition(CodegenParser.PostconditionContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Debug}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDebug(CodegenParser.DebugContext ctx);
	/**
	 * Visit a parse tree produced by the {@code DeleteObject}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeleteObject(CodegenParser.DeleteObjectContext ctx);
	/**
	 * Visit a parse tree produced by the {@code StatementPassthrough}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStatementPassthrough(CodegenParser.StatementPassthroughContext ctx);
	/**
	 * Visit a parse tree produced by the {@code BlankLine}
	 * labeled alternative in {@link CodegenParser#stat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBlankLine(CodegenParser.BlankLineContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#sharedCommentBlock}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSharedCommentBlock(CodegenParser.SharedCommentBlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#sharedCommentStat}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSharedCommentStat(CodegenParser.SharedCommentStatContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#sharedFunctionDef}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSharedFunctionDef(CodegenParser.SharedFunctionDefContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#argDeclClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArgDeclClause(CodegenParser.ArgDeclClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#argDeclList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArgDeclList(CodegenParser.ArgDeclListContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#returnType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReturnType(CodegenParser.ReturnTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#sharedClassDef}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSharedClassDef(CodegenParser.SharedClassDefContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#extendsClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExtendsClause(CodegenParser.ExtendsClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#implementsClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitImplementsClause(CodegenParser.ImplementsClauseContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassCommentBlock}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassCommentBlock(CodegenParser.ClassCommentBlockContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassCommentStat}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassCommentStat(CodegenParser.ClassCommentStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Public}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPublic(CodegenParser.PublicContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Private}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrivate(CodegenParser.PrivateContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Protected}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProtected(CodegenParser.ProtectedContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassScalarDeclStat}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassScalarDeclStat(CodegenParser.ClassScalarDeclStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassListDecl2Stat}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassListDecl2Stat(CodegenParser.ClassListDecl2StatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassListDeclStat}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassListDeclStat(CodegenParser.ClassListDeclStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassListDecl3Stat}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassListDecl3Stat(CodegenParser.ClassListDecl3StatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassMapDecl2Stat}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassMapDecl2Stat(CodegenParser.ClassMapDecl2StatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassMapDeclStat}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassMapDeclStat(CodegenParser.ClassMapDeclStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassTupleDeclStat}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassTupleDeclStat(CodegenParser.ClassTupleDeclStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassUserTypeDeclStat}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassUserTypeDeclStat(CodegenParser.ClassUserTypeDeclStatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassFunctionDef}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassFunctionDef(CodegenParser.ClassFunctionDefContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassEnumDef}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassEnumDef(CodegenParser.ClassEnumDefContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassEval}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassEval(CodegenParser.ClassEvalContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassPassthrough}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassPassthrough(CodegenParser.ClassPassthroughContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ClassBlankLine}
	 * labeled alternative in {@link CodegenParser#classMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassBlankLine(CodegenParser.ClassBlankLineContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#sharedEnumDef}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSharedEnumDef(CodegenParser.SharedEnumDefContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#ifClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIfClause(CodegenParser.IfClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#elseIfClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitElseIfClause(CodegenParser.ElseIfClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#elseClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitElseClause(CodegenParser.ElseClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#ifEvalClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIfEvalClause(CodegenParser.IfEvalClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#elseIfEvalClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitElseIfEvalClause(CodegenParser.ElseIfEvalClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#elseEvalClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitElseEvalClause(CodegenParser.ElseEvalClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#caseClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCaseClause(CodegenParser.CaseClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#defaultClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefaultClause(CodegenParser.DefaultClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#catchClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCatchClause(CodegenParser.CatchClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#finallyClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFinallyClause(CodegenParser.FinallyClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#range}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRange(CodegenParser.RangeContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#forexpr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitForexpr(CodegenParser.ForexprContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#forexpr2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitForexpr2(CodegenParser.Forexpr2Context ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#foreachType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitForeachType(CodegenParser.ForeachTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#assignExpr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAssignExpr(CodegenParser.AssignExprContext ctx);
	/**
	 * Visit a parse tree produced by the {@code VariableLValue}
	 * labeled alternative in {@link CodegenParser#lvalue}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVariableLValue(CodegenParser.VariableLValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ObjectRefLValue}
	 * labeled alternative in {@link CodegenParser#lvalue}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitObjectRefLValue(CodegenParser.ObjectRefLValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code StaticMemberAccessLValue}
	 * labeled alternative in {@link CodegenParser#lvalue}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStaticMemberAccessLValue(CodegenParser.StaticMemberAccessLValueContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#scalarInit}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitScalarInit(CodegenParser.ScalarInitContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#scalarDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitScalarDecl(CodegenParser.ScalarDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#listDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListDecl(CodegenParser.ListDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#listDecl2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListDecl2(CodegenParser.ListDecl2Context ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#listDecl3}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListDecl3(CodegenParser.ListDecl3Context ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#mapDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMapDecl(CodegenParser.MapDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#mapDecl2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMapDecl2(CodegenParser.MapDecl2Context ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#tupleDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTupleDecl(CodegenParser.TupleDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#tupleDecl2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTupleDecl2(CodegenParser.TupleDecl2Context ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#userTypeDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUserTypeDecl(CodegenParser.UserTypeDeclContext ctx);
	/**
	 * Visit a parse tree produced by the {@code objectMemberAccess}
	 * labeled alternative in {@link CodegenParser#objectRef}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitObjectMemberAccess(CodegenParser.ObjectMemberAccessContext ctx);
	/**
	 * Visit a parse tree produced by the {@code memberAccess}
	 * labeled alternative in {@link CodegenParser#objectRef}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMemberAccess(CodegenParser.MemberAccessContext ctx);
	/**
	 * Visit a parse tree produced by the {@code methodAccess}
	 * labeled alternative in {@link CodegenParser#objectRef}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMethodAccess(CodegenParser.MethodAccessContext ctx);
	/**
	 * Visit a parse tree produced by the {@code objectMethodAccess}
	 * labeled alternative in {@link CodegenParser#objectRef}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitObjectMethodAccess(CodegenParser.ObjectMethodAccessContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#object}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitObject(CodegenParser.ObjectContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#staticMethodAccess}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStaticMethodAccess(CodegenParser.StaticMethodAccessContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#staticMemberAccess}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStaticMemberAccess(CodegenParser.StaticMemberAccessContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#functionCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionCall(CodegenParser.FunctionCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#listSubscript}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListSubscript(CodegenParser.ListSubscriptContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#mapLookup}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMapLookup(CodegenParser.MapLookupContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#tupleSubscript}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTupleSubscript(CodegenParser.TupleSubscriptContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#list2Subscript}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitList2Subscript(CodegenParser.List2SubscriptContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#map2Lookup}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMap2Lookup(CodegenParser.Map2LookupContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#tuple2Subscript}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTuple2Subscript(CodegenParser.Tuple2SubscriptContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#exprList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExprList(CodegenParser.ExprListContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#expr0List}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExpr0List(CodegenParser.Expr0ListContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#mapExprList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMapExprList(CodegenParser.MapExprListContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#mapItem}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMapItem(CodegenParser.MapItemContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#scalarList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitScalarList(CodegenParser.ScalarListContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Passthrough}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPassthrough(CodegenParser.PassthroughContext ctx);
	/**
	 * Visit a parse tree produced by the {@code FunctionCallRValue}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionCallRValue(CodegenParser.FunctionCallRValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ByteCast}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitByteCast(CodegenParser.ByteCastContext ctx);
	/**
	 * Visit a parse tree produced by the {@code EquivalenceOps}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEquivalenceOps(CodegenParser.EquivalenceOpsContext ctx);
	/**
	 * Visit a parse tree produced by the {@code String}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitString(CodegenParser.StringContext ctx);
	/**
	 * Visit a parse tree produced by the {@code NewList}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNewList(CodegenParser.NewListContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Regex}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRegex(CodegenParser.RegexContext ctx);
	/**
	 * Visit a parse tree produced by the {@code UnaryOps}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUnaryOps(CodegenParser.UnaryOpsContext ctx);
	/**
	 * Visit a parse tree produced by the {@code StringCast}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStringCast(CodegenParser.StringCastContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Int64Cast}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInt64Cast(CodegenParser.Int64CastContext ctx);
	/**
	 * Visit a parse tree produced by the {@code VariableRValue}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVariableRValue(CodegenParser.VariableRValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Boolean}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBoolean(CodegenParser.BooleanContext ctx);
	/**
	 * Visit a parse tree produced by the {@code TupleSubscriptRValue}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTupleSubscriptRValue(CodegenParser.TupleSubscriptRValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Backtick_String}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBacktick_String(CodegenParser.Backtick_StringContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Float}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFloat(CodegenParser.FloatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Int32Cast}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInt32Cast(CodegenParser.Int32CastContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ShortCast}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitShortCast(CodegenParser.ShortCastContext ctx);
	/**
	 * Visit a parse tree produced by the {@code BitwiseOr}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBitwiseOr(CodegenParser.BitwiseOrContext ctx);
	/**
	 * Visit a parse tree produced by the {@code BitwiseXor}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBitwiseXor(CodegenParser.BitwiseXorContext ctx);
	/**
	 * Visit a parse tree produced by the {@code CharCast}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCharCast(CodegenParser.CharCastContext ctx);
	/**
	 * Visit a parse tree produced by the {@code BitwiseAnd}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBitwiseAnd(CodegenParser.BitwiseAndContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Map2LookupRValue}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMap2LookupRValue(CodegenParser.Map2LookupRValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Tuple2SubscriptRValue}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTuple2SubscriptRValue(CodegenParser.Tuple2SubscriptRValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code MapLookupRValue}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMapLookupRValue(CodegenParser.MapLookupRValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code StaticMethodAccessRValue}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStaticMethodAccessRValue(CodegenParser.StaticMethodAccessRValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ListSubscriptRValue}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListSubscriptRValue(CodegenParser.ListSubscriptRValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code MapKeys}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMapKeys(CodegenParser.MapKeysContext ctx);
	/**
	 * Visit a parse tree produced by the {@code NewObject}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNewObject(CodegenParser.NewObjectContext ctx);
	/**
	 * Visit a parse tree produced by the {@code MapSize}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMapSize(CodegenParser.MapSizeContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Exponentiation}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExponentiation(CodegenParser.ExponentiationContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ComparisonOps}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitComparisonOps(CodegenParser.ComparisonOpsContext ctx);
	/**
	 * Visit a parse tree produced by the {@code MultOps}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMultOps(CodegenParser.MultOpsContext ctx);
	/**
	 * Visit a parse tree produced by the {@code StringCat}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStringCat(CodegenParser.StringCatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code LogicalOr}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLogicalOr(CodegenParser.LogicalOrContext ctx);
	/**
	 * Visit a parse tree produced by the {@code RegexCompareOps}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRegexCompareOps(CodegenParser.RegexCompareOpsContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ListSize}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListSize(CodegenParser.ListSizeContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Parenthesis}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParenthesis(CodegenParser.ParenthesisContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Format}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFormat(CodegenParser.FormatContext ctx);
	/**
	 * Visit a parse tree produced by the {@code StringEquivOps}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStringEquivOps(CodegenParser.StringEquivOpsContext ctx);
	/**
	 * Visit a parse tree produced by the {@code LongCast}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLongCast(CodegenParser.LongCastContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Char}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitChar(CodegenParser.CharContext ctx);
	/**
	 * Visit a parse tree produced by the {@code LogicalAnd}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLogicalAnd(CodegenParser.LogicalAndContext ctx);
	/**
	 * Visit a parse tree produced by the {@code NewMap}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNewMap(CodegenParser.NewMapContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Int16Cast}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInt16Cast(CodegenParser.Int16CastContext ctx);
	/**
	 * Visit a parse tree produced by the {@code HexInteger}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHexInteger(CodegenParser.HexIntegerContext ctx);
	/**
	 * Visit a parse tree produced by the {@code StringCompOps}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStringCompOps(CodegenParser.StringCompOpsContext ctx);
	/**
	 * Visit a parse tree produced by the {@code DoubleCast}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDoubleCast(CodegenParser.DoubleCastContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Ternary}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTernary(CodegenParser.TernaryContext ctx);
	/**
	 * Visit a parse tree produced by the {@code MapKeysAsList}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMapKeysAsList(CodegenParser.MapKeysAsListContext ctx);
	/**
	 * Visit a parse tree produced by the {@code AddOps}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAddOps(CodegenParser.AddOpsContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Integer}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInteger(CodegenParser.IntegerContext ctx);
	/**
	 * Visit a parse tree produced by the {@code List2SubscriptRValue}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitList2SubscriptRValue(CodegenParser.List2SubscriptRValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code ObjectRefRValue}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitObjectRefRValue(CodegenParser.ObjectRefRValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code IsNull}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIsNull(CodegenParser.IsNullContext ctx);
	/**
	 * Visit a parse tree produced by the {@code StaticMemberAccessRValue}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStaticMemberAccessRValue(CodegenParser.StaticMemberAccessRValueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code BitShiftOps}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBitShiftOps(CodegenParser.BitShiftOpsContext ctx);
	/**
	 * Visit a parse tree produced by the {@code IntegerCast}
	 * labeled alternative in {@link CodegenParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIntegerCast(CodegenParser.IntegerCastContext ctx);
	/**
	 * Visit a parse tree produced by the {@code EvalPragmaTrue}
	 * labeled alternative in {@link CodegenParser#evalExpr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEvalPragmaTrue(CodegenParser.EvalPragmaTrueContext ctx);
	/**
	 * Visit a parse tree produced by the {@code EvalPragmaFalse}
	 * labeled alternative in {@link CodegenParser#evalExpr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEvalPragmaFalse(CodegenParser.EvalPragmaFalseContext ctx);
	/**
	 * Visit a parse tree produced by the {@code EvalPragmaBoolean}
	 * labeled alternative in {@link CodegenParser#evalExpr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEvalPragmaBoolean(CodegenParser.EvalPragmaBooleanContext ctx);
	/**
	 * Visit a parse tree produced by the {@code EvalPragmaIntEq}
	 * labeled alternative in {@link CodegenParser#evalExpr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEvalPragmaIntEq(CodegenParser.EvalPragmaIntEqContext ctx);
	/**
	 * Visit a parse tree produced by the {@code EvalPragmaStrEq}
	 * labeled alternative in {@link CodegenParser#evalExpr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEvalPragmaStrEq(CodegenParser.EvalPragmaStrEqContext ctx);
	/**
	 * Visit a parse tree produced by the {@code EvalPragmaRegex}
	 * labeled alternative in {@link CodegenParser#evalExpr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEvalPragmaRegex(CodegenParser.EvalPragmaRegexContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#variable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVariable(CodegenParser.VariableContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#scalarType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitScalarType(CodegenParser.ScalarTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#listType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListType(CodegenParser.ListTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#mapType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMapType(CodegenParser.MapTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#tupleType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTupleType(CodegenParser.TupleTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#userType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUserType(CodegenParser.UserTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#anyType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAnyType(CodegenParser.AnyTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link CodegenParser#id}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitId(CodegenParser.IdContext ctx);
}