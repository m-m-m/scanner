/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.List;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParserIgnore;

/// Implementation of [CharScannerParser] aggregating a choice of child [CharScannerParser]s.
///
/// @since 1.0.0
// Java generic types sometimes suck: impossible to extend and reuse CharScannerParserChoice.
public class CharScannerParserChoiceIgnore extends AbstractCharScannerParserChildList<Boolean, CharScannerParserIgnore> implements CharScannerParserIgnore {

  /// @param name the [name][#getName()].
  /// @param choices the [List] if [CharScannerParser] as choices to aggregate.
  public CharScannerParserChoiceIgnore(String name, List<CharScannerParserIgnore> choices) {

    super(name, choices);
  }

  @Override
  protected void appendDeclarationInfix(StringBuilder sb) {

    sb.append(" | ");
  }

  @Override
  public Boolean doParse(CharStreamScanner scanner) {

    for (CharScannerParserIgnore option : this.children) {
      Boolean result = option.doParse(scanner);
      if (result != null) {
        return result;
      }
    }
    return null;
  }

}
