/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.syntax;

import java.util.function.Function;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.syntax.impl.CharScannerMapperEscapeDefault;
import io.github.mmm.scanner.syntax.impl.CharScannerMapperEscapeMap;

/// Extends {@link CharScannerMapper} for escaping.
///
/// @see CharScannerBlockSyntax#escape()
/// @since 1.0.0
public interface CharScannerMapperEscape extends CharScannerMapper {

  /// @return the [code-point][String#codePointAt(int)] starting the escape sequence. This is called the escape
  ///         character such as `\`. The caller needs to scan for this character and when
  ///         [consumed][CharStreamScanner#next()] call [#map(CharStreamScanner, StringBuilder)]. This will consume the
  ///         rest of the escape syntax and append the mapped text to the passed [StringBuilder].
  int getStart();

  /// @return the default instance of [CharScannerMapperEscape] (e.g. [mapping][#map(CharStreamScanner, StringBuilder)]
  ///         `\n` to a newline and `\\` to `\`).
  static CharScannerMapperEscape getDefault() {

    return CharScannerMapperEscapeDefault.INSTANCE;
  }

  /// E.g. to create an [CharScannerMapperEscape] for HTML you would use `start'=`&` and `end`=`;` with a [Function]
  /// mapping "amp" to "&", etc.
  ///
  /// @param start the [start][#getStart()] code-point (escape character).
  /// @param mapper the [Function] mapping escape-sequence to the mapped text.
  /// @param end the [code-point][String#codePointAt(int)] ending the escape-sequence.
  /// @param max the maximum length of the escape-sequence.
  /// @return the corresponding [CharScannerMapperEscape] instance.
  static CharScannerMapperEscape of(int start, Function<String, String> mapper, int end, int max) {

    return new CharScannerMapperEscapeMap(start, mapper, end, max);
  }

}
