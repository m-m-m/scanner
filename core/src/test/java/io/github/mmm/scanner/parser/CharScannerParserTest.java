/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.StringReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.base.number.NumberType;
import io.github.mmm.base.text.CaseConversion;
import io.github.mmm.scanner.number.CharScannerRadixMode;
import io.github.mmm.scanner.syntax.CharScannerBlockSyntax;
import io.github.mmm.scanner.syntax.CharScannerIgnoreMode;
import io.github.mmm.scanner.syntax.CharScannerIgnoreSyntax;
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
    CharScannerParserIgnore ignoreParser = CharScannerParser.ofIgnoreWhitespaces();
    CharScannerIgnoreSyntax ignoreSyntax = CharScannerIgnoreSyntax.ofAll(ignoreParser);
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.EMPTY.withSeparator(";").withIgnore(ignoreSyntax);
    // act
    CharScannerParser<List<String>> parser = CharScannerParser.ofList("CSV", syntax);
    List<String> values = parser.parse(" one; two ; three");
    // assert
    assertThat(values).containsExactly("one", "two", "three");
  }

  @Test
  void testListParanthesis() {

    // arrange
    CharScannerParserIgnore ignoreParser = CharScannerParser.ofIgnoreWhitespaces();
    CharScannerIgnoreSyntax ignoreSyntax = CharScannerIgnoreSyntax.ofAll(ignoreParser);
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.PARANTHESIS.withSeparator(",").withIgnore(ignoreSyntax);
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
    CharScannerParserIgnore ignoreParser = CharScannerParser.ofIgnoreWhitespaces();
    CharScannerIgnoreSyntax ignoreSyntax = CharScannerIgnoreSyntax.ofAll(ignoreParser);
    CharScannerParser<List<String>> listParser = CharScannerParser.ofList("array",
        CharScannerBlockSyntax.SQUARE_BRACKETS.withSeparator(",").withIgnore(ignoreSyntax), choiceParser);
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
    CharScannerParserIgnore ignoreParser = CharScannerParser.ofIgnoreWhitespaces();
    CharScannerIgnoreSyntax ignoreSyntax = CharScannerIgnoreSyntax.ofAll(ignoreParser);
    CharScannerParser<List<String>> listParser = CharScannerParser.ofList("array",
        CharScannerBlockSyntax.PARANTHESIS.withSeparator(",").withIgnore(ignoreSyntax).withSeparatorLazy(true), choiceParser);
    CharScannerSequneceFactory<Function, Object, Object> factory = (args, _) -> new Function((String) args.get(0), (List<String>) args.get(1));
    CharScannerParser<Function> sequenceParser = CharScannerParser.ofSequence("function", List.of(nameParser, listParser), ignoreSyntax, factory);
    Function function = sequenceParser.parse("add ('one' ,\"two\"\n, 'three' ) ");
    // assert
    assertThat(function.name()).isEqualTo("add");
    assertThat(function.args()).containsExactly("one", "two", "three");
  }

  private record Function(String name, List<String> args) {
  }

  @Test
  void testIdentifierEmpty() {

    // arrange
    CharScannerParser<String> parser = CharScannerParser.ofIdentifier("name", CharFilter.LATIN_LETTER, CharFilter.IDENTIFIER);
    // act & assert
    assertThat(assertThrows(RuntimeException.class, () -> parser.parse("")))
        .hasMessageContaining("Required at least 1 character(s) ([a-z][A-Z] followed by [a-z][A-Z][0-9]{._-}) but found only 0");
  }

  @Test
  void testIdentifierInvalidStart() {

    // arrange
    CharScannerParser<String> parser = CharScannerParser.ofIdentifier("name", CharFilter.LATIN_LETTER, CharFilter.IDENTIFIER);
    // act & assert
    assertThat(assertThrows(RuntimeException.class, () -> parser.parse("123invalid")))
        .hasMessageContaining("Required at least 1 character(s) ([a-z][A-Z] followed by [a-z][A-Z][0-9]{._-}) but found only 0");
  }

  @Test
  void testNumberIntegerInvalid() {

    // arrange
    CharScannerParser<Integer> parser = CharScannerParser.ofNumber(Integer.class);
    // act & assert
    assertThat(assertThrows(RuntimeException.class, () -> parser.parse("not-a-number")))
        .hasMessageContaining("not parsed to the end");
  }

  @Test
  void testNumberDoubleInvalid() {

    // arrange
    CharScannerParser<Double> parser = CharScannerParser.ofNumber(Double.class);
    // act & assert
    assertThat(assertThrows(RuntimeException.class, () -> parser.parse("not-a-double")))
        .hasMessageContaining("not parsed to the end");
  }

  @Test
  void testNumberLongOverflow() {

    // arrange
    CharScannerParser<Long> parser = CharScannerParser.ofNumber(Long.class);
    // act & assert
    assertThat(assertThrows(RuntimeException.class, () -> parser.parse("999999999999999999999999999999999999999")))
        .hasMessageContaining("For input string");
  }

  @Test
  void testBlockDoubleQuotes() {

    // arrange
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.DOUBLE_QUOTES;
    // act
    CharScannerParser<String> parser = CharScannerParser.ofBlock("double-quotes", syntax);
    String unquoted = parser.parse("\"abc\"");
    // assert
    assertThat(unquoted).isEqualTo("abc");
  }

  @Test
  void testBlockCurlyBraces() {

    // arrange
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.CURLY_BRACES;
    // act
    CharScannerParser<String> parser = CharScannerParser.ofBlock("curly-braces", syntax);
    String unquoted = parser.parse("{content}");
    // assert
    assertThat(unquoted).isEqualTo("content");
  }

  @Test
  void testBlockSquareBrackets() {

    // arrange
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.SQUARE_BRACKETS;
    // act
    CharScannerParser<String> parser = CharScannerParser.ofBlock("square-brackets", syntax);
    String unquoted = parser.parse("[content]");
    // assert
    assertThat(unquoted).isEqualTo("content");
  }

  @Test
  void testBlockEmpty() {

    // arrange & act & assert
    assertThat(assertThrows(IllegalArgumentException.class,
        () -> CharScannerParser.ofBlock("empty", CharScannerBlockSyntax.EMPTY)))
        .hasMessageContaining("Start and end required");
  }

  @Test
  void testBlockWithCustomEscape() {

    // arrange
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.DOUBLE_QUOTES.withEscape(CharScannerMapperEscape.getDefault());
    // act
    CharScannerParser<String> parser = CharScannerParser.ofBlock("custom-escape", syntax);
    String unquoted = parser.parse("\"Hello \\n World\"");
    // assert
    assertThat(unquoted).isEqualTo("Hello \n World");
  }

  @Test
  void testListEmpty() {

    // arrange
    CharScannerParserIgnore ignoreParser = CharScannerParser.ofIgnoreWhitespaces();
    CharScannerIgnoreSyntax ignoreSyntax = CharScannerIgnoreSyntax.ofAll(ignoreParser);
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.SQUARE_BRACKETS.withSeparator(",").withIgnore(ignoreSyntax);
    // act
    CharScannerParser<List<String>> parser = CharScannerParser.ofList("empty-array", syntax);
    List<String> values = parser.parse("[]");
    // assert
    assertThat(values).isEmpty();
  }

  @Test
  void testListSingleElement() {

    // arrange
    CharScannerParserIgnore ignoreParser = CharScannerParser.ofIgnoreWhitespaces();
    CharScannerIgnoreSyntax ignoreSyntax = CharScannerIgnoreSyntax.ofAll(ignoreParser);
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.SQUARE_BRACKETS.withSeparator(",").withIgnore(ignoreSyntax);
    // act
    CharScannerParser<List<String>> parser = CharScannerParser.ofList("single-element", syntax);
    List<String> values = parser.parse("[element]");
    // assert
    assertThat(values).containsExactly("element");
  }

  @Test
  void testListTrailingSeparator() {

    // arrange
    CharScannerParserIgnore ignoreParser = CharScannerParser.ofIgnoreWhitespaces();
    CharScannerIgnoreSyntax ignoreSyntax = CharScannerIgnoreSyntax.ofAll(ignoreParser);
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.SQUARE_BRACKETS.withSeparator(",").withIgnore(ignoreSyntax).withSeparatorLazy(true);
    // act
    CharScannerParser<List<String>> parser = CharScannerParser.ofList("trailing-separator", syntax);
    List<String> values = parser.parse("[one, two, ]");
    // assert
    assertThat(values).containsExactly("one", "two");
  }

  @Test
  void testChoiceNoMatch() {

    // arrange
    CharScannerParser<String> singleQuotesParser = CharScannerParser.ofBlock("single-quotes", CharScannerBlockSyntax.SINGLE_QUOTES);
    CharScannerParser<String> doubleQuotesParser = CharScannerParser.ofBlock("double-quotes", CharScannerBlockSyntax.DOUBLE_QUOTES);
    // act
    CharScannerParser<String> choiceParser = CharScannerParser.ofChoice("quotes", List.of(singleQuotesParser, doubleQuotesParser));
    // assert
    assertThat(choiceParser.parse("'matched'")).isEqualTo("matched");
    assertThat(choiceParser.parse("\"matched\"")).isEqualTo("matched");
    assertThat(assertThrows(RuntimeException.class, () -> choiceParser.parse("unmatched")))
        .hasMessageContaining("not parsed to the end");
  }

  @Test
  void testFlagPresent() {

    // arrange
    CharScannerParser<Boolean> flagParser = CharScannerParser.ofFlag("test");
    // act
    Boolean result = flagParser.parse("test");
    // assert
    assertThat(result).isTrue();
  }

  @Test
  void testFlagAbsent() {

    // arrange
    CharScannerParser<Boolean> flagParser = CharScannerParser.ofFlag("test");
    // act & assert
    assertThat(assertThrows(RuntimeException.class, () -> flagParser.parse("other")))
        .hasMessageContaining("not parsed to the end");
  }

  @Test
  void testIgnoreWhitespaces() {

    // arrange
    CharScannerParserIgnore ignoreParser = CharScannerParser.ofIgnoreWhitespaces();
    // act & assert
    assertThat(ignoreParser.isIgnore()).isTrue();
    assertThat(ignoreParser.getName()).isEqualTo("whitespace");
  }

  @Test
  void testIgnoreCustom() {

    // arrange
    CharScannerParserIgnore ignoreParser = CharScannerParser.ofIgnore("custom", CharFilter.of(c -> c == '-', "dash"));
    // act & assert
    assertThat(ignoreParser.isIgnore()).isTrue();
    assertThat(ignoreParser.getName()).isEqualTo("custom");
  }

  @Test
  void testRequiredParserSuccess() {

    // arrange
    CharScannerParser<String> identifierParser = CharScannerParser.ofIdentifier();
    CharScannerParser<String> requiredParser = CharScannerParser.ofRequired(identifierParser);
    // act
    String result = requiredParser.parse("valid_identifier");
    // assert
    assertThat(result).isEqualTo("valid_identifier");
  }

  @Test
  void testRequiredParserFailure() {

    // arrange
    CharScannerParser<String> identifierParser = CharScannerParser.ofIdentifier();
    CharScannerParser<String> requiredParser = CharScannerParser.ofRequired(identifierParser);
    // act & assert
    assertThat(assertThrows(RuntimeException.class, () -> requiredParser.parse("")))
        .hasMessageContaining("Required at least 1 character(s)");
  }

  @Test
  void testSequenceWithFlag() {

    // arrange
    CharScannerParser<String> nameParser = CharScannerParser.ofIdentifier("name", CharFilter.LATIN_LETTER, CharFilter.IDENTIFIER);
    CharScannerParser<Boolean> flagParser = CharScannerParser.ofFlag("optional");
    CharScannerParserIgnore ignoreParser = CharScannerParser.ofIgnoreWhitespaces();
    CharScannerIgnoreSyntax ignoreSyntax = CharScannerIgnoreSyntax.ofAll(ignoreParser);

    // act
    CharScannerSequneceFactory<FunctionWithFlag, Object, Object> factory = (args, _) -> {
      String name = (String) args.get(0);
      Boolean flag = (Boolean) args.get(1);
      return new FunctionWithFlag(name, flag != null);
    };
    CharScannerParser<FunctionWithFlag> sequenceParser = CharScannerParser.ofSequence("function-with-flag", List.of(nameParser, flagParser), ignoreSyntax,
        factory);

    FunctionWithFlag function1 = sequenceParser.parse("test optional");
    FunctionWithFlag function2 = sequenceParser.parse("test");

    // assert
    assertThat(function1.name()).isEqualTo("test");
    assertThat(function1.hasFlag()).isTrue();
    assertThat(function2.name()).isEqualTo("test");
    assertThat(function2.hasFlag()).isFalse();
  }

  @Test
  void testChoiceKeyword() {

    // arrange
    CharScannerParser<String> parser1 = CharScannerParser.ofBlock("value1", CharScannerBlockSyntax.DOUBLE_QUOTES);
    CharScannerParser<String> parser2 = CharScannerParser.ofBlock("value2", CharScannerBlockSyntax.SQUARE_BRACKETS);
    Map<String, CharScannerParser<? extends String>> choices = Map.of("key1", parser1, "key2", parser2);

    // act
    CharScannerParser<String> choiceParser = CharScannerParser.ofChoiceKeyword("keywords", choices);
    String result1 = choiceParser.parse("key1\"value1\"");
    String result2 = choiceParser.parse("key2[value2]");

    // assert
    assertThat(result1).isEqualTo("value1");
    assertThat(result2).isEqualTo("value2");
  }

  @Test
  void testEnumAndOptions() {

    // arrange
    CharScannerParser<TestMode> enumParser = CharScannerParser.ofEnum(TestMode.class, true);
    CharScannerParser<String> optionsParser = CharScannerParser.ofOptions(String.class, true,
        Map.of("yes", "enabled", "no", "disabled"));

    // act & assert
    assertThat(enumParser.parse("active")).isEqualTo(TestMode.ACTIVE);
    assertThat(enumParser.parse("OFF")).isEqualTo(TestMode.OFF);
    assertThat(assertThrows(RuntimeException.class, () -> enumParser.parse("unknown")))
        .hasMessageContaining("not parsed to the end");
    assertThat(optionsParser.parse("YES")).isEqualTo("enabled");
    assertThat(optionsParser.parse("NO")).isEqualTo("disabled");
  }

  @Test
  void testChoiceKeywordCaseAndWhitespace() {

    // arrange
    CharScannerIgnoreSyntax ignoreSyntax = CharScannerIgnoreSyntax.ofAll(CharScannerIgnoreMode.OPTIONAL,
        CharScannerParser.ofIgnoreWhitespaces());
    CharScannerParser<Integer> child = CharScannerParser.ofNumber(Integer.class);
    CharScannerParser<Integer> choiceParser = CharScannerParser.ofChoiceKeyword("choice", Map.of("key", child),
        CharScannerParser.ofIdentifier(), CaseConversion.LOWER_CASE,
        CharScannerParser.ofIgnoreWhitespaces(), ignoreSyntax.infix());

    // act & assert
    assertThat(choiceParser.parse("KEY   42")).isEqualTo(42);
  }

  @Test
  void testChoiceKeywordUnexpectedKeyword() {

    // arrange
    CharScannerParser<String> child = CharScannerParser.ofBlock("payload", CharScannerBlockSyntax.DOUBLE_QUOTES);
    CharScannerParser<String> choiceParser = CharScannerParser.ofChoiceKeyword("choice", Map.of("known", child));

    // act & assert
    assertThat(assertThrows(RuntimeException.class, () -> choiceParser.parse("unknown")))
        .hasMessageContaining("Unexpected keyword 'unknown'");
  }

  @Test
  void testListMinimumAndMaximum() {

    // arrange
    CharScannerIgnoreSyntax ignoreSyntax = CharScannerIgnoreSyntax.ofAll(CharScannerParser.ofIgnoreWhitespaces());
    CharScannerBlockSyntax syntax = CharScannerBlockSyntax.SQUARE_BRACKETS.withSeparator(",").withIgnore(ignoreSyntax);
    CharScannerParser<Integer> integerParser = CharScannerParser.ofNumber(Integer.class);

    // act
    CharScannerParser<List<Integer>> exactTwo = CharScannerParser.ofList("pair", syntax, integerParser, 2, 2);

    // assert
    assertThat(exactTwo.parse("[1, 2]")).containsExactly(1, 2);
    assertThat(assertThrows(RuntimeException.class, () -> exactTwo.parse("[1]"))).hasMessageContaining("Range");
    assertThat(assertThrows(RuntimeException.class, () -> exactTwo.parse("[1, 2, 3]"))).hasMessageContaining("Range");
  }

  @Test
  void testIgnoreChoice() {

    // arrange
    CharScannerParserIgnore choice = CharScannerParser.ofIgnoreChoice("ignored",
        List.of(CharScannerParser.ofIgnore("dash", CharFilter.of(c -> c == '-', "dash")), CharScannerParser.ofIgnoreWhitespaces()));

    // act & assert
    assertThat(choice.isIgnore()).isTrue();
    assertThat(choice.getName()).isEqualTo("ignored");
  }

  @Test
  void testRequiredParserIdempotentAndFlagCaseInsensitive() {

    // arrange
    CharScannerParser<String> identifierParser = CharScannerParser.ofIdentifier();
    CharScannerParser<String> requiredParser = CharScannerParser.ofRequired(identifierParser);

    // act & assert
    assertThat(CharScannerParser.ofRequired(requiredParser)).isSameAs(requiredParser);
    assertThat(CharScannerParser.ofFlag("enable", true).parse("ENABLE")).isTrue();
    assertThat(CharScannerParser.ofKeyword("key", true).parse("KEY")).isEqualTo("key");
  }

  private enum TestMode {
    ACTIVE, OFF
  }

  private record FunctionWithFlag(String name, boolean hasFlag) {
  }

}
