// Generated from src/main/grammar/Macrodef.g4 by ANTLR 4.13.0

    package org.pureprogrammer;

import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.*;
import org.antlr.v4.runtime.tree.*;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue"})
public class MacrodefParser extends Parser {
	static { RuntimeMetaData.checkVersion("4.13.0", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		T__0=1, T__1=2, T__2=3, T__3=4, SKIPCOMMENT=5, MACROENTRY=6, VOID=7, SCALAR=8, 
		LIST=9, MAP=10, TUPLE=11, USERTYPE=12, ANYLIST=13, ANYMAP=14, ANYTUPLE=15, 
		ANYUSERTYPE=16, ANY=17, VARARG=18, ID=19, NL=20, WS=21;
	public static final int
		RULE_file = 0, RULE_defs = 1, RULE_macroDef = 2, RULE_argType = 3, RULE_returnType = 4;
	private static String[] makeRuleNames() {
		return new String[] {
			"file", "defs", "macroDef", "argType", "returnType"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, "'('", "','", "')'", "'=>'", null, null, "'void'", null, null, 
			null, null, null, null, null, null, null, null, "'...'"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, null, null, null, null, "SKIPCOMMENT", "MACROENTRY", "VOID", "SCALAR", 
			"LIST", "MAP", "TUPLE", "USERTYPE", "ANYLIST", "ANYMAP", "ANYTUPLE", 
			"ANYUSERTYPE", "ANY", "VARARG", "ID", "NL", "WS"
		};
	}
	private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
	public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);

	/**
	 * @deprecated Use {@link #VOCABULARY} instead.
	 */
	@Deprecated
	public static final String[] tokenNames;
	static {
		tokenNames = new String[_SYMBOLIC_NAMES.length];
		for (int i = 0; i < tokenNames.length; i++) {
			tokenNames[i] = VOCABULARY.getLiteralName(i);
			if (tokenNames[i] == null) {
				tokenNames[i] = VOCABULARY.getSymbolicName(i);
			}

			if (tokenNames[i] == null) {
				tokenNames[i] = "<INVALID>";
			}
		}
	}

	@Override
	@Deprecated
	public String[] getTokenNames() {
		return tokenNames;
	}

	@Override

	public Vocabulary getVocabulary() {
		return VOCABULARY;
	}

	@Override
	public String getGrammarFileName() { return "Macrodef.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public ATN getATN() { return _ATN; }

	public MacrodefParser(TokenStream input) {
		super(input);
		_interp = new ParserATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@SuppressWarnings("CheckReturnValue")
	public static class FileContext extends ParserRuleContext {
		public List<DefsContext> defs() {
			return getRuleContexts(DefsContext.class);
		}
		public DefsContext defs(int i) {
			return getRuleContext(DefsContext.class,i);
		}
		public FileContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_file; }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof MacrodefVisitor ) return ((MacrodefVisitor<? extends T>)visitor).visitFile(this);
			else return visitor.visitChildren(this);
		}
	}

	public final FileContext file() throws RecognitionException {
		FileContext _localctx = new FileContext(_ctx, getState());
		enterRule(_localctx, 0, RULE_file);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(11); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(10);
				defs();
				}
				}
				setState(13); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( _la==ID || _la==NL );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class DefsContext extends ParserRuleContext {
		public DefsContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_defs; }
	 
		public DefsContext() { }
		public void copyFrom(DefsContext ctx) {
			super.copyFrom(ctx);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class BlankLineContext extends DefsContext {
		public TerminalNode NL() { return getToken(MacrodefParser.NL, 0); }
		public BlankLineContext(DefsContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof MacrodefVisitor ) return ((MacrodefVisitor<? extends T>)visitor).visitBlankLine(this);
			else return visitor.visitChildren(this);
		}
	}
	@SuppressWarnings("CheckReturnValue")
	public static class DefinitionContext extends DefsContext {
		public MacroDefContext macroDef() {
			return getRuleContext(MacroDefContext.class,0);
		}
		public DefinitionContext(DefsContext ctx) { copyFrom(ctx); }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof MacrodefVisitor ) return ((MacrodefVisitor<? extends T>)visitor).visitDefinition(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DefsContext defs() throws RecognitionException {
		DefsContext _localctx = new DefsContext(_ctx, getState());
		enterRule(_localctx, 2, RULE_defs);
		try {
			setState(17);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case ID:
				_localctx = new DefinitionContext(_localctx);
				enterOuterAlt(_localctx, 1);
				{
				setState(15);
				macroDef();
				}
				break;
			case NL:
				_localctx = new BlankLineContext(_localctx);
				enterOuterAlt(_localctx, 2);
				{
				setState(16);
				match(NL);
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class MacroDefContext extends ParserRuleContext {
		public TerminalNode ID() { return getToken(MacrodefParser.ID, 0); }
		public ReturnTypeContext returnType() {
			return getRuleContext(ReturnTypeContext.class,0);
		}
		public TerminalNode NL() { return getToken(MacrodefParser.NL, 0); }
		public List<ArgTypeContext> argType() {
			return getRuleContexts(ArgTypeContext.class);
		}
		public ArgTypeContext argType(int i) {
			return getRuleContext(ArgTypeContext.class,i);
		}
		public List<TerminalNode> MACROENTRY() { return getTokens(MacrodefParser.MACROENTRY); }
		public TerminalNode MACROENTRY(int i) {
			return getToken(MacrodefParser.MACROENTRY, i);
		}
		public MacroDefContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_macroDef; }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof MacrodefVisitor ) return ((MacrodefVisitor<? extends T>)visitor).visitMacroDef(this);
			else return visitor.visitChildren(this);
		}
	}

	public final MacroDefContext macroDef() throws RecognitionException {
		MacroDefContext _localctx = new MacroDefContext(_ctx, getState());
		enterRule(_localctx, 4, RULE_macroDef);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(19);
			match(ID);
			setState(20);
			match(T__0);
			setState(22);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 524032L) != 0)) {
				{
				setState(21);
				argType();
				}
			}

			setState(28);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==T__1) {
				{
				{
				setState(24);
				match(T__1);
				setState(25);
				argType();
				}
				}
				setState(30);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(31);
			match(T__2);
			setState(32);
			match(T__3);
			setState(33);
			returnType();
			setState(34);
			match(NL);
			setState(38);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==MACROENTRY) {
				{
				{
				setState(35);
				match(MACROENTRY);
				}
				}
				setState(40);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ArgTypeContext extends ParserRuleContext {
		public TerminalNode SCALAR() { return getToken(MacrodefParser.SCALAR, 0); }
		public TerminalNode LIST() { return getToken(MacrodefParser.LIST, 0); }
		public TerminalNode MAP() { return getToken(MacrodefParser.MAP, 0); }
		public TerminalNode TUPLE() { return getToken(MacrodefParser.TUPLE, 0); }
		public TerminalNode USERTYPE() { return getToken(MacrodefParser.USERTYPE, 0); }
		public TerminalNode ANY() { return getToken(MacrodefParser.ANY, 0); }
		public TerminalNode ANYLIST() { return getToken(MacrodefParser.ANYLIST, 0); }
		public TerminalNode ANYMAP() { return getToken(MacrodefParser.ANYMAP, 0); }
		public TerminalNode ANYTUPLE() { return getToken(MacrodefParser.ANYTUPLE, 0); }
		public TerminalNode ANYUSERTYPE() { return getToken(MacrodefParser.ANYUSERTYPE, 0); }
		public TerminalNode VARARG() { return getToken(MacrodefParser.VARARG, 0); }
		public ArgTypeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_argType; }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof MacrodefVisitor ) return ((MacrodefVisitor<? extends T>)visitor).visitArgType(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ArgTypeContext argType() throws RecognitionException {
		ArgTypeContext _localctx = new ArgTypeContext(_ctx, getState());
		enterRule(_localctx, 6, RULE_argType);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(41);
			_la = _input.LA(1);
			if ( !((((_la) & ~0x3f) == 0 && ((1L << _la) & 524032L) != 0)) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ReturnTypeContext extends ParserRuleContext {
		public TerminalNode SCALAR() { return getToken(MacrodefParser.SCALAR, 0); }
		public TerminalNode LIST() { return getToken(MacrodefParser.LIST, 0); }
		public TerminalNode MAP() { return getToken(MacrodefParser.MAP, 0); }
		public TerminalNode TUPLE() { return getToken(MacrodefParser.TUPLE, 0); }
		public TerminalNode USERTYPE() { return getToken(MacrodefParser.USERTYPE, 0); }
		public TerminalNode ANY() { return getToken(MacrodefParser.ANY, 0); }
		public TerminalNode ANYLIST() { return getToken(MacrodefParser.ANYLIST, 0); }
		public TerminalNode ANYMAP() { return getToken(MacrodefParser.ANYMAP, 0); }
		public TerminalNode ANYTUPLE() { return getToken(MacrodefParser.ANYTUPLE, 0); }
		public TerminalNode ANYUSERTYPE() { return getToken(MacrodefParser.ANYUSERTYPE, 0); }
		public TerminalNode VOID() { return getToken(MacrodefParser.VOID, 0); }
		public ReturnTypeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_returnType; }
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof MacrodefVisitor ) return ((MacrodefVisitor<? extends T>)visitor).visitReturnType(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ReturnTypeContext returnType() throws RecognitionException {
		ReturnTypeContext _localctx = new ReturnTypeContext(_ctx, getState());
		enterRule(_localctx, 8, RULE_returnType);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(43);
			_la = _input.LA(1);
			if ( !((((_la) & ~0x3f) == 0 && ((1L << _la) & 262016L) != 0)) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	public static final String _serializedATN =
		"\u0004\u0001\u0015.\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001\u0002"+
		"\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004\u0001"+
		"\u0000\u0004\u0000\f\b\u0000\u000b\u0000\f\u0000\r\u0001\u0001\u0001\u0001"+
		"\u0003\u0001\u0012\b\u0001\u0001\u0002\u0001\u0002\u0001\u0002\u0003\u0002"+
		"\u0017\b\u0002\u0001\u0002\u0001\u0002\u0005\u0002\u001b\b\u0002\n\u0002"+
		"\f\u0002\u001e\t\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002"+
		"\u0001\u0002\u0005\u0002%\b\u0002\n\u0002\f\u0002(\t\u0002\u0001\u0003"+
		"\u0001\u0003\u0001\u0004\u0001\u0004\u0001\u0004\u0000\u0000\u0005\u0000"+
		"\u0002\u0004\u0006\b\u0000\u0002\u0001\u0000\b\u0012\u0001\u0000\u0007"+
		"\u0011-\u0000\u000b\u0001\u0000\u0000\u0000\u0002\u0011\u0001\u0000\u0000"+
		"\u0000\u0004\u0013\u0001\u0000\u0000\u0000\u0006)\u0001\u0000\u0000\u0000"+
		"\b+\u0001\u0000\u0000\u0000\n\f\u0003\u0002\u0001\u0000\u000b\n\u0001"+
		"\u0000\u0000\u0000\f\r\u0001\u0000\u0000\u0000\r\u000b\u0001\u0000\u0000"+
		"\u0000\r\u000e\u0001\u0000\u0000\u0000\u000e\u0001\u0001\u0000\u0000\u0000"+
		"\u000f\u0012\u0003\u0004\u0002\u0000\u0010\u0012\u0005\u0014\u0000\u0000"+
		"\u0011\u000f\u0001\u0000\u0000\u0000\u0011\u0010\u0001\u0000\u0000\u0000"+
		"\u0012\u0003\u0001\u0000\u0000\u0000\u0013\u0014\u0005\u0013\u0000\u0000"+
		"\u0014\u0016\u0005\u0001\u0000\u0000\u0015\u0017\u0003\u0006\u0003\u0000"+
		"\u0016\u0015\u0001\u0000\u0000\u0000\u0016\u0017\u0001\u0000\u0000\u0000"+
		"\u0017\u001c\u0001\u0000\u0000\u0000\u0018\u0019\u0005\u0002\u0000\u0000"+
		"\u0019\u001b\u0003\u0006\u0003\u0000\u001a\u0018\u0001\u0000\u0000\u0000"+
		"\u001b\u001e\u0001\u0000\u0000\u0000\u001c\u001a\u0001\u0000\u0000\u0000"+
		"\u001c\u001d\u0001\u0000\u0000\u0000\u001d\u001f\u0001\u0000\u0000\u0000"+
		"\u001e\u001c\u0001\u0000\u0000\u0000\u001f \u0005\u0003\u0000\u0000 !"+
		"\u0005\u0004\u0000\u0000!\"\u0003\b\u0004\u0000\"&\u0005\u0014\u0000\u0000"+
		"#%\u0005\u0006\u0000\u0000$#\u0001\u0000\u0000\u0000%(\u0001\u0000\u0000"+
		"\u0000&$\u0001\u0000\u0000\u0000&\'\u0001\u0000\u0000\u0000\'\u0005\u0001"+
		"\u0000\u0000\u0000(&\u0001\u0000\u0000\u0000)*\u0007\u0000\u0000\u0000"+
		"*\u0007\u0001\u0000\u0000\u0000+,\u0007\u0001\u0000\u0000,\t\u0001\u0000"+
		"\u0000\u0000\u0005\r\u0011\u0016\u001c&";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}