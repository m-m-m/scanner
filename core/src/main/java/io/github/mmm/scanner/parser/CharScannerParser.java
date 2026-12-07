package io.github.mmm.scanner.parser;

import java.io.Reader;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.base.number.NumberType;
import io.github.mmm.base.qname.PackageName;
import io.github.mmm.base.qname.TypeName;
import io.github.mmm.scanner.AbstractCharScannerParser;
import io.github.mmm.scanner.CharReaderScanner;
import io.github.mmm.scanner.CharSequenceScanner;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.number.CharScannerRadixHandler;
import io.github.mmm.scanner.number.CharScannerRadixMode;
import io.github.mmm.scanner.parser.impl.CharScannerParserBlock;
import io.github.mmm.scanner.parser.impl.CharScannerParserChoice;
import io.github.mmm.scanner.parser.impl.CharScannerParserEnum;
import io.github.mmm.scanner.parser.impl.CharScannerParserFlag;
import io.github.mmm.scanner.parser.impl.CharScannerParserIdentifier;
import io.github.mmm.scanner.parser.impl.CharScannerParserIgnoreBlock;
import io.github.mmm.scanner.parser.impl.CharScannerParserIgnoreChars;
import io.github.mmm.scanner.parser.impl.CharScannerParserList;
import io.github.mmm.scanner.parser.impl.CharScannerParserNumber;
import io.github.mmm.scanner.parser.impl.CharScannerParserPackageName;
import io.github.mmm.scanner.parser.impl.CharScannerParserRequired;
import io.github.mmm.scanner.parser.impl.CharScannerParserSequence;
import io.github.mmm.scanner.parser.impl.CharScannerParserTypeName;
import io.github.mmm.scanner.syntax.CharScannerBlockSyntax;

/// Interface of a parser the can [parse][#parse(String)] a Java object from a [string representation][Object#toString()].
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @since 1.0.0
public interface CharScannerParser<T> {

  /// The default maximum for tokens.
  int DEFAULT_MAX = 4096;

  /// @param data the [string representation][Object#toString()] to parse.
  /// @return the parsed data as Java object.
  default T parse(String data) {

    return parse(new CharSequenceScanner(data));
  }

  /// @param reader the [Reader] with the [string representation][Object#toString()] to parse.
  /// @return the parsed data as Java object.
  default T parse(Reader reader) {

    return parse(new CharReaderScanner(reader));
  }

  /// @param scanner the [CharStreamScanner] with the [string representation][Object#toString()] to parse.
  /// @return the parsed value. May be `null` if nothing was found and consumed from the [CharStreamScanner].
  T parse(CharStreamScanner scanner);

  /// @return `true` if this is an [ignoring parser][CharScannerParserIgnoreChars], `false` otherwise. An ignoring parser will simply ignore and skip specific
  ///         characters from the [CharStreamScanner] and will always return `null` from [#parse(CharStreamScanner)].
  default boolean isIgnore() {

    return false;
  }

  /// @param <T> type of [Enum].
  /// @param enumType the [Enum] [Class].
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  /// @return the new [CharScannerParser].
  static <T extends Enum<T>> CharScannerParser<T> ofEnum(Class<T> enumType, boolean ignoreCase) {

    return CharScannerParserEnum.of(enumType, ignoreCase);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param type the option value [Class].
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  /// @param options the [Map] from payload keywords to parsed values.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofOptions(Class<T> type, boolean ignoreCase, Map<String, T> options) {

    return new CharScannerParserEnum<>(type, ignoreCase, options);
  }

  /// @param keyword the expected payload keyword.
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofKeyword(String keyword) {

    return ofKeyword(keyword, false);
  }

  /// @param keyword the expected payload keyword.
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofKeyword(String keyword, boolean ignoreCase) {

    return new CharScannerParserEnum<>(String.class, ignoreCase, Map.of(keyword, keyword));
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param keyword the expected payload keyword.
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  /// @param value the mapped value. May be `null` for no value.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofKeyword(String keyword, boolean ignoreCase, T value) {

    Objects.requireNonNull(value);
    @SuppressWarnings({ "rawtypes", "unchecked" })
    Class<T> type = (Class) value.getClass();
    return new CharScannerParserEnum<>(type, ignoreCase, Map.of(keyword, value));
  }

  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param filter the [CharFilter] for the characters of the token.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier(CharFilter filter) {

    return ofIdentifier("identifier", filter);
  }

  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param filter the [CharFilter] for the characters of the token.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier(String name, CharFilter filter) {

    return ofIdentifier(name, filter, filter);
  }

  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param first the [CharFilter] for the first character of the token.
  /// @param further the [CharFilter] for sub-sequent characters of the token.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier(String name, CharFilter first, CharFilter further) {

    return ofIdentifier(name, first, further, 1);
  }

  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param first the [CharFilter] for the first character of the token.
  /// @param further the [CharFilter] for sub-sequent characters of the token.
  /// @param min the minimum allowed number of characters.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier(String name, CharFilter first, CharFilter further, int min) {

    return ofIdentifier(name, first, further, min, DEFAULT_MAX);
  }

  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param filter the [CharFilter] for the characters of the token.
  /// @param min the minimum allowed number of characters.
  /// @param max the maximum allowed number of characters.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier(String name, CharFilter filter, int min, int max) {

    return ofIdentifier(name, filter, filter, min, max);
  }

  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param first the [CharFilter] for the first character of the token.
  /// @param further the [CharFilter] for sub-sequent characters of the token.
  /// @param min the minimum allowed number of characters.
  /// @param max the maximum allowed number of characters.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier(String name, CharFilter first, CharFilter further, int min, int max) {

    return ofIdentifier(name, first, further, CharScannerTokenFactory.IDENTITY, min, max);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param first the [CharFilter] for the first character of the token.
  /// @param further the [CharFilter] for sub-sequent characters of the token.
  /// @param factory the [CharScannerTokenFactory].
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofIdentifier(String name, CharFilter first, CharFilter further, CharScannerTokenFactory<T> factory) {

    return ofIdentifier(name, first, further, factory, 1);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param first the [CharFilter] for the first character of the token.
  /// @param further the [CharFilter] for sub-sequent characters of the token.
  /// @param factory the [CharScannerTokenFactory].
  /// @param min the minimum allowed number of characters.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofIdentifier(String name, CharFilter first, CharFilter further, CharScannerTokenFactory<T> factory, int min) {

    return ofIdentifier(name, first, further, factory, min, DEFAULT_MAX);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param first the [CharFilter] for the first character of the token.
  /// @param further the [CharFilter] for sub-sequent characters of the token.
  /// @param factory the [CharScannerTokenFactory].
  /// @param min the minimum allowed number of characters.
  /// @param max the maximum allowed number of characters.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofIdentifier(String name, CharFilter first, CharFilter further, CharScannerTokenFactory<T> factory, int min, int max) {

    return new CharScannerParserIdentifier<>(name, first, further, min, max, factory);
  }

  /// @return the [CharScannerParser] for [PackageName].
  static CharScannerParser<PackageName> ofPackageName() {

    return CharScannerParserPackageName.INSTANCE;
  }

  /// @return the [CharScannerParser] for [TypeName].
  static CharScannerParser<TypeName> ofTypeName() {

    return CharScannerParserTypeName.INSTANCE;
  }

  /// @param <N> type of the [Number].
  /// @param numberClass the [Number] [Class].
  /// @return the new [CharScannerParser].
  static <N extends Number> CharScannerParser<N> ofNumber(Class<N> numberClass) {

    return ofNumber(NumberType.of(numberClass));
  }

  /// @param <N> type of the [Number].
  /// @param numberType the [NumberType].
  /// @return the new [CharScannerParser].
  static <N extends Number> CharScannerParser<N> ofNumber(NumberType<N> numberType) {

    return ofNumber(numberType.getType().getSimpleName(), numberType, CharScannerRadixMode.ONLY_10);
  }

  /// @param <N> type of the [Number].
  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param numberType the [NumberType].
  /// @param radixHandler the [CharScannerRadixHandler].
  /// @return the new [CharScannerParser].
  static <N extends Number> CharScannerParser<N> ofNumber(String name, NumberType<N> numberType) {

    return ofNumber(name, numberType, CharScannerRadixMode.ONLY_10);
  }

  /// @param <N> type of the [Number].
  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param numberType the [NumberType].
  /// @param radixHandler the [CharScannerRadixHandler].
  /// @return the new [CharScannerParser].
  static <N extends Number> CharScannerParser<N> ofNumber(String name, NumberType<N> numberType, CharScannerRadixHandler radixHandler) {

    return new CharScannerParserNumber<>(name, numberType, radixHandler);
  }

  /// @param keyword the optional keyword.
  /// @return the new [CharScannerParser] returning `true` if the `keyword` was found (and `false otherwise).
  static CharScannerParser<Boolean> ofFlag(String keyword) {

    return new CharScannerParserFlag(keyword);
  }

  /// @return the new [CharScannerParserIgnore] ignoring whitespaces.
  static CharScannerParserIgnore ofIgnoreWhitespaces() {

    return ofIgnore(CharFilter.WHITESPACE);
  }

  /// @param filter the [CharFilter] [accepting][CharFilter#accept(int)] the characters to ignore.
  /// @return the new [CharScannerParserIgnore].
  static CharScannerParserIgnore ofIgnore(CharFilter filter) {

    return ofIgnore(filter.getDescription(), filter);
  }

  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param filter the [CharFilter] [accepting][CharFilter#accept(int)] the characters to ignore.
  /// @return the new [CharScannerParserIgnore].
  static CharScannerParserIgnore ofIgnore(String name, CharFilter filter) {

    return new CharScannerParserIgnoreChars(name, filter);
  }

  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @return the new [CharScannerParserIgnore].
  static CharScannerParserIgnore ofIgnoreBlock(String name, CharScannerBlockSyntax blockSyntax) {

    return new CharScannerParserIgnoreBlock(name, blockSyntax);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param parser the {@link CharScannerParser} to make required (mandatory).
  /// @return the required [CharScannerParser].
  static <T> CharScannerParser<T> ofRequire(CharScannerParser<T> parser) {

    return CharScannerParserRequired.of(parser);
  }

  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param syntax the [CharScannerBlockSyntax].
  /// @return the new [CharScannerParser] parsing the given `syntax` as [String] omitting [start][CharScannerBlockSyntax#start()] and
  ///         [end][CharScannerBlockSyntax#end()] and mapping [escape-sequences][CharScannerBlockSyntax#escape()].
  static CharScannerParser<String> ofBlock(String name, CharScannerBlockSyntax syntax) {

    return new CharScannerParserBlock(name, syntax);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param choices the array of [CharScannerParser] as choices to aggregate.
  /// @return the new [CharScannerParser].
  @SuppressWarnings("unchecked")
  static <T> CharScannerParser<T> ofChoice(String name, CharScannerParser<? extends T>... choices) {

    return ofChoice(name, List.of(choices));
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param choices the [List] of [CharScannerParser] as choices to aggregate.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofChoice(String name, List<CharScannerParser<? extends T>> choices) {

    return new CharScannerParserChoice<>(name, choices);
  }

  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParser] to parse a single item of the list.
  /// @return the new [CharScannerParserIgnore].
  static CharScannerParser<List<String>> ofList(String name, CharScannerBlockSyntax blockSyntax) {

    String separator = blockSyntax.separator();
    if (separator.codePoints().count() != 1) {
      throw new IllegalArgumentException("Separator must be 1 code-point but is '" + separator + "'!");
    }
    int cp = separator.codePointAt(0);
    CharFilter blacklist = blockSyntax.ignoreFilter().compose(c -> c == cp);
    blacklist = composeFilter(blacklist, blockSyntax.start());
    blacklist = composeFilter(blacklist, blockSyntax.end());
    CharFilter filter = blacklist.negate();
    return ofList(name, blockSyntax, ofIdentifier(filter), 0);
  }

  private static CharFilter composeFilter(CharFilter filter, String string) {

    if (string.isEmpty()) {
      return filter;
    }
    if (string.codePoints().count() != 1) {
      throw new IllegalArgumentException("Start/end must not exceed 1 code-point but is '" + string + "'!");
    }
    int cp = string.codePointAt(0);
    return filter.compose(c -> c == cp);
  }

  /// @param <T> type of the parsed list items.
  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParser] to parse a single item of the list.
  /// @return the new [CharScannerParserIgnore].
  static <T> CharScannerParser<List<T>> ofList(String name, CharScannerBlockSyntax blockSyntax, CharScannerParser<? extends T> child) {

    return ofList(name, blockSyntax, child, 0);
  }

  /// @param <T> type of the parsed list items.
  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParser] to parse a single item of the list.
  /// @param min the minimum required list items.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<List<T>> ofList(String name, CharScannerBlockSyntax blockSyntax, CharScannerParser<? extends T> child, int min) {

    return ofList(name, blockSyntax, child, min, DEFAULT_MAX);
  }

  /// @param <T> type of the parsed list items.
  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParser] to parse a single item of the list.
  /// @param min the minimum required list items.
  /// @param max the maximum allowed list items.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<List<T>> ofList(String name, CharScannerBlockSyntax blockSyntax, CharScannerParser<? extends T> child, int min, int max) {

    return new CharScannerParserList<>(name, blockSyntax, child, min, max);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param <C> type of the child values in the sequence.
  /// @param name the [parser-name][AbstractCharScannerParser#getName()].
  /// @param sequence the [List] with the [CharScannerParser]s to aggregate sequentially.
  /// @param ignore the [ignoring parser][#ofIgnore(CharFilter)] discarding characters to ignore (e.g. whitespaces) between the sequence.
  /// @param factory the [CharScannerSequneceFactory].
  /// @return the new [CharScannerParser].
  static <T, C> CharScannerParser<T> ofSequence(String name, List<CharScannerParser<? extends C>> sequence, CharScannerParser<?> ignore,
      CharScannerSequneceFactory<T, C> factory) {

    return new CharScannerParserSequence<>(name, sequence, ignore, factory);
  }

}
