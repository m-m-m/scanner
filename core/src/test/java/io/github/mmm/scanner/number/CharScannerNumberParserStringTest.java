package io.github.mmm.scanner.number;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.TimeUnit;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import io.github.mmm.scanner.CharSequenceScanner;

/// Test of [CharScannerNumberParserString].
@Timeout(value = 10, unit = TimeUnit.SECONDS, threadMode = ThreadMode.SEPARATE_THREAD)
class CharScannerNumberParserStringTest extends Assertions {

  private static CharScannerNumberParserString parse(String number, CharScannerNumberParserString parser, String rest) {

    try (CharSequenceScanner scanner = new CharSequenceScanner(number)) {
      scanner.readNumber(parser);
      assertThat(scanner.read(Integer.MAX_VALUE)).as(number).isEqualTo(rest);
      return parser;
    }
  }

  private static CharScannerNumberParserString parse(String number, CharScannerRadixHandler radixMode,
      boolean acceptDecimal, boolean addRadix, String rest) {

    return parse(number, new CharScannerNumberParserString(radixMode, acceptDecimal, addRadix), rest);
  }

  /// @param number the integer number to parse.
  @ParameterizedTest
  @ValueSource(strings = { "0", "-0", "+1", "-1", "123456789012345678901234567890",
  "-98765432109876543210987654321098765432109876543210" })
  void testBigInteger(String number) {

    CharScannerNumberParserString parser = parse(number, CharScannerRadixMode.ONLY_10, false, false, "");
    assertThat(parser.asString()).isEqualTo(number);
    assertThat(parser.asBigInteger()).isEqualTo(new BigInteger(number));
  }

  /// @param number the integer number to parse with radix prefix.
  /// @param expected the expected [String] value (without radix as `addRadix` is `false`).
  /// @param radix the expected radix.
  @ParameterizedTest
  @CsvSource(value = { "-0x1234567890ABCDEF1234567890abcdef, -1234567890ABCDEF1234567890abcdef, 16", //
  "0b101010, 101010, 2", //
  "0777, 777, 8", //
  "0XfF, fF, 16" })
  void testBigIntegerWithRadix(String number, String expected, int radix) {

    CharScannerNumberParserString parser = parse(number, CharScannerRadixMode.ALL, false, false, "");
    assertThat(parser.asString()).isEqualTo(expected);
    assertThat(parser.asBigInteger()).isEqualTo(new BigInteger(expected, radix));
  }

  /// @param number the integer number to parse with radix prefix that shall be preserved.
  @ParameterizedTest
  @ValueSource(strings = { "-0x1F", "0B101", "0777", "+0XaB" })
  void testAddRadix(String number) {

    assertThat(parse(number, CharScannerRadixMode.ALL, false, true, "").asString()).isEqualTo(number);
  }

  /// @param number the decimal number to parse.
  @ParameterizedTest
  @ValueSource(strings = { "0.0", "-0.0", "1.5", "+1.5", "-123.456e-7", "1E+10", "0.000000000000000000000000000001",
  "98765432109876543210.98765432109876543210", ".5", "5.", "1e0", "00012.34000" })
  void testBigDecimal(String number) {

    CharScannerNumberParserString parser = parse(number, CharScannerRadixMode.ONLY_10, true, false, "");
    assertThat(parser.asString()).isEqualTo(number);
    assertThat(parser.asBigDecimal()).isEqualTo(new BigDecimal(number));
    assertThat(parser.asDouble()).isEqualTo(Double.valueOf(number));
    assertThat(parser.asFloat()).isEqualTo(Float.valueOf(number));
  }

  /// @param number the decimal number to parse with decimals not accepted.
  /// @param expected the expected [String] value.
  /// @param rest the expected remaining characters not consumed by the scanner.
  @ParameterizedTest
  @CsvSource(value = { "123.45, 123, .45", //
  "123e45, 123, e45", //
  "123E-4, 123, E-4" })
  void testDecimalNotAccepted(String number, String expected, String rest) {

    assertThat(parse(number, CharScannerRadixMode.ONLY_10, false, false, rest).asString()).isEqualTo(expected);
  }

  /// @param number the hexadecimal floating point number to parse.
  @ParameterizedTest
  @ValueSource(strings = { "0xAB.CDP+1", "-0x1.8p-3", "0x1p0" })
  void testHexDecimal(String number) {

    CharScannerNumberParserString parser = parse(number, CharScannerRadixMode.ALL, true, true, "");
    assertThat(parser.asString()).isEqualTo(number);
    assertThat(parser.asDouble()).isEqualTo(Double.valueOf(number));
  }

  /// @param number the decimal number with delimiters to parse.
  /// @param expected the expected [BigDecimal] value as [String].
  @ParameterizedTest
  @CsvSource(value = { "1_000, 1000", //
  "1_000.000_1, 1000.0001", //
  "1_000.000_1e1_0, 1000.0001e10", //
  "1_0e5, 10e5", //
  "-1_2_3, -123" })
  void testDelimiters(String number, String expected) {

    CharScannerNumberParserString parser = new CharScannerNumberParserString(CharScannerRadixMode.ONLY_10, true, false,
        "_", false);
    parse(number, parser, "");
    assertThat(parser.asString()).isEqualTo(expected);
    assertThat(parser.asBigDecimal()).isEqualTo(new BigDecimal(expected));
  }

  @Test
  void testDelimiterNotAccepted() {

    CharScannerNumberParserString parser = parse("1_000", CharScannerRadixMode.ONLY_10, true, false, "_000");
    assertThat(parser.asBigDecimal()).isEqualTo(BigDecimal.ONE);
  }

  /// @param number the special number to parse.
  @ParameterizedTest
  @ValueSource(strings = { "NaN", "Infinity", "-Infinity", "+Infinity" })
  void testSpecials(String number) {

    CharScannerNumberParserString parser = new CharScannerNumberParserString(CharScannerRadixMode.ONLY_10, true, false,
        "", true);
    parse(number, parser, "");
    assertThat(parser.asString()).isEqualTo(number);
    assertThat(parser.asDouble()).isEqualTo(Double.valueOf(number));
  }

  /// @param number the special number to parse when specials are not supported.
  @ParameterizedTest
  @ValueSource(strings = { "NaN", "Infinity" })
  void testSpecialsNotSupported(String number) {

    assertThat(parse(number, CharScannerRadixMode.ONLY_10, true, false, number).asString()).isNull();
  }

  /// @param number the input without any number.
  @ParameterizedTest
  @ValueSource(strings = { "", "abc", "x1", "-", "+a" })
  void testEmpty(String number) {

    CharScannerNumberParserString parser = parse(number, CharScannerRadixMode.ONLY_10, true, false, number);
    assertThat(parser.asString()).isNull();
    assertThat(parser.asBigDecimal()).isNull();
    assertThat(parser.asBigInteger()).isNull();
    assertThat(parser.asDouble()).isNull();
    assertThat(parser.asFloat()).isNull();
  }

  /// @param number the number followed by other characters.
  /// @param expected the expected [String] value.
  /// @param rest the expected remaining characters not consumed by the scanner.
  @ParameterizedTest
  @CsvSource(value = { "-12.5e3xyz, -12.5e3, xyz", //
  "'42;', 42, ;" })
  void testStopsAtNonDigit(String number, String expected, String rest) {

    CharScannerNumberParserString parser = parse(number, CharScannerRadixMode.ONLY_10, true, false, rest);
    assertThat(parser.asString()).isEqualTo(expected);
  }

  @Test
  void testMultipleDots() {

    CharScannerNumberParserString parser = parse("1.5.3", CharScannerRadixMode.ONLY_10, true, false, "");
    assertThat(parser.asString()).isEqualTo("1.5.3");
    assertThatThrownBy(parser::asBigDecimal).isInstanceOf(NumberFormatException.class);
  }

}
