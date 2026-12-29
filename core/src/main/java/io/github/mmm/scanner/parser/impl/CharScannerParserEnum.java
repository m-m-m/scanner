/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.AbstractCharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] scanning an [Enum].
///
/// @param <E> type of the [Enum].
/// @since 1.0.0
public class CharScannerParserEnum<E> extends AbstractCharScannerParser<E> {

  private final Map<String, E> options;

  private final boolean ignoreCase;

  /// @param name the [name][#getName()].
  /// @param enumType the [Enum] [Class].
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  /// @param options the [Map] from payload keywords to parsed values.
  public CharScannerParserEnum(String name, Class<E> enumType, boolean ignoreCase, Map<String, E> options) {

    super(name);
    this.options = options;
    this.ignoreCase = ignoreCase;
  }

  @Override
  public E doParse(CharStreamScanner scanner) {

    for (Entry<String, E> entry : this.options.entrySet()) {
      if (scanner.expect(entry.getKey(), this.ignoreCase)) {
        return entry.getValue();
      }
    }
    return null;
  }

  /// @param <E> type of [Enum].
  /// @param enumType the [Enum] [Class].
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  /// @return the new [CharScannerParserEnum].
  public static <E extends Enum<E>> CharScannerParserEnum<E> of(Class<E> enumType, boolean ignoreCase) {

    E[] constants = enumType.getEnumConstants();
    Map<String, E> options = new HashMap<>(constants.length);
    for (E e : constants) {
      options.put(e.toString(), e);
    }
    return new CharScannerParserEnum<>(enumType.getSimpleName(), enumType, ignoreCase, options);
  }
}
