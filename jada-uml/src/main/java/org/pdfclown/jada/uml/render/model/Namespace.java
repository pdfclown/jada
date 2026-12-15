/*
 * Copyright 2016-2026 Talsma ICT
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
// SPDX-License-Identifier: Apache-2.0
// Component: UMLDoclet @ 6374a7c
// SourceName: nl.talsmasoftware.umldoclet.uml.Namespace

/*
  CHANGES TO THE ORIGINAL FILE

  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (Namespace.java) is part of jada-uml module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.

  Changes: adaptation and redesign for Jada.
 */
package org.pdfclown.jada.uml.render.model;

import static java.util.Objects.requireNonNull;
import static org.pdfclown.common.util.Chars.DOT;
import static org.pdfclown.common.util.Chars.SLASH;
import static org.pdfclown.common.util.Conditions.requireElement;
import static org.pdfclown.common.util.Exceptions.missing;
import static org.pdfclown.jada.core.util.lang.LangModels.MODULE__UNNAMED;
import static org.pdfclown.jada.uml.util.Plantumls.normalNs;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.lang.model.element.PackageElement;
import javax.lang.model.util.Elements;
import org.jspecify.annotations.Nullable;
import org.pdfclown.common.util.io.IndentWriter;

/**
 * UML namespace.
 * <p>
 * Corresponds to a Java package.
 * </p>
 *
 * @author Sjoerd Talsma (original implementation)
 * @author Stefano Chizzolini (adaptation and redesign for Jada)
 */
public class Namespace extends UmlNode {
  /**
   * Module names by package.
   * <p>
   * Caches module names for lookup.
   * </p>
   */
  private static final Map<String, String> packageModuleNames = new HashMap<>();

  private final String moduleName;
  private final String name;

  /**
   * @param moduleName
   *          (empty, for unnamed module; {@code null}, for automatic discovery).
   */
  public Namespace(@Nullable UmlNode parent, String name, @Nullable String moduleName) {
    super(parent);

    this.name = requireNonNull(name, "`name`").trim();
    this.moduleName = moduleName != null ? moduleName.trim()
        : packageModuleNames.computeIfAbsent(name,
            $k -> ModuleLayer.boot().modules().stream()
                .filter($ -> $.getPackages().contains($k))
                .findFirst().map(Module::getName).orElse(MODULE__UNNAMED));
  }

  /**
   * Gets the corresponding element.
   */
  public PackageElement asElement() {
    Elements elements = getConfig().getEnv().getElementUtils();
    var ret = moduleName.equals(MODULE__UNNAMED) ? elements.getPackageElement(name)
        : elements.getPackageElement(requireElement(elements.getModuleElement(moduleName),
            moduleName, "module"), name);
    if (ret == null)
      throw missing(moduleName + SLASH + name, "package");

    return ret;
  }

  /**
   * Gets whether this namespace contains the given type.
   */
  public boolean contains(@Nullable TypeName typeName) {
    return typeName != null && typeName.getQualifiedName().startsWith(name + DOT);
  }

  /**
   * @implNote Marked as final to enforce equivalence symmetry.
   */
  @Override
  public final boolean equals(@Nullable Object o) {
    return this == o || (o instanceof Namespace that
        && this.name.equals(that.name));
  }

  public String getModuleName() {
    return moduleName;
  }

  /**
   * Namespace name.
   *
   * @return Empty, if default package.
   */
  public String getName() {
    return name;
  }

  /**
   * @implNote Marked as final to enforce equivalence symmetry.
   */
  @Override
  public final int hashCode() {
    return name.hashCode();
  }

  @Override
  public IndentWriter writeTo(IndentWriter out) throws IOException {
    writeNameTo(out.append("package").space()).append('{').nl();
    writeChildrenTo(out.withIndent());
    out.append('}').nl();
    return out;
  }

  /**
   * Adds {@link #getName() name} to the diagram.
   *
   * @param out
   *          Output to append the package name to.
   * @return {@code out}
   */
  private IndentWriter writeNameTo(IndentWriter out) throws IOException {
    out.append(normalNs(name)).space();
    return out;
  }
}
