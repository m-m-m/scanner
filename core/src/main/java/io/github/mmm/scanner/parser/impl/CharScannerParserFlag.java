/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import io.github.mmm.scanner.AbstractCharScannerParser;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] for an optional keyword acting as boolean flag.
///
/// @since 1.0.0
public class CharScannerParserFlag extends AbstractCharScannerParser<Boolean> {

  private final String option;

  /// @param keyword the keyword leading to [Boolean#TRUE].
  public CharScannerParserFlag(String keyword) {

    super(keyword);
    this.option = keyword;
  }

  @Override
  protected Boolean doParse(CharStreamScanner scanner) {

    return scanner.expect(this.option);
  }

}
