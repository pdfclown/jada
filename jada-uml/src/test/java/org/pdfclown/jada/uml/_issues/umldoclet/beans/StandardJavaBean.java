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
// SourceName: nl.talsmasoftware.umldoclet.features.beans.StandardJavaBean

/*
  CHANGES TO THE ORIGINAL FILE

  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (StandardJavaBean.java) is part of jada-uml module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.

  Changes: adaptation and redesign for Jada.
 */
package org.pdfclown.jada.uml._issues.umldoclet.beans;

/**
 * @author Sjoerd Talsma (original implementation)
 * @author Stefano Chizzolini (adaptation and redesign for Jada)
 */
@SuppressWarnings("NotNullFieldNotInitialized")
public class StandardJavaBean {
  private String stringValue;
  private int intValue;
  private boolean booleanValue;
  private StandardJavaBean child;

  /*
   * NOTE: This method tests that `get` is not treated as a property getter (name MUST be
   * non-empty).
   */
  public Object get() {
    return "";
  }

  public StandardJavaBean getChild() {
    return child;
  }

  public int getIntValue() {
    return intValue;
  }

  public String getStringValue() {
    return stringValue;
  }

  public boolean isBooleanValue() {
    return booleanValue;
  }

  public void setBooleanValue(boolean booleanValue) {
    this.booleanValue = booleanValue;
  }

  public void setChild(StandardJavaBean child) {
    this.child = child;
  }

  public void setIntValue(int intValue) {
    this.intValue = intValue;
  }

  public void setStringValue(String stringValue) {
    this.stringValue = stringValue;
  }
}
