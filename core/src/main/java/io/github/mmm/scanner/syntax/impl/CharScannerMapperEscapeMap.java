/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.syntax.impl;

import java.util.Objects;
import java.util.function.Function;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.syntax.AbstractCharScannerMapperEscape;
import io.github.mmm.scanner.syntax.CharScannerMapperEscape;

/// Default implementation of [CharScannerMapperEscape].
public class CharScannerMapperEscapeMap extends AbstractCharScannerMapperEscape {

  private final Function<String, String> mapper;

  private final int end;

  private final int max;

  /// @param start the [start][#getStart()].
  /// @param mapper the [Function] mapping an escape-sequence to the mapped text.
  /// @param end the [code-point][String#codePointAt(int)] ending the escape-sequence.
  /// @param max the maximum length of the escape-sequence.
  public CharScannerMapperEscapeMap(int start, Function<String, String> mapper, int end, int max) {

    super(start);
    Objects.requireNonNull(mapper);
    this.mapper = mapper;
    this.end = end;
    this.max = max;
  }

  @Override
  public void map(CharStreamScanner scanner, StringBuilder sb) {

    String sequence = scanner.readWhile(c -> c != this.end, 0, this.max);
    if (scanner.hasNext()) {
      int cp = scanner.next();
      assert (cp == this.end);
    }
    map(sequence, sb, scanner);
  }

  private void map(String sequence, StringBuilder sb, CharStreamScanner scanner) {

    String mapped = this.mapper.apply(sequence);
    if (mapped == null) {
      scanner.addWarning("Unmapped escape sequence '" + sequence + "'.");
      sb.appendCodePoint(getStart());
      sb.append(sequence);
      sb.appendCodePoint(this.end);
    } else {
      sb.append(mapped);
    }
  }

}
