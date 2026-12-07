/* Copyright (c) The m-m-m Team, Licensed under the Apache License, Version 2.0
 * http://www.apache.org/licenses/LICENSE-2.0 */
package io.github.mmm.scanner.parser.impl;

import java.util.List;

import io.github.mmm.base.filter.CharFilter;
import io.github.mmm.scanner.CharStreamScanner;
import io.github.mmm.scanner.parser.CharScannerParser;
import io.github.mmm.scanner.parser.CharScannerParserIgnore;

/// Implementation of [CharScannerParser] ignoring and [skipping][CharStreamScanner#skipWhile(CharFilter)] specific characters.
///
/// @since 1.0.0
public class CharScannerParserIgnoreList extends AbstractCharScannerParserChildren<Boolean, CharScannerParserIgnore> implements CharScannerParserIgnore {

  private final CharScannerParserIgnore required;

  private final boolean requirePrefix;

  private final boolean requireInfix;

  private final boolean requireSuffix;

  /// @param name the [name][#getName()].
  /// @param optionals the [List] of [ignoring][#isIgnore()] [CharScannerParser].
  /// @param required the required [ignoring][#isIgnore()] [CharScannerParser] or `null` if nothing is required.
  /// @param requirePrefix `true` if the `required` parser must match as prefix (at the start), `false` otherwise.
  /// @param requireInfix `true` if the `required` parser must match as infix (between each parser from `optionals`), `false` otherwise.
  /// @param requireSuffix `true` if the `required` parser must match as suffix (at the end), `false` otherwise.
  public CharScannerParserIgnoreList(String name, List<CharScannerParserIgnore> optionals, CharScannerParserIgnore required, boolean requirePrefix,
      boolean requireInfix, boolean requireSuffix) {

    super(name, optionals);
    this.required = required;
    this.requirePrefix = requirePrefix;
    this.requireInfix = requireInfix;
    this.requireSuffix = requireSuffix;
    if ((this.required == null) && (this.requirePrefix || this.requireInfix || this.requireSuffix)) {
      throw new IllegalArgumentException("Cannot require prefix, infix, or suffix if required parser is null.");
    }
  }

  @Override
  protected Boolean doParse(CharStreamScanner scanner) {

    int errorCount = 0;
    Boolean prefix = null;
    if (this.required != null) {
      prefix = this.required.parse(scanner);
      errorCount = addErrorCount(errorCount, prefix);
    }
    if (this.requirePrefix && !isTrue(prefix)) {
      errorCount = addError(scanner, "prefix", errorCount);
      return prefix;
    }
    Boolean infix = null;
    while (scanner.hasNext()) {
      Boolean hasOptional = parseOptionals(scanner);
      errorCount = addErrorCount(errorCount, hasOptional);
      if (hasOptional == null) {
        break;
      } else if (isTrue(hasOptional) && (this.required != null)) {
        Boolean foundInfix = this.required.parse(scanner);
        errorCount = addErrorCount(errorCount, foundInfix);
        if (isTrue(foundInfix)) {
          infix = foundInfix;
        } else if (this.requireInfix) {
          errorCount = addError(scanner, "infix", errorCount);
          return Boolean.FALSE; // fast fail
        }
      }
    }
    if (this.required != null) {
      Boolean suffix = null;
      if (infix == null) {
        suffix = prefix;
      } else {
        suffix = this.required.parse(scanner);
      }
      if (this.requireSuffix) {
        if (!isTrue(suffix)) {
          errorCount = addError(scanner, "suffix", errorCount);
        }
      } else if ((prefix == null) && (infix == null) && (suffix == null)) {
        errorCount = addError(scanner, "any", errorCount);
      }
    }
    if (errorCount == 0) {
      return Boolean.TRUE;
    }
    return Boolean.FALSE;
  }

  private int addError(CharStreamScanner scanner, String positionType, int errorCount) {

    scanner.addError("Required " + this.required + " at " + positionType + " position was not found.");
    return errorCount + 1;
  }

  private Boolean parseOptionals(CharStreamScanner scanner) {

    for (CharScannerParserIgnore optional : this.children) {
      Boolean result = optional.parse(scanner);
      if (result != null) {
        return result;
      }
    }
    return null;
  }

  // name = op1 | op2
  // name = required ( op1 | op2 )* // prefix
  // name = required ( ( op1 | op2 )* required )? // prefix + suffix
  // name = ( required ( op1 | op2 )? )* // prefix + infix
  // name = required ( ( op1 | op2 )? required )* // prefix + infix + suffix
  // name = ( ( op1 | op2 )? required )* // infix + suffix
  // name = ( ( op1 | op2 ) required )* // infix
  // name = ( op1 | op2 )* required // suffix

  @Override
  protected void appendDeclarationPrefix(StringBuilder sb) {

    if (this.requirePrefix) {
      if (this.requireInfix && !this.requireSuffix) {
        sb.append("( ");
      }
      sb.append(this.required);
      sb.append(" ( ");
      if (this.requireSuffix) {
        sb.append(" ( ");
      }
    } else if (this.requireInfix) {
      sb.append("( ( ");
    } else if (this.requireSuffix) {
      sb.append(" ( ");
    }
  }

  @Override
  protected void appendDeclarationInfix(StringBuilder sb) {

    sb.append(" | ");
  }

  @Override
  protected void appendDeclarationSuffix(StringBuilder sb) {

    if (this.requirePrefix) {
      sb.append(" )");
      if (this.requireInfix) {
        sb.append('?');
        if (this.requireSuffix) {
          sb.append(' ');
          sb.append(this.required);
          sb.append(" )*");
        }
      } else {
        sb.append('*');
        if (this.requireSuffix) {
          sb.append(' ');
          sb.append(this.required);
          sb.append(" )?");
        }
      }
    } else if (this.requireInfix) {
      sb.append("( ( ");
      sb.append(" )");
      if (this.requireSuffix) {
        sb.append('?');
      }
      sb.append(' ');
      sb.append(this.required);
      sb.append(" )*");
    } else if (this.requireSuffix) {
      sb.append(" )* ");
      sb.append(this.required);
    }
  }

}
