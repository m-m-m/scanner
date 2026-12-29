/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser;

import java.io.Reader;
import java.util.Objects;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.base.text.TextFormatMessage;
import io.github.mmm.base.text.TextPositionType;
import io.github.mmm.scanner.CharReaderScanner;
import io.github.mmm.scanner.CharSequenceScanner;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.impl.CharScannerParserRequired;
import io.github.mmm.scanner.syntax.CharScannerIgnoreMode;
import io.github.mmm.scanner.syntax.CharScannerIgnoreSyntax;

/// Abstract base implementation of [CharScannerParser].
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @since 1.0.0
public abstract class AbstractCharScannerParser<T> implements CharScannerParser<T> {

  /// @see #getName()
  protected final String name;

  private final boolean ignore;

  /// @param name the [name][#getName()].
  public AbstractCharScannerParser(String name) {

    super();
    this.name = name;
    this.ignore = (this instanceof CharScannerParserIgnore) || (this instanceof CharScannerParserRequired required && required.getDelegate().isIgnore());
  }

  @Override
  public final boolean isIgnore() {

    return this.ignore;
  }

  @Override
  public T parse(String data) {

    return parseComplete(new CharSequenceScanner(data));
  }

  @Override
  public T parse(Reader reader) {

    return parseComplete(new CharReaderScanner(reader));
  }

  private T parseComplete(CharStreamScanner scanner) {

    T result = parse(scanner);
    if (scanner.hasNext()) {
      scanner.skipWhile(CharFilter.WHITESPACE);
      if (scanner.hasNext()) {
        throw handleParseError(new IllegalStateException("Internal error: not parsed to the end"), scanner);
      }
    }
    return result;
  }

  @Override
  public final T parse(CharStreamScanner scanner) {

    T result;
    try {
      result = doParse(scanner);
    } catch (RuntimeException e) {
      throw handleParseError(e, scanner);
    }
    return result;
  }

  /// @param error the catched [RuntimeException].
  /// @param scanner the [CharStreamScanner] holding the last position in the statement to parse.
  /// @return hint for the compiler.
  protected RuntimeException handleParseError(RuntimeException error, CharStreamScanner scanner) {

    StringBuilder sb = new StringBuilder();
    sb.append("Failed to parse ");
    sb.append(this.name);
    scanner.appendPosition(sb);
    if (!isSensitive()) {
      sb.append(" after \n");
      sb.append(scanner.getBufferParsed());
      sb.append("\nand before \n");
      sb.append(scanner.getBufferToParse());
      sb.append('\n');
    }
    sb.append(" with error: ");
    sb.append(error.getMessage());
    for (TextFormatMessage message : scanner.getMessages()) {
      message.appendMessage(sb);
    }
    throw new IllegalArgumentException(sb.toString(), error);
  }

  /// @return `true` if this parser is handling sensitive data and payload should not be added to exceptions or log messages, `false` otherwise.
  protected boolean isSensitive() {

    return false;
  }

  @Override
  public final String getName() {

    return this.name;
  }

  @Override
  public String toString() {

    return this.name;
  }

  /// @param value the [Boolean] to check.
  /// @return `true` if `true`, `false` otherwise.
  protected static boolean isTrue(Boolean value) {

    return Boolean.TRUE.equals(value);
  }

  /// @param value the [Boolean] to check.
  /// @return `true` if `false`, `false` otherwise.
  protected static boolean isFalse(Boolean value) {

    return Boolean.FALSE.equals(value);
  }

  /// @param count the current error count.
  /// @param value the [Boolean] to check.
  /// @return `count+1` if `value` is `false`, `count` otherwise.
  protected static int addErrorCount(int count, Boolean value) {

    if (isFalse(value)) {
      count++;
    }
    return count;
  }

  /// @param scanner the [CharStreamScanner].
  /// @param ignore the [CharScannerIgnoreSyntax].
  /// @param position the [TextPositionType].
  /// @return the parsing result.
  protected static Boolean ignore(CharStreamScanner scanner, CharScannerIgnoreSyntax ignore, TextPositionType position) {

    return ignore(scanner, ignore, position, false);
  }

  /// @param scanner the [CharStreamScanner].
  /// @param ignore the [CharScannerIgnoreSyntax].
  /// @param position the [TextPositionType].
  /// @param ignoreRequired `true` to ignore the required check, `false` otherwise.
  /// @return the parsing result.
  protected static Boolean ignore(CharStreamScanner scanner, CharScannerIgnoreSyntax ignore, TextPositionType position, boolean ignoreRequired) {

    if (ignore == null) {
      return null;
    }
    return ignore(scanner, ignore.parser(), ignore.getMode(position), position, ignoreRequired);
  }

  /// @param scanner the [CharStreamScanner].
  /// @param parser the [CharScannerParserIgnore].
  /// @param mode the CharScannerIgnoreMode].
  /// @param position the [TextPositionType].
  /// @return the parsing result.
  protected static Boolean ignore(CharStreamScanner scanner, CharScannerParser<Boolean> parser, CharScannerIgnoreMode mode, TextPositionType position) {

    return ignore(scanner, parser, mode, position, false);
  }

  /// @param scanner the [CharStreamScanner].
  /// @param parser the [CharScannerParserIgnore].
  /// @param mode the CharScannerIgnoreMode].
  /// @param position the [TextPositionType].
  /// @param ignoreRequired `true` to ignore the required check, `false` otherwise.
  /// @return the parsing result.
  protected static Boolean ignore(CharStreamScanner scanner, CharScannerParser<Boolean> parser, CharScannerIgnoreMode mode, TextPositionType position,
      boolean ignoreRequired) {

    if (mode == CharScannerIgnoreMode.NONE) {
      return null;
    }
    Boolean result = parser.doParse(scanner);
    if (!ignoreRequired) {
      ignoreValidate(result, mode, position, parser);
    }
    return result;
  }

  /// @param result the current parsing result to validate.
  /// @param mode the CharScannerIgnoreMode].
  /// @param position the [TextPositionType].
  /// @param parser the [CharScannerParserIgnore].
  protected static void ignoreValidate(Boolean result, CharScannerIgnoreMode mode, TextPositionType position, CharScannerParser<Boolean> parser) {

    if ((mode == CharScannerIgnoreMode.REQUIRED) && !isTrue(result)) {
      throw new IllegalStateException("Ignored characters (" + parser.getName() + ") are required at " + position + " but were not found!");
    }
  }

  /// State for ignore handling.
  protected static class IgnoreState {

    private final CharScannerIgnoreSyntax ignore;

    private TextPositionType position;

    private Boolean ignoreResult;

    /// @param ignore the [CharScannerIgnoreSyntax].
    public IgnoreState(CharScannerIgnoreSyntax ignore) {

      super();
      this.ignore = ignore;
    }

    private void require(TextPositionType expected) {

      if (this.position != expected) {
        throw new IllegalStateException("Expected " + expected + " but was " + this.position);
      }
    }

    /// Call this method at the start before looping over child items.
    ///
    /// @param scanner the [CharStreamScanner].
    public void prefix(CharStreamScanner scanner) {

      require(null);
      this.position = TextPositionType.PREFIX;
      if (this.ignore == null) {
        return;
      }
      this.ignoreResult = AbstractCharScannerParser.ignore(scanner, this.ignore, this.position);
    }

    /// Call this method for every child item that was parsed.
    public void infixToken() {

      if (this.position == TextPositionType.PREFIX) { // first token after prefix?
        this.position = TextPositionType.INFIX;
        this.ignoreResult = null;
        return;
      }
      require(TextPositionType.INFIX);
      if (this.ignore == null) {
        return;
      }
      ignoreValidate(this.ignoreResult, this.ignore.infix(), TextPositionType.INFIX, this.ignore.parser());
      this.ignoreResult = null;
    }

    /// Call this method after every processed child item. Validation will be deferred to next call of either [#infix(CharStreamScanner)] or
    /// [#suffix(CharStreamScanner)].
    ///
    /// @param scanner the [CharStreamScanner].
    public void infix(CharStreamScanner scanner) {

      if (this.position == TextPositionType.PREFIX) { // no infix yet?
        return; // ignore infix if infixToken() was not called before.
      }
      require(TextPositionType.INFIX);
      if (this.ignore == null) {
        return;
      }
      this.ignoreResult = ignore(scanner, this.ignore, this.position, true);
    }

    /// Call this method after every processed child item. Validation will happen according to presence of `separator`. No need to call [#infixToken()] when
    /// using this method variant.
    ///
    /// @param scanner the [CharStreamScanner].
    /// @param separator the expected separator.
    /// @param ignoreCase `true` to ignore case, `false` otherwise.
    /// @return `true` if separator was found, `false` otherwise.
    public boolean infix(CharStreamScanner scanner, String separator, boolean ignoreCase) {

      if (this.position == TextPositionType.PREFIX) { // first token after prefix?
        this.position = TextPositionType.INFIX;
      }
      if ((this.ignore == null) || (this.ignore.infix() == CharScannerIgnoreMode.NONE)) {
        return scanner.expect(separator, ignoreCase);
      }
      require(TextPositionType.INFIX);
      CharScannerParser<Boolean> parser = this.ignore.parser();
      this.ignoreResult = parser.doParse(scanner);
      boolean separatorFound = scanner.expect(separator, ignoreCase);
      mergeResult(parser.doParse(scanner));
      if (separatorFound) {
        ignoreValidate(this.ignoreResult, this.ignore.infix(), TextPositionType.INFIX, parser);
      }
      return separatorFound;
    }

    private void mergeResult(Boolean result) {

      if (this.ignoreResult == null) {
        this.ignoreResult = result;
      } else if (isTrue(this.ignoreResult) || isTrue(result)) {
        this.ignoreResult = Boolean.TRUE;
      }
    }

    /// Call this method at the end of your loop when child items are processed and completed.
    ///
    /// @param scanner the [CharStreamScanner].
    public void suffix(CharStreamScanner scanner) {

      Objects.requireNonNull(this.position);
      if (this.ignore == null) {
        return;
      }
      if (this.position == TextPositionType.PREFIX) { // no infix at all?
        this.position = TextPositionType.SUFFIX;
        ignoreValidate(this.ignoreResult, this.ignore.suffix(), TextPositionType.SUFFIX, this.ignore.parser());
        return;
      }
      require(TextPositionType.INFIX);
      if (this.ignoreResult == null) {
        ignoreValidate(this.ignoreResult, this.ignore.suffix(), TextPositionType.SUFFIX, this.ignore.parser());
        this.ignoreResult = null;
      } else {
        ignore(scanner, this.ignore, TextPositionType.SUFFIX);
      }
      this.position = TextPositionType.SUFFIX;
    }

  }

}