/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParserIgnore;

/// Implementation of [CharScannerParser] ignoring and [skipping][CharStreamScanner#skipWhile(CharFilter)] specific
/// characters.
///
/// @since 1.0.0
public class CharScannerParserIgnoreKeyword extends CharScannerParserFlag implements CharScannerParserIgnore {

  /// @param keyword the expected keyword.
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  public CharScannerParserIgnoreKeyword(String keyword, boolean ignoreCase) {

    super(keyword, ignoreCase);
  }

}
