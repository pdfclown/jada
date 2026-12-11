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
// SourceName: nl.talsmasoftware.umldoclet.features.Issue164PackageDependenciesTest

/*
  CHANGES TO THE ORIGINAL FILE

  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (Issue164_PackageDependenciesIT.java) is part of jada-uml module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.

  Changes: adaptation and redesign for Jada.
 */
package org.pdfclown.jada.uml._issues.umldoclet;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.pdfclown.common.util.io.Files.FILE_EXTENSION__HTML;
import static org.pdfclown.jada.core.util.lang.Javadocs.FILENAME__PACKAGE_DEPS;
import static org.pdfclown.jada.core.util.lang.Javadocs.FILENAME__PACKAGE_SUMMARY;
import static org.pdfclown.jada.uml.internal.util.io.Files.FILE_EXTENSION__PLANTUML;
import static org.pdfclown.jada.uml.util.Plantumls.PUML_REF__ASSOCIATES;
import static org.pdfclown.jada.uml.util.Plantumls.puml;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.pdfclown.common.build.system.ProjectDirId;
import org.pdfclown.common.util.io.ResourceNames;
import org.pdfclown.jada.core.Jada;
import org.pdfclown.jada.core.test.assertion.Assertions.JavadocAssertArgs;
import org.pdfclown.jada.core.test.assertion.Assertions.JavadocAssertArgs.ArgGroups;
import org.pdfclown.jada.uml.UmlExtension;
import org.pdfclown.jada.uml.__test.BaseIT;
import org.pdfclown.jada.uml.internal.util.io.DelegateWriter;
import org.pdfclown.jada.uml.internal.util.io.Files;
import org.pdfclown.jada.uml.proc.PageProcessor;
import org.pdfclown.jada.uml.render.UmlFactory;
import org.pdfclown.jada.uml.render.model.UmlNode;

/**
 * @author Sjoerd Talsma (original implementation)
 * @author Stefano Chizzolini (adaptation and redesign for Jada)
 */
public class Issue164_PackageDependenciesIT extends BaseIT {
  Issue164_PackageDependenciesIT() {
    super(ProjectDirId.MAIN_TYPE_SOURCE, List.of(
        UmlExtension.class.getPackageName(),
        PageProcessor.class.getPackageName(),
        UmlFactory.class.getPackageName(),
        DelegateWriter.class.getPackageName(),
        UmlNode.class.getPackageName(),
        Files.class.getPackageName()));

    singleRun();
  }

  @Override
  protected void onSingleRunInit(JavadocAssertArgs args) {
    args.args(ArgGroups.get(ArgGroups.KEY__JSR335_TAGS));
  }

  // SourceName: testPackageDependencies
  @Test
  void _main() {
    String puml = outputContent(FILENAME__PACKAGE_DEPS + FILE_EXTENSION__PLANTUML);
    var umlExtensionPackage = UmlExtension.class.getPackageName();

    assertThat("Jada doclet extension superclass dependency", puml,
        containsString(puml()
            .join(umlExtensionPackage)
            .join(PUML_REF__ASSOCIATES)
            .join(Jada.class.getPackageName()).toString()));
    assertThat("package-summary links", puml,
        containsString("\"%s\" [[%s{%s}]]".formatted(
            umlExtensionPackage, ResourceNames.relBased(
                FILENAME__PACKAGE_SUMMARY + FILE_EXTENSION__HTML, UmlExtension.class),
            umlExtensionPackage)));
  }
}
