/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner;

/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @deprecated use [io.github.mmm.scanner.parser.CharScannerParser] instead.
@Deprecated(forRemoval = true)
public interface CharScannerParser<T> extends io.github.mmm.scanner.parser.CharScannerParser<T> {

  @Deprecated(forRemoval = true)
  @Override
  default String getName() {

    return "unnamed-parser";
  }

}
