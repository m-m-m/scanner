/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.ArrayList;
import java.util.List;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.syntax.CharScannerBlockSyntax;

/// Implementation of [CharScannerParser] parsing a list of items.
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @since 1.0.0
public class CharScannerParserList<T> extends CharScannerParserListBase<List<T>, T> {

  /// @param name the [name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParser] to parse a single item of the list.
  /// @param min the [#getMin()].
  /// @param max the [#getMax()].
  public CharScannerParserList(String name, CharScannerBlockSyntax blockSyntax, CharScannerParser<T> child, int min, int max) {

    super(name, blockSyntax, child, min, max);
  }

  @Override
  List<T> empty() {

    return new ArrayList<>();
  }

  @Override
  List<T> result(List<T> args) {

    return args;
  }

}