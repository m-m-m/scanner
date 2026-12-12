/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import io.github.mmm.base.qname.PackageName;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.AbstractCharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] parsing a [PackageName].
///
/// @since 1.0.0
public class CharScannerParserPackageName extends AbstractCharScannerParser<PackageName> {

  /// The singleton instance.
  public static final CharScannerParserPackageName INSTANCE = new CharScannerParserPackageName();

  private CharScannerParserPackageName() {

    super("package-name");
  }

  @Override
  public PackageName doParse(CharStreamScanner scanner) {

    PackageName packageName = null;
    do {
      String identifier = scanner.readWhile(PackageName.FILTER_FIRST, PackageName.FILTER_FURTHER, 1);
      packageName = new PackageName(packageName, identifier);
    } while (scanner.expectOne('.'));
    return packageName;
  }

}
