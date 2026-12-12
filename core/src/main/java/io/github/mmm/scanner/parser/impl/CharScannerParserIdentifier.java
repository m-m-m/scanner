/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.AbstractCharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerTokenFactory;

/// Implementation of [CharScannerParser] scanning a token (name or identifier).
///
/// @param <T> type of the AST token to parse.
/// @since 1.0.0
public class CharScannerParserIdentifier<T> extends AbstractCharScannerParser<T> {

  private static final CharScannerParserIdentifier<String> DEFAULT = new CharScannerParserIdentifier<>("identifier",
      CharFilter.LATIN_LETTER, CharFilter.IDENTIFIER, 1, DEFAULT_MAX, CharScannerTokenFactory.IDENTITY);

  private final CharFilter first;

  private final CharFilter further;

  private final int min;

  private final int max;

  private final CharScannerTokenFactory<T> factory;

  /// @param name the [name][#getName()].
  /// @param first the [CharFilter] for the first character of the token.
  /// @param further the [CharFilter] for sub-sequent characters of the token.
  /// @param min the minimum allowed number of characters.
  /// @param max the maximum allowed number of characters.
  /// @param factory the [CharScannerTokenFactory].
  public CharScannerParserIdentifier(String name, CharFilter first, CharFilter further, int min, int max,
      CharScannerTokenFactory<T> factory) {

    super(name);
    this.first = first;
    this.further = further;
    this.min = min;
    this.max = max;
    this.factory = factory;
  }

  @Override
  public T doParse(CharStreamScanner scanner) {

    String token = scanner.readWhile(this.first, this.further, this.min, this.max);
    if (token.isEmpty()) {
      return null;
    }
    return this.factory.create(token);
  }

  /// @return the default instance.
  public static CharScannerParserIdentifier<String> get() {

    return DEFAULT;
  }

}
