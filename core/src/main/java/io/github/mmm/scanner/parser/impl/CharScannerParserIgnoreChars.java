/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.scanner.AbstractCharScannerParser;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParserIgnore;

/// Implementation of [CharScannerParser] ignoring and [skipping][CharStreamScanner#skipWhile(CharFilter)] specific characters.
///
/// @since 1.0.0
public class CharScannerParserIgnoreChars extends AbstractCharScannerParser<Boolean> implements CharScannerParserIgnore {

  private final CharFilter filter;

  /// @param name the [name][#getName()].
  /// @param filter the [CharFilter] [accepting][CharFilter#accept(int)] the characters to ignore.
  public CharScannerParserIgnoreChars(String name, CharFilter filter) {

    super(name);
    this.filter = filter;
  }

  @Override
  protected Boolean doParse(CharStreamScanner scanner) {

    int skipped = scanner.skipWhile(this.filter);
    if (skipped == 0) {
      return null;
    }
    return Boolean.TRUE;
  }

}
