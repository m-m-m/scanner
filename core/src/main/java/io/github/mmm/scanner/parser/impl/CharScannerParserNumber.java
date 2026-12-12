/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import io.github.mmm.base.number.NumberType;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.number.CharScannerNumberParserFloatingPoint;
import io.github.mmm.scanner.number.CharScannerNumberParserInteger;
import io.github.mmm.scanner.number.CharScannerNumberParserString;
import io.github.mmm.scanner.number.CharScannerRadixHandler;
import io.github.mmm.scanner.number.CharScannerRadixMode;
import io.github.mmm.scanner.parser.AbstractCharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParser;

/// Implementation of [CharScannerParser] scanning an [Enum].
///
/// @param <N> type of the [Number].
/// @since 1.0.0
public class CharScannerParserNumber<N extends Number> extends AbstractCharScannerParser<N> {

  private final NumberType<N> numberType;

  private final CharScannerRadixHandler radixHandler;

  /// @param name the [name][#getName()].
  /// @param numberType the [NumberType].
  /// @param radixHandler the [CharScannerRadixHandler]. E.g. [CharScannerRadixMode#ONLY_10].
  public CharScannerParserNumber(String name, NumberType<N> numberType, CharScannerRadixHandler radixHandler) {

    super(name);
    this.numberType = numberType;
    this.radixHandler = radixHandler;
  }

  @Override
  public N doParse(CharStreamScanner scanner) {

    if ((this.numberType == NumberType.BIG_INTEGER) || (this.numberType == NumberType.BIG_DECIMAL)) {
      return doParseAsString(scanner);
    } else if (this.numberType.isDecimal()) {
      CharScannerNumberParserFloatingPoint<N> numberParser = new CharScannerNumberParserFloatingPoint<>(this.radixHandler,
          this.numberType);
      scanner.readNumber(numberParser);
      return numberParser.asNumber();
    } else {
      CharScannerNumberParserInteger<N> numberParser = new CharScannerNumberParserInteger<>(this.radixHandler, this.numberType);
      scanner.readNumber(numberParser);
      return numberParser.asNumber();
    }
  }

  private N doParseAsString(CharStreamScanner scanner) {

    CharScannerNumberParserString numberParser = new CharScannerNumberParserString(this.radixHandler, this.numberType.isDecimal(), false);
    scanner.readNumber(numberParser);
    String number = numberParser.asString();
    return this.numberType.parse(number);
  }

}
