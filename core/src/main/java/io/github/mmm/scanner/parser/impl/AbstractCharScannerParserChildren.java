/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.List;
import java.util.Objects;

import io.github.mmm.scanner.AbstractCharScannerParser;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] having [children][#getChildren()].
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @param <C> type of the [children][#getChildren()].
/// @since 1.0.0
public abstract class AbstractCharScannerParserChildren<T, C extends CharScannerParser<?>> extends AbstractCharScannerParser<T> {

  /// @see #getChildren()
  protected final List<C> children;

  /// @param name the [name][#getName()].
  /// @param children the [children][#getChildren()].
  public AbstractCharScannerParserChildren(String name, List<C> children) {

    super(name);
    Objects.requireNonNull(children);
    if (children.size() < 1) {
      throw new IllegalArgumentException("At least two children are required.");
    }
    this.children = children;
  }

  /// @return the [List] of child-[parsers][CharScannerParser].
  public List<C> getChildren() {

    return this.children;
  }

  /// @param sb the [StringBuilder] where an optional prefix can be appended.
  protected void appendDeclarationPrefix(StringBuilder sb) {

  }

  /// @param sb the [StringBuilder] where an infix separator can be appended.
  protected void appendDeclarationInfix(StringBuilder sb) {

    sb.append(' ');
  }

  /// @param sb the [StringBuilder] where an optional suffix can be appended.
  protected void appendDeclarationSuffix(StringBuilder sb) {

  }

  @Override
  public String toString() {

    StringBuilder sb = new StringBuilder();
    sb.append(this.name).append(" = ");
    appendDeclarationPrefix(sb);
    boolean first = true;
    for (C child : this.children) {
      if (first) {
        first = false;
      } else {
        appendDeclarationInfix(sb);
      }
      if (child instanceof AbstractCharScannerParser<?> acsp) {
        sb.append(acsp.getName());
      } else {
        sb.append(child.toString());
      }
    }
    appendDeclarationSuffix(sb);
    sb.append(" ;");
    return sb.toString();
  }

}
