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
// SourceName: nl.talsmasoftware.umldoclet.uml.Field

/*
  CHANGES TO THE ORIGINAL FILE

  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (Field.java) is part of jada-uml module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.

  Changes: adaptation and redesign for Jada.
 */
package org.pdfclown.jada.uml.render.model;

import static java.util.Objects.requireNonNull;
import static org.pdfclown.common.util.Objects.nonNull;
import static org.pdfclown.jada.uml.render.model.Type.Classification.ENUM;

import java.io.IOException;
import org.pdfclown.common.util.io.IndentWriter;

/**
 * Model object for a Field in a UML class.
 *
 * @author Sjoerd Talsma (original implementation)
 * @author Stefano Chizzolini (adaptation and redesign for Jada)
 */
@SuppressWarnings("PointlessBitwiseExpression")
public class Field extends TypeMember {
  /**
   * (empty flag)
   */
  public static final int FLAG__NONE = 0;
  /**
   * Property (synthetic field).
   */
  public static final int FLAG__PROPERTY = 1 << 0;
  /**
   * Abstract (synthetic field).
   */
  public static final int FLAG__ABSTRACT = 1 << 1;

  private final int flags;

  public Field(Type containingType, String name, TypeName type, int flags) {
    super(containingType, name, requireNonNull(type, "`type`"));

    this.flags = flags;
  }

  @Override
  public TypeName getType() {
    return nonNull(super.getType());
  }

  /**
   * Gets whether this field matches the given flags.
   */
  public boolean isFlag(int value) {
    return (flags & value) == value;
  }

  @Override
  public IndentWriter writeTo(IndentWriter out) throws IOException {
    if (!getConfig().getFieldConfig().includes(getVisibility()))
      return out;

    return super.writeTo(out);
  }

  @Override
  protected IndentWriter writeTypeTo(IndentWriter out) throws IOException {
    return isEnumConst() ? out : super.writeTypeTo(out);
  }

  // SourceName: isEnumType
  private boolean isEnumConst() {
    return isStatic()
        && getParent().getClassification().equals(ENUM)
        && getType().equals(getParent().getName());
  }
}
