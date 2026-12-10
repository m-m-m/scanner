package io.github.mmm.scanner.number;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import io.github.mmm.base.number.NumberType;
import io.github.mmm.scanner.CharSequenceScanner;

/// Test of [CharScannerNumberParserInteger].
@Timeout(value = 10, unit = TimeUnit.SECONDS, threadMode = ThreadMode.SEPARATE_THREAD)
class CharScannerNumberParserIntegerTest extends Assertions {

  private static <N extends Number> CharScannerNumberParserInteger<N> parse(String number, NumberType<N> type,
      CharScannerRadixHandler radixMode, String delimiters, String rest) {

    CharScannerNumberParserInteger<N> parser = new CharScannerNumberParserInteger<>(radixMode, type, delimiters);
    try (CharSequenceScanner scanner = new CharSequenceScanner(number)) {
      scanner.readNumber(parser);
      assertThat(scanner.read(Integer.MAX_VALUE)).as(number).isEqualTo(rest);
      return parser;
    }
  }

  private static <N extends Number> CharScannerNumberParserInteger<N> parse(String number, NumberType<N> type,
      CharScannerRadixHandler radixMode, String rest) {

    return parse(number, type, radixMode, "", rest);
  }

  private static Long parseLong(String number) {

    return parse(number, NumberType.LONG, CharScannerRadixMode.ONLY_10, "").asLong();
  }

  private static Integer parseInteger(String number) {

    return parse(number, NumberType.INTEGER, CharScannerRadixMode.ONLY_10, "").asInteger();
  }

  private static CharScannerRadixMode radixMode(String mode) {

    return CharScannerRadixMode.valueOf(mode);
  }

  /// @param number the number to parse as [Long] - result must match [Long#parseLong(String)].
  @ParameterizedTest
  @ValueSource(strings = { "0", "+0", "-0", "1", "+1", "-1", "42", "-42", "000123", "-000123", "9223372036854775807",
  "+9223372036854775807", "-9223372036854775808", "9223372036854775808", "-9223372036854775809", "99999999999999999999",
  "-99999999999999999999", "0009223372036854775808" })
  void testLong(String number) {

    Long expected = null;
    NumberFormatException expectedError = null;
    try {
      expected = Long.valueOf(Long.parseLong(number));
    } catch (NumberFormatException e) {
      expectedError = e;
    }
    if (expectedError == null) {
      assertThat(parseLong(number)).isEqualTo(expected);
    } else {
      assertThatThrownBy(() -> parseLong(number)).isInstanceOf(NumberFormatException.class)
          .hasMessage(expectedError.getMessage());
    }
  }

  /// @param number the number to parse as [Integer] - result must match [Integer#parseInt(String)].
  @ParameterizedTest
  @ValueSource(strings = { "0", "-0", "+1", "-1", "2147483647", "-2147483648", "2147483648", "-2147483649",
  "9223372036854775807", "123456789012" })
  void testInteger(String number) {

    Integer expected = null;
    NumberFormatException expectedError = null;
    try {
      expected = Integer.valueOf(Integer.parseInt(number));
    } catch (NumberFormatException e) {
      expectedError = e;
    }
    if (expectedError == null) {
      assertThat(parseInteger(number)).isEqualTo(expected);
    } else {
      assertThatThrownBy(() -> parseInteger(number)).isInstanceOf(NumberFormatException.class)
          .hasMessage(expectedError.getMessage());
    }
  }

  /// @param number the number to parse as [Short].
  @ParameterizedTest
  @ValueSource(strings = { "0", "-1", "32767", "-32768" })
  void testShort(String number) {

    assertThat(parse(number, NumberType.SHORT, CharScannerRadixMode.ONLY_10, "").asNumber())
        .isEqualTo(Short.valueOf(number));
  }

  /// @param number the number to parse as [Byte].
  @ParameterizedTest
  @ValueSource(strings = { "0", "-1", "127", "-128" })
  void testByte(String number) {

    assertThat(parse(number, NumberType.BYTE, CharScannerRadixMode.ONLY_10, "").asNumber())
        .isEqualTo(Byte.valueOf(number));
  }

  /// @param number the number exceeding the range of [Short] or [Byte].
  @ParameterizedTest
  @ValueSource(strings = { "32768", "-32769", "128", "-129" })
  void testShortAndByteOverflow(String number) {

    NumberType<?> type = (number.length() > 4) ? NumberType.SHORT : NumberType.BYTE;
    assertThatThrownBy(() -> parse(number, type, CharScannerRadixMode.ONLY_10, "").asNumber())
        .isInstanceOf(NumberFormatException.class).hasMessage("For input string: \"" + number + "\"");
  }

  /// @param number the number to parse as [Long].
  /// @param mode the [CharScannerRadixMode].
  /// @param expected the expected result.
  /// @param rest the expected remaining characters not consumed by the scanner.
  @ParameterizedTest
  @CsvSource(value = { "0x7fffffffffffffff, ALL, 9223372036854775807, ''",
  "-0x8000000000000000, ALL, -9223372036854775808, ''", //
  "0XFF, ALL, 255, ''", //
  "0xFf, ALL, 255, ''", //
  "0b1111011, ALL, 123, ''", //
  "-0B1111011, ALL, -123, ''", //
  "0173, ALL, 123, ''", //
  "0173, NO_OCTAL, 173, ''", //
  "0x1F, NO_OCTAL, 31, ''", //
  "0x1F, ONLY_10, 0, x1F", //
  "0b11, ONLY_10, 0, b11" })
  void testRadix(String number, String mode, long expected, String rest) {

    assertThat(parse(number, NumberType.LONG, radixMode(mode), rest).asLong()).isEqualTo(expected);
  }

  /// @param number the invalid number to parse as [Long].
  /// @param message the expected message of the [NumberFormatException].
  @ParameterizedTest
  @CsvSource(value = { "0b102; For input string: \"0b102\" under radix 2",
  "0789; For input string: \"0789\" under radix 8",
  "0x8000000000000000; For input string: \"0x8000000000000000\" under radix 16",
  "-0XFFFFFFFFFFFFFFFFF; For input string: \"-0XFFFFFFFFFFFFFFFFF\" under radix 16" }, delimiter = ';', quoteCharacter = '\'')
  void testRadixErrors(String number, String message) {

    assertThatThrownBy(() -> parse(number, NumberType.LONG, CharScannerRadixMode.ALL, "").asLong())
        .isInstanceOf(NumberFormatException.class).hasMessage(message);
  }

  /// @param number the number to parse as [Long].
  /// @param delimiters the accepted delimiters.
  /// @param expected the expected result.
  /// @param rest the expected remaining characters not consumed by the scanner.
  @ParameterizedTest
  @CsvSource(value = { "1_000_000, _, 1000000, ''", //
  "0xFF_FF, _, 65535, ''", //
  "1_000, '', 1, _000" })
  void testDelimiter(String number, String delimiters, long expected, String rest) {

    assertThat(parse(number, NumberType.LONG, CharScannerRadixMode.ALL, delimiters, rest).asLong()).isEqualTo(expected);
  }

  /// @param number the number to parse as [Integer].
  /// @param expected the expected result.
  /// @param rest the expected remaining characters not consumed by the scanner.
  @ParameterizedTest
  @CsvSource(value = { "123abc, 123, abc", //
  "'-42;', -42, ;", //
  "12.5, 12, .5", //
  "12e5, 12, e5", //
  "12E+5, 12, E+5" })
  void testStopsAtNonDigit(String number, int expected, String rest) {

    assertThat(parse(number, NumberType.INTEGER, CharScannerRadixMode.ONLY_10, rest).asInteger()).isEqualTo(expected);
  }

  /// @param number the input without any number.
  @ParameterizedTest
  @ValueSource(strings = { "", "abc", "-", "+x", "NaN", "Infinity", "-Infinity", ".5" })
  void testEmpty(String number) {

    assertThat(parse(number, NumberType.INTEGER, CharScannerRadixMode.ONLY_10, number).asInteger()).isNull();
  }

  @Test
  void testAsDoubleAndToString() {

    CharScannerNumberParserInteger<Long> parser = parse("-9223372036854775808", NumberType.LONG,
        CharScannerRadixMode.ONLY_10, "");
    assertThat(parser.asDouble()).isEqualTo(-9223372036854775808.0);
    assertThat(parser).hasToString("-9223372036854775808");
    assertThat(parse("42", NumberType.LONG, CharScannerRadixMode.ONLY_10, "")).hasToString("42");
    assertThat(parse("9223372036854775808", NumberType.LONG, CharScannerRadixMode.ONLY_10, ""))
        .hasToString("For input string: \"9223372036854775808\"");
  }

  @Test
  void testDecimalTypeRejected() {

    assertThatThrownBy(() -> new CharScannerNumberParserInteger<>(CharScannerRadixMode.ALL, NumberType.DOUBLE))
        .isInstanceOf(IllegalArgumentException.class);
  }

  /// Random values in decimal, hex and binary notation compared to the JDK.
  @Test
  void testRandom() {

    Random random = new Random(4711);
    for (int i = 0; i < 20_000; i++) {
      long l = random.nextLong() >> random.nextInt(64);
      String decimal = Long.toString(l);
      assertThat(parseLong(decimal)).as(decimal).isEqualTo(l);
      int n = random.nextInt() >> random.nextInt(32);
      assertThat(parseInteger(Integer.toString(n))).as(Integer.toString(n)).isEqualTo(n);
      String hex = Long.toString(l, 16);
      String hexLiteral = (l < 0) ? "-0x" + hex.substring(1) : "0x" + hex;
      assertThat(parse(hexLiteral, NumberType.LONG, CharScannerRadixMode.ALL, "").asLong()).as(hexLiteral).isEqualTo(l);
      String binary = Integer.toString(n, 2);
      String binaryLiteral = (n < 0) ? "-0b" + binary.substring(1) : "0b" + binary;
      assertThat(parse(binaryLiteral, NumberType.INTEGER, CharScannerRadixMode.ALL, "").asInteger()).as(binaryLiteral)
          .isEqualTo(n);
    }
  }

}
