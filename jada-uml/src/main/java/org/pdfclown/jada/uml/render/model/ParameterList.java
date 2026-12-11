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
// SourceName: nl.talsmasoftware.umldoclet.uml.Parameters

/*
  CHANGES TO THE ORIGINAL FILE

  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (Parameters.java) is part of jada-uml module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.

  Changes: adaptation and redesign for Jada.
 */
package org.pdfclown.jada.uml.render.model;

import static org.pdfclown.common.util.Chars.COLON;
import static org.pdfclown.common.util.Chars.COMMA;
import static org.pdfclown.common.util.Chars.ROUND_BRACKET_CLOSE;
import static org.pdfclown.common.util.Chars.ROUND_BRACKET_OPEN;
import static org.pdfclown.common.util.Chars.SPACE;
import static org.pdfclown.common.util.Strings.ELLIPSIS;
import static org.pdfclown.common.util.Strings.EMPTY;
import static org.pdfclown.common.util.Strings.S;

import java.io.IOException;
import org.jspecify.annotations.Nullable;
import org.pdfclown.common.util.io.IndentWriter;
import org.pdfclown.jada.uml.UmlConfig.MethodConfig;
import org.pdfclown.jada.uml.UmlConfig.TypeMode;

/**
 * Parameters.
 *
 * @author Sjoerd Talsma (original implementation)
 * @author Stefano Chizzolini (adaptation and redesign for Jada)
 */
public class ParameterList extends UmlNode {
  /**
   * Parameter.
   *
   * @author Sjoerd Talsma (original implementation)
   * @author Stefano Chizzolini (adaptation and redesign for Jada)
   */
  public class Parameter extends UmlNode {
    private final @Nullable String name;
    private @Nullable TypeName type;

    private Parameter(@Nullable String name, @Nullable TypeName type) {
      super(ParameterList.this);

      this.name = name;
      this.type = type;
    }

    /**
     * Parameter name.
     */
    public @Nullable String getName() {
      return name;
    }

    /**
     * Parameter type.
     */
    public @Nullable TypeName getType() {
      return type;
    }

    @Override
    public IndentWriter writeTo(IndentWriter out) throws IOException {
      String sep = EMPTY;
      MethodConfig methodConfig = getConfig().getMethodConfig();
      if (name != null
          && MethodConfig.ParamNameMode.BEFORE_TYPE.equals(methodConfig.getParamNameMode())) {
        out.append(name);
        sep = S + COLON + SPACE;
      }
      if (type != null && !TypeMode.NONE.equals(methodConfig.getParamTypeMode())) {
        String typeUml = type.toUml(methodConfig.getParamTypeMode(), null);
        if (varArgs && typeUml.endsWith("[]")) {
          typeUml = typeUml.substring(0, typeUml.length() - 2) + ELLIPSIS;
        }
        out.append(sep).append(typeUml);
        sep = S + SPACE;
      }
      if (name != null
          && MethodConfig.ParamNameMode.AFTER_TYPE.equals(methodConfig.getParamNameMode())) {
        out.append(sep).append(name);
      }
      return out;
    }
  }

  // SourceName: varargs
  private boolean varArgs;

  public ParameterList(@Nullable UmlNode parent) {
    super(parent);
  }

  /**
   * Adds a new parameter.
   */
  public ParameterList add(String name, TypeName type) {
    addChild(new Parameter(name, type));
    return this;
  }

  @Override
  public void addChild(UmlNode child) {
    if (child instanceof Parameter) {
      super.addChild(child);
    }
  }

  @Override
  public boolean isEmpty() {
    return false;
  }

  /**
   * Whether this parameter list allows a variable number of arguments.
   */
  public boolean isVarArgs() {
    return varArgs;
  }

  // SourceName: varargs
  /**
   * Sets {@link #isVarArgs() varArgs}.
   */
  public ParameterList setVarArgs(boolean value) {
    varArgs = value;
    return this;
  }

  @Override
  public IndentWriter writeChildrenTo(IndentWriter out) throws IOException {
    out.append(ROUND_BRACKET_OPEN);
    String sep = EMPTY;
    for (UmlNode param : getChildren()) {
      param.writeTo(out.append(sep));
      sep = S + COMMA + SPACE;
    }
    out.append(ROUND_BRACKET_CLOSE);
    return out;
  }

  @Override
  public IndentWriter writeTo(IndentWriter out) throws IOException {
    return writeChildrenTo(out);
  }

  void replaceParameterizedType(@Nullable TypeName from, TypeName to) {
    if (from != null) {
      getChildren().stream()
          .filter(Parameter.class::isInstance).map(Parameter.class::cast)
          .filter($ -> from.equals($.type))
          .forEach($ -> $.type = to);
    }
  }
}
