/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.syntax.CharScannerBlockSyntax;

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
  public CharScannerParserList(String name, CharScannerBlockSyntax blockSyntax, CharScannerParser<? extends T> child, int min, int max) {

    super(name, min, max);
    Objects.requireNonNull(blockSyntax);
    if (blockSyntax.separator().isEmpty()) {
      throw new IllegalArgumentException("No separator: " + blockSyntax);
    }
    this.blockSyntax = blockSyntax;
    this.child = child;
  }

  @Override
  protected List<T> doParse(CharStreamScanner scanner) {

    if (!scanner.expect(this.blockSyntax.start())) {
      return null;
    }
    String end = this.blockSyntax.end();
    boolean hasEnd = !end.isEmpty();
    String separator = this.blockSyntax.separator();
    CharFilter ignoreFilter = this.blockSyntax.ignoreFilter();
    scanner.skipWhile(ignoreFilter);
    boolean endFound = false;
    List<T> result = new ArrayList<>();
    int size = 0;
    while (scanner.hasNext()) {
      T item = this.child.parse(scanner);
      result.add(item);
      size++;
      scanner.skipWhile(ignoreFilter);
      boolean separatorFound = scanner.expect(separator);
      if (separatorFound) {
        scanner.skipWhile(ignoreFilter);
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
      if (size > this.max) {
        throw new IllegalStateException("TODO: Range");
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
