/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser;

import io.github.mmm.scanner.CharStreamScanner;

/// Interface for an [ignoring][#isIgnore()] [CharScannerParser]. It will [return][#parse(CharStreamScanner)] ...
///
/// * a [Boolean#TRUE] if the expected part to ignore was found.
/// * a [Boolean#FALSE] if characters have been consumed and ignored but were not in the expected format. E.g. two spaces were expected but only one was found.
/// * `null` if no character has been [consumed][CharStreamScanner#next()].
///
/// @since 1.0.0
public interface CharScannerParserIgnore extends CharScannerParser<Boolean> {

  @Override
  default boolean isIgnore() {

    return true;
  }

}
