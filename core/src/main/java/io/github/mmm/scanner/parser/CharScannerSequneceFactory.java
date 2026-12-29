package io.github.mmm.scanner.parser;

import java.util.Collection;
import java.util.List;

import io.github.mmm.scanner.CharStreamScanner;

/// Interface for a factory used to [create][#create(List, Object)] a specific AST node. **ATTENTION:** Also study the documentation of
/// [CharScannerParserIgnore] before designing your parsers and implementing this interface.
///
/// @param <T> type of the object to [create][#create(List, Object)].
/// @param <A> type of the arguments. Use [Void] for none.
/// @param <C> type of the [context][CharStreamScanner#getContext()].
/// @since 1.0.0
public interface CharScannerSequneceFactory<T, A, C> {

  /// Empty factory instance that always return `null`. Useful for a syntax that can be ignored (e.g. a comment or extra spaces).
  CharScannerSequneceFactory<Object, Void, Object> NONE = (_, _) -> null;

  /// Create the actual AST node from the given arguments. E.g. if this factory is creating a _function_ then the `children` could be the _arguments_ to the
  /// function.
  ///
  /// @param children the [Collection] with the child AST objects that have already been parsed. May be empty if no children were parsed.
  /// @param context the [scanner context][CharStreamScanner#getContext()].
  /// @return the created AST node. May also be `null` if
  T create(List<A> children, C context);

  /// @param <T> type of the object to create (will always be `null`).
  /// @return the [empty factory instance][#NONE] for type-safe usage.
  static <T> CharScannerSequneceFactory<Object, Void, Object> getNone() {

    return NONE;
  }

}
