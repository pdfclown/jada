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
// SourceName: nl.talsmasoftware.umldoclet.uml.TypeMemberTest

/*
  CHANGES TO THE ORIGINAL FILE

  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (TypeMemberTest.java) is part of jada-uml module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.

  Changes: adaptation and redesign for Jada.
 */
package org.pdfclown.jada.uml.render.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.Test;
import org.pdfclown.jada.uml.__test.BaseTest;
import org.pdfclown.jada.uml.render.UmlPostProcessorsTest;

/**
 * @author Sjoerd Talsma (original implementation)
 * @author Stefano Chizzolini (adaptation and redesign for Jada)
 */
class TypeMemberTest extends BaseTest {
  private static class MinimalTypeMember extends TypeMember {
    private MinimalTypeMember(String name) {
      super(new Type(UmlPostProcessorsTest.UNNAMED, Type.Classification.CLASS,
          UmlPostProcessorsTest.typeName("Type")), name, null);
    }
  }

  // SourceName: testMinimalTypeMemberInstance
  @Test
  void _minimalTypeMemberInstance() {
    var minimalInstance = new MinimalTypeMember("name");

    assertThat(minimalInstance.hashCode(), is(new MinimalTypeMember("name").hashCode()));
    assertThat(minimalInstance, is(equalTo(new MinimalTypeMember("name"))));
    // TODO: newline rendering should be in the writeChildren logic, not the child itself
    //        assertThat(minimalInstance, hasToString("+name"));
  }
}
