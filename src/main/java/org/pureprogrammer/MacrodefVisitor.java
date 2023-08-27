// Generated from src/main/grammar/Macrodef.g4 by ANTLR 4.13.0

    package org.pureprogrammer;

import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link MacrodefParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface MacrodefVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link MacrodefParser#file}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFile(MacrodefParser.FileContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Definition}
	 * labeled alternative in {@link MacrodefParser#defs}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefinition(MacrodefParser.DefinitionContext ctx);
	/**
	 * Visit a parse tree produced by the {@code BlankLine}
	 * labeled alternative in {@link MacrodefParser#defs}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBlankLine(MacrodefParser.BlankLineContext ctx);
	/**
	 * Visit a parse tree produced by {@link MacrodefParser#macroDef}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMacroDef(MacrodefParser.MacroDefContext ctx);
	/**
	 * Visit a parse tree produced by {@link MacrodefParser#argType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArgType(MacrodefParser.ArgTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link MacrodefParser#returnType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReturnType(MacrodefParser.ReturnTypeContext ctx);
}