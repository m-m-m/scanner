/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.AbstractCharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParserIgnore;

/// Implementation of [CharScannerParser] ignoring and [skipping][CharStreamScanner#skipWhile(CharFilter)] specific
/// characters.
///
/// @since 1.0.0
public class CharScannerParserIgnoreChars extends AbstractCharScannerParser<Boolean>
    implements CharScannerParserIgnore {

  private static final CharScannerParserIgnoreChars WHITESPACES = new CharScannerParserIgnoreChars(null,
      CharFilter.WHITESPACE);

  private final CharFilter filter;

  /// @param name the [name][#getName()].
  /// @param filter the [filter][#getFilter()].
  public CharScannerParserIgnoreChars(String name, CharFilter filter) {

    if (name == null) {
      name = filter.getDescription();
    }
    super(name);
    this.filter = filter;
  }

  @Override
  public Boolean doParse(CharStreamScanner scanner) {

    int skipped = scanner.skipWhile(this.filter);
    if (skipped == 0) {
      return null;
    }
    return Boolean.TRUE;
  }

  /// @return the [CharFilter] [accepting][CharFilter#accept(int)] the characters to ignore.
  public CharFilter getFilter() {

    return this.filter;
  }

  /// @return the instance of [CharScannerParserIgnoreChars] for [CharFilter#WHITESPACE].
  public static final CharScannerParserIgnoreChars ofWhitespaces() {

    return WHITESPACES;
  }

}
