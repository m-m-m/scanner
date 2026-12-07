/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.Objects;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.scanner.AbstractCharScannerParser;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParserIgnore;
import io.github.mmm.scanner.syntax.CharScannerBlockSyntax;

/// Implementation of [CharScannerParser] ignoring and [skipping][CharStreamScanner#skipWhile(CharFilter)] a [blockSyntax][CharScannerBlockSyntax].
///
/// @since 1.0.0
public class CharScannerParserIgnoreBlock extends AbstractCharScannerParser<Boolean> implements CharScannerParserIgnore {

  private final CharScannerBlockSyntax blockSyntax;

  /// @param name the [name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax] to ignore.
  public CharScannerParserIgnoreBlock(String name, CharScannerBlockSyntax blockSyntax) {

    super(name);
    Objects.requireNonNull(blockSyntax);
    if (blockSyntax.start().isEmpty() || blockSyntax.end().isEmpty()) {
      throw new IllegalArgumentException("Block syntax must have start and end:" + blockSyntax);
    }
    this.blockSyntax = blockSyntax;
  }

  @Override
  protected Boolean doParse(CharStreamScanner scanner) {

    if (!scanner.expect(this.blockSyntax.start())) {
      return null;
    }
    String end = this.blockSyntax.end();
    int cp = end.codePointAt(0);
    String separator = this.blockSyntax.separator();
    CharFilter ignoreFilter = this.blockSyntax.ignoreFilter();
    Boolean result = null;
    int skipCount = scanner.skipWhile(ignoreFilter);
    if (skipCount > 0) {
      result = Boolean.FALSE;
    }
    while (scanner.hasNext()) {
      skipCount = scanner.skipWhile(c -> c != cp);
      if (scanner.expect(end)) {
        return Boolean.TRUE;
      }
      skipCount += scanner.skipWhile(ignoreFilter);
      boolean separatorFound = scanner.expect(separator);
      if (separatorFound) {
        scanner.skipWhile(ignoreFilter);
      } else {
        if (skipCount == 0) {
          scanner.addError("Neither found end '" + end + "' nor separator '" + separator + "' nor ignored chars " + ignoreFilter.getDescription());
        } else {
          scanner.addError("Neither found end '" + end + "' nor separator '" + separator);
          result = Boolean.FALSE;
        }
        return result;
      }
    }
    if (result != Boolean.TRUE) {
      scanner.addError("Reached end of stream wihout finding expected end '" + end + "'");
    }
    return result;
  }

}
