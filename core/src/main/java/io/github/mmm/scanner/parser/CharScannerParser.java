package io.github.mmm.scanner.parser;

import java.io.Reader;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import io.github.mmm.base.exception.ObjectNotFoundException;
import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.base.number.NumberType;
import io.github.mmm.base.qname.PackageName;
import io.github.mmm.base.qname.TypeName;
import io.github.mmm.base.text.CaseConversion;
import io.github.mmm.scanner.CharReaderScanner;
import io.github.mmm.scanner.CharSequenceScanner;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.number.CharScannerRadixHandler;
import io.github.mmm.scanner.number.CharScannerRadixMode;
import io.github.mmm.scanner.parser.impl.CharScannerParserBlock;
import io.github.mmm.scanner.parser.impl.CharScannerParserBlockIgnore;
import io.github.mmm.scanner.parser.impl.CharScannerParserChoice;
import io.github.mmm.scanner.parser.impl.CharScannerParserChoiceIgnore;
import io.github.mmm.scanner.parser.impl.CharScannerParserChoiceKeyword;
import io.github.mmm.scanner.parser.impl.CharScannerParserEnum;
import io.github.mmm.scanner.parser.impl.CharScannerParserFlag;
import io.github.mmm.scanner.parser.impl.CharScannerParserIdentifier;
import io.github.mmm.scanner.parser.impl.CharScannerParserIgnoreChars;
import io.github.mmm.scanner.parser.impl.CharScannerParserIgnoreKeyword;
import io.github.mmm.scanner.parser.impl.CharScannerParserList;
import io.github.mmm.scanner.parser.impl.CharScannerParserListIgnore;
import io.github.mmm.scanner.parser.impl.CharScannerParserNumber;
import io.github.mmm.scanner.parser.impl.CharScannerParserPackageName;
import io.github.mmm.scanner.parser.impl.CharScannerParserRequired;
import io.github.mmm.scanner.parser.impl.CharScannerParserSequence;
import io.github.mmm.scanner.parser.impl.CharScannerParserSequenceIgnore;
import io.github.mmm.scanner.parser.impl.CharScannerParserTypeName;
import io.github.mmm.scanner.syntax.CharScannerBlockSyntax;
import io.github.mmm.scanner.syntax.CharScannerIgnoreMode;
import io.github.mmm.scanner.syntax.CharScannerIgnoreSyntax;

/// Interface of a parser the can [parse][#parse(String)] a Java object from a [string representation][Object#toString()]. Please extend
/// [AbstractCharScannerParser] in order to implement this interface.
///
/// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
/// @see CharScannerParserIgnore
/// @see AbstractCharScannerParser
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

  /// Implements the actual parsing without considering any exception handling that is done by [#parse(CharStreamScanner)]. In case you want to enhance the
  /// exception handling consider extending [AbstractCharScannerParser#handleParseError(RuntimeException, CharStreamScanner)].
  ///
  /// @param scanner the [CharStreamScanner] to read from.
  /// @return the parsed value.
  /// @see #parse(CharStreamScanner)
  T doParse(CharStreamScanner scanner);

  /// Like [#doParse(CharStreamScanner)] but will throw [ObjectNotFoundException] if nothing was parsed instead of returning `null`.
  ///
  /// @param scanner the [CharStreamScanner] to read from.
  /// @return the parsed value.
  /// @see #doParse(CharStreamScanner)
  default T doParseRequired(CharStreamScanner scanner) {

    T result = doParse(scanner);
    if (result == null) {
      throw new ObjectNotFoundException(toString());
    }
    return result;
  }

  /// @return `true` if this is an ignoring parser, `false` otherwise. If this method returns `true` it must not necessarily be an instance of
  ///         [CharScannerParserIgnore].
  /// @see CharScannerParserIgnore
  default boolean isIgnore() {

    return false;
  }

  /// @return the logical name of this parser. It is a static text that should precisely describe the token or unit of this parser such as "method-name",
  ///         "class-body", "condition", "expression", "assignment", etc.
  String getName();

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

    return ofOptions(type.getSimpleName(), type, ignoreCase, options);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][#getName()].
  /// @param type the option value [Class].
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  /// @param options the [Map] from payload keywords to parsed values.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofOptions(String name, Class<T> type, boolean ignoreCase, Map<String, T> options) {

    return new CharScannerParserEnum<>(name, type, ignoreCase, options);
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
  /// @see #ofFlag(String, boolean)
  static CharScannerParser<String> ofKeyword(String keyword, boolean ignoreCase) {

    return new CharScannerParserEnum<>(keyword, String.class, ignoreCase, Map.of(keyword, keyword));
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
    return new CharScannerParserEnum<>(keyword, type, ignoreCase, Map.of(keyword, value));
  }

  /// @param name the [parser-name][#getName()].
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier() {

    return CharScannerParserIdentifier.get();
  }

  /// @param name the [parser-name][#getName()].
  /// @param filter the [CharFilter] for the characters of the token.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier(CharFilter filter) {

    return ofIdentifier("identifier", filter);
  }

  /// @param name the [parser-name][#getName()].
  /// @param filter the [CharFilter] for the characters of the token.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier(String name, CharFilter filter) {

    return ofIdentifier(name, filter, filter);
  }

  /// @param name the [parser-name][#getName()].
  /// @param first the [CharFilter] for the first character of the token.
  /// @param further the [CharFilter] for sub-sequent characters of the token.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier(String name, CharFilter first, CharFilter further) {

    return ofIdentifier(name, first, further, 1);
  }

  /// @param name the [parser-name][#getName()].
  /// @param first the [CharFilter] for the first character of the token.
  /// @param further the [CharFilter] for sub-sequent characters of the token.
  /// @param min the minimum allowed number of characters.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier(String name, CharFilter first, CharFilter further, int min) {

    return ofIdentifier(name, first, further, min, DEFAULT_MAX);
  }

  /// @param name the [parser-name][#getName()].
  /// @param filter the [CharFilter] for the characters of the token.
  /// @param min the minimum allowed number of characters.
  /// @param max the maximum allowed number of characters.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier(String name, CharFilter filter, int min, int max) {

    return ofIdentifier(name, filter, filter, min, max);
  }

  /// @param name the [parser-name][#getName()].
  /// @param first the [CharFilter] for the first character of the token.
  /// @param further the [CharFilter] for sub-sequent characters of the token.
  /// @param min the minimum allowed number of characters.
  /// @param max the maximum allowed number of characters.
  /// @return the new [CharScannerParser].
  static CharScannerParser<String> ofIdentifier(String name, CharFilter first, CharFilter further, int min, int max) {

    return ofIdentifier(name, first, further, CharScannerTokenFactory.IDENTITY, min, max);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][#getName()].
  /// @param first the [CharFilter] for the first character of the token.
  /// @param further the [CharFilter] for sub-sequent characters of the token.
  /// @param factory the [CharScannerTokenFactory].
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofIdentifier(String name, CharFilter first, CharFilter further, CharScannerTokenFactory<T> factory) {

    return ofIdentifier(name, first, further, factory, 1);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][#getName()].
  /// @param first the [CharFilter] for the first character of the token.
  /// @param further the [CharFilter] for sub-sequent characters of the token.
  /// @param factory the [CharScannerTokenFactory].
  /// @param min the minimum allowed number of characters.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofIdentifier(String name, CharFilter first, CharFilter further, CharScannerTokenFactory<T> factory, int min) {

    return ofIdentifier(name, first, further, factory, min, DEFAULT_MAX);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][#getName()].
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
  /// @param name the [parser-name][#getName()].
  /// @param numberType the [NumberType].
  /// @param radixHandler the [CharScannerRadixHandler].
  /// @return the new [CharScannerParser].
  static <N extends Number> CharScannerParser<N> ofNumber(String name, NumberType<N> numberType) {

    return ofNumber(name, numberType, CharScannerRadixMode.ONLY_10);
  }

  /// @param <N> type of the [Number].
  /// @param name the [parser-name][#getName()].
  /// @param numberType the [NumberType].
  /// @param radixHandler the [CharScannerRadixHandler].
  /// @return the new [CharScannerParser].
  static <N extends Number> CharScannerParser<N> ofNumber(String name, NumberType<N> numberType, CharScannerRadixHandler radixHandler) {

    return new CharScannerParserNumber<>(name, numberType, radixHandler);
  }

  /// @param keyword the optional keyword.
  /// @return the new [CharScannerParser] returning `true` if the `keyword` was found. Otherwise the parser returns `null` due to its contract since nothing was
  ///         consumed.
  /// @see #ofKeyword(String, boolean)
  static CharScannerParser<Boolean> ofFlag(String keyword) {

    return ofFlag(keyword, false);
  }

  /// @param keyword the optional keyword.
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  /// @return the new [CharScannerParser] returning `true` if the `keyword` was found and `false` otherwise (not `null` even though nothing was consumed!).
  /// @see #ofKeyword(String, boolean)
  /// @see #ofIgnoreKeyword(String, boolean)
  static CharScannerParser<Boolean> ofFlag(String keyword, boolean ignoreCase) {

    return new CharScannerParserFlag(keyword, ignoreCase);
  }

  /// @param keyword the optional keyword.
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  /// @return the new [CharScannerParserIgnore] returning `true` if the `keyword` was found. Otherwise the parser returns `null` due to its contract since
  ///         nothing was consumed. This is very similar to [#ofFlag(String)] but when used as first child of a sequence its [Boolean] result will not be
  ///         included in the arguments passed to the factory.
  /// @see #ofKeyword(String, boolean)
  /// @see #ofFlag(String)
  static CharScannerParserIgnore ofIgnoreKeyword(String keyword, boolean ignoreCase) {

    return new CharScannerParserIgnoreKeyword(keyword, ignoreCase);
  }

  /// @param keyword the optional keyword.
  /// @param ignoreCase - `true` to ignore the case, `false` otherwise.
  /// @return the new [CharScannerParserIgnore] returning `true` if the `keyword` was found. Otherwise the parser returns `null` due to its contract since
  ///         nothing was consumed. This is very similar to [#ofFlag(String)] but when used as first child of a sequence its [Boolean] result will not be
  ///         included in the arguments passed to the factory.
  /// @see #ofKeyword(String, boolean)
  /// @see #ofFlag(String)
  static CharScannerParser<Boolean> ofRequiredKeyword(String keyword, boolean ignoreCase) {

    return ofRequired(ofIgnoreKeyword(keyword, ignoreCase));
  }

  /// @return the new [CharScannerParserIgnore] ignoring whitespaces.
  static CharScannerParserIgnore ofIgnoreWhitespaces() {

    return CharScannerParserIgnoreChars.ofWhitespaces();
  }

  /// @param filter the [CharFilter] [accepting][CharFilter#accept(int)] the characters to ignore.
  /// @return the new [CharScannerParserIgnore].
  static CharScannerParserIgnore ofIgnore(CharFilter filter) {

    return ofIgnore(null, filter);
  }

  /// @param name the [parser-name][#getName()].
  /// @param filter the [CharFilter] [accepting][CharFilter#accept(int)] the characters to ignore.
  /// @return the new [CharScannerParserIgnore].
  static CharScannerParserIgnore ofIgnore(String name, CharFilter filter) {

    return new CharScannerParserIgnoreChars(name, filter);
  }

  /// @param name the [parser-name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @return the new [CharScannerParserIgnore].
  static CharScannerParserIgnore ofIgnoreBlock(String name, CharScannerBlockSyntax blockSyntax) {

    return new CharScannerParserBlockIgnore(name, blockSyntax);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param parser the {@link CharScannerParser} to make required (mandatory).
  /// @return the required [CharScannerParser].
  static <T> CharScannerParser<T> ofRequired(CharScannerParser<T> parser) {

    return CharScannerParserRequired.of(parser);
  }

  /// @param name the [parser-name][#getName()].
  /// @param syntax the [CharScannerBlockSyntax].
  /// @return the new [CharScannerParser] parsing the given `syntax` as [String] omitting [start][CharScannerBlockSyntax#start()] and
  ///         [end][CharScannerBlockSyntax#end()] and mapping [escape-sequences][CharScannerBlockSyntax#escape()].
  static CharScannerParser<String> ofBlock(String name, CharScannerBlockSyntax syntax) {

    return new CharScannerParserBlock(name, syntax);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][#getName()].
  /// @param choices the [List] of [CharScannerParser] as choices to aggregate.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofChoice(String name, List<CharScannerParser<? extends T>> choices) {

    return new CharScannerParserChoice<>(name, choices);
  }

  /// @param choices the [List] of [CharScannerParserIgnore] as choices to aggregate.
  /// @return the new [CharScannerParser].
  static CharScannerParserIgnore ofIgnoreChoice(List<CharScannerParserIgnore> choices) {

    return new CharScannerParserChoiceIgnore("ignore", choices);
  }

  /// @param name the [parser-name][#getName()].
  /// @param choices the [List] of [CharScannerParserIgnore] as choices to aggregate.
  /// @return the new [CharScannerParser].
  static CharScannerParserIgnore ofIgnoreChoice(String name, List<CharScannerParserIgnore> choices) {

    return new CharScannerParserChoiceIgnore(name, choices);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][#getName()].
  /// @param keyword2choice maps from the parsed keyword to the [CharScannerParser] to use for further parsing.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofChoiceKeyword(String name, Map<String, CharScannerParser<? extends T>> keyword2choice) {

    return ofChoiceKeyword(name, keyword2choice, ofIdentifier());
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][#getName()].
  /// @param keyword2choice maps from the parsed keyword to the [CharScannerParser] to use for further parsing.
  /// @param keywordParser the [identifier parser][#ofIdentifier(CharFilter)] to parse the keyword.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofChoiceKeyword(String name, Map<String, CharScannerParser<? extends T>> keyword2choice,
      CharScannerParser<String> keywordParser) {

    return ofChoiceKeyword(name, keyword2choice, keywordParser, CaseConversion.ORIGINAL_CASE);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][#getName()].
  /// @param keyword2choice maps from the parsed keyword to the [CharScannerParser] to use for further parsing.
  /// @param keywordParser the [identifier parser][#ofIdentifier(CharFilter)] to parse the keyword.
  /// @param caseConversion the [CaseConversion] used to convert the keywords case (for case insensitivity use e.g. [CaseConversion#LOWER_CASE] together with
  ///        lower-case keys in the given [Map]).
  /// @param ignoreParser the [CharScannerParserIgnore] used to consume ignored characters after the keyword and before invoking the mapped child parser.
  /// @param ignoreMode the [CharScannerIgnoreMode].
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofChoiceKeyword(String name, Map<String, CharScannerParser<? extends T>> keyword2choice,
      CharScannerParser<String> keywordParser, CaseConversion caseConversion) {

    return ofChoiceKeyword(name, keyword2choice, keywordParser, caseConversion, null);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][#getName()].
  /// @param keyword2choice maps from the parsed keyword to the [CharScannerParser] to use for further parsing.
  /// @param keywordParser the [identifier parser][#ofIdentifier(CharFilter)] to parse the keyword.
  /// @param caseConversion the [CaseConversion] used to convert the keywords case (for case insensitivity use e.g. [CaseConversion#LOWER_CASE] together with
  ///        lower-case keys in the given [Map]).
  /// @param ignoreParser the [CharScannerParserIgnore] used to consume ignored characters after the keyword and before invoking the mapped child parser.
  /// @param ignoreMode the [CharScannerIgnoreMode].
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofChoiceKeyword(String name, Map<String, CharScannerParser<? extends T>> keyword2choice,
      CharScannerParser<String> keywordParser, CaseConversion caseConversion, CharScannerParser<Boolean> ignoreParser) {

    CharScannerIgnoreMode mode = CharScannerIgnoreMode.REQUIRED;
    if (ignoreParser == null) {
      mode = CharScannerIgnoreMode.NONE;
    }
    return ofChoiceKeyword(name, keyword2choice, keywordParser, caseConversion, ignoreParser, mode);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param name the [parser-name][#getName()].
  /// @param keyword2choice maps from the parsed keyword to the [CharScannerParser] to use for further parsing.
  /// @param keywordParser the [identifier parser][#ofIdentifier(CharFilter)] to parse the keyword.
  /// @param caseConversion the [CaseConversion] used to convert the keywords case (for case insensitivity use e.g. [CaseConversion#LOWER_CASE] together with
  ///        lower-case keys in the given [Map]).
  /// @param ignoreParser the [CharScannerParserIgnore] used to consume ignored characters after the keyword and before invoking the mapped child parser.
  /// @param ignoreMode the [CharScannerIgnoreMode].
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<T> ofChoiceKeyword(String name, Map<String, CharScannerParser<? extends T>> keyword2choice,
      CharScannerParser<String> keywordParser, CaseConversion caseConversion, CharScannerParser<Boolean> ignoreParser, CharScannerIgnoreMode ignoreMode) {

    return new CharScannerParserChoiceKeyword<>(name, keyword2choice, keywordParser, caseConversion, ignoreParser, ignoreMode);
  }

  /// @param name the [parser-name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @return the new [CharScannerParserIgnore].
  static CharScannerParser<List<String>> ofList(String name, CharScannerBlockSyntax blockSyntax) {

    CharFilter blacklist = null;
    CharScannerIgnoreSyntax ignore = blockSyntax.ignore();
    if (ignore != null) {
      CharScannerParser<Boolean> ignoreParser = ignore.parser();
      if (ignoreParser instanceof CharScannerParserIgnoreChars ignoreChars) {
        blacklist = ignoreChars.getFilter();
      } else {
        throw new IllegalArgumentException("Use ofList with a simple CharFilter as ignore parser or provide an explicit child parser!");
      }
    }
    blacklist = composeFilter(blacklist, blockSyntax.separator(), "Separator");
    blacklist = composeFilter(blacklist, blockSyntax.start(), "Start");
    blacklist = composeFilter(blacklist, blockSyntax.end(), "End");
    CharFilter filter = blacklist.negate();
    return ofList(name, blockSyntax, ofIdentifier(filter), 0);
  }

  private static CharFilter composeFilter(CharFilter filter, String string, String pos) {

    if (string.isEmpty()) {
      return filter;
    }
    if (string.codePoints().count() != 1) {
      throw new IllegalArgumentException(pos + " must be one code-point but is '" + string + "'!");
    }
    int cp = string.codePointAt(0);
    CharFilter extraFilter = c -> c == cp;
    if (filter == null) {
      return extraFilter;
    }
    return filter.compose(extraFilter);
  }

  /// @param <T> type of the parsed list items.
  /// @param name the [parser-name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParser] to parse a single item of the list.
  /// @return the new [CharScannerParserIgnore].
  static <T> CharScannerParser<List<T>> ofList(String name, CharScannerBlockSyntax blockSyntax, CharScannerParser<T> child) {

    return ofList(name, blockSyntax, child, 0);
  }

  /// @param <T> type of the parsed list items.
  /// @param name the [parser-name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParser] to parse a single item of the list.
  /// @param min the minimum required list items.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<List<T>> ofList(String name, CharScannerBlockSyntax blockSyntax, CharScannerParser<T> child, int min) {

    return ofList(name, blockSyntax, child, min, DEFAULT_MAX);
  }

  /// @param <T> type of the parsed list items.
  /// @param name the [parser-name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParser] to parse a single item of the list.
  /// @param min the minimum required list items.
  /// @param max the maximum allowed list items.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParser<List<T>> ofList(String name, CharScannerBlockSyntax blockSyntax, CharScannerParser<T> child, int min, int max) {

    return new CharScannerParserList<>(name, blockSyntax, child, min, max);
  }

  /// @param name the [parser-name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParserIgnore] to parse a single item of the list.
  /// @return the new [CharScannerParserIgnore].
  static CharScannerParserIgnore ofIgnoreList(String name, CharScannerBlockSyntax blockSyntax, CharScannerParserIgnore child) {

    return ofIgnoreList(name, blockSyntax, child, 0);
  }

  /// @param name the [parser-name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParserIgnore] to parse a single item of the list.
  /// @param min the minimum required list items.
  /// @return the new [CharScannerParserIgnore].
  static CharScannerParserIgnore ofIgnoreList(String name, CharScannerBlockSyntax blockSyntax, CharScannerParserIgnore child, int min) {

    return ofIgnoreList(name, blockSyntax, child, 0, DEFAULT_MAX);
  }

  /// @param <T> type of the parsed list items.
  /// @param name the [parser-name][#getName()].
  /// @param blockSyntax the [CharScannerBlockSyntax].
  /// @param child the [CharScannerParserIgnore] to parse a single item of the list.
  /// @param min the minimum required list items.
  /// @param max the maximum allowed list items.
  /// @return the new [CharScannerParser].
  static <T> CharScannerParserIgnore ofIgnoreList(String name, CharScannerBlockSyntax blockSyntax, CharScannerParserIgnore child, int min, int max) {

    return new CharScannerParserListIgnore(name, blockSyntax, child, min, max);
  }

  /// @param name the [parser-name][#getName()].
  /// @param sequence the [List] with the [CharScannerParser]s to aggregate sequentially. See
  ///        [#ofSequence(String, List, CharScannerIgnoreSyntax, CharScannerSequneceFactory)] for further details.
  /// @param ignore the [CharScannerIgnoreSyntax] or `null` for none.
  /// @param factory the [CharScannerSequneceFactory].
  /// @return the new [CharScannerParser].
  @SuppressWarnings({ "unchecked", "rawtypes" })
  static CharScannerParserIgnore ofSequence(String name, List<? extends CharScannerParser<?>> sequence, CharScannerIgnoreSyntax ignore) {

    return new CharScannerParserSequenceIgnore(name, (List) sequence, ignore);
  }

  /// @param <T> type of the [parsed value][#parse(CharStreamScanner)].
  /// @param <A> type of the arguments of the sequence.
  /// @param <C> type of the [scanner context][CharStreamScanner#getContext()].
  /// @param name the [parser-name][#getName()].
  /// @param sequence the [List] with the [CharScannerParser]s to aggregate sequentially. Shall not be empty. If the first [CharScannerParser] returns `null` the
  ///        entire sequence gets skipped and the resulting parser will also return `null`. This is especially useful for sequences starting with a
  ///        [keyword][#ofKeyword(String)] and to combine multiple sequences as [choice][#ofChoice(String, List)]. Further parsers in the given list will be
  ///        treated optional. So if they return `null` the sequence will continue. In case you want to prevent this, make it
  ///        [required][#ofRequired(CharScannerParser)]. If a parser in this list is to be [ignored][#isIgnore()], its result will be ignored and not passed as
  ///        argument to the `factory`.
  /// @param ignore the [CharScannerIgnoreSyntax] or `null` for none.
  /// @param factory the [CharScannerSequneceFactory].
  /// @return the new [CharScannerParser].
  static <T, A, C> CharScannerParser<T> ofSequence(String name, List<? extends CharScannerParser<? extends A>> sequence, CharScannerIgnoreSyntax ignore,
      CharScannerSequneceFactory<T, A, C> factory) {

    return new CharScannerParserSequence<>(name, sequence, ignore, factory);
  }

}
