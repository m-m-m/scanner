package io.github.mmm.scanner.parser;

/// Interface for a factory used to [create][#create(String)] a specific AST token.
///
/// @param <T> type of the object to [create][#create(String)].
/// @since 1.0.0
public interface CharScannerTokenFactory<T> {

  /// Identify factory instance that maps the token to itself.
  CharScannerTokenFactory<String> IDENTITY = s -> s;

  /// Create the actual AST node from the given token.
  ///
  /// @param token the parsed token.
  /// @return the created AST node.
  T create(String token);

}
