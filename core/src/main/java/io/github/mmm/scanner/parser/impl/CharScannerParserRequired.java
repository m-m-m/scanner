/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import io.github.mmm.base.exception.ObjectNotFoundException;
import io.github.mmm.scanner.AbstractCharScannerParser;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] adapting another [CharScannerParser].
///
/// @param <T> type of the value to parse.
/// @since 1.0.0
public class CharScannerParserRequired<T> extends AbstractCharScannerParser<T> {

  private final CharScannerParser<T> delegate;

  private CharScannerParserRequired(CharScannerParser<T> delegate) {

    super(delegate.toString());
    this.delegate = delegate;
  }

  @Override
  protected T doParse(CharStreamScanner scanner) {

    T result = doParse(this.delegate, scanner);
    if (result == null) {
      throw new ObjectNotFoundException(toString());
    }
    return result;
  }

  /// @param <T> type of the value to parse.
  /// @param delegate the [CharScannerParser] to make required.
  /// @return the required [CharScannerParser].
  public static <T> CharScannerParser<T> of(CharScannerParser<T> delegate) {

    if (delegate instanceof CharScannerParserRequired<?>) {
      return delegate;
    }
    return new CharScannerParserRequired<>(delegate);
  }

}
