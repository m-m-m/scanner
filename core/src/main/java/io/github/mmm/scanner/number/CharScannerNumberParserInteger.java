package io.github.mmm.scanner.number;

import java.util.Locale;
import java.util.Objects;

import io.github.mmm.base.number.NumberType;

/// [CharScannerNumberParser] to parse integer [Number] values such as [Long], [Integer], [Short] or [Byte].
/// For floating point numbers see [CharScannerNumberParserFloatingPoint].
///
/// @param <N> type of [Number].
/// @since 1.0.0
public class CharScannerNumberParserInteger<N extends Number> extends CharScannerNumberParserBase {

  private final NumberType<N> numberType;

  private long min;

  private long minMul;

  /// The negative value of the number (negative to support [Long#MIN_VALUE]).
  private long mantissa;

  /// The constructor.
  ///
  /// @param radixMode the [CharScannerRadixHandler] for [#radix(int, char)].
  /// @param numberType the [NumberType].
  public CharScannerNumberParserInteger(CharScannerRadixHandler radixMode, NumberType<N> numberType) {

    this(radixMode, numberType, "", max(numberType));
  }

  /// The constructor.
  ///
  /// @param radixMode the [CharScannerRadixHandler] for [#radix(int, char)].
  /// @param numberType the [NumberType].
  /// @param delimiters the accepted [delimiter][#special(int)] characters.
  public CharScannerNumberParserInteger(CharScannerRadixHandler radixMode, NumberType<N> numberType, String delimiters) {

    this(radixMode, numberType, delimiters, max(numberType));
  }

  /// The constructor.
  ///
  /// @param radixMode the [CharScannerRadixHandler] for [#radix(int, char)].
  /// @param numberType the [NumberType].
  /// @param delimiters the accepted [delimiter][#special(int)] characters.
  /// @param max the maximum allowed number (e.g. [Integer#MAX_VALUE] to parse an [Integer] value).
  public CharScannerNumberParserInteger(CharScannerRadixHandler radixMode, NumberType<N> numberType, String delimiters,
      long max) {

    super(radixMode, specials(delimiters, false));
    Objects.requireNonNull(numberType);
    if (numberType.isDecimal()) {
      throw new IllegalArgumentException(numberType + " - use " + CharScannerNumberParserFloatingPoint.class.getSimpleName());
    }
    this.numberType = numberType;
    this.min = -max;
    this.dotPosition = -1;
  }

  private static long max(NumberType<?> numberType) {

    Number maxNumber = numberType.getMax();
    if (maxNumber != null) {
      return maxNumber.longValue();
    }
    return Long.MAX_VALUE;
  }

  @Override
  protected boolean isAcceptDecimal() {

    return false;
  }

  @Override
  public boolean sign(char signChar) {

    if (signChar == '-') {
      if ((this.min == -Long.MAX_VALUE) || (this.min == -Integer.MAX_VALUE) || (this.min == -Short.MAX_VALUE)
          || (this.min == -Byte.MAX_VALUE)) {
        this.min--; // e.g. Integer.MIN_VALUE
      }
    }
    return super.sign(signChar);
  }

  @Override
  protected StringBuilder builder() {

    if (this.builder == null) {
      this.builder = new StringBuilder();
      if (this.sign != 0) {
        this.builder.append(this.sign);
      }
      appendRadix();
      appendZeros(this.digitsLeadingZeros);
      if (this.mantissa != 0) {
        String num = Long.toUnsignedString(-this.mantissa, this.radix);
        if (Boolean.TRUE.equals(this.upperCase)) {
          num = num.toUpperCase(Locale.ROOT);
        }
        this.builder.append(num);
      }
    }
    return this.builder;
  }

  @Override
  public boolean digit(int digit, int digitChar) {

    super.digit(digit, digitChar);
    if (this.error) {
      return true;
    }
    if (this.minMul == 0) {
      this.minMul = this.min / this.radix;
    }
    preventCase(digit, digitChar);
    if ((digit >= this.radix) || (this.mantissa < this.minMul)) {
      error(digitChar);
      return true;
    }
    this.mantissa = this.mantissa * this.radix;
    if (this.mantissa < this.min + digit) {
      this.mantissa = this.mantissa / this.radix;
      error(digitChar);
      return true;
    }
    this.mantissa = this.mantissa - digit;
    return true;
  }

  private boolean isEmpty() {

    return !this.error && (this.digitsTotal == 0);
  }

  /// @return the parsed value as [Integer].
  /// @throws NumberFormatException if parsing failed.
  public Integer asInteger() {

    assert (this.numberType == NumberType.INTEGER);
    if (isEmpty()) {
      return null;
    }
    return Integer.valueOf((int) getLong());
  }

  /// @return the parsed value as [Long].
  /// @throws NumberFormatException if parsing failed.
  public Long asLong() {

    assert (this.numberType == NumberType.LONG);
    if (isEmpty()) {
      return null;
    }
    return Long.valueOf(getLong());
  }

  private long getLong() {

    throwOnError();
    if (this.sign != '-') {
      return -this.mantissa;
    } else {
      return this.mantissa;
    }
  }

  @Override
  public Double asDouble() {

    if (isEmpty()) {
      return null;
    }
    return Double.valueOf(getLong());
  }

  /// @return the parsed [Number] according to the [NumberType] provided at construction time.
  public N asNumber() {

    if (isEmpty()) {
      return null;
    }
    Class<N> type = this.numberType.getType();
    Number result;
    if (type == Long.class) {
      result = Long.valueOf(getLong());
    } else if (type == Integer.class) {
      result = Integer.valueOf((int) getLong());
    } else {
      result = this.numberType.valueOf(Long.valueOf(getLong()));
    }
    return type.cast(result);
  }

  @Override
  public String toString() {

    if (this.error) {
      return getErrorMessage();
    }
    if (this.builder != null) {
      return this.builder.toString();
    }
    if (isEmpty()) {
      return "";
    }
    return Long.toString(getLong());
  }

}
