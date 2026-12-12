/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.List;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerSequneceFactory;
import io.github.mmm.scanner.syntax.CharScannerIgnoreSyntax;

/// Implementation of [CharScannerParser] aggregating a sequence of child [CharScannerParser]s.
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @param <A> type of the argument values of the sequence.
/// @param <C> type of the [scanner context][CharStreamScanner#getContext()].
/// @since 1.0.0
public class CharScannerParserSequence<T, A, C> extends AbstractCharScannerParserSequence<T, A, CharScannerParser<? extends A>, C> {

  private final CharScannerSequneceFactory<T, A, C> factory;

  /// @param name the [name][#getName()].
  /// @param sequence the [List] with the [CharScannerParser]s to aggregate sequentially.
  /// @param ignore the [CharScannerIgnoreSyntax].
  /// @param factory the [CharScannerSequneceFactory].
  public CharScannerParserSequence(String name, List<? extends CharScannerParser<? extends A>> sequence, CharScannerIgnoreSyntax ignore,
      CharScannerSequneceFactory<T, A, C> factory) {

    super(name, sequence, ignore);
    this.factory = factory;
  }

  @Override
  protected T create(List<A> args, C context) {

    return this.factory.create(args, context);
  }

}
