/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.syntax;

import java.util.Objects;

/// [Record] for a block syntax. A block is something like a quotation or brackets that is enclosed with a [start][#start()] and an [end][#end()]. Examples:
/// * `"ab\"c"`: Double quote syntax with [start][#start()]=[end][#end()]=`"` and [escape][#escape()]=`\`.
/// * `'ab\'c'`: Single quote syntax with [start][#start()]=[end][#end()]=`'` and [escape][#escape()]=`\`.
/// * `\[1,2\]`: Square brackets with [start][#start()]=`\[` and [end][#end()]=`\]`.
/// * `(1,2)`: Parenthesis with [start][#start()]=`\(` and [end][#end()]=`\)`.
///
/// @param start the [String] used to start the block.
/// @param end the [String] used to end the block.
/// @param escape the [CharScannerMapperEscape] or `null` for no escaping.
/// @param separator the [String] to separate list items occurring between [start][#start()] and [end][#end()] (e.g. "," or ";"). For example
///        [#PARANTHESIS].[withSeparator(",")][#withSeparator(String)] specifies a list of parameters separated by comma and enclosed with parenthesis such as
///        `"(1,2)"`.
/// @param separatorLazy `true` for treating the separator lazy, `false` otherwise. A lazy [separator][#separator()] is a trailing one added after the last item
///        and the [end][#end()] so if `true` e.g. `"(a,b,)"` is the same as `(a,b)`).
/// @param quoteEscape `true` for simple _quote escaping_, `false` otherwise. If both [#start()] and [#end()] are equal and have just a single
///        [coide-point][String#codePointAt(int)] (quote) then this flag may be `true` allowing a double occurrence of that code-point to be an escape syntax for
///        it. E.g. for a single-quote with quote escaping the string `'a''b'` will be parsed as `a'b`.
/// @param ignoreCase `true` for case-insensitive handling of [#start()], [#end()], and [#separator()], `false` otherwise (case-sensitive, default).
/// @param ignore the [CharScannerIgnoreSyntax] that ignores characters (e.g. whitespace) at the [start][CharScannerIgnoreSyntax#prefix()] or
///        [end][CharScannerIgnoreSyntax#suffix()] of this block as well as [between items][CharScannerIgnoreSyntax#infix()]. Will be `null` to disable ignoring.
///        Please note that a block parser cannot distinguish between an [infix][CharScannerIgnoreSyntax#infix()] and the
///        [suffix][CharScannerIgnoreSyntax#suffix()] if [end][#end()] is empty.
/// @since 1.0.0
public record CharScannerBlockSyntax(String start, String end, CharScannerMapperEscape escape, String separator, boolean separatorLazy, boolean quoteEscape,
    boolean ignoreCase, CharScannerIgnoreSyntax ignore) {

  /// Double quotes.
  public static final CharScannerBlockSyntax DOUBLE_QUOTES = new CharScannerBlockSyntax("\"");

  /// Single quotes.
  public static final CharScannerBlockSyntax SINGLE_QUOTES = new CharScannerBlockSyntax("'");

  /// Parenthesis (no escape).
  public static final CharScannerBlockSyntax PARANTHESIS = new CharScannerBlockSyntax("(", ")");

  /// Angled brackets (no escape).
  public static final CharScannerBlockSyntax ANGLED_BRACKETS = new CharScannerBlockSyntax("<", ">");

  /// Square brackets (no escape).
  public static final CharScannerBlockSyntax SQUARE_BRACKETS = new CharScannerBlockSyntax("[", "]");

  /// Curly braces (no escape).
  public static final CharScannerBlockSyntax CURLY_BRACES = new CharScannerBlockSyntax("{", "}");

  /// Double angled brackets (no escape).
  public static final CharScannerBlockSyntax DOUBLE_ANGLED_BRACKETS = new CharScannerBlockSyntax("«", "»");

  /// Code line comment like `// this is a line comment terminated by newline`.
  public static final CharScannerBlockSyntax CODE_LINE_COMMENT = new CharScannerBlockSyntax("//", "\n");

  /// Code block comment like `/* this is a block comment that could also contain newlines */`.
  public static final CharScannerBlockSyntax CODE_BLOCK_COMMENT = new CharScannerBlockSyntax("/*", "*/");

  /// Code line comment like `// this is a line comment terminated by newline`.
  public static final CharScannerBlockSyntax TEXT_LINE_COMMENT = new CharScannerBlockSyntax("#", "\n");

  /// SQL line comment like `-- this is a line comment terminated by newline`.
  public static final CharScannerBlockSyntax SQL_LINE_COMMENT = new CharScannerBlockSyntax("--", "\n");

  /// XML block comment like `<!-- this is a block comment that could also contain newlines -->`.
  public static final CharScannerBlockSyntax XML_BLOCK_COMMENT = new CharScannerBlockSyntax("<!--", "-->");

  /// Empty block syntax. E.g. to extend with [#withSeparator(String)].
  public static final CharScannerBlockSyntax EMPTY = new CharScannerBlockSyntax("");

  /// Canonical constructor.
  public CharScannerBlockSyntax {

    if (start == null) {
      start = "";
    }
    if (end == null) {
      end = "";
    }
    if (quoteEscape && ((start.codePoints().count() != 1) || !start.equals(end))) {
      throw new IllegalArgumentException("Quote escape mode can only be used if start=end with length 1.");
    }
  }

  /// The quotation constructor
  ///
  /// @param startAndEnd [#start()] and [#end()].
  public CharScannerBlockSyntax(String startAndEnd) {

    this(startAndEnd, false);
  }

  /// The quotation constructor
  ///
  /// @param startAndEnd [#start()] and [#end()].
  /// @param quoteEscape the [#quoteEscape()].
  public CharScannerBlockSyntax(String startAndEnd, boolean quoteEscape) {

    this(startAndEnd, startAndEnd, null, "", false, quoteEscape, false, null);
  }

  /// The constructor
  ///
  /// @param start [#start()].
  /// @param end [#end()].
  public CharScannerBlockSyntax(String start, String end) {

    this(start, end, null, "", false, false, false, null);
  }

  /// The quotation constructor
  ///
  /// @param startAndEnd [#start()] and [#end()].
  /// @param escape [#escape()].
  public CharScannerBlockSyntax(String startAndEnd, CharScannerMapperEscape escape) {

    this(startAndEnd, startAndEnd, escape, "", false, false, false, null);
  }

  /// @param newEscape new value of [#escape()].
  /// @return the new [CharScannerBlockSyntax].
  public CharScannerBlockSyntax withEscape(CharScannerMapperEscape newEscape) {

    if (Objects.equals(newEscape, this.escape)) {
      return this;
    }
    return new CharScannerBlockSyntax(this.start, this.end, newEscape, this.separator, this.separatorLazy, this.quoteEscape, this.ignoreCase, this.ignore);
  }

  /// @param newSeparatorLazy new value of [#separatorLazy()].
  /// @return the new [CharScannerBlockSyntax].
  public CharScannerBlockSyntax withSeparatorLazy(boolean newSeparatorLazy) {

    if (newSeparatorLazy == this.separatorLazy) {
      return this;
    }
    return new CharScannerBlockSyntax(this.start, this.end, this.escape, this.separator, newSeparatorLazy, this.quoteEscape, this.ignoreCase, this.ignore);
  }

  /// @param newSeparator new value of [#separator()].
  /// @return the new [CharScannerBlockSyntax].
  public CharScannerBlockSyntax withSeparator(String newSeparator) {

    if (Objects.equals(newSeparator, this.separator)) {
      return this;
    }
    return new CharScannerBlockSyntax(this.start, this.end, this.escape, newSeparator, this.separatorLazy, this.quoteEscape, this.ignoreCase, this.ignore);
  }

  /// @param newQuoteEscape new value of [#quoteEscape()].
  /// @return the new [CharScannerBlockSyntax].
  public CharScannerBlockSyntax withQuoteEscape(boolean newQuoteEscape) {

    if (newQuoteEscape == this.quoteEscape) {
      return this;
    }
    return new CharScannerBlockSyntax(this.start, this.end, this.escape, this.separator, this.separatorLazy, newQuoteEscape, this.ignoreCase, this.ignore);
  }

  /// @return the new [CharScannerBlockSyntax].
  public CharScannerBlockSyntax withIgnoreCase() {

    return withIgnoreCase(true);
  }

  /// @param newIgnoreCase new value of [#ignoreCase()].
  /// @return the new [CharScannerBlockSyntax].
  public CharScannerBlockSyntax withIgnoreCase(boolean newIgnoreCase) {

    if (newIgnoreCase == this.ignoreCase) {
      return this;
    }
    return new CharScannerBlockSyntax(this.start, this.end, this.escape, this.separator, this.separatorLazy, this.quoteEscape, newIgnoreCase, this.ignore);
  }

  /// @param newIgnore new value of [#ignore()].
  /// @return the new [CharScannerBlockSyntax].
  public CharScannerBlockSyntax withIgnore(CharScannerIgnoreSyntax newIgnore) {

    if (Objects.equals(newIgnore, this.ignore)) {
      return this;
    }
    return new CharScannerBlockSyntax(this.start, this.end, this.escape, this.separator, this.separatorLazy, this.quoteEscape, this.ignoreCase, newIgnore);
  }

}
