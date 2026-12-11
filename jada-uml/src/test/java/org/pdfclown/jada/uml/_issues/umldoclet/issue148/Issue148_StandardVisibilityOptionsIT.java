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
// SourceName: nl.talsmasoftware.umldoclet.features.Issue148StandardIncludeOptionsTest

/*
  CHANGES TO THE ORIGINAL FILE

  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (Issue148_StandardVisibilityOptionsIT.java) is part of jada-uml module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.

  Changes: adaptation and redesign for Jada.
 */
package org.pdfclown.jada.uml._issues.umldoclet.issue148;

import static java.nio.file.Files.exists;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.pdfclown.common.util.io.Files.FILE_EXTENSION__HTML;
import static org.pdfclown.jada.uml.UmlConfig.OPTION__PROPERTIES_FLATTENED;
import static org.pdfclown.jada.uml.__test.Utils.pumlLink;
import static org.pdfclown.jada.uml.internal.Internals.FILENAME__PACKAGE;
import static org.pdfclown.jada.uml.internal.util.io.Files.FILE_EXTENSION__PLANTUML;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.pdfclown.jada.uml.__test.BaseIT;

/**
 * Test the include options by the Standard doclet.
 * <p>
 * Verify that the visibility is interpreted the same by the UML doclet.
 * </p>
 * <p>
 * The options to be supported:
 * </p>
 * <ul>
 * <li>{@code -package}</li>
 * <li>{@code -private}</li>
 * <li>{@code -protected}</li>
 * <li>{@code -public}</li>
 * <li>{@code --show-types [private|protected|package|all]}</li>
 * <li>{@code --show-members [private|protected|package|all]}</li>
 * </ul>
 *
 * @author Sjoerd Talsma (original implementation)
 * @author Stefano Chizzolini (adaptation and redesign for Jada)
 */
public class Issue148_StandardVisibilityOptionsIT extends BaseIT {
  Issue148_StandardVisibilityOptionsIT() {
    super(Issue148_StandardVisibilityOptionsIT.class.getPackageName());
  }

  // SourceName: testOptionPackage
  @Test
  void _option__package() {
    runJavadoc("-package");
    {
      String puml = outputContent(getEnv().outputName(
          FILENAME__PACKAGE + FILE_EXTENSION__PLANTUML));

      assertThat(puml, allOf(
          not(containsString(pumlLink("Access.PrivateClass"))),
          containsString(pumlLink("PackageProtectedClass")),
          containsString(pumlLink("Access.ProtectedClass")),
          containsString(pumlLink("PublicClass"))));
      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, containsString("~packageProtectedField"));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, containsString("~getPackageProtectedValue()"));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
    {
      String puml = outputContent(getEnv().outputName(
          "PackageProtectedClass" + FILE_EXTENSION__PLANTUML));

      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, containsString("~packageProtectedField"));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, containsString("~getPackageProtectedValue()"));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
  }

  // SourceName: testOptionPrivate
  @Test
  void _option__private() {
    runJavadoc("-private");
    {
      String puml = outputContent(getEnv().outputName(
          FILENAME__PACKAGE + FILE_EXTENSION__PLANTUML));

      assertThat(puml, allOf(
          containsString(pumlLink("Access.PrivateClass")),
          containsString(pumlLink("PackageProtectedClass")),
          containsString(pumlLink("Access.ProtectedClass")),
          containsString(pumlLink("PublicClass"))));
      assertThat(puml, containsString("-privateField"));
      assertThat(puml, containsString("~packageProtectedField"));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, containsString("-getPrivateValue()"));
      assertThat(puml, containsString("~getPackageProtectedValue()"));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
    {
      String puml = outputContent(getEnv().outputName(
          "Access.PrivateClass" + FILE_EXTENSION__PLANTUML));

      assertThat(puml, containsString("-privateField"));
      assertThat(puml, containsString("~packageProtectedField"));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, containsString("-getPrivateValue()"));
      assertThat(puml, containsString("~getPackageProtectedValue()"));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
  }

  // SourceName: testOptionProtected
  @Test
  void _option__protected() {
    runJavadoc("-protected");
    {
      String puml = outputContent(getEnv().outputName(
          FILENAME__PACKAGE + FILE_EXTENSION__PLANTUML));

      assertThat(puml, allOf(
          not(containsString(pumlLink("Access.PrivateClass"))),
          not(containsString(pumlLink("PackageProtectedClass"))),
          containsString(pumlLink("Access.ProtectedClass")),
          containsString(pumlLink("PublicClass"))));
      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
    {
      String puml = outputContent(getEnv().outputName(
          "Access.ProtectedClass" + FILE_EXTENSION__PLANTUML));

      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
  }

  // SourceName: testOptionPublic
  @Test
  void _option__public() {
    runJavadoc("-public");
    {
      String puml = outputContent(getEnv().outputName(
          FILENAME__PACKAGE + FILE_EXTENSION__PLANTUML));

      assertThat(puml, allOf(
          not(containsString(pumlLink("Access.PrivateClass"))),
          not(containsString(pumlLink("PackageProtectedClass"))),
          not(containsString(pumlLink("Access.ProtectedClass"))),
          containsString(pumlLink("PublicClass"))));
      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, not(containsString("#protectedField")));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, not(containsString("#getProtectedValue()")));
      assertThat(puml, containsString("+getPublicValue()"));
    }
    {
      String puml = outputContent(getEnv().outputName("PublicClass" + FILE_EXTENSION__PLANTUML));

      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, not(containsString("#protectedField")));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, not(containsString("#getProtectedValue()")));
      assertThat(puml, containsString("+getPublicValue()"));
    }
  }

  // SourceName: testOptionShowMembersPackage
  @Test
  void _option__showMembers_package() {
    runJavadoc("--show-members", "package");
    {
      String puml = outputContent(getEnv().outputName(
          FILENAME__PACKAGE + FILE_EXTENSION__PLANTUML));

      assertThat(puml, allOf(
          not(containsString(pumlLink("Access.PrivateClass"))),
          not(containsString(pumlLink("PackageProtectedClass"))),
          containsString(pumlLink("Access.ProtectedClass")),
          containsString(pumlLink("PublicClass"))));
      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, containsString("~packageProtectedField"));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, containsString("~getPackageProtectedValue()"));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
    {
      String puml = outputContent(getEnv().outputName("PublicClass" + FILE_EXTENSION__PLANTUML));

      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, containsString("~packageProtectedField"));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, containsString("~getPackageProtectedValue()"));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
  }

  // SourceName: testOptionShowMembersPrivate
  @Test
  void _option__showMembers_private() {
    runJavadoc("--show-members", "private");
    {
      String puml = outputContent(getEnv().outputName(
          FILENAME__PACKAGE + FILE_EXTENSION__PLANTUML));

      assertThat(puml, allOf(
          not(containsString(pumlLink("Access.PrivateClass"))),
          not(containsString(pumlLink("PackageProtectedClass"))),
          containsString(pumlLink("Access.ProtectedClass")),
          containsString(pumlLink("PublicClass"))));
      assertThat(puml, containsString("-privateField"));
      assertThat(puml, containsString("~packageProtectedField"));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, containsString("-getPrivateValue()"));
      assertThat(puml, containsString("~getPackageProtectedValue()"));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
    {
      String puml = outputContent(getEnv().outputName("PublicClass" + FILE_EXTENSION__PLANTUML));

      assertThat(puml, containsString("-privateField"));
      assertThat(puml, containsString("~packageProtectedField"));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, containsString("-getPrivateValue()"));
      assertThat(puml, containsString("~getPackageProtectedValue()"));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
  }

  // SourceName: testOptionShowMembersProtected
  @Test
  void _option__showMembers_protected() {
    runJavadoc("--show-members", "protected");
    {
      String puml = outputContent(getEnv().outputName(
          FILENAME__PACKAGE + FILE_EXTENSION__PLANTUML));

      assertThat(puml, allOf(
          not(containsString(pumlLink("Access.PrivateClass"))),
          not(containsString(pumlLink("PackageProtectedClass"))),
          containsString(pumlLink("Access.ProtectedClass")),
          containsString(pumlLink("PublicClass"))));
      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
    {
      String puml = outputContent(getEnv().outputName(
          "Access.ProtectedClass" + FILE_EXTENSION__PLANTUML));

      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
  }

  // SourceName: testOptionShowMembersPublic
  @Test
  void _option__showMembers_public() {
    runJavadoc("--show-members", "public");
    {
      String puml = outputContent(getEnv().outputName(
          FILENAME__PACKAGE + FILE_EXTENSION__PLANTUML));

      assertThat(puml, allOf(
          not(containsString(pumlLink("Access.PrivateClass"))),
          not(containsString(pumlLink("PackageProtectedClass"))),
          containsString(pumlLink("Access.ProtectedClass")),
          containsString(pumlLink("PublicClass"))));
      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, not(containsString("#protectedField")));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, not(containsString("#getProtectedValue()")));
      assertThat(puml, containsString("+getPublicValue()"));
    }
    {
      String puml = outputContent(getEnv().outputName("PublicClass" + FILE_EXTENSION__PLANTUML));

      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, not(containsString("#protectedField")));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, not(containsString("#getProtectedValue()")));
      assertThat(puml, containsString("+getPublicValue()"));
    }
  }

  // SourceName: testOptionShowTypesPackage
  @Test
  void _option__showTypes_package() {
    runJavadoc("--show-types", "package");
    {
      String puml = outputContent(getEnv().outputName(
          FILENAME__PACKAGE + FILE_EXTENSION__PLANTUML));

      assertThat(puml, allOf(
          not(containsString(pumlLink("Access.PrivateClass"))),
          containsString(pumlLink("PackageProtectedClass")),
          containsString(pumlLink("Access.ProtectedClass")),
          containsString(pumlLink("PublicClass"))));
      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
    {
      String puml = outputContent(getEnv().outputName(
          "PackageProtectedClass" + FILE_EXTENSION__PLANTUML));

      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
  }

  // SourceName: testOptionShowTypesPrivate
  @Test
  void _option__showTypes_private() {
    runJavadoc("--show-types", "private");
    {
      String puml = outputContent(getEnv().outputName(
          FILENAME__PACKAGE + FILE_EXTENSION__PLANTUML));

      assertThat(puml, allOf(
          containsString(pumlLink("Access.PrivateClass")),
          containsString(pumlLink("PackageProtectedClass")),
          containsString(pumlLink("Access.ProtectedClass")),
          containsString(pumlLink("PublicClass"))));
      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
    {
      String puml = outputContent(getEnv().outputName(
          "Access.PrivateClass" + FILE_EXTENSION__PLANTUML));

      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
  }

  // SourceName: testOptionShowTypesProtected
  @Test
  void _option__showTypes_protected() {
    runJavadoc("--show-types", "protected");
    {
      String puml = outputContent(getEnv().outputName(
          FILENAME__PACKAGE + FILE_EXTENSION__PLANTUML));

      assertThat(puml, allOf(
          not(containsString(pumlLink("Access.PrivateClass"))),
          not(containsString(pumlLink("PackageProtectedClass"))),
          containsString(pumlLink("Access.ProtectedClass")),
          containsString(pumlLink("PublicClass"))));
      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
    {
      String puml = outputContent(getEnv().outputName(
          "Access.ProtectedClass" + FILE_EXTENSION__PLANTUML));

      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
  }

  // SourceName: testOptionShowTypesPublic
  @Test
  void _option__showTypes_public() {
    runJavadoc("--show-types", "public");
    {
      String puml = outputContent(getEnv().outputName(
          FILENAME__PACKAGE + FILE_EXTENSION__PLANTUML));

      assertThat(puml, allOf(
          not(containsString(pumlLink("Access.PrivateClass"))),
          not(containsString(pumlLink("PackageProtectedClass"))),
          not(containsString(pumlLink("Access.ProtectedClass"))),
          containsString(pumlLink("PublicClass"))));
      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
    {
      String puml = outputContent(getEnv().outputName("PublicClass" + FILE_EXTENSION__PLANTUML));

      assertThat(puml, not(containsString("-privateField")));
      assertThat(puml, not(containsString("~packageProtectedField")));
      assertThat(puml, containsString("#protectedField"));
      assertThat(puml, containsString("+publicField"));

      assertThat(puml, not(containsString("-getPrivateValue()")));
      assertThat(puml, not(containsString("~getPackageProtectedValue()")));
      assertThat(puml, containsString("#getProtectedValue()"));
      assertThat(puml, containsString("+getPublicValue()"));
    }
  }

  private void runJavadoc(String... options) {
    runJavadoc(javadocArgs()
        .arg(OPTION__PROPERTIES_FLATTENED)
        .args(options));

    Stream.of("Access.PrivateClass",
        "PackageProtectedClass",
        "Access.ProtectedClass",
        "PublicClass")
        .forEach($ -> assertThat("File " + $ + FILE_EXTENSION__PLANTUML + " exists",
            exists(getEnv().outputPath($ + FILE_EXTENSION__PLANTUML)),
            is(exists(getEnv().outputPath($ + FILE_EXTENSION__HTML)))));
  }
}
