package io.github.mmm.scanner.number;

import java.math.BigDecimal;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import io.github.mmm.base.number.NumberType;
import io.github.mmm.scanner.CharSequenceScanner;

/// Test of [CharScannerNumberParserFloatingPoint] comparing against [Double#parseDouble(String)] and
/// [Float#parseFloat(String)].
@Timeout(value = 30, unit = TimeUnit.SECONDS, threadMode = ThreadMode.SEPARATE_THREAD)
class CharScannerNumberParserFloatingPointTest extends Assertions {

  @Test
  void testPowersOfFiveTable() {

    long[] table = CharScannerNumberParserFloatingPoint.PowersOfFive.TABLE;
    // well-known reference values from the fast_float table
    assertThat(table[0]).isEqualTo(0xeef453d6923bd65aL); // 5^-342
    assertThat(table[1]).isEqualTo(0x113faa2906a13b3fL);
    int one = 2 * 342; // 5^0
    assertThat(table[one]).isEqualTo(0x8000000000000000L);
    assertThat(table[one + 1]).isEqualTo(0L);
    assertThat(table[one - 2]).isEqualTo(0xccccccccccccccccL); // 5^-1
    assertThat(table[one - 1]).isEqualTo(0xcccccccccccccccdL);
    assertThat(table[one + 2]).isEqualTo(0xa000000000000000L); // 5^1
  }

  /// @param number the decimal number to parse (also tested with explicit sign).
  @ParameterizedTest
  @ValueSource(strings = { "0", "-0", "0.0", "-0.000e10", "1", "-1", "0.1", "0.2", "0.3", "1.7976931348623157e308",
  "1.7976931348623158e308", "1.7976931348623159e308", "1.8e308", "-1.7976931348623157E308", "2.2250738585072014E-308",
  "2.2250738585072011e-308", "2.2250738585072012e-308", "2.2250738585072013e-308", "4.9e-324",
  "4.9406564584124654e-324", "2.4703282292062327e-324", "2.4703282292062328e-324", "2.47032822920623272088e-324",
  "2.4703282292062327208828439643411068618252990130716238221279284125033775364e-324", "1e-400", "1e400", "1e-342",
  "1e-343", "1e308", "1e309", "1e23", "8.98846567431158e307", "9007199254740992", "9007199254740993",
  "9007199254740994", "9007199254740995", "9007199254740993.0000000000000000001",
  "9007199254740992.9999999999999999999", "123456789012345678901234567890", "1.00000000000000011102230246251565404",
  "1.00000000000000011102230246251565405", "1.000000000000000111022302462515654042363166809082031250",
  "1.000000000000000111022302462515654042363166809082031251", "7.2057594037927933e16", "3.4028234663852886e38",
  "3.4028235677973366e38", "3.4028235677973367e38", "1.4e-45", "7.006492321624085e-46", "7.006492321624086e-46",
  "1.1754943508222875e-38", "16777217", "16777216.5", "16777217.000000000000000000001", "33554435",
  "0.000000000000000000000000000000000000000000001", "000123.4560000e-0002", "1234567890123456789",
  "12345678901234567890", "18446744073709551615", "18446744073709551616", "99999999999999999999e-20", "4.35679195e-14",
  "0.0000000000000000000000000000000000000000000000000000000000000001e-260", "100000000000000000000", "1e22", "1e-22",
  "123e-22", "9.9999999999999999e22", "NaN", "-NaN", "Infinity", "-Infinity", "9.8765432109876543210e+307",
  "1.0000000000000000000000001", "1000000000000000000000000000001e-30",
  "9007199254740993000000000000000000000000001e-27", "16777217000000000000000000000000001e-27" })
  void testDecimal(String number) {

    check(number);
    if (!number.startsWith("-") && !number.startsWith("N") && !number.startsWith("I")) {
      check("-" + number);
      check("+" + number);
    }
  }

  /// @param number the hexadecimal number to parse.
  @ParameterizedTest
  @ValueSource(strings = { "0x1p0", "0x1.fffffffffffffp1023", "0x1.fffffffffffff8p1023", "0x1.fffffffffffff7fffffp1023",
  "0x1p-1074", "0x1p-1075", "0x1.0000000000001p-1075", "0x1p-1076", "0x0.0000000000001p-1022", "0x1.ffffffffffffe8p0",
  "0x1.ffffffffffffe80000000001p0", "0x1.ffffffffffffe7p0", "0x1.ffffffffffffffp0", "0xFFFFFFFFFFFFFFFFFFFFp0",
  "0x123456789ABCDEF0123456789ABCDEF01234567890ABCDEFP+2", "0x0.00000000000001234567890ABCDEFP-900",
  "0xAB.CDEF01234567890ABCDEFP+1", "0x1.000001p0", "0x1.0000018p0", "0x1.0000008p0", "0x1.00000080000000001p0",
  "0x1p-149", "0x1p-150", "0x1.8p-150", "0x1.fffffep127", "0x1.ffffffp127", "-0x1.8p-1" })
  void testHex(String number) {

    check(number);
  }

  @Test
  void testRandomDoubles() {

    Random random = new Random(4711);
    for (int i = 0; i < 20_000; i++) {
      double d = Double.longBitsToDouble(random.nextLong());
      if (Double.isFinite(d)) {
        check(Double.toString(d));
        check(new BigDecimal(d).toString()); // exact decimal expansion (up to ~767 digits)
        check(Double.toHexString(d));
      }
      float f = Float.intBitsToFloat(random.nextInt());
      if (Float.isFinite(f)) {
        check(Float.toString(f));
        check(Float.toHexString(f));
      }
    }
  }

  /// @param number the number with '_' delimiters to parse.
  @ParameterizedTest
  @ValueSource(strings = { "1_000", "1_000.000_1", "1_2.0_0e+1_0", "1_0e5", "-9_007_199_254_740_993", "0x1_F.8p0" })
  void testDelimiters(String number) {

    double expected = Double.parseDouble(number.replace("_", ""));
    CharScannerNumberParserFloatingPoint<Double> parser = new CharScannerNumberParserFloatingPoint<>(
        CharScannerRadixMode.NO_OCTAL, NumberType.DOUBLE, "_");
    try (CharSequenceScanner scanner = new CharSequenceScanner(number)) {
      scanner.readNumber(parser);
      assertThat(scanner.hasNext()).isFalse();
      assertThat(parser.asDouble()).isEqualTo(expected);
    }
  }

  @Test
  void testRandomHalfwayCases() {

    // midpoints between adjacent doubles/floats are the hardest cases for correct rounding
    Random random = new Random(42);
    for (int i = 0; i < 5_000; i++) {
      double d = Math.abs(Double.longBitsToDouble(random.nextLong()));
      if (Double.isFinite(d) && (d < Double.MAX_VALUE)) {
        BigDecimal mid = new BigDecimal(d).add(new BigDecimal(Math.nextUp(d))).divide(BigDecimal.TWO);
        check(mid.toString());
        check(mid.add(mid.ulp()).toString());
        check(mid.subtract(mid.ulp()).toString());
        check(mid.round(new java.math.MathContext(17)).toString());
        check(mid.round(new java.math.MathContext(19)).toString());
        check(mid.round(new java.math.MathContext(20)).toString());
      }
      float f = Math.abs(Float.intBitsToFloat(random.nextInt()));
      if (Float.isFinite(f) && (f < Float.MAX_VALUE)) {
        BigDecimal mid = new BigDecimal(f).add(new BigDecimal(Math.nextUp(f))).divide(BigDecimal.TWO);
        check(mid.toString());
        check(mid.add(mid.ulp()).toString());
        check(mid.subtract(mid.ulp()).toString());
        check(mid.round(new java.math.MathContext(9)).toString());
      }
    }
  }

  @Test
  void testRandomDigits() {

    Random random = new Random(0x5EED);
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 20_000; i++) {
      sb.setLength(0);
      int digits = 1 + random.nextInt((i % 10 == 0) ? 60 : 22);
      int dot = random.nextInt(digits + 1);
      for (int j = 0; j < digits; j++) {
        if (j == dot) {
          sb.append('.');
        }
        int digit = random.nextInt(10);
        if ((random.nextInt(4) == 0)) {
          digit = random.nextBoolean() ? 0 : 9;
        }
        sb.append((char) ('0' + digit));
      }
      if (random.nextBoolean()) {
        sb.append('e');
        sb.append(random.nextInt(700) - 350);
      }
      check(sb.toString());
    }
  }

  private static void check(String number) {

    checkDouble(number);
    checkFloat(number);
  }

  private static void checkDouble(String number) {

    double expected = Double.parseDouble(number);
    CharScannerNumberParserFloatingPoint<Double> parser = new CharScannerNumberParserFloatingPoint<>(
        CharScannerRadixMode.NO_OCTAL, NumberType.DOUBLE);
    try (CharSequenceScanner scanner = new CharSequenceScanner(number)) {
      scanner.readNumber(parser);
      Double actual = parser.asDouble();
      assertThat(scanner.hasNext()).as(number).isFalse();
      assertThat(actual).as(number).isNotNull();
      assertThat(Double.doubleToRawLongBits(actual.doubleValue()))
          .as(number + " -> " + actual + " instead of " + expected).isEqualTo(Double.doubleToRawLongBits(expected));
    }
  }

  private static void checkFloat(String number) {

    float expected = Float.parseFloat(number);
    CharScannerNumberParserFloatingPoint<Float> parser = new CharScannerNumberParserFloatingPoint<>(
        CharScannerRadixMode.NO_OCTAL, NumberType.FLOAT);
    try (CharSequenceScanner scanner = new CharSequenceScanner(number)) {
      scanner.readNumber(parser);
      Float actual = parser.asFloat();
      assertThat(actual).as(number).isNotNull();
      assertThat(Float.floatToRawIntBits(actual.floatValue())).as(number + " -> " + actual + " instead of " + expected)
          .isEqualTo(Float.floatToRawIntBits(expected));
    }
  }

}
