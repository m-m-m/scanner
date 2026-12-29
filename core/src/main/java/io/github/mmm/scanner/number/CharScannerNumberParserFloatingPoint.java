package io.github.mmm.scanner.number;

import java.math.BigInteger;
import java.util.Locale;
import java.util.Objects;

import io.github.mmm.base.number.NumberType;

/// [CharScannerNumberParser] to parse floating point numbers such as [Double] or [Float] while the characters are
/// scanned. Unlike parsing via [String] no intermediate text is created (except in the very rare case of more than 19
/// significant decimal digits right at a rounding boundary). The result is always correctly rounded (round half to
/// even) and therefore identical to [Double#parseDouble(String)] or [Float#parseFloat(String)].
///
/// Decimal numbers are converted using the Clinger fast-path or the Eisel-Lemire algorithm (see "Number Parsing at a
/// Gigabyte per Second" by Daniel Lemire and "Fast Number Parsing Without Fallback" by Noble Mushtak and Daniel
/// Lemire). Numbers with a radix that is a power of two (e.g. hexadecimal) are rounded exactly.
///
/// @param <N> type of [Number].
/// @since 1.0.0
public class CharScannerNumberParserFloatingPoint<N extends Number> extends CharScannerNumberParserBase {

  private static final int MAX_DECIMAL_DIGITS = 19;

  private static final int MAX_BINARY_BITS = 63;

  /// Exponents are clamped to this value - any larger exponent results in zero or infinity anyway.
  private static final long EXPONENT_LIMIT = 10_000_000_000L;

  private static final long[] LONG_POWER_10 = { 1L, 10L, 100L, 1_000L, 10_000L, 100_000L, 1_000_000L, 10_000_000L,
  100_000_000L, 1_000_000_000L, 10_000_000_000L, 100_000_000_000L, 1_000_000_000_000L, 10_000_000_000_000L,
  100_000_000_000_000L, 1_000_000_000_000_000L, 10_000_000_000_000_000L, 100_000_000_000_000_000L,
  1_000_000_000_000_000_000L };

  /// Powers of ten that are exactly representable as double.
  private static final double[] DOUBLE_POWER_10 = { 1e0, 1e1, 1e2, 1e3, 1e4, 1e5, 1e6, 1e7, 1e8, 1e9, 1e10, 1e11, 1e12,
  1e13, 1e14, 1e15, 1e16, 1e17, 1e18, 1e19, 1e20, 1e21, 1e22 };

  /// Powers of ten that are exactly representable as float.
  private static final float[] FLOAT_POWER_10 = { 1e0f, 1e1f, 1e2f, 1e3f, 1e4f, 1e5f, 1e6f, 1e7f, 1e8f, 1e9f, 1e10f };

  private final NumberType<N> numberType;

  /// The significant digits as unsigned long (decimal) or the significant bits (radix 2, 4, 8, 16, 32).
  private long significand;

  /// The number of decimal digits in [#significand].
  private int significandDigits;

  /// Zeros after the first non-zero digit that have not yet been added to [#significand].
  private int pendingZeros;

  /// Exponent (base 10 for decimal, base 2 otherwise) to apply to [#significand] in addition to [#exponent].
  private long scale;

  /// `true` if non-zero digits did not fit into [#significand], `false` otherwise.
  private boolean truncated;

  /// The digits that did not fit into [#significand]. Lazily created only if [#truncated].
  private StringBuilder truncatedDigits;

  /// The absolute value of the exponent.
  private long exponent;

  /// The number of bits per digit or `0` for radix 10.
  private int radixBits;

  /// NaN or +/-Infinity in case of such special number, `0` otherwise.
  private double nonNumber;

  /// The constructor.
  ///
  /// @param radixMode the [CharScannerRadixHandler] for [#radix(int, char)].
  /// @param numberType the [NumberType] (e.g. [NumberType#DOUBLE] or [NumberType#FLOAT]).
  public CharScannerNumberParserFloatingPoint(CharScannerRadixHandler radixMode, NumberType<N> numberType) {

    this(radixMode, numberType, "");
  }

  /// The constructor.
  ///
  /// @param radixMode the [CharScannerRadixHandler] for [#radix(int, char)].
  /// @param numberType the [NumberType] (e.g. [NumberType#DOUBLE] or [NumberType#FLOAT]).
  /// @param delimiters the accepted [delimiter][#special(int)] characters.
  public CharScannerNumberParserFloatingPoint(CharScannerRadixHandler radixMode, NumberType<N> numberType,
      String delimiters) {

    super(radixMode, specials(delimiters, true));
    Objects.requireNonNull(numberType);
    if (!numberType.isDecimal()) {
      throw new IllegalArgumentException(numberType.toString());
    }
    this.numberType = numberType;
    this.dotPosition = -1;
  }

  @Override
  protected boolean isAcceptDecimal() {

    return true;
  }

  @Override
  public int radix(int newRadix, char c) {

    int r = super.radix(newRadix, c);
    if ((r != 0) && (r != 10)) {
      if (Integer.bitCount(r) != 1) {
        throw new IllegalStateException("Unsupported radix for floating point number: " + r);
      }
      this.radixBits = Integer.numberOfTrailingZeros(r);
    }
    return r;
  }

  @Override
  public void special(String special) {

    if (special.length() > 1) {
      switch (special) {
        case NAN:
          this.nonNumber = Double.NaN;
          break;
        case INFINITY:
          if (this.sign == '-') {
            this.nonNumber = Double.NEGATIVE_INFINITY;
          } else {
            this.nonNumber = Double.POSITIVE_INFINITY;
          }
          break;
      }
    }
    super.special(special);
  }

  @Override
  protected StringBuilder builder() {

    if (this.builder == null) {
      StringBuilder sb = new StringBuilder();
      this.builder = sb;
      if (this.sign != 0) {
        sb.append(this.sign);
      }
      if (this.nonNumber != 0) {
        sb.append(Double.isNaN(this.nonNumber) ? NAN : INFINITY);
        return sb;
      }
      appendRadix();
      int start = sb.length();
      appendZeros(this.digitsLeadingZeros);
      if (this.significand != 0) {
        String digits = Long.toUnsignedString(this.significand, this.radix);
        if (this.truncatedDigits != null) {
          digits = digits + this.truncatedDigits;
        }
        if (Boolean.TRUE.equals(this.upperCase)) {
          digits = digits.toUpperCase(Locale.ROOT);
        }
        sb.append(digits);
      }
      appendZeros(this.pendingZeros);
      if (this.dotPosition >= 0) {
        sb.insert(start + this.dotPosition, '.');
      }
      if (this.exponentSymbol != 0) {
        appendExponent(false);
        appendZeros(this.exponentDigitsLeadingZeros);
        if (this.exponentDigitsTotal > this.exponentDigitsLeadingZeros) {
          sb.append(this.exponent);
        }
      }
    }
    return this.builder;
  }

  @Override
  public boolean digit(int digit, int digitChar) {

    super.digit(digit, digitChar);
    if (this.error) {
      return true;
    } else if (this.nonNumber != 0) { // special can not be followed by digits
      error(digitChar);
      return true;
    }
    if (this.exponentSymbol != 0) {
      if (digit >= 10) { // exponent is always decimal
        error(digitChar);
      } else if (this.exponent < EXPONENT_LIMIT / 10) {
        this.exponent = this.exponent * 10 + digit;
      } else {
        this.exponent = EXPONENT_LIMIT;
      }
      return true;
    }
    preventCase(digit, digitChar);
    if (digit >= this.radix) {
      error(digitChar);
      return true;
    }
    // every digit is virtually added to the significand: after the dot this requires to decrease the scale
    // every digit not added to the significand needs to increase the scale
    int unit = (this.radixBits == 0) ? 1 : this.radixBits;
    if (this.dotPosition >= 0) {
      this.scale -= unit;
    }
    if (digit == 0) {
      if ((this.significand != 0)) { // otherwise leading zero
        this.pendingZeros++;
        this.scale += unit;
      }
      return true;
    }
    int count = this.pendingZeros + 1;
    if (!this.truncated && (capacity() >= count)) {
      shiftSignificand(count);
      this.significand = this.significand + digit;
      this.scale -= (long) this.pendingZeros * unit;
    } else {
      if (!this.truncated) {
        // fill up the significand with as many zeros as possible to keep maximum precision
        int zeros = Math.min(this.pendingZeros, capacity());
        shiftSignificand(zeros);
        this.scale -= (long) zeros * unit;
        this.pendingZeros -= zeros;
        this.truncated = true;
      }
      if (this.truncatedDigits == null) {
        this.truncatedDigits = new StringBuilder();
      }
      for (int i = this.pendingZeros; i > 0; i--) {
        this.truncatedDigits.append('0');
      }
      this.truncatedDigits.append(Character.forDigit(digit, this.radix));
      this.scale += unit;
    }
    this.pendingZeros = 0;
    return true;
  }

  /// @return the number of digits that can still be added to [#significand].
  private int capacity() {

    if (this.radixBits == 0) {
      return MAX_DECIMAL_DIGITS - this.significandDigits;
    }
    int bits = Long.SIZE - Long.numberOfLeadingZeros(this.significand);
    return (MAX_BINARY_BITS - bits) / this.radixBits;
  }

  /// Appends the given number of zero digits to [#significand].
  private void shiftSignificand(int count) {

    if (count > 0) {
      if (this.radixBits == 0) {
        this.significand = this.significand * LONG_POWER_10[count];
        this.significandDigits += count;
      } else {
        this.significand = this.significand << (count * this.radixBits);
      }
    }
  }

  private boolean isEmpty() {

    return !this.error && (this.digitsTotal == 0) && (this.nonNumber == 0);
  }

  /// @return the parsed value as [Double] or `null` if no number was found.
  /// @throws NumberFormatException if parsing failed.
  @Override
  public Double asDouble() {

    if (isEmpty()) {
      return null;
    }
    return Double.valueOf(getDouble());
  }

  /// @return the parsed value as [Float] or `null` if no number was found.
  /// @throws NumberFormatException if parsing failed.
  public Float asFloat() {

    if (isEmpty()) {
      return null;
    }
    return Float.valueOf(getFloat());
  }

  /// @return the parsed [Number] according to the [NumberType] provided at construction time or `null` if no number
  ///         was found.
  /// @throws NumberFormatException if parsing failed.
  public N asNumber() {

    if (isEmpty()) {
      return null;
    }
    Class<N> type = this.numberType.getType();
    Number result;
    if (type == Float.class) {
      result = Float.valueOf(getFloat());
    } else if (type == Double.class) {
      result = Double.valueOf(getDouble());
    } else {
      result = this.numberType.valueOf(Double.valueOf(getDouble()));
    }
    return type.cast(result);
  }

  private boolean isNegative() {

    return this.sign == '-';
  }

  private long getExponent() {

    if (this.exponentSign == '-') {
      return this.scale - this.exponent;
    }
    return this.scale + this.exponent;
  }

  private double getDouble() {

    throwOnError();
    if (this.nonNumber != 0) {
      return this.nonNumber;
    }
    boolean negative = isNegative();
    if (this.significand == 0) {
      return negative ? -0.0 : 0.0;
    }
    long q = getExponent();
    long bits;
    if (this.radixBits == 0) {
      long w = this.significand;
      if (!this.truncated && (q >= -22) && (q <= 22) && (w >= 0) && (w <= (1L << 53))) {
        // Clinger fast-path: w and 10^|q| are exact doubles so a single operation gives correct rounding
        double d = w;
        if (q < 0) {
          d = d / DOUBLE_POWER_10[(int) -q];
        } else {
          d = d * DOUBLE_POWER_10[(int) q];
        }
        return negative ? -d : d;
      }
      bits = decimalToBits(q, FloatFormat.BINARY64);
      if (bits < 0) {
        return Double.parseDouble(getDecimalString(q));
      }
    } else {
      bits = binaryToBits(q, FloatFormat.BINARY64);
    }
    if (negative) {
      bits = bits | Long.MIN_VALUE;
    }
    return Double.longBitsToDouble(bits);
  }

  private float getFloat() {

    throwOnError();
    if (this.nonNumber != 0) {
      return (float) this.nonNumber;
    }
    boolean negative = isNegative();
    if (this.significand == 0) {
      return negative ? -0.0f : 0.0f;
    }
    long q = getExponent();
    long bits;
    if (this.radixBits == 0) {
      long w = this.significand;
      if (!this.truncated && (q >= -10) && (q <= 10) && (w >= 0) && (w <= (1L << 24))) {
        float f = w;
        if (q < 0) {
          f = f / FLOAT_POWER_10[(int) -q];
        } else {
          f = f * FLOAT_POWER_10[(int) q];
        }
        return negative ? -f : f;
      }
      bits = decimalToBits(q, FloatFormat.BINARY32);
      if (bits < 0) {
        return Float.parseFloat(getDecimalString(q));
      }
    } else {
      bits = binaryToBits(q, FloatFormat.BINARY32);
    }
    int intBits = (int) bits;
    if (negative) {
      intBits = intBits | Integer.MIN_VALUE;
    }
    return Float.intBitsToFloat(intBits);
  }

  /// @param q the decimal exponent.
  /// @param format the [FloatFormat].
  /// @return the IEEE 754 bits (without sign) or `-1` if the result could not be determined due to truncation.
  private long decimalToBits(long q, FloatFormat format) {

    long bits = eiselLemire(q, this.significand, format);
    if (this.truncated) {
      // exact value is in the open interval (w, w+1) * 10^q - if both bounds round the same, we are done
      long bitsUp = eiselLemire(q, this.significand + 1, format);
      if (bits != bitsUp) {
        return -1;
      }
    }
    return bits;
  }

  /// Fallback for the rare cases where more than 19 significant digits are relevant for rounding.
  private String getDecimalString(long q) {

    String digits = Long.toUnsignedString(this.significand);
    StringBuilder sb = new StringBuilder(digits.length() + this.truncatedDigits.length() + 14);
    if (isNegative()) {
      sb.append('-');
    }
    sb.append(digits);
    sb.append(this.truncatedDigits);
    sb.append('E');
    sb.append(q - this.truncatedDigits.length());
    return sb.toString();
  }

  /// Eisel-Lemire algorithm computing w * 10^q correctly rounded.
  ///
  /// @param q the decimal exponent.
  /// @param w the decimal significand as unsigned long (non-zero).
  /// @param format the [FloatFormat].
  /// @return the IEEE 754 bits (without sign).
  private static long eiselLemire(long q, long w, FloatFormat format) {

    if (q < format.minPowerOfTen) {
      return 0;
    } else if (q > format.maxPowerOfTen) {
      return format.infinityBits;
    }
    int mantissaBits = format.mantissaBits;
    int lz = Long.numberOfLeadingZeros(w);
    w <<= lz;
    int index = 2 * ((int) q - PowersOfFive.MIN_EXPONENT);
    long[] powers = PowersOfFive.TABLE;
    long high = Math.unsignedMultiplyHigh(w, powers[index]);
    long low = w * powers[index];
    long precisionMask = -1L >>> (mantissaBits + 3);
    if ((high & precisionMask) == precisionMask) {
      long secondHigh = Math.unsignedMultiplyHigh(w, powers[index + 1]);
      low += secondHigh;
      if (Long.compareUnsigned(secondHigh, low) > 0) {
        high++;
      }
    }
    int upperBit = (int) (high >>> 63);
    int shift = upperBit + 64 - mantissaBits - 3;
    long mantissa = high >>> shift;
    int power2 = power((int) q) + upperBit - lz - format.minExponent;
    if (power2 <= 0) { // subnormal
      if ((-power2 + 1) >= 64) {
        return 0;
      }
      mantissa >>>= -power2 + 1;
      mantissa += (mantissa & 1);
      mantissa >>>= 1;
      // rounding may turn a subnormal into the smallest normal value
      power2 = (mantissa < (1L << mantissaBits)) ? 0 : 1;
      return mantissa | ((long) power2 << mantissaBits);
    }
    if ((Long.compareUnsigned(low, 1) <= 0) && (q >= format.minRoundToEven) && (q <= format.maxRoundToEven)
        && ((mantissa & 3) == 1)) {
      // exactly halfway between two floating point values: round to even
      if ((mantissa << shift) == high) {
        mantissa &= ~1L;
      }
    }
    mantissa += (mantissa & 1);
    mantissa >>>= 1;
    if (mantissa >= (2L << mantissaBits)) {
      mantissa = 1L << mantissaBits;
      power2++;
    }
    mantissa &= ~(1L << mantissaBits);
    if (power2 >= format.infinitePower) {
      return format.infinityBits;
    }
    return mantissa | ((long) power2 << mantissaBits);
  }

  /// @param q the decimal exponent.
  /// @return floor(log2(10^q)) + 63
  private static int power(int q) {

    return (((152170 + 65536) * q) >> 16) + 63;
  }

  /// Exact conversion of significand * 2^ep with round half to even.
  ///
  /// @param ep the binary exponent.
  /// @param format the [FloatFormat].
  /// @return the IEEE 754 bits (without sign).
  private long binaryToBits(long ep, FloatFormat format) {

    long c = this.significand;
    boolean sticky = this.truncated;
    int bl = Long.SIZE - Long.numberOfLeadingZeros(c);
    if (bl > 60) { // ensure room for shifting tail bits
      int s = bl - 60;
      if ((c & ((1L << s) - 1)) != 0) {
        sticky = true;
      }
      c >>>= s;
      ep += s;
      bl = 60;
    }
    if (sticky) {
      if (bl < 60) {
        int s = 60 - bl;
        c <<= s;
        ep -= s;
        bl = 60;
      }
      c |= 1; // with 60 bits this is always below the rounding bit
    }
    int mantissaBits = format.mantissaBits;
    int precision = mantissaBits + 1;
    int bias = -format.minExponent;
    int qMin = 1 - bias - mantissaBits;
    int eMin = 1 - bias;
    if (ep < (qMin - bl)) {
      return 0;
    } else if (ep > (bias - bl + 1)) {
      return format.infinityBits;
    }
    int q = (int) ep;
    int shr;
    if (q > (eMin - bl)) {
      shr = bl - precision;
      q += shr;
    } else {
      shr = qMin - q;
      q = qMin;
    }
    if (shr > 0) {
      long threshold = 1L << shr;
      long tail = (c & (threshold - 1)) << 1;
      c >>>= shr;
      if ((tail > threshold) || ((tail == threshold) && ((c & 1) != 0))) {
        c++;
        if (c >= (1L << precision)) {
          c >>>= 1;
          q++;
        }
      }
    } else {
      c <<= -shr;
    }
    long biasedExponent = (c < (1L << mantissaBits)) ? 0 : q + bias + mantissaBits;
    return (biasedExponent << mantissaBits) | (c & ((1L << mantissaBits) - 1));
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
    if (this.numberType.getType() == Float.class) {
      return Float.toString(getFloat());
    }
    return Double.toString(getDouble());
  }

  /// Parameters of an IEEE 754 binary floating point format.
  private static final class FloatFormat {

    private static final FloatFormat BINARY64 = new FloatFormat(52, -1023, 0x7FF, -342, 308, -4, 23);

    private static final FloatFormat BINARY32 = new FloatFormat(23, -127, 0xFF, -64, 38, -17, 10);

    private final int mantissaBits;

    private final int minExponent;

    private final int infinitePower;

    private final long infinityBits;

    private final int minPowerOfTen;

    private final int maxPowerOfTen;

    private final int minRoundToEven;

    private final int maxRoundToEven;

    private FloatFormat(int mantissaBits, int minExponent, int infinitePower, int minPowerOfTen, int maxPowerOfTen,
        int minRoundToEven, int maxRoundToEven) {

      this.mantissaBits = mantissaBits;
      this.minExponent = minExponent;
      this.infinitePower = infinitePower;
      this.infinityBits = ((long) infinitePower) << mantissaBits;
      this.minPowerOfTen = minPowerOfTen;
      this.maxPowerOfTen = maxPowerOfTen;
      this.minRoundToEven = minRoundToEven;
      this.maxRoundToEven = maxRoundToEven;
    }
  }

  /// 128-bit approximations of 5^q for q in [-342, 308] normalized so the highest bit is set. Lazily computed when
  /// the fast-path does not apply.
  static final class PowersOfFive {

    static final int MIN_EXPONENT = -342;

    static final int MAX_EXPONENT = 308;

    static final long[] TABLE = create();

    private static long[] create() {

      long[] table = new long[2 * (MAX_EXPONENT - MIN_EXPONENT + 1)];
      BigInteger five = BigInteger.valueOf(5);
      int i = 0;
      for (int q = MIN_EXPONENT; q <= MAX_EXPONENT; q++) {
        BigInteger value;
        if (q < 0) {
          BigInteger power5 = five.pow(-q);
          int z = power5.bitLength(); // smallest z with 2^z >= 5^-q as 5^-q is no power of 2
          int b = (q >= -27) ? (z + 127) : (2 * z + 128);
          value = BigInteger.ONE.shiftLeft(b).divide(power5).add(BigInteger.ONE);
        } else {
          value = five.pow(q);
        }
        int shift = value.bitLength() - 128;
        if (shift > 0) {
          value = value.shiftRight(shift);
        } else if ((shift < 0) && (q >= 0)) {
          value = value.shiftLeft(-shift);
        }
        table[i++] = value.shiftRight(64).longValue();
        table[i++] = value.longValue();
      }
      return table;
    }
  }

}
