/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner;

/// Simplified implementation of [CharScannerSyntax] as immutable type.
///
/// @deprecated see [CharScannerSyntax].
@Deprecated(forRemoval = true)
@SuppressWarnings({ "removal" })
final class CharScannerSyntaxType implements CharScannerSyntax {

  @Deprecated(forRemoval = true)
  static final CharScannerSyntaxType SINGLE_QUOTE = new CharScannerSyntaxType('\\', '\'');

  @Deprecated(forRemoval = true)
  static final CharScannerSyntaxType DOUBLE_QUOTE = new CharScannerSyntaxType('\\', '"');

  @Deprecated(forRemoval = true)
  static final CharScannerSyntaxType BOTH_QUOTES = new CharScannerSyntaxType('\\', '"', '\'');

  private final int escape;

  private final int quote;

  private final int altQuote;

  private CharScannerSyntaxType(int escape, int quote) {

    this(escape, quote, CharStreamScanner.EOS);
  }

  private CharScannerSyntaxType(int escape, int quote, int altQuote) {

    super();
    this.escape = escape;
    this.quote = quote;
    this.altQuote = altQuote;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getEscape() {

    return this.escape;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getQuoteStart() {

    return this.quote;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getQuoteEnd() {

    return this.quote;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getQuoteEscape() {

    return this.escape;
  }

  @Deprecated(forRemoval = true)
  @Override
  public boolean isQuoteInclude() {

    return false;
  }

  @Deprecated(forRemoval = true)
  @Override
  public boolean isQuoteEscapeLazy() {

    return false;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getAltQuoteStart() {

    return this.altQuote;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getAltQuoteEnd() {

    return this.altQuote;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getAltQuoteEscape() {

    return this.escape;
  }

  @Deprecated(forRemoval = true)
  @Override
  public boolean isAltQuoteInclude() {

    return false;
  }

  @Deprecated(forRemoval = true)
  @Override
  public boolean isAltQuoteEscapeLazy() {

    return false;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getEntityStart() {

    return CharStreamScanner.EOS;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getEntityEnd() {

    return CharStreamScanner.EOS;
  }

}
