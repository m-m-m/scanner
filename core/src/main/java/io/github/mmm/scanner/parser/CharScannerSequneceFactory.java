package io.github.mmm.scanner.parser;

import java.util.Collection;
import java.util.List;

/// Interface for a factory used to [create][#create(List)] a specific AST node.
///
/// @param <T> type of the object to [create][#create(List)].
/// @param <C> type of the children. Use [Void] for no children.
/// @since 1.0.0
public interface CharScannerSequneceFactory<T, C> {

  /// Empty factory instance that always return `null`. Useful for a syntax that can be ignored (e.g. a comment or
  /// extra spaces).
  CharScannerSequneceFactory<Object, Void> NONE = (_) -> null;

  /// Create the actual AST node from the given arguments. E.g. if this factory is creating a _function_ then the
  /// `children` could be the _arguments_ to the function.
  ///
  /// @param children the [Collection] with the child AST objects that have already been parsed. May be empty if no
  ///        children were parsed.
  /// @return the created AST node. May also be `null` if
  T create(List<C> children);

  /// @param <T> type of the object to create (will always be `null`).
  /// @return the [empty factory instance][#NONE] for type-safe usage.
  static <T> CharScannerSequneceFactory<Object, Void> getNone() {

    return NONE;
  }

}
