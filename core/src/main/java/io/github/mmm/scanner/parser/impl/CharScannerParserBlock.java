/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.Objects;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.AbstractCharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.syntax.CharScannerBlockSyntax;
import io.github.mmm.scanner.syntax.CharScannerMapperEscape;

/// Implementation of [CharScannerParser] parsing a given [CharScannerBlockSyntax] as a [String] (e.g. for quotation).
///
/// @since 1.0.0
public class CharScannerParserBlock extends AbstractCharScannerParser<String> {

  private final CharScannerBlockSyntax blockSyntax;

  /// @param name the [name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  public CharScannerParserBlock(String name, CharScannerBlockSyntax blockSyntax) {

    super(name);
    Objects.requireNonNull(blockSyntax);
    if (!blockSyntax.separator().isEmpty()) {
      throw new IllegalArgumentException("Separator not supported: " + blockSyntax);
    }
    if (blockSyntax.start().isEmpty() || blockSyntax.end().isEmpty()) {
      throw new IllegalArgumentException("Start and end required: " + blockSyntax);
    }
    this.blockSyntax = blockSyntax;
  }

  @Override
  public String doParse(CharStreamScanner scanner) {

    boolean ignoreCase = this.blockSyntax.ignoreCase();
    if (!scanner.expect(this.blockSyntax.start(), ignoreCase)) {
      return null;
    }
    IgnoreState ignoreState = new IgnoreState(this.blockSyntax.ignore());
    ignoreState.prefix(scanner);
    String end = this.blockSyntax.end();
    int endCp = end.codePointAt(0);
    int endCpCase = endCp;
    if (ignoreCase) {
      endCpCase = Character.toLowerCase(endCp);
      if (endCpCase == endCp) {
        endCpCase = Character.toUpperCase(endCp);
      }
    }
    CharScannerMapperEscape escapeMapper = this.blockSyntax.escape();
    int escape = -2; // can never clash, invalid unicode
    if (escapeMapper != null) {
      escape = escapeMapper.getStart();
    }
    StringBuilder sb = new StringBuilder();
    while (scanner.hasNext()) {
      int cp = scanner.peek();
      if (((cp == endCp) || (cp == endCpCase)) && scanner.expect(end, ignoreCase) && isEnd(scanner, endCp, sb)) {
        break;
      }
      cp = scanner.next(); // won't change cp
      if ((cp == escape) && (escapeMapper != null)) { // pointless null-check just to prevent stupid compiler warning
        escapeMapper.map(scanner, sb);
      } else {
        sb.appendCodePoint(cp);
      }
    }
    ignoreState.suffix(scanner);
    return sb.toString();
  }

  private boolean isEnd(CharStreamScanner scanner, int endCp, StringBuilder sb) {

    if (this.blockSyntax.quoteEscape()) {
      int cp = scanner.peek();
      if (cp == endCp) {
        scanner.next();
        sb.appendCodePoint(cp); // doubled quote is escaped quote
        return false;
      }
    }
    return true;
  }

}
