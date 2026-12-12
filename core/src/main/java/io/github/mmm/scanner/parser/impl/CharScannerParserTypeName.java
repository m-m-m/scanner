/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.Locale;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.base.qname.AbstractQualifiedName;
import io.github.mmm.base.qname.PackageName;
import io.github.mmm.base.qname.TypeName;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.AbstractCharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] parsing a [TypeName].
///
/// @since 1.0.0
public class CharScannerParserTypeName extends AbstractCharScannerParser<TypeName> {

  /// The singleton instance.
  public static final CharScannerParserTypeName INSTANCE = new CharScannerParserTypeName();

  private static final CharFilter FILTER_FIRST = CharFilter.LATIN_LETTER.compose(AbstractQualifiedName.FILTER_SPECIALS);

  private static final CharFilter FILTER_FURTHER = CharFilter.LATIN_LETTER_OR_DIGIT.compose(AbstractQualifiedName.FILTER_SPECIALS);

  private CharScannerParserTypeName() {

    super("package-name");
  }

  @Override
  public TypeName doParse(CharStreamScanner scanner) {

    PackageName packageName = null;
    do {
      String identifier = scanner.readWhile(FILTER_FIRST, FILTER_FURTHER, 1);
      String lowerCase = identifier.toLowerCase(Locale.ROOT);
      if (identifier.equals(lowerCase)) {
        packageName = new PackageName(packageName, identifier);
      } else {
        return new TypeName(packageName, identifier);
      }
    } while (scanner.expectOne('.'));
    throw new IllegalStateException("Not a type name: " + packageName);
  }

}
