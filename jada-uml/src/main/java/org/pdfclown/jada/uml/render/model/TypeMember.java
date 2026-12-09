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
// SourceName: nl.talsmasoftware.umldoclet.uml.TypeMember

/*
  CHANGES TO THE ORIGINAL FILE

  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (TypeMember.java) is part of jada-uml module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.

  Changes: adaptation and redesign for Jada.
 */
package org.pdfclown.jada.uml.render.model;

import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;
import static org.pdfclown.common.util.Exceptions.wrongArg;

import java.io.IOException;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import org.pdfclown.common.util.io.IndentWriter;
import org.pdfclown.jada.uml.UmlConfig.Visibility;

/**
 * Model object for a Field or Method in a UML class.
 *
 * @author Sjoerd Talsma (original implementation)
 * @author Stefano Chizzolini (adaptation and redesign for Jada)
 */
public abstract class TypeMember extends UmlNode {
  // SourceName: isDeprecated
  private boolean deprecated;
  private final String name;
  // SourceName: isStatic
  private boolean static_;
  private @Nullable TypeName type;
  private @Nullable Visibility visibility;

  /**
   * @param type
   *          Declaration type (field) or return type (method); {@code null}, if void method.
   */
  protected TypeMember(@Nullable Type containingType, String name, @Nullable TypeName type) {
    super(containingType);

    name = requireNonNull(name, "`name`").trim();
    if (name.isEmpty())
      throw wrongArg("name", name, "INVALID (empty) for member of {}",
          containingType != null ? containingType.getName() : type != null ? type : "?");

    this.name = name;
    this.type = type;
  }

  /**
   * @implNote In order to enforce equivalence symmetry yet allow non-isomorphic inheritability,
   *           {@code o} is compared by exact class match — this violates the Liskov Substitution
   *           Principle, but is the lesser evil.
   */
  @Override
  @SuppressWarnings("EqualsGetClass")
  public boolean equals(@Nullable Object o) {
    if (this == o)
      return true;
    else if (o == null || this.getClass() != o.getClass())
      return false;

    var that = (TypeMember) o;
    return Objects.equals(this.getParent(), that.getParent())
        && this.name.equals(that.name);
  }

  public String getName() {
    return name;
  }

  public @Nullable TypeName getType() {
    return type;
  }

  public Visibility getVisibility() {
    return requireNonNullElse(visibility, Visibility.PUBLIC);
  }

  @Override
  public int hashCode() {
    return Objects.hash(getParent(), name);
  }

  public boolean isDeprecated() {
    return deprecated;
  }

  @Override
  public boolean isEmpty() {
    return false;
  }

  public boolean isStatic() {
    return static_;
  }

  public void setDeprecated(boolean value) {
    deprecated = value;
  }

  public void setStatic(boolean value) {
    static_ = value;
  }

  public void setVisibility(Visibility value) {
    visibility = value;
  }

  @Override
  public IndentWriter writeTo(IndentWriter out) throws IOException {
    if (static_) {
      out.append("{static}").space();
    }
    out.append(umlVisibility());
    if (deprecated) {
      out.append("--").append(name).append("--");
    } else {
      out.append(name);
    }
    writeParametersTo(out);
    writeTypeTo(out);
    out.nl();
    return out;
  }

  /**
   * Writes parameters to the given writer.
   */
  protected IndentWriter writeParametersTo(IndentWriter out) throws IOException {
    return out;
  }

  /**
   * Writes {@link #getType() type} to the given writer.
   */
  protected IndentWriter writeTypeTo(IndentWriter out) throws IOException {
    if (type != null) {
      out.append(": ").append(type.toString());
    }
    return out;
  }

  void replaceParameterizedType(@Nullable TypeName from, TypeName to) {
    if (from != null && from.equals(this.type)) {
      this.type = to;
    }
  }

  private String umlVisibility() {
    return switch (getVisibility()) {
      case PRIVATE -> "-";
      case PROTECTED -> "#";
      case PACKAGE_PRIVATE -> "~";
      default /* assume PUBLIC */ -> "+";
    };
  }
}
