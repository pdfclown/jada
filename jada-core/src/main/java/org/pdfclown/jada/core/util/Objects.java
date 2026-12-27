/*
  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (Objects.java) is part of jada-core module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.
 */
package org.pdfclown.jada.core.util;

import static org.pdfclown.common.util.Chars.DOT;
import static org.pdfclown.common.util.Exceptions.wrongArg;
import static org.pdfclown.common.util.Objects.subTypes;
import static org.pdfclown.common.util.Objects.textLiteral;
import static org.pdfclown.common.util.Objects.xcast;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;

/**
 * Object utilities.
 *
 * @author Stefano Chizzolini
 */
public final class Objects {
  private enum TypesSingleton {
    INSTANCE;

    @SuppressWarnings("ImmutableEnumChecker")
    final ScanResult value = new ClassGraph()
        .enableClassInfo()
        .addClassLoader(Objects.class.getClassLoader())
        .scan();
  }

  /**
   * Gets concrete type descendants in Jada doclet classpath.
   * <p>
   * Useful to discover implementations of Jada-related types.
   * </p>
   *
   * @param type
   *          Type (either class or interface) whose descendants are searched.
   * @implNote For the sake of efficiency, system types are excluded from the classpath search.
   */
  public static <T> Stream<Class<? extends T>> realSubTypes(Class<T> type) {
    //noinspection Convert2MethodRef
    return subTypes(type, types())
        .filter($ -> !Modifier.isAbstract($.getModifiers()))
        .map($ -> xcast($) /* WARN: DO NOT convert to `Objects::xcast` (malfunction hazard!) */);
  }

  /**
   * Gets the simply qualified class name from a fully qualified one.
   *
   * @throws IllegalArgumentException
   *           if {@code packageName} is incompatible with {@code fqn}.
   */
  public static String sqnd(String fqn, String packageName) {
    if (packageName.isEmpty())
      return fqn;
    else if (fqn.startsWith(packageName) && fqn.charAt(packageName.length()) == DOT)
      return fqn.substring(packageName.length() + 1);
    else
      throw wrongArg("packageName", packageName, "incompatible with `fqn` ({})", textLiteral(fqn));
  }

  /**
   * Types available in Jada doclet classpath.
   *
   * @implNote For the sake of efficiency, system types are excluded from the classpath search.
   */
  public static ScanResult types() {
    return TypesSingleton.INSTANCE.value;
  }

  private Objects() {
  }
}
