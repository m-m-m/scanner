/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.syntax;

import java.util.Objects;

import io.github.mmm.base.text.TextPositionType;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParserIgnore;
import io.github.mmm.scanner.parser.CharScannerSequneceFactory;

/// Configures how to use a [CharScannerParserIgnore] in a
/// [sequence][CharScannerParser#ofSequence(String, java.util.List, CharScannerIgnoreSyntax, CharScannerSequneceFactory)] or
/// [block][CharScannerParser#ofBlock(String, io.github.mmm.scanner.syntax.CharScannerBlockSyntax)]. The most common example is to ignore
/// [whitespaces][CharScannerParser#ofIgnoreWhitespaces()]. Via [CharScannerIgnoreMode] you can configure the ignoring at
/// [start][#prefix()], [between elements][#infix()], and at [end][#prefix()].
///
/// @param prefix [CharScannerIgnoreMode] applied to the start of the sequence or block.
/// @param infix [CharScannerIgnoreMode] applied between elements in the sequence or block.
/// @param suffix [CharScannerIgnoreMode] applied to the end of the sequence or block.
/// @param parser the [CharScannerParserIgnore] used according to this configuration.
/// @since 1.0.0
public record CharScannerIgnoreSyntax(CharScannerIgnoreMode prefix, CharScannerIgnoreMode infix, CharScannerIgnoreMode suffix,
    CharScannerParser<Boolean> parser) {

  /// The constructor.
  public CharScannerIgnoreSyntax {

    if (prefix == null) {
      prefix = CharScannerIgnoreMode.NONE;
    }
    if (infix == null) {
      infix = CharScannerIgnoreMode.NONE;
    }
    if (suffix == null) {
      suffix = CharScannerIgnoreMode.NONE;
    }
    Objects.requireNonNull(parser);
  }

  /// @param type the [TextPositionType] of the requested mode.
  /// @return the requested [CharScannerIgnoreMode].
  public CharScannerIgnoreMode getMode(TextPositionType type) {

    return switch (type) {
      case PREFIX -> this.prefix;
      case INFIX -> this.infix;
      case SUFFIX -> this.suffix;
      default -> throw new IllegalArgumentException(type.name());
    };
  }

  /// @param parser the value of [#parser()].
  /// @return the new [CharScannerIgnoreSyntax].
  public static CharScannerIgnoreSyntax ofAll(CharScannerParserIgnore parser) {

    return ofAll(CharScannerIgnoreMode.OPTIONAL, parser);
  }

  /// @param mode the [CharScannerIgnoreMode] used for [#prefix()], [#infix()], and [#suffix()].
  /// @param parser the value of [#parser()].
  /// @return the new [CharScannerIgnoreSyntax].
  public static CharScannerIgnoreSyntax ofAll(CharScannerIgnoreMode mode, CharScannerParserIgnore parser) {

    return new CharScannerIgnoreSyntax(mode, mode, mode, parser);
  }

  /// @param mode the [CharScannerIgnoreMode] used for [#prefix()], [#infix()], and [#suffix()].
  /// @param parser the value of [#parser()].
  /// @return the new [CharScannerIgnoreSyntax].
  public static CharScannerIgnoreSyntax ofInfix(CharScannerIgnoreMode mode, CharScannerParserIgnore parser) {

    assert (mode != null) && (mode != CharScannerIgnoreMode.NONE) : mode;
    return new CharScannerIgnoreSyntax(CharScannerIgnoreMode.NONE, mode, CharScannerIgnoreMode.NONE, parser);
  }
}
