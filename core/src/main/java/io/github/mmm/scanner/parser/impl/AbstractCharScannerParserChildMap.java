/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] having [children][#getChildMap()].
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @param <K> type of the [map keys][Map#get(Object)].
/// @param <C> type of the [children][#getChildMap()].
/// @since 1.0.0
public abstract class AbstractCharScannerParserChildMap<T, K, C extends CharScannerParser<?>>
    extends AbstractCharScannerParserChildren<T, C> {

  /// @see #getChildMap()
  protected final Map<K, ? extends C> childMap;

  /// @param name the [name][#getName()].
  /// @param children the [children][#getChildMap()].
  public AbstractCharScannerParserChildMap(String name, Map<K, ? extends C> children) {

    super(name);
    Objects.requireNonNull(children);
    if (children.size() < 1) {
      throw new IllegalArgumentException("At least two children are required.");
    }
    this.childMap = children;
  }

  @Override
  public Collection<? extends C> getChildren() {

    return this.childMap.values();
  }

  /// @return the [Map] of child-[parsers][CharScannerParser].
  public Map<K, ? extends C> getChildMap() {

    return this.childMap;
  }

  /// @param sb the [StringBuilder] where an infix separator can be appended.
  @Override
  protected void appendDeclarationInfix(StringBuilder sb) {

    sb.append("\n | ");
  }

  @Override
  public void toString(StringBuilder sb) {

    boolean first = true;
    for (Entry<K, ? extends C> entry : this.childMap.entrySet()) {
      if (first) {
        first = false;
      } else {
        appendDeclarationInfix(sb);
      }
      sb.append(entry.getKey());
      sb.append(' ');
      sb.append(entry.getValue().getName());
    }
  }

}
