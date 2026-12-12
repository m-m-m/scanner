/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.List;
import java.util.Objects;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] having [children][#getChildren()].
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @param <C> type of the [children][#getChildren()].
/// @since 1.0.0
public abstract class AbstractCharScannerParserChildList<T, C extends CharScannerParser<?>>
    extends AbstractCharScannerParserChildren<T, C> {

  /// @see #getChildren()
  protected final List<? extends C> children;

  /// @param name the [name][#getName()].
  /// @param children the [children][#getChildren()].
  public AbstractCharScannerParserChildList(String name, List<? extends C> children) {

    super(name);
    Objects.requireNonNull(children);
    if (children.size() < 1) {
      throw new IllegalArgumentException("At least two children are required.");
    }
    this.children = children;
  }

  @Override
  public List<? extends C> getChildren() {

    return this.children;
  }

  @Override
  public void toString(StringBuilder sb) {

    boolean first = true;
    for (C child : this.children) {
      if (first) {
        first = false;
      } else {
        appendDeclarationInfix(sb);
      }
      sb.append(child.getName());
    }
  }

}
