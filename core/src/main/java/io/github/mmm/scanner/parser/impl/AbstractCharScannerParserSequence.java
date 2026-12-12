/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.ArrayList;
import java.util.List;

import io.github.mmm.base.text.TextPositionType;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.syntax.CharScannerIgnoreSyntax;

/// Abstract base implementation of [CharScannerParser] aggregating a sequence of child [CharScannerParser]s.
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @param <A> type of the argument values of the sequence.
/// @param <P> type of the child parsers in the sequence.
/// @param <C> type of the [scanner context][CharStreamScanner#getContext].
/// @since 1.0.0
public abstract class AbstractCharScannerParserSequence<T, A, P extends CharScannerParser<? extends A>, C> extends AbstractCharScannerParserChildList<T, P> {

  private final CharScannerIgnoreSyntax ignore;

  /// @param name the [name][#getName()].
  /// @param sequence the [List] with the [CharScannerParser]s to aggregate sequentially.
  /// @param ignore the [CharScannerIgnoreSyntax].
  public AbstractCharScannerParserSequence(String name, List<? extends P> sequence, CharScannerIgnoreSyntax ignore) {

    super(name, sequence);
    this.ignore = ignore;
  }

  @Override
  public T doParse(CharStreamScanner scanner) {

    ignore(scanner, this.ignore, TextPositionType.PREFIX);
    List<A> args = null;
    int max = this.children.size() - 1;
    TextPositionType index = TextPositionType.INFIX;
    for (int i = 0; i <= max; i++) {
      CharScannerParser<? extends A> item = this.children.get(i);
      A arg = item.doParse(scanner);
      if ((i == 0) && (arg == null)) {
        return null;
      }
      if (!item.isIgnore()) {
        if (args == null) {
          args = new ArrayList<>(max);
        }
        if ((arg == null) && args.isEmpty()) {
          return null;
        }
        args.add(arg);
      }
      if (i == max) {
        index = TextPositionType.SUFFIX;
      }
      if ((arg != null) || (index == TextPositionType.SUFFIX)) {
        ignore(scanner, this.ignore, index);
      }
    }
    C context = null;
    if (scanner.hasContext()) {
      context = scanner.getContext();
    }
    return create(args, context);
  }

  /// @param args the [List] of arguments or `null` for none.
  /// @param context the [context][CharStreamScanner#getContext()].
  /// @return the composed parsing result.
  protected abstract T create(List<A> args, C context);

}
