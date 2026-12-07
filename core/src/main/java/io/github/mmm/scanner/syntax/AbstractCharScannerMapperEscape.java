/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.syntax;

/// Abstract base implementation of [CharScannerMapperEscape].
///
/// @since 1.0.0
public abstract class AbstractCharScannerMapperEscape implements CharScannerMapperEscape {

  private final int start;

  /// Default constructor using `\`.
  protected AbstractCharScannerMapperEscape() {

    this('\\');
  }

  /// @param start the [start][#getStart()].
  protected AbstractCharScannerMapperEscape(int start) {

    super();
    this.start = start;
  }

  @Override
  public int getStart() {

    return this.start;
  }

  @Override
  public String toString() {

    return super.toString();
  }

}
