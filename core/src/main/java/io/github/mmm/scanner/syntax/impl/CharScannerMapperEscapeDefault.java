/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.syntax.impl;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.syntax.AbstractCharScannerMapperEscape;
import io.github.mmm.scanner.syntax.CharScannerMapperEscape;

/// Default implementation of [CharScannerMapperEscape].
public class CharScannerMapperEscapeDefault extends AbstractCharScannerMapperEscape {

  /// The singleton instance.
  public static final CharScannerMapperEscapeDefault INSTANCE = new CharScannerMapperEscapeDefault();

  /// Default constructor using `\`.
  public CharScannerMapperEscapeDefault() {

    super();
  }

  /// @param start the [start][#getStart()].
  public CharScannerMapperEscapeDefault(int start) {

    super(start);
  }

  @Override
  public void map(CharStreamScanner scanner, StringBuilder sb) {

    int cp = scanner.next();
    if (cp == CharStreamScanner.EOS) {
      return;
    }
    cp = switch (cp) {
      case 'b' -> '\b';
      case 'f' -> '\f';
      case 'n' -> '\n';
      case 'r' -> '\r';
      case 's' -> '\s';
      case 't' -> '\t';
      case '0' -> '\0';
      case '1' -> '\1';
      case '2' -> '\2';
      case '3' -> '\3';
      case '4' -> '\4';
      case '5' -> '\5';
      case '6' -> '\6';
      case '7' -> '\7';
      default -> cp;
    };
    sb.appendCodePoint(cp);
  }

}
