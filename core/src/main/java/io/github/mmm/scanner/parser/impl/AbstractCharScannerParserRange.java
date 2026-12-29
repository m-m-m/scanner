/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import io.github.mmm.base.exception.ObjectMismatchException;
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
    if (min < 0) {
      throw new IllegalArgumentException("" + min);
    } else if (min > max) {
      throw new IllegalArgumentException("min=" + min + " !< max=" + max);
    }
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

  /// @param size the size to verify against the range from [#getMin()] to [#getMax()].
  protected void verifyRange(int size) {

    if ((size < this.min) || (size > this.max)) {
      throw new ObjectMismatchException("size", size, "in range [" + this.min + "," + this.max + "]");
    }
  }

}
