/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.AbstractCharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] scanning a token (name or identifier).
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @since 1.0.0
public abstract class AbstractCharScannerParserRange<T> extends AbstractCharScannerParser<T> {

  /// @see #getMin()
  protected final int min;

  /// @see #getMax()
  protected final int max;

  /// @param name the [name][#getName()].
  /// @param min the minimum allowed.
  /// @param max the maximum allowed.
  public AbstractCharScannerParserRange(String name, int min, int max) {

    super(name);
    this.min = min;
    this.max = max;
  }

  /// @return the minimum allowed.
  public int getMin() {

    return this.min;
  }

  /// @return the maximum allowed.
  public int getMax() {

    return this.max;
  }

}
