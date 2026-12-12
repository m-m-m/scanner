/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.List;

import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParserIgnore;
import io.github.mmm.scanner.syntax.CharScannerIgnoreSyntax;

/// Implementation of [CharScannerParserIgnore] aggregating a sequence of child [CharScannerParser]s.
///
/// @since 1.0.0
public class CharScannerParserSequenceIgnore extends AbstractCharScannerParserSequence<Boolean, Object, CharScannerParser<Object>, Object>
    implements CharScannerParserIgnore {

  /// @param name the [name][#getName()].
  /// @param sequence the [List] with the [CharScannerParser]s to aggregate sequentially.
  /// @param ignore the [CharScannerIgnoreSyntax].
  public CharScannerParserSequenceIgnore(String name, List<CharScannerParser<Object>> sequence, CharScannerIgnoreSyntax ignore) {

    super(name, sequence, ignore);
  }

  @Override
  protected Boolean create(List<Object> args, Object context) {

    return Boolean.TRUE;
  }

}
