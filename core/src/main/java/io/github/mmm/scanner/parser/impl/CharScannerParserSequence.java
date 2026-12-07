/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.ArrayList;
import java.util.List;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerSequneceFactory;

/// Implementation of [CharScannerParser] aggregating a sequence of child [CharScannerParser]s.
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @param <C> type of the child values in the sequence. Use [Object] if you do not have a common parent type.
/// @since 1.0.0
public class CharScannerParserSequence<T, C> extends AbstractCharScannerParserChildren<T, CharScannerParser<? extends C>> {

  private final CharScannerParser<?> ignore;

  private final CharScannerSequneceFactory<T, C> factory;

  /// @param name the [name][#getName()].
  /// @param sequence the [List] with the [CharScannerParser]s to aggregate sequentially.
  /// @param ignore the [CharScannerParser] discarding ignored characters between each sequence item.
  /// @param factory the [CharScannerSequneceFactory].
  public CharScannerParserSequence(String name, List<CharScannerParser<? extends C>> sequence, CharScannerParser<?> ignore,
      CharScannerSequneceFactory<T, C> factory) {

    super(name, sequence);
    this.ignore = ignore;
    this.factory = factory;
  }

  @Override
  protected T doParse(CharStreamScanner scanner) {

    List<C> args = new ArrayList<>(this.children.size());
    for (CharScannerParser<? extends C> item : this.children) {
      C result = item.parse(scanner);
      if (item.isIgnore()) {
        assert (result == null) : result;
      } else {
        if ((result == null) && args.isEmpty()) {
          return null;
        }
        args.add(result);
      }
      if (this.ignore != null) {
        this.ignore.parse(scanner);
      }
    }
    return this.factory.create(args);
  }

}
