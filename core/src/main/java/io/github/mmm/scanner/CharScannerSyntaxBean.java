/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner;

import java.util.HashMap;
import java.util.Map;

/// This is the implementation of [CharScannerSyntax] as Java bean. The actual `char`s like [escape][#getEscape()] are
/// realized as simple bean-properties and initialized with `'\0'` so they are disabled by default.
///
/// @see CharStreamScanner#readUntil(int, boolean, CharScannerSyntax)
/// @deprecated see [CharScannerSyntax].
@SuppressWarnings({ "javadoc", "removal" })
@Deprecated(forRemoval = true)
public class CharScannerSyntaxBean implements CharScannerSyntax {

  private int escape;

  private int quoteStart;

  private int quoteEnd;

  private int quoteEscape;

  private boolean quoteInclude;

  private boolean quoteEscapeLazy;

  private int altQuoteStart;

  private int altQuoteEnd;

  private int altQuoteEscape;

  private boolean altQuoteInclude;

  private boolean altQuoteEscapeLazy;

  private int entityStart;

  private int entityEnd;

  private Map<Integer, Integer> escapeMap;

  /// The constructor.
  @Deprecated(forRemoval = true)
  public CharScannerSyntaxBean() {

    super();
    this.escape = CharStreamScanner.EOS;
    this.quoteStart = CharStreamScanner.EOS;
    this.quoteEnd = CharStreamScanner.EOS;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getEscape() {

    return this.escape;
  }

  /// @param escape is the [escape][#getEscape()] to set.
  @Deprecated(forRemoval = true)
  public void setEscape(int escape) {

    this.escape = escape;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getQuoteStart() {

    return this.quoteStart;
  }

  /// @param quoteStart is the [quoteStart][#getQuoteStart()] to set.
  @Deprecated(forRemoval = true)
  public void setQuoteStart(int quoteStart) {

    this.quoteStart = quoteStart;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getQuoteEnd() {

    return this.quoteEnd;
  }

  /// @param quoteEnd is the [quoteEnd][#getQuoteEnd()] to set.
  @Deprecated(forRemoval = true)
  public void setQuoteEnd(int quoteEnd) {

    this.quoteEnd = quoteEnd;
  }

  /// This method sets both the [quote-start][#getQuoteStart()] and [quote-end][#getQuoteEnd()] character.
  ///
  /// @param quote the quote character to set.
  @Deprecated(forRemoval = true)
  public void setQuote(int quote) {

    this.quoteStart = quote;
    this.quoteEnd = quote;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getQuoteEscape() {

    return this.quoteEscape;
  }

  /// @param quoteEscape the new value of [#getQuoteEnd()].
  @Deprecated(forRemoval = true)
  public void setQuoteEscape(int quoteEscape) {

    this.quoteEscape = quoteEscape;
  }

  @Deprecated(forRemoval = true)
  @Override
  public boolean isQuoteInclude() {

    return this.quoteInclude;
  }

  /// @param quoteInclude the new value of [#isQuoteInclude()].
  @Deprecated(forRemoval = true)
  public void setQuoteInclude(boolean quoteInclude) {

    this.quoteInclude = quoteInclude;
  }

  @Deprecated(forRemoval = true)
  @Override
  public boolean isQuoteEscapeLazy() {

    return this.quoteEscapeLazy;
  }

  /// @param quoteEscapeLazy the new value of [#isQuoteEscapeLazy()].
  @Deprecated(forRemoval = true)
  public void setQuoteEscapeLazy(boolean quoteEscapeLazy) {

    this.quoteEscapeLazy = quoteEscapeLazy;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getAltQuoteStart() {

    return this.altQuoteStart;
  }

  /// @param alternativeQuoteStart the new value of [#getAltQuoteStart()].
  @Deprecated(forRemoval = true)
  public void setAltQuoteStart(int alternativeQuoteStart) {

    this.altQuoteStart = alternativeQuoteStart;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getAltQuoteEnd() {

    return this.altQuoteEnd;
  }

  /// @param alternativeQuoteEnd the new value of [#getAltQuoteEnd()].
  @Deprecated(forRemoval = true)
  public void setAltQuoteEnd(int alternativeQuoteEnd) {

    this.altQuoteEnd = alternativeQuoteEnd;
  }

  /// This method sets both the [alt-quote-start][#getAltQuoteStart()] and [alt-quote-end][#getAltQuoteEnd()] character.
  ///
  /// @param altQuote the alt-quote character to set.
  @Deprecated(forRemoval = true)
  public void setAltQuote(int altQuote) {

    this.altQuoteStart = altQuote;
    this.altQuoteEnd = altQuote;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getAltQuoteEscape() {

    return this.altQuoteEscape;
  }

  /// @param altQuoteEscape the new value of [#getAltQuoteEscape()].
  @Deprecated(forRemoval = true)
  public void setAltQuoteEscape(int altQuoteEscape) {

    this.altQuoteEscape = altQuoteEscape;
  }

  @Deprecated(forRemoval = true)
  @Override
  public boolean isAltQuoteInclude() {

    return this.altQuoteInclude;
  }

  /// @param altQuoteInclude the new value of [#isAltQuoteInclude()].
  @Deprecated(forRemoval = true)
  public void setAltQuoteInclude(boolean altQuoteInclude) {

    this.altQuoteInclude = altQuoteInclude;
  }

  @Deprecated(forRemoval = true)
  @Override
  public boolean isAltQuoteEscapeLazy() {

    return this.altQuoteEscapeLazy;
  }

  /// @param altQuoteEscapeLazy the new value of [#isAltQuoteEscapeLazy()].
  @Deprecated(forRemoval = true)
  public void setAltQuoteEscapeLazy(boolean altQuoteEscapeLazy) {

    this.altQuoteEscapeLazy = altQuoteEscapeLazy;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getEntityStart() {

    return this.entityStart;
  }

  /// @param entityStart the new value of [#getEntityStart()].
  @Deprecated(forRemoval = true)
  public void setEntityStart(int entityStart) {

    this.entityStart = entityStart;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int getEntityEnd() {

    return this.entityEnd;
  }

  /// @param entityEnd the new value of [#getEntityEnd()].
  @Deprecated(forRemoval = true)
  public void setEntityEnd(int entityEnd) {

    this.entityEnd = entityEnd;
  }

  @Deprecated(forRemoval = true)
  @Override
  public int mapEscaped(int codePoint) {

    if (this.escapeMap != null) {
      Integer result = this.escapeMap.get(codePoint);
      if (result != null) {
        return result.intValue();
      }
    }
    return CharScannerSyntax.super.mapEscaped(codePoint);
  }

  /// Adds a custom mapping to [#mapEscaped(int)].
  ///
  /// @param sourceCp the source [code-point][String#codePointAt(int)].
  /// @param targetCp the mapped target [code-point][String#codePointAt(int)].
  @Deprecated(forRemoval = true)
  public void addEscapeMapping(int sourceCp, int targetCp) {

    if (this.escapeMap == null) {
      this.escapeMap = new HashMap<>();
    }
    this.escapeMap.put(sourceCp, targetCp);
  }

}
