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
// SourceName: nl.talsmasoftware.umldoclet.uml.Link

/*
  CHANGES TO THE ORIGINAL FILE

  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (Link.java) is part of jada-uml module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.

  Changes: adaptation and redesign for Jada.
 */
package org.pdfclown.jada.uml.render.model;

import static org.pdfclown.common.util.Chars.CURLY_BRACE_CLOSE;
import static org.pdfclown.common.util.Chars.CURLY_BRACE_OPEN;
import static org.pdfclown.common.util.io.Files.relativize;
import static org.pdfclown.common.util.net.Uris.SCHEME__FILE;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.pdfclown.common.util.io.IndentWriter;

/**
 * Class for rendering links in the generated UML
 *
 * @author Sjoerd Talsma (original implementation)
 * @author Stefano Chizzolini (adaptation and redesign for Jada)
 */
public class Link extends UmlNode {
  // SourceName: LINK_FROM
  private static final ThreadLocal<@Nullable Path> BASE_DIRECTORY = new ThreadLocal<>();

  /**
   * Creates a link for the given package.
   */
  public static Link forPackage(Namespace namespace) {
    return new Link(namespace,
        namespace.getConfig().getConfig().resolveLink(namespace.asElement()).orElse(null),
        namespace.getName());
  }

  /**
   * Creates a link for the given type.
   */
  public static Link forType(Type type) {
    return new Link(type,
        type.getConfig().getConfig().resolveLink(type.asElement()).orElse(null),
        type.getName().getEnclosedName());
  }

  // SourceName: linkFrom
  /**
   * Sets the base directory to resolve relative links.
   * <p>
   * This setting is configured on a per-thread basis.
   * </p>
   *
   * @return whether the base path was modified or not
   */
  public static boolean updateBaseDirectory(@Nullable Path value) {
    if (Objects.equals(value, BASE_DIRECTORY.get()))
      return false;

    if (value == null) {
      BASE_DIRECTORY.remove();
    } else {
      BASE_DIRECTORY.set(value);
    }
    return true;
  }

  private final @Nullable URI target;
  private final String title;

  private Link(UmlNode parent, @Nullable URI target, String title) {
    super(parent);

    this.target = target;
    this.title = title;
  }

  @Override
  public IndentWriter writeTo(IndentWriter out) throws IOException {
    if (target != null) {
      out.append("[[")
          .append(relativeTarget().orElseGet(target::toASCIIString))
          .append(CURLY_BRACE_OPEN).append(title).append(CURLY_BRACE_CLOSE)
          .append("]]");
    }
    return out;
  }

  // SourceName: linkFromDir
  private Optional<Path> baseDirectory() {
    return Optional.ofNullable(BASE_DIRECTORY.get())
        .or(() -> Optional.of(getConfig().getConfig().getOutputDirectory()))
        .filter(Files::isDirectory);
  }

  private Optional<String> relativeTarget() {
    return Optional.ofNullable(target)
        .filter($ -> SCHEME__FILE.equals($.getScheme())).map(Path::of)
        .flatMap($targetFile -> baseDirectory().map($ -> relativize($targetFile, $).toString()));
  }
}
