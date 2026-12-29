/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser;

import io.github.mmm.scanner.CharStreamScanner;

/// Interface for an [ignoring][#isIgnore()] [CharScannerParser]. When creating complex parsers you typically should follow divide and conquer splitting your
/// work into smaller modular sub-parsers for single fragments of your grammar. Doing so often makes it complex to communicate between them and creating your AST
/// (abstract syntax tree) especially when you are using immutable types or things to build appear in a different order in your syntax than what is needed to
/// create AST nodes. Therefore we created [CharStreamScanner#getContext()] that allows your top-level parser to create a context object that can then be used by
/// all sub-parsres to communicate and contribute parsed payload and fragments. You can design such context to your own need following builder-pattern, etc. In
/// such case your sub-parsers only need to signal if they where successful or could not find what they have been looking for (e.g. if things are optional). That
/// is exactly what this interface is all about. Further, if [#isIgnore()] returns `true` then
/// [list-parsers][CharScannerParser#ofList(String, io.github.mmm.scanner.syntax.CharScannerBlockSyntax)] will not append their result to the arguments. If that
/// applies for all child-parsers not even a [list][java.util.List] needs to be created saving resources.
///
/// A [CharScannerParserIgnore] will [return][#parse(CharStreamScanner)] ...
///
/// * a [Boolean#TRUE] if the expected part to parse was found.
/// * `null` the expected payload was not found (and typically no character has been [consumed][CharStreamScanner#next()]).
/// * potentially [Boolean#FALSE] if characters have been consumed but were not in the expected format. E.g. two spaces were expected but only one was found.
///   Only relevant for advanced and tolerant parsers since otherwise you simply throw parsing exceptions right away.
///
/// @since 1.0.0
public interface CharScannerParserIgnore extends CharScannerParser<Boolean> {

  @Override
  default boolean isIgnore() {

    return true;
  }

}
