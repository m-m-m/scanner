/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import io.github.mmm.base.text.TextPositionType;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.syntax.CharScannerBlockSyntax;
import io.github.mmm.scanner.syntax.CharScannerIgnoreSyntax;

/// Implementation of [CharScannerParser] parsing a list of items.
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @since 1.0.0
public class CharScannerParserList<T> extends AbstractCharScannerParserRange<List<T>> {

  private final CharScannerParser<? extends T> child;

  private final CharScannerBlockSyntax blockSyntax;

  /// @param name the [name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParser] to parse a single item of the list.
  /// @param min the [#getMin()].
  /// @param max the [#getMax()].
  public CharScannerParserList(String name, CharScannerBlockSyntax blockSyntax, CharScannerParser<? extends T> child,
      int min, int max) {

    super(name, min, max);
    Objects.requireNonNull(blockSyntax);
    if (blockSyntax.separator().isEmpty()) {
      throw new IllegalArgumentException("No separator: " + blockSyntax);
    }
    this.blockSyntax = blockSyntax;
    this.child = child;
  }

  @Override
  public List<T> doParse(CharStreamScanner scanner) {

    if (!scanner.expect(this.blockSyntax.start())) {
      return null;
    }
    CharScannerIgnoreSyntax ignore = this.blockSyntax.ignore();
    ignore(scanner, ignore, TextPositionType.PREFIX);
    String end = this.blockSyntax.end();
    boolean hasEnd = !end.isEmpty();
    if (hasEnd && scanner.expect(end)) {
      ignore(scanner, ignore, TextPositionType.SUFFIX);
      if (this.min > 0) {
        throw new IllegalStateException("TODO: Range");
      }
      return new ArrayList<>();
    }
    String separator = this.blockSyntax.separator();
    boolean endFound = false;
    List<T> result = new ArrayList<>();
    int size = 0;
    while (scanner.hasNext()) {
      T item = this.child.parse(scanner);
      result.add(item);
      size++;
      if (size > this.max) {
        throw new IllegalStateException("TODO: Range");
      }
      ignore(scanner, ignore, TextPositionType.INFIX, true);
      boolean separatorFound = scanner.expect(separator);
      if (separatorFound) {
        ignore(scanner, ignore, TextPositionType.INFIX);
      }
      if (hasEnd) {
        endFound = scanner.expect(end);
        if (endFound) {
          if (separatorFound && !this.blockSyntax.separatorLazy()) {
            throw new IllegalStateException("TODO: Trailing Separator");
          }
          break;
        }
      }
    }
    if (hasEnd && !endFound) {
      scanner.require(end);
    }
    if (size < this.min) {
      throw new IllegalStateException("TODO: Range");
    }
    return result;
  }

}