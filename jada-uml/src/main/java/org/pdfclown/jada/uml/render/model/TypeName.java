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
// SourceName: nl.talsmasoftware.umldoclet.uml.TypeName

/*
  CHANGES TO THE ORIGINAL FILE

  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (TypeName.java) is part of jada-uml module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.

  Changes: adaptation and redesign for Jada.
 */
package org.pdfclown.jada.uml.render.model;

import static java.util.Objects.requireNonNull;
import static org.apache.commons.lang3.StringUtils.isEmpty;
import static org.pdfclown.common.util.Chars.DOT;
import static org.pdfclown.common.util.Exceptions.runtime;
import static org.pdfclown.common.util.Objects.nonNull;
import static org.pdfclown.common.util.Objects.textLiteral;
import static org.pdfclown.jada.core.internal.temp.util.Objects.sqnd;

import java.io.IOException;
import org.jspecify.annotations.Nullable;
import org.pdfclown.common.util.annot.Snapshot;
import org.pdfclown.jada.uml.UmlConfig.TypeMode;

/**
 * Class representing a type name.
 * <p>
 * This is less simple than it sounds: A type basically has a 'qualified name' and a 'simple name'
 * (these may be equal).
 * </p>
 * <p>
 * Also, if the type is a generic type, the actual type parameters can be seen as 'part' of the
 * name: The names of {@code List<String>} and {@code List<Integer>} are different, while in Java
 * the actual types are equal (due to erasure of the generic type).
 * </p>
 *
 * @author Sjoerd Talsma (original implementation)
 * @author Stefano Chizzolini (adaptation and redesign for Jada)
 */
public class TypeName {
  /**
   * Array representation.
   *
   * @author Sjoerd Talsma (original implementation)
   * @author Stefano Chizzolini (adaptation and redesign for Jada)
   */
  public static class Array extends TypeName {
    /**
     * Creates an instance with the given component type.
     */
    public static Array of(TypeName componentType) {
      return new Array(requireNonNull(componentType, "`componentType`"));
    }

    private Array(TypeName componentType) {
      super(componentType.packageName, componentType.simpleName, componentType.qualifiedName,
          componentType.typeParameters);
    }

    @Override
    protected String toUml(@Nullable TypeMode mode, @Nullable Namespace namespace) {
      return super.toUml(mode, namespace) + "[]";
    }
  }

  /**
   * Variable representation.
   *
   * @author Sjoerd Talsma (original implementation)
   * @author Stefano Chizzolini (adaptation and redesign for Jada)
   */
  public static class Variable extends TypeName {
    /**
     * Creates an upper-bound variable.
     *
     * @param bound
     *          Upper bound.
     */
    public static Variable extendsBound(String variable, TypeName bound) {
      return new Variable(variable, requireNonNull(bound, "`bound`"), true);
    }

    /**
     * Creates a lower-bound variable.
     *
     * @param bound
     *          Lower bound.
     */
    public static Variable superBound(String variable, TypeName bound) {
      return new Variable(variable, requireNonNull(bound, "`bound`"), false);
    }

    // SourceName: isExtends
    private final boolean extends_;
    private final String variable;

    private Variable(String variable, TypeName bound, boolean extends_) {
      super(requireNonNull(bound, "`bound`").packageName, bound.simpleName, bound.qualifiedName,
          bound.typeParameters);

      this.variable = variable;
      this.extends_ = extends_;
    }

    @Override
    public boolean equals(@Nullable Object o) {
      return super.equals(o)
          && this.extends_ == nonNull((Variable) o).extends_;
    }

    @Override
    protected String toUml(@Nullable TypeMode mode, @Nullable Namespace namespace) {
      return "%s %s %s".formatted(variable, extends_ ? "extends" : "super",
          super.toUml(mode, namespace));
    }
  }

  private static boolean isMarkupTag(String value) {
    return value.equalsIgnoreCase("<u")
        || value.equalsIgnoreCase("<b")
        || value.equalsIgnoreCase("<i");
  }

  private static boolean isQualified(@Nullable TypeMode mode) {
    return mode != null && mode.name().startsWith("QUALIFIED");
  }

  // SourceName: packagename
  private final String packageName;
  // SourceName: qualified
  private final String qualifiedName;
  // SourceName: simple
  private final String simpleName;
  // SourceName: generics
  private final TypeName[] typeParameters;

  public TypeName(String packageName, String simpleName, String qualifiedName,
      TypeName... typeParameters) {
    this.packageName = requireNonNull(packageName, "`packageName`");
    this.simpleName = requireNonNull(simpleName, "`simpleName`");
    this.qualifiedName = requireNonNull(qualifiedName, "`qualifiedName`");
    this.typeParameters = requireNonNull(typeParameters, "`typeParameters`").clone();
  }

  /**
   * @implNote In order to enforce equivalence symmetry yet allow non-isomorphic inheritability,
   *           {@code o} is compared by exact class match — this violates the Liskov Substitution
   *           Principle, but is the lesser evil.
   */
  @Override
  @SuppressWarnings("EqualsGetClass")
  public boolean equals(@Nullable Object o) {
    return this == o || (o != null && this.getClass() == o.getClass()
        && this.qualifiedName.equals(((TypeName) o).qualifiedName));
  }

  /**
   * Enclosed name.
   * <p>
   * Corresponds to the simple name of the type, qualified by the enclosed name of its enclosing
   * type.
   * </p>
   */
  public String getEnclosedName() {
    return sqnd(qualifiedName, packageName);
  }

  /**
   * Package name.
   */
  public String getPackageName() {
    return packageName;
  }

  /**
   * Qualified name.
   */
  public String getQualifiedName() {
    return qualifiedName;
  }

  /**
   * Gets the qualified name, possibly combining {@link #getPackageName() packageName} and
   * {@link #getQualifiedName() qualifiedName}.
   */
  public String getQualifiedName(@Nullable String separator) {
    int plen = packageName.length();
    return qualifiedName.length() > plen && plen > 0 && !isEmpty(separator)
        ? packageName + separator + qualifiedName.substring(plen + 1)
        : qualifiedName;
  }

  /**
   * Simple name.
   */
  public String getSimpleName() {
    return simpleName;
  }

  // SourceName: getGenerics
  /**
   * Type variables declared by the generic declaration of the type.
   */
  public TypeName @Snapshot [] getTypeParameters() {
    return typeParameters.clone();
  }

  @Override
  public int hashCode() {
    return qualifiedName.hashCode();
  }

  @Override
  public String toString() {
    return toUml(TypeMode.SIMPLE, null);
  }

  /**
   * Generates the UML representation of this element.
   */
  protected String toUml(@Nullable TypeMode mode, @Nullable Namespace namespace) {
    var output = new StringBuilder();
    if (mode == null) {
      mode = TypeMode.SIMPLE;
    }
    if (!TypeMode.NONE.equals(mode)) {
      try {
        if (namespace != null && this.qualifiedName.startsWith(namespace.getName() + DOT)) {
          output.append(this.qualifiedName.substring(namespace.getName().length() + 1));
        } else if (isQualified(mode)) {
          output.append(this.qualifiedName);
        } else {
          output.append(this.simpleName);
        }
        writeGenericsTo(output, TypeMode.QUALIFIED_GENERICS.equals(mode) ? mode : TypeMode.SIMPLE);
      } catch (IOException ex) {
        throw runtime("Type name {} writing FAILED", textLiteral(qualifiedName), ex);
      }
    }
    return output.toString();
  }

  private <A extends Appendable> A writeGenericsTo(A output, TypeMode mode)
      throws IOException {
    if (typeParameters.length > 0) {
      StringBuilder buffer = new StringBuilder();
      String sep = "<";
      for (TypeName generic : typeParameters) {
        buffer.append(sep).append(generic.toUml(mode, null));
        sep = ", ";
      }
      String res = buffer.toString();
      if (isMarkupTag(res)) {
        res = "<\u200B" + res.substring(1) /*
                                            * Inserts zero-width-space character between '<' and
                                            * markup character
                                            */;
      }
      output.append(res).append(">");
    }
    return output;
  }
}
