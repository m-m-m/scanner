/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.List;
import java.util.Map;

import io.github.mmm.base.text.CaseConversion;
import io.github.mmm.base.text.TextPositionType;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParserIgnore;
import io.github.mmm.scanner.syntax.CharScannerIgnoreMode;

/// Implementation of [CharScannerParser] aggregating a choice of child [CharScannerParser]s.
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @since 1.0.0
public class CharScannerParserChoiceKeyword<T> extends AbstractCharScannerParserChildMap<T, String, CharScannerParser<? extends T>> {

  private final CharScannerParser<String> keywordParser;

  private final CaseConversion caseConversion;

  private final CharScannerParser<Boolean> ignoreParser;

  private final CharScannerIgnoreMode ignoreMode;

  /// @param name the [name][#getName()].
  /// @param keyword2choice the [List] if [CharScannerParser] as choices to aggregate.
  /// @param keywordParser the [CharScannerParser] to parse the keyword.
  /// @param caseConversion the [CaseConversion].
  /// @param ignoreParser the [CharScannerParserIgnore].
  /// @param ignoreMode the [CharScannerIgnoreMode].
  public CharScannerParserChoiceKeyword(String name, Map<String, CharScannerParser<? extends T>> keyword2choice, CharScannerParser<String> keywordParser,
      CaseConversion caseConversion, CharScannerParser<Boolean> ignoreParser, CharScannerIgnoreMode ignoreMode) {

    super(name, keyword2choice);
    this.keywordParser = keywordParser;
    this.caseConversion = caseConversion;
    this.ignoreParser = ignoreParser;
    this.ignoreMode = ignoreMode;
  }

  @Override
  protected void appendDeclarationInfix(StringBuilder sb) {

    sb.append(" | ");
  }

  @Override
  public T doParse(CharStreamScanner scanner) {

    String keyword = this.keywordParser.doParse(scanner);
    if (keyword == null) {
      return null;
    }
    keyword = this.caseConversion.convert(keyword);
    CharScannerParser<? extends T> parser = this.childMap.get(keyword);
    if (parser == null) {
      throw new IllegalStateException("Unexpected keyword '" + keyword + "' - expected one of " + this.childMap.values());
    }
    ignore(scanner, this.ignoreParser, this.ignoreMode, TextPositionType.INFIX);
    return parser.doParse(scanner);
  }

}
