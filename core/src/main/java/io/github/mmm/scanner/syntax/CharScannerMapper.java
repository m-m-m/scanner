/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.syntax;

import io.github.mmm.scanner.CharStreamScanner;

/// Interface for a mapper of code-points or entire fragments of payload. A simple example is
/// [CharScannerMapperEscape#getDefault()] that maps the common backslash escape-sequences.
///
/// @see CharStreamScanner
/// @see CharScannerMapperEscape
/// @since 1.0.0
public interface CharScannerMapper {

  /// @param scanner the [CharStreamScanner] to [consume][CharStreamScanner#next()] from.
  /// @param sb the [StringBuilder] where to append the parsed and mapped text.
  void map(CharStreamScanner scanner, StringBuilder sb);

}
