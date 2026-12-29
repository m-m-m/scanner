/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.List;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParserIgnore;
import io.github.mmm.scanner.syntax.CharScannerBlockSyntax;

/// Implementation of [CharScannerParser] ignoring and [skipping][CharStreamScanner#skipWhile(CharFilter)] a [blockSyntax][CharScannerBlockSyntax].
///
/// @since 1.0.0
public class CharScannerParserListIgnore extends CharScannerParserListBase<Boolean, Boolean> implements CharScannerParserIgnore {

  /// @param name the [name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax] to ignore.
  /// @param child the [CharScannerParserIgnore] to parse a single item of the list.
  /// @param min the [#getMin()].
  /// @param max the [#getMax()].
  public CharScannerParserListIgnore(String name, CharScannerBlockSyntax blockSyntax, CharScannerParserIgnore child, int min, int max) {

    super(name, blockSyntax, child, min, max);
  }

  @Override
  Boolean empty() {

    return Boolean.TRUE;
  }

  @Override
  Boolean result(List<Boolean> args) {

    return Boolean.TRUE;
  }

}
