/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.syntax;

import io.github.mmm.scanner.parser.CharScannerParserIgnore;

/// [Enum] with the available modes how to handle ignored fragments.
///
/// @see CharScannerParserIgnore
/// @since 1.0.0
public enum CharScannerIgnoreMode {

  /// Do not use [CharScannerParserIgnore].
  NONE,

  /// Use [CharScannerParserIgnore] but ignore result.
  OPTIONAL,

  /// Use [CharScannerParserIgnore] as
  /// [required][io.github.mmm.scanner.parser.CharScannerParser#ofRequire(io.github.mmm.scanner.parser.CharScannerParser)].
  REQUIRED;

}
