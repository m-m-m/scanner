/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner;

import java.io.Reader;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.base.text.TextFormatMessage;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParserIgnore;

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
    this.ignore = (this instanceof CharScannerParserIgnore);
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

  /// Implements the actual parsing without considering any exception handling that is done by [#parse(CharStreamScanner)]. In case you want to enhance the
  /// exception handling consider extending [#handleParseError(RuntimeException, CharStreamScanner)].
  ///
  /// @param scanner the [CharStreamScanner] to read from.
  /// @return the parsed value.
  /// @see #parse(CharStreamScanner)
  protected abstract T doParse(CharStreamScanner scanner);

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
      sb.append(" and before \n");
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

  /// @return the logical name of this parser. It is a static text that should precisely describe the token or unit of this parser such as "method-name",
  ///         "class-body", "condition", "expression", "assignment", etc.
  public final String getName() {

    return this.name;
  }

  @Override
  public String toString() {

    return this.name;
  }

  /// @param <T> type of the parsed value.
  /// @param parser the [CharScannerParser].
  /// @param scanner the [CharStreamScanner].
  /// @return the result of [#doParse(CharStreamScanner)].
  @SuppressWarnings("unchecked")
  protected static <T> T doParse(CharScannerParser<T> parser, CharStreamScanner scanner) {

    if (scanner instanceof AbstractCharScannerParser acsp) {
      return (T) acsp.doParse(scanner);
    }
    return parser.parse(scanner);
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

}
