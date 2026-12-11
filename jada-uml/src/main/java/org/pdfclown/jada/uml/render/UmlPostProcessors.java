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
// SourceName: nl.talsmasoftware.umldoclet.uml.util.UmlPostProcessors

/*
  CHANGES TO THE ORIGINAL FILE

  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (UmlPostProcessors.java) is part of jada-uml module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.

  Changes: adaptation and redesign for Jada.
 */
package org.pdfclown.jada.uml.render;

import static org.apache.commons.lang3.StringUtils.uncapitalize;
import static org.pdfclown.common.util.Conditions.requireNotBlank;
import static org.pdfclown.common.util.Objects.equalsAny;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.pdfclown.common.util.annot.ReadOnly;
import org.pdfclown.jada.uml.render.model.Field;
import org.pdfclown.jada.uml.render.model.Method;
import org.pdfclown.jada.uml.render.model.ParameterList;
import org.pdfclown.jada.uml.render.model.ParameterList.Parameter;
import org.pdfclown.jada.uml.render.model.Type;
import org.pdfclown.jada.uml.render.model.TypeMember;
import org.pdfclown.jada.uml.render.model.TypeName;
import org.pdfclown.jada.uml.render.model.UmlNode;

/**
 * Post-processing functionality for generated UML models.
 *
 * @author Sjoerd Talsma (original implementation)
 * @author Stefano Chizzolini (adaptation and redesign for Jada)
 */
final class UmlPostProcessors {
  // SourceName: nl.talsmasoftware.umldoclet.uml.util.JavaBeanProperty
  /**
   * Representation of a property.
   * <p>
   * A JavaBeans property {@biblio.spec JAVA-BEANS} comprises read and write methods to access
   * object's state (either a field or dynamic information). This class represents a superset of
   * JavaBeans properties, as any method syntactically compatible with the JavaBeans specification,
   * no matter its visibility or concreteness, is detected as property.
   * </p>
   *
   * @author Sjoerd Talsma (original implementation)
   * @author Stefano Chizzolini (adaptation and redesign for Jada)
   * @implNote Contrary to the upstream project, non-public and abstract accessors are considered
   *           properties in order to make UML diagrams as terse and logically consistent as
   *           possible.
   */
  static class Property {
    /**
     * Detects the properties from the UML {@link Type} of a Java class.
     * <p>
     * The following members will be matched:
     * </p>
     * <ul>
     * <li>any {@linkplain Field field}</li>
     * <li>any getter {@linkplain Method method}</li>
     * <li>any setter {@linkplain Method method}</li>
     * </ul>
     *
     * @implNote Contrary to the upstream project (which requires properties to be public), members
     *           are considered properties no matter their visibility.
     */
    static Collection<Property> detectFrom(Type type) {
      var propertiesByName = new LinkedHashMap<String, Property>();
      type.getChildren().stream()
          .filter(TypeMember.class::isInstance)
          .map(TypeMember.class::cast)
          .forEach($typeMember -> propertyName($typeMember).ifPresent(
              $propertyName -> propertiesByName
                  .computeIfAbsent($propertyName, Property::new)
                  .add($typeMember)));
      return propertiesByName.values();
    }

    private static boolean isBooleanType(@Nullable TypeName type) {
      return type != null && equalsAny(type.getQualifiedName(), "boolean", "java.lang.Boolean");
    }

    private static @ReadOnly List<UmlNode> parameters(Method method) {
      return method.getChildren().stream()
          .filter(ParameterList.class::isInstance)
          .map(UmlNode::getChildren)
          .findFirst().orElse(List.of());
    }

    // SourceName: propertyNameOf
    /**
     * Gets the property name corresponding to the type member, if any.
     * <p>
     * {@linkplain Field} names are returned as-is; getter/setter {@linkplain Method methods} are
     * stripped of their prefix (that is, {@code "get"}, {@code "is"}, or {@code "set"}) and the
     * initial character is converted to lower-case.
     * </p>
     *
     * @implNote Contrary to the upstream project (which requires properties not to be abstract),
     *           abstract accessors are considered properties.
     */
    private static Optional<String> propertyName(TypeMember member) {
      var ret = Optional.<String>empty();
      if (member instanceof Field) {
        ret = Optional.of(member.getName());
      } else if (member instanceof Method method) {
        // SourceName: propertyNameOfAccessor(Method)
        if (!method.isStatic()) {
          String prefix = null;
          List<UmlNode> parameters = parameters(method);
          // Getter?
          if (method.getType() != null && parameters.isEmpty()) {
            // Generic getter?
            if (method.getName().startsWith("get")) {
              prefix = "get";
            }
            // Boolean getter?
            else if (isBooleanType(method.getType()) && method.getName().startsWith("is")) {
              prefix = "is";
            }
          }
          // Setter?
          else if (method.getName().startsWith("set") && parameters.size() == 1) {
            prefix = "set";
          }
          if (prefix != null && !prefix.equals(method.getName())) {
            ret = Optional.of(uncapitalize(method.getName().substring(prefix.length())));
          }
        }
      }
      return ret;
    }

    private @Nullable Method getter;
    private final String name;
    private @Nullable Method setter;

    private Property(String name) {
      this.name = requireNotBlank(name, "name");
    }

    // SourceName: replaceGetterAndSetterByField
    /**
     * Replaces getter and setter methods with the corresponding field in the parent type.
     *
     * @implNote Contrary to the upstream project, which requires both getter and setter to be
     *           present, replacement occurs even if only one of them is present; moreover,
     *           {@link Field#isDeprecated() deprecated} is set.
     */
    void replaceAccessorsWithField() {
      Method source = null;
      TypeName sourceType = null;
      if (getter != null) {
        source = getter;
        sourceType = getter.getType();
      } else if (setter != null) {
        source = setter;
        sourceType = ((Parameter) parameters(setter).get(0)).getType();
      }
      if (source != null) {
        if (sourceType == null)
          throw new NullPointerException("Property type (`%s` method)".formatted(source.getName()));

        Field field = new Field(source.getParent(), name, sourceType, Field.FLAG__PROPERTY
            | (source.isAbstract() ? Field.FLAG__ABSTRACT : Field.FLAG__NONE));
        {
          field.setVisibility(source.getVisibility());
          field.setDeprecated(source.isDeprecated());
        }
        field.getParent().removeChildren(this::isSameProperty);
        field.getParent().addChild(field);
      }
    }

    /**
     * Adds a detected {@link Method} to this property.
     * <p>
     * This method assumes that the member conforms to the correct naming convention for JavaBeans,
     * no additional check is performed.
     * </p>
     */
    private void add(TypeMember member) {
      if (member instanceof Method m) {
        if (member.getName().startsWith("set")) {
          setter = m;
        } else {
          getter = m;
        }
      }
    }

    /**
     * Tests whether the {@linkplain #propertyName(TypeMember) property name of} the UML node
     * matches the name of this property.
     *
     * @implNote Although this method accepts any {@link UmlNode}, only {@link Field} and
     *           {@link Method} instances can test positive.
     */
    private boolean isSameProperty(UmlNode node) {
      return node instanceof TypeMember typeMember
          && propertyName(typeMember).filter(name::equals).isPresent();
    }
  }

  // SourceName: javaBeanPropertiesAsFieldsPostProcessor
  /**
   * Replaces accessor {@linkplain Method methods} (that is, getters and setters) with corresponding
   * {@linkplain Field fields}.
   *
   * @implNote Contrary to the upstream project, non-public and abstract accessors are considered
   *           properties in order to make UML diagrams as terse and logically consistent as
   *           possible.
   */
  public static void propertiesAsFields(@Nullable Type type) {
    if (type == null)
      return;

    Property.detectFrom(type).stream()
        .sorted(Comparator.comparing($ -> $.name))
        .forEach(Property::replaceAccessorsWithField);
  }

  private UmlPostProcessors() {
  }
}
