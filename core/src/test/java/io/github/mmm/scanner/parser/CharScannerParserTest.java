/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.base.number.NumberType;
import io.github.mmm.scanner.number.CharScannerRadixMode;
import io.github.mmm.scanner.syntax.CharScannerBlockSyntax;
import io.github.mmm.scanner.syntax.CharScannerMapperEscape;

/// Test of [CharScannerParser].
class CharScannerParserTest extends Assertions {

  @Test
  void testIdentifier() {

    // arrange
    CharScannerParser<String> parser = CharScannerParser.ofIdentifier("name", CharFilter.LATIN_LETTER, CharFilter.IDENTIFIER);
    // act
    String identifier = parser.parse("A_b1-c2");
    // assert
    assertThat(identifier).isEqualTo("A_b1-c2");
    assertThat(assertThrows(RuntimeException.class, () -> parser.parse("'..'")))
        .hasMessageContaining("Required at least 1 character(s) ([a-z][A-Z] followed by [a-z][A-Z][0-9]{._-}) but found only 0");
  }

  @Test
  void testNumberLong() {

    // arrange
    CharScannerParser<Long> parser = CharScannerParser.ofNumber(Long.class);
    // act
    Long number = parser.parse("-1234567890123456789");
    // assert
    assertThat(number).isEqualTo(-1234567890123456789L);
  }

  @Test
  void testNumberLongRadix() {

    // arrange
    CharScannerParser<Long> parser = CharScannerParser.ofNumber("long", NumberType.LONG, CharScannerRadixMode.ALL);
    // act
    Long number10 = parser.parse("-1234567890123456789");
    Long number16 = parser.parse("0x123456789aBcDeF");
    Long number08 = parser.parse("07654321076543210");
    Long number02 = parser.parse("0b1010110111010011");
    // assert
    assertThat(number10).isEqualTo(-1234567890123456789L);
    assertThat(number16).isEqualTo(0x123456789ABCDEFL);
    assertThat(number08).isEqualTo(07654321076543210L);
    assertThat(number02).isEqualTo(0b1010110111010011L);
  }

  @Test
  void testNumberInteger() {

    // arrange
    CharScannerParser<Integer> parser = CharScannerParser.ofNumber(Integer.class);
    // act
    Integer number = parser.parse("+123456789");
    // assert
    assertThat(number).isEqualTo(123456789);
  }

  @Test
  void testNumberBigDecimal() {

    // arrange
    String value = "-1.41421356237309504887242096980785696718753769E-100";
    CharScannerParser<BigDecimal> parser = CharScannerParser.ofNumber(BigDecimal.class);
    // act
    BigDecimal number = parser.parse(value);
    // assert
    assertThat(number).isEqualTo(new BigDecimal(value));
  }

  @Test
  void testNumberBigInteger() {

    // arrange
    String value = "141421356237309504887242096980785696718753769";
    CharScannerParser<BigInteger> parser = CharScannerParser.ofNumber(BigInteger.class);
    // act
    BigInteger number = parser.parse(value);
    // assert
    assertThat(number).isEqualTo(new BigInteger(value));
  }

  @Test
  void testNumberDouble() {

    // arrange
    CharScannerParser<Double> parser = CharScannerParser.ofNumber(Double.class);
    // act
    Double number = parser.parse("-1.4142135623730951");
    // assert
    assertThat(number).isEqualTo(-1.4142135623730951D);
  }

  @Test
  void testBlock() {

    // arrange
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.SINGLE_QUOTES;
    // act
    CharScannerParser<String> parser = CharScannerParser.ofBlock("single-quotes", syntax);
    String unquoted = parser.parse("'abc'");
    // assert
    assertThat(unquoted).isEqualTo("abc");
  }

  @Test
  void testBlockQuoteEscape() {

    // arrange
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.SINGLE_QUOTES.withQuoteEscape(true);
    // act
    CharScannerParser<String> parser = CharScannerParser.ofBlock("single-quotes", syntax);
    String unquoted = parser.parse("'a''bc'");
    // assert
    assertThat(unquoted).isEqualTo("a'bc");
  }

  @Test
  void testBlockEscape() {

    // arrange
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.SINGLE_QUOTES.withEscape(CharScannerMapperEscape.getDefault());
    // act
    CharScannerParser<String> parser = CharScannerParser.ofBlock("single-quotes", syntax);
    String unquoted = parser.parse("'a\\n\\\\b\\tc'");
    // assert
    assertThat(unquoted).isEqualTo("a\n\\b\tc");
  }

  @Test
  void testList() {

    // arrange
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.EMPTY.withSeparator(";").withIgnoreFilter(CharFilter.WHITESPACE);
    // act
    CharScannerParser<List<String>> parser = CharScannerParser.ofList("CSV", syntax);
    List<String> values = parser.parse(" one; two ; three");
    // assert
    assertThat(values).containsExactly("one", "two", "three");
  }

  @Test
  void testListParanthesis() {

    // arrange
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.PARANTHESIS.withSeparator(",").withIgnoreFilter(CharFilter.WHITESPACE);
    // act
    CharScannerParser<List<String>> parser = CharScannerParser.ofList("parameters", syntax);
    List<String> values = parser.parse("(one ,two\n,\tthree)");
    // assert
    assertThat(values).containsExactly("one", "two", "three");
  }

  @Test
  void testListWithChoice() {

    // arrange
    CharScannerParser<String> singleQuotesParser = CharScannerParser.ofBlock("single-quotes", CharScannerBlockSyntax.SINGLE_QUOTES);
    CharScannerParser<String> doubleQuotesParser = CharScannerParser.ofBlock("double-quotes", CharScannerBlockSyntax.DOUBLE_QUOTES);
    // act
    CharScannerParser<String> choiceParser = CharScannerParser.ofChoice("quotes", List.of(singleQuotesParser, doubleQuotesParser));
    CharScannerParser<List<String>> listParser = CharScannerParser.ofList("array",
        CharScannerBlockSyntax.SQUARE_BRACKETS.withSeparator(",").withIgnoreFilter(CharFilter.WHITESPACE), choiceParser);
    List<String> values = listParser.parse("['one' ,\"two\"\n, 'three' ]");
    // assert
    assertThat(values).containsExactly("one", "two", "three");
  }

  @SuppressWarnings("unchecked")
  @Test
  void testSequence() {

    // arrange
    CharScannerParser<String> nameParser = CharScannerParser.ofIdentifier("name", CharFilter.LATIN_LETTER, CharFilter.IDENTIFIER);
    CharScannerParser<String> singleQuotesParser = CharScannerParser.ofBlock("single-quotes", CharScannerBlockSyntax.SINGLE_QUOTES);
    CharScannerParser<String> doubleQuotesParser = CharScannerParser.ofBlock("double-quotes", CharScannerBlockSyntax.DOUBLE_QUOTES);
    // act
    CharScannerParser<String> choiceParser = CharScannerParser.ofChoice("quotes", List.of(singleQuotesParser, doubleQuotesParser));
    CharScannerParser<List<String>> listParser = CharScannerParser.ofList("array",
        CharScannerBlockSyntax.PARANTHESIS.withSeparator(",").withIgnoreFilter(CharFilter.WHITESPACE).withSeparatorLazy(true), choiceParser);
    CharScannerParserIgnore ignore = CharScannerParser.ofIgnoreWhitespaces();
    CharScannerSequneceFactory<Function, Object> factory = children -> new Function((String) children.get(0), (List<String>) children.get(1));
    CharScannerParser<Function> sequenceParser = CharScannerParser.ofSequence("function", List.of(nameParser, listParser), ignore, factory);
    Function function = sequenceParser.parse("add ('one' ,\"two\"\n, 'three' ) ");
    // assert
    assertThat(function.name()).isEqualTo("add");
    assertThat(function.args()).containsExactly("one", "two", "three");
  }

  private record Function(String name, List<String> args) {
  }

}
