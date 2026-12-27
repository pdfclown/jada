/*
  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (Objects.java) is part of jada-core module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.
 */
package org.pdfclown.jada.core.internal.temp.util;

import static org.pdfclown.common.util.Chars.DOLLAR;
import static org.pdfclown.common.util.Chars.DOT;
import static org.pdfclown.common.util.Exceptions.wrongArg;
import static org.pdfclown.common.util.Objects.found;
import static org.pdfclown.common.util.Objects.textLiteral;
import static org.pdfclown.common.util.Strings.NULL;

import org.jspecify.annotations.Nullable;

/**
 * @author Stefano Chizzolini
 */
public class Objects {
  /**
   * Gets the dotted simply-qualified class name from a generic class name.
   * <p>
   * Corresponds to the {@linkplain Class#getSimpleName() simple class name} qualified with its
   * enclosing classes till the top level; if it contains any inner-class binary name separator ($),
   * behaves like {@link org.pdfclown.common.util.Objects#sqnd(String)}, otherwise strips the
   * {@code packageName}.
   * </p>
   *
   * @throws IllegalArgumentException
   *           if {@code packageName} is needed for resolution yet incompatible with
   *           {@code typeName}.
   */
  public static String sqnd(@Nullable String typeName, String packageName) {
    if (typeName == null)
      return NULL;
    else if (found(typeName.indexOf(DOLLAR)))
      return org.pdfclown.common.util.Objects.sqnd(typeName);
    else if (packageName.isEmpty())
      return typeName;
    else if (typeName.length() > packageName.length() && typeName.startsWith(packageName)
        && typeName.charAt(packageName.length()) == DOT)
      return typeName.substring(packageName.length() + 1);
    else
      throw wrongArg("packageName", packageName, "incompatible with `typeName` ({})",
          textLiteral(typeName));
  }
}
