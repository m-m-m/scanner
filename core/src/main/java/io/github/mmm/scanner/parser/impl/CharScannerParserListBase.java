/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.syntax.CharScannerBlockSyntax;
import io.github.mmm.scanner.syntax.CharScannerIgnoreSyntax;

/// Implementation of [CharScannerParser] parsing a list of items.
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @param <C> type of the child parser values.
/// @since 1.0.0
public abstract class CharScannerParserListBase<T, C> extends AbstractCharScannerParserRange<T> {

  private final CharScannerParser<C> child;

  private final CharScannerBlockSyntax blockSyntax;

  /// @param name the [name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParser] to parse a single item of the list.
  /// @param min the [#getMin()].
  /// @param max the [#getMax()].
  public CharScannerParserListBase(String name, CharScannerBlockSyntax blockSyntax, CharScannerParser<C> child, int min, int max) {

    super(name, min, max);
    Objects.requireNonNull(blockSyntax);
    if (blockSyntax.separator().isEmpty()) {
      throw new IllegalArgumentException("No separator: " + blockSyntax);
    }
    this.blockSyntax = blockSyntax;
    this.child = child;
  }

  T empty() {

    return null;
  }

  T result(List<C> args) {

    return empty();
  }

  @Override
  public T doParse(CharStreamScanner scanner) {

    if (!scanner.expect(this.blockSyntax.start())) {
      return null;
    }
    CharScannerIgnoreSyntax ignore = this.blockSyntax.ignore();
    boolean ignoreCase = this.blockSyntax.ignoreCase();
    IgnoreState ignoreState = new IgnoreState(ignore);
    ignoreState.prefix(scanner);
    String end = this.blockSyntax.end();
    boolean hasEnd = !end.isEmpty();
    if (hasEnd && scanner.expect(end, ignoreCase)) {
      ignoreState.infixToken(); // end token consumed so calling infixToken to consume suffix
      ignoreState.suffix(scanner);
      verifyRange(0);
      return empty();
    }
    String separator = this.blockSyntax.separator();
    boolean endFound = false;
    List<C> result = null;
    if (!isIgnore()) {
      result = new ArrayList<>();
    }
    int size = 0;
    boolean separatorFound = true;
    while (separatorFound && scanner.hasNext()) {
      C item = this.child.doParse(scanner);
      if (result != null) {
        result.add(item);
      }
      size++;
      if (size > this.max) {
        verifyRange(size);
      }
      separatorFound = ignoreState.infix(scanner, separator, ignoreCase);
      if (hasEnd) {
        endFound = scanner.expect(end, ignoreCase);
        if (endFound) {
          if (separatorFound && !this.blockSyntax.separatorLazy()) {
            throw new IllegalStateException("Trailing Separator not allowed (unless lazy separator is configured)!");
          }
          break;
        }
      }
    }
    if (hasEnd && !endFound) {
      scanner.require(end, ignoreCase);
    }
    ignoreState.suffix(scanner);
    verifyRange(size);
    return result(result);
  }

}