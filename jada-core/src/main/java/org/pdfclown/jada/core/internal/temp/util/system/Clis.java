/*
  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (Clis.java) is part of jada-core module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.
 */
package org.pdfclown.jada.core.internal.temp.util.system;

import static org.apache.commons.lang3.SystemUtils.IS_OS_WINDOWS;
import static org.pdfclown.common.util.Exceptions.wrongArg;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Command-line utilities.
 *
 * @author Stefano Chizzolini
 */
public class Clis {
  private static final Predicate<String> IS_WINDOWS_ABSOLUTE_PATH =
      Pattern.compile("^(?:[A-Za-z]:[\\\\/]|\\\\\\\\)").asPredicate();

  /**
   * Parses a location, no matter whether it exists.
   *
   * @return Either {@link URI} or {@link Path}.
   * @throws IllegalArgumentException
   *           if {@code value} is invalid.
   */
  public static Object parseLocation(String value) {
    try {
      URI uri = new URI(value);
      if (uri.isAbsolute()) {
        //noinspection ResultOfMethodCallIgnored
        uri.toURL() /* Fails on unknown protocols, including drive letters */;
        return uri;
      }
    } catch (URISyntaxException | MalformedURLException ex) {
      /*
       * Scheme (that is, not a drive letter as in "C://docs")?
       *
       * NOTE: Avoids malformed paths from hierarchical schemes.
       */
      if (value.indexOf("://") > 1)
        throw wrongArg(null, value, null, ex);
    }
    /*
     * Windows-like path in non-Windows system?
     *
     * NOTE: Avoids spurious paths (Windows-like paths as "C:/docs/file.pdf" would be handled as
     * relative paths in Unix filesystem).
     */
    if (IS_WINDOWS_ABSOLUTE_PATH.test(value) && !IS_OS_WINDOWS)
      throw wrongArg(null, value, "Unexpected Windows-like path");

    try {
      return Path.of(value);
    } catch (InvalidPathException ex) {
      throw wrongArg(null, value, null, ex);
    }
  }
}
