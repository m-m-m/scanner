/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.List;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] aggregating a choice of child [CharScannerParser]s.
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @since 1.0.0
public class CharScannerParserChoice<T> extends AbstractCharScannerParserChildren<T, CharScannerParser<? extends T>> {

  /// @param name the [name][#getName()].
  /// @param choices the [List] if [CharScannerParser] as choices to aggregate.
  public CharScannerParserChoice(String name, List<CharScannerParser<? extends T>> choices) {

    super(name, choices);
  }

  @Override
  protected void appendDeclarationInfix(StringBuilder sb) {

    sb.append(" | ");
  }

  @Override
  protected T doParse(CharStreamScanner scanner) {

    for (CharScannerParser<? extends T> option : this.children) {
      T result = option.parse(scanner);
      if (result != null) {
        return result;
      }
    }
    return null;
  }

}
