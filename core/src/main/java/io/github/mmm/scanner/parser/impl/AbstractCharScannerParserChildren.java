/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.Collection;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.AbstractCharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] having [children][#getChildren()].
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @param <C> type of the [children][#getChildren()].
/// @since 1.0.0
public abstract class AbstractCharScannerParserChildren<T, C extends CharScannerParser<?>>
    extends AbstractCharScannerParser<T> {

  /// @param name the [name][#getName()].
  public AbstractCharScannerParserChildren(String name) {

    super(name);
  }

  /// @return the [Collection] of child-[parsers][CharScannerParser].
  public abstract Collection<? extends C> getChildren();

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
  public final String toString() {

    StringBuilder sb = new StringBuilder();
    sb.append(this.name).append(" = ");
    appendDeclarationPrefix(sb);
    toString(sb);
    appendDeclarationSuffix(sb);
    sb.append(" ;");
    return sb.toString();
  }

  abstract void toString(StringBuilder sb);

}
