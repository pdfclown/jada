/*
  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (JadaScriptContext.java) is part of jada-core module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.
 */
package org.pdfclown.jada.core;

import static org.pdfclown.common.util.Exceptions.runtime;

import groovy.lang.Binding;
import groovy.lang.Script;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Deque;
import java.util.Map;
import javax.tools.Diagnostic.Kind;
import org.jspecify.annotations.Nullable;

/**
 * Jada script context.
 * <p>
 * Scripts are defined in the {@code hooks} {@linkplain JadaConfig#getResourceDirectories() resource
 * subdirectory}; each script instance is bound to a dedicated context accessible via {@code self}
 * variable.
 * </p>
 * <p>
 * Data can be shared with other scripts across the whole Jada execution via
 * {@link #put(String, Object)} and {@link #get(String)} methods.
 * </p>
 *
 * @author Stefano Chizzolini
 */
public class JadaScriptContext implements JadaObject {
  private static final String BINDING_KEY__SELF = "self";

  private final Deque<Path> hookFiles;
  private final JadaScriptManager manager;
  private final String phase;
  private @Nullable Script superHook;

  JadaScriptContext(JadaScriptManager manager, String phase, Deque<Path> hookFiles) {
    this.manager = manager;
    this.phase = phase;
    this.hookFiles = hookFiles;
  }

  /**
   * Calls the ancestor of this script, that is a script of the same phase belonging to the next
   * resource directory in the {@linkplain JadaConfig#getResourceDirectories() priority list}.
   *
   * @return Whether the ancestor script existed.
   */
  public boolean callSuper() {
    if (superHook == null) {
      if (hookFiles.isEmpty())
        return false;

      var hookFile = hookFiles.pop();

      manager.getJada().getLog().print(Kind.NOTE, this, "{} phase: {} script hook running", phase,
          hookFile);

      try {
        superHook = manager.getGroovy().parse(hookFile.toFile());
        superHook.setBinding(new Binding(Map.of(BINDING_KEY__SELF,
            new JadaScriptContext(manager, phase, hookFiles))));
      } catch (IOException ex) {
        throw runtime("{} script loading FAILED", hookFile, ex);
      }
    }
    superHook.run();
    return true;
  }

  /**
   * Retrieves the value associated to a name.
   */
  public @Nullable Object get(String name) {
    return manager.getSharedData().get(name);
  }

  @Override
  public Jada getJada() {
    return manager.getJada();
  }

  /**
   * Jada execution phase.
   */
  public String getPhase() {
    return phase;
  }

  /**
   * Stores a value associated to the name.
   */
  public void put(String name, Object value) {
    manager.getSharedData().put(name, value);
  }
}
