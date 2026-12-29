/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.Objects;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.base.text.TextPositionType;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.AbstractCharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParserIgnore;
import io.github.mmm.scanner.syntax.CharScannerBlockSyntax;
import io.github.mmm.scanner.syntax.CharScannerIgnoreSyntax;

/// Implementation of [CharScannerParser] ignoring and [skipping][CharStreamScanner#skipWhile(CharFilter)] a [blockSyntax][CharScannerBlockSyntax].
///
/// @since 1.0.0
public class CharScannerParserBlockIgnore extends AbstractCharScannerParser<Boolean> implements CharScannerParserIgnore {

  private final CharScannerBlockSyntax blockSyntax;

  /// @param name the [name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax] to ignore.
  public CharScannerParserBlockIgnore(String name, CharScannerBlockSyntax blockSyntax) {

    super(name);
    Objects.requireNonNull(blockSyntax);
    if (blockSyntax.start().isEmpty() || blockSyntax.end().isEmpty()) {
      throw new IllegalArgumentException("Block syntax must have start and end:" + blockSyntax);
    }
    this.blockSyntax = blockSyntax;
  }

  @Override
  public Boolean doParse(CharStreamScanner scanner) {

    if (!scanner.expect(this.blockSyntax.start())) {
      return null;
    }
    CharScannerIgnoreSyntax ignore = this.blockSyntax.ignore();
    boolean ignoreCase = this.blockSyntax.ignoreCase();
    IgnoreState ignoreState = new IgnoreState(ignore);
    ignoreState.prefix(scanner);
    String end = this.blockSyntax.end();
    int endCp = end.codePointAt(0);
    String separator = this.blockSyntax.separator();
    Boolean result = null;
    boolean separatorFound = true;
    while (scanner.hasNext() && separatorFound) {
      int skipCount = scanner.skipWhile(c -> c != endCp);
      if (scanner.expect(end, ignoreCase)) {
        ignore(scanner, ignore, TextPositionType.SUFFIX);
        return Boolean.TRUE;
      }
      separatorFound = ignoreState.infix(scanner, separator, ignoreCase);
      if (separatorFound) {
      } else {
        if (skipCount == 0) {
          scanner.addError("Neither found end '" + end + "' nor separator '" + separator + "' nor ignored chars " + ignore);
        } else {
          scanner.addError("Neither found end '" + end + "' nor separator '" + separator);
          result = Boolean.FALSE;
        }
        return result;
      }
    }
    ignoreState.suffix(scanner);
    if (result != Boolean.TRUE) {
      scanner.addError("Reached end of stream wihout finding expected end '" + end + "'");
    }
    return result;
  }

}
