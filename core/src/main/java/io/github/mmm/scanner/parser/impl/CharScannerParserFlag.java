/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.AbstractCharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] for an optional keyword acting as boolean flag.
///
/// @since 1.0.0
public class CharScannerParserFlag extends AbstractCharScannerParser<Boolean> {

  private final boolean ignoreCase;

  /// @param keyword the keyword leading to [Boolean#TRUE].
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  public CharScannerParserFlag(String keyword, boolean ignoreCase) {

    super(keyword);
    this.ignoreCase = ignoreCase;
  }

  @Override
  public Boolean doParse(CharStreamScanner scanner) {

    if (scanner.expect(this.name, this.ignoreCase)) {
      return Boolean.TRUE;
    }
    return Boolean.FALSE;
  }

}
