/*
  SPDX-FileCopyrightText: 2025-2026 Stefano Chizzolini and contributors

  SPDX-License-Identifier: LGPL-3.0-or-later

  This file (JadaConfig.java) is part of jada-core module in Jada project
  <https://github.com/pdfclown/jada>

  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER. If you reuse (entirely or partially)
  this file, you MUST add your own copyright notice in a separate comment block below this file
  header, listing the main changes you applied to the original source.
 */
package org.pdfclown.jada.core;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.Files.isRegularFile;
import static java.util.Collections.unmodifiableList;
import static java.util.Collections.unmodifiableMap;
import static java.util.Objects.requireNonNull;
import static org.apache.commons.lang3.StringUtils.stripEnd;
import static org.pdfclown.common.util.Chars.ANGLE_BRACKET_OPEN;
import static org.pdfclown.common.util.Chars.BACKSLASH;
import static org.pdfclown.common.util.Chars.DOT;
import static org.pdfclown.common.util.Chars.SLASH;
import static org.pdfclown.common.util.Chars.UNDERSCORE;
import static org.pdfclown.common.util.Exceptions.runtime;
import static org.pdfclown.common.util.Exceptions.unexpected;
import static org.pdfclown.common.util.Exceptions.wrongArg;
import static org.pdfclown.common.util.Exceptions.wrongArgOpt;
import static org.pdfclown.common.util.Objects.anyThat;
import static org.pdfclown.common.util.Objects.fqn;
import static org.pdfclown.common.util.Objects.textLiteral;
import static org.pdfclown.common.util.Strings.EMPTY;
import static org.pdfclown.common.util.Strings.S;
import static org.pdfclown.common.util.Strings.lcase;
import static org.pdfclown.common.util.function.Functions.to;
import static org.pdfclown.common.util.function.Functions.toElse;
import static org.pdfclown.common.util.function.Functions.toOrNull;
import static org.pdfclown.common.util.io.Files.FILE_EXTENSION__HTML;
import static org.pdfclown.common.util.io.Files.filename;
import static org.pdfclown.common.util.io.Files.normal;
import static org.pdfclown.common.util.net.Uris.uri;
import static org.pdfclown.common.util.reflect.Reflects.stackFrame;
import static org.pdfclown.jada.core.internal.JadaMessage.P__OPERATION;
import static org.pdfclown.jada.core.internal.temp.util.Objects.sqnd;
import static org.pdfclown.jada.core.internal.temp.util.system.Clis.parseLocation;
import static org.pdfclown.jada.core.util.lang.Javadocs.FILENAME__ELEMENT_LIST;
import static org.pdfclown.jada.core.util.lang.Javadocs.FILENAME__MODULE_SUMMARY;
import static org.pdfclown.jada.core.util.lang.Javadocs.FILENAME__PACKAGE_LIST;
import static org.pdfclown.jada.core.util.lang.Javadocs.FILENAME__PACKAGE_SUMMARY;
import static org.pdfclown.jada.core.util.lang.LangModels.MODULE__UNNAMED;

import com.sun.tools.javac.util.Log;
import com.sun.tools.javac.util.Log.WriterKind;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ModuleElement;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic.Kind;
import javax.tools.DocumentationTool;
import javax.tools.JavaFileManager;
import jdk.javadoc.doclet.Doclet;
import jdk.javadoc.doclet.Reporter;
import jdk.javadoc.doclet.Taglet;
import org.jspecify.annotations.Nullable;
import org.pdfclown.common.util.XtEnum;
import org.pdfclown.common.util.annot.MonotonicNonNull;
import org.pdfclown.common.util.annot.ReadOnly;
import org.pdfclown.common.util.io.Resource;
import org.pdfclown.common.util.system.Clis.FileInclusionFilter;
import org.pdfclown.jada.core.internal.JadaMessage;
import org.pdfclown.jada.core.system.Logger;
import org.pdfclown.jada.core.system.SystemConfig;
import org.pdfclown.jada.core.util.lang.LangModels;
import org.pdfclown.jada.core.util.lang.LangModels.FQName;

/**
 * {@link Jada} configuration.
 *
 * @author Stefano Chizzolini
 */
public class JadaConfig extends SystemConfig implements JadaObject {
  /**
   * File attachment.
   *
   * @author Stefano Chizzolini
   */
  public static class Attachment {
    /**
     * Creates a resource attachment.
     *
     * @param groupName
     *          Group resource name, corresponding to the target folder (for example,
     *          {@code "MyExtension"} maps to {@code "resource-files/MyExtension"} folder).
     */
    public static Attachment resource(Resource resource, String groupName) {
      var basePath = Path.of("resource-files");
      return new Attachment(resource, groupName.isEmpty() ? basePath : basePath.resolve(groupName));
    }

    Resource source;
    Path target;

    /**
     * New attachment, whose target filename corresponds to the source filename.
     */
    public Attachment(Resource source, Path targetDir) {
      this(source, targetDir, EMPTY);
    }

    /**
     * New attachment.
     *
     * @param targetFilename
     *          (if empty, uses the source filename)
     */
    public Attachment(Resource source, Path targetDir, String targetFilename) {
      if (!source.exists())
        throw wrongArg("Resource {} MISSING", textLiteral(source.asString()));
      else if (targetDir.isAbsolute())
        throw wrongArg("targetDir", targetDir, "MUST be relative");

      if (targetFilename.isEmpty()) {
        targetFilename = filename(source.getName());
      }

      this.source = source;
      this.target = targetDir.resolve(targetFilename);
    }

    /**
     * File source.
     */
    public Resource getSource() {
      return source;
    }

    /**
     * File target, that is relative path in the generated documentation where to copy the
     * {@link #getSource() source}.
     */
    public Path getTarget() {
      return target;
    }

    @Override
    public String toString() {
      return target.toString();
    }
  }

  /**
   * Where to display external Javadoc links.
   *
   * @author Stefano Chizzolini
   * @see <a href=
   *      "https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Elements/a#target"><code>target</code>
   *      HTML attribute</a>
   */
  public enum ExternalLinkTarget implements XtEnum<String> {
    /**
     * New graphics context (tab or window).
     */
    BLANK,
    /**
     * Current browsing context.
     */
    SELF,
    /**
     * Topmost browsing context in the same graphics context.
     */
    TOP;

    private final String code = S + UNDERSCORE + lcase(name());

    @Override
    public String getCode() {
      return code;
    }
  }

  /**
   * Jada logger.
   *
   * @author Stefano Chizzolini
   */
  protected static class JadaLogger extends Logger {
    public JadaLogger() {
      super();
    }

    private JadaLogger(JadaConfig config, Reporter base) {
      super(config, base);
    }

    @Override
    protected void onLogEvent(Kind kind) {
      // Problem occurred?
      if (kind.compareTo(Kind.NOTE) < 0) {
        /*
         * NOTE: In case of error, we have to automatically infer whether it was caused by a Jada
         * extension, so it can be notified accordingly.
         */
        stackFrame($ -> ((JadaConfig) JadaLogger.this.config).extensions.values().stream()
            .filter($$ -> $.getClassName().startsWith($$.getClass().getPackageName())).findFirst()
            // Found: end the call stack walk!
            .map($$ -> {
              $$.onProblem(kind);
              return true;
            })
            // Not found: keep walking the call stack!
            .orElse(false));
      }
    }
  }

  /**
   * Manages links to Javadoc pages.
   * <p>
   * Links can be defined as follows:
   * </p>
   * <ul>
   * <li><b>local</b> (implicit)</li>
   * <li><b>external</b> ({@linkplain #register(String, String) registered})</li>
   * <li><b>Java platform</b> (implicit external — JDK 16+)</li>
   * </ul>
   *
   * @author Stefano Chizzolini
   */
  private static class LinkManager {
    /**
     * External link.
     * <p>
     * Locations are in absolute form, with trailing path separator (safe for
     * {@linkplain URI#resolve(String) resolution}).
     * </p>
     *
     * @param baseUri
     *          Target base location.
     * @param listBaseUri
     *          Element list base location.
     * @author Stefano Chizzolini
     */
    private record ExternalLink(URI baseUri, URI listBaseUri) {
      private static URI location(String value, Path baseDir) {
        return to(parseLocation(stripEnd(value, S + SLASH + BACKSLASH) + SLASH),
            $ -> $ instanceof Path p ? baseDir.resolve(p).toUri() : (URI) $);
      }

      /**
       * @param rawBaseUri
       *          Base link target (either URI or filesystem path; either absolute or relative).
       * @param rawListBaseUri
       *          Element list directory (either URI or filesystem path; either absolute or
       *          relative).
       * @param outputDir
       *          Javadoc build directory (used to resolve relative locations).
       */
      static ExternalLink of(String rawBaseUri, String rawListBaseUri, Path outputDir) {
        URI baseUri;
        try {
          baseUri = location(rawBaseUri, outputDir);
        } catch (RuntimeException ex) {
          throw wrongArg("rawBaseUri", rawBaseUri, null, ex);
        }

        URI listBaseUri;
        try {
          listBaseUri = location(rawListBaseUri, outputDir);
        } catch (RuntimeException ex) {
          throw wrongArg("rawListBaseUri", rawListBaseUri, null, ex);
        }

        return new ExternalLink(baseUri, listBaseUri);
      }

      @Override
      public String toString() {
        return baseUri.equals(listBaseUri) ? baseUri.toString()
            : "%s [%s]".formatted(baseUri, listBaseUri);
      }
    }

    /**
     * External target.
     *
     * @param baseUri
     *          Target base location.
     * @param module
     *          Module name.
     * @author Stefano Chizzolini
     */
    private record ExternalTarget(URI baseUri, String module) {
    }

    private final JadaConfig config;
    private final List<ExternalLink> externalLinks = new ArrayList<>();

    /*
     * DERIVED FIELDS
     */
    private transient @MonotonicNonNull @Nullable Map<String, ExternalTarget> externalTargets;
    private transient @MonotonicNonNull @Nullable URI javaPlatformBaseUri;
    private transient @MonotonicNonNull @Nullable SourceVersion sourceVersion;

    private LinkManager(JadaConfig config) {
      this.config = config;
    }

    public void register(String rawBaseUri, String rawListBaseUri) {
      externalLinks.add(LinkManager.ExternalLink.of(rawBaseUri, rawListBaseUri,
          config.getOutputDirectory()));
    }

    private URI getJavaPlatformBaseUri() {
      if (javaPlatformBaseUri == null) {
        int release = Integer.parseInt(getSourceVersion().name().substring("RELEASE_".length()));
        javaPlatformBaseUri = uri("https://docs.oracle.com/en/java/javase/" + release
            + "/docs/api/");
      }
      return javaPlatformBaseUri;
    }

    private SourceVersion getSourceVersion() {
      if (sourceVersion == null) {
        sourceVersion = config.getEnv().getSourceVersion();
      }
      return sourceVersion;
    }

    private void loadElementList(ExternalLink link) {
      config.getLog().print(Kind.OTHER, this, "Element list at {0} loading...", link);

      if (Stream.of(
          FILENAME__ELEMENT_LIST /* JDK 10+ */,
          FILENAME__PACKAGE_LIST /* JDK 9- */)
          .anyMatch($ -> readElementList(link.listBaseUri().resolve($), link.baseUri()))) {
        config.getLog().print(Kind.NOTE, this, "Element list at {0} LOADED", link);
      } else {
        config.getLog().print(Kind.ERROR, this, "Element list at {0} UNAVAILABLE", link);
      }
    }

    private boolean readElementList(URI location, URI baseUri) {
      requireNonNull(externalTargets);

      try {
        try (var reader = new BufferedReader(
            new InputStreamReader(location.toURL().openStream(), UTF_8))) {
          String module = MODULE__UNNAMED /*
                                           * Default module (in case of `package-list` there is no
                                           * "module:" line)
                                           */;
          String line;
          while ((line = toOrNull(reader.readLine(), String::strip)) != null) {
            if (line.contains(S + ANGLE_BRACKET_OPEN)) {
              /*
               * NOTE: In case of missing file, some servers respond with an HTML error page.
               */
              config.getLog().print(Kind.WARNING, this,
                  "Element list at \"{0}\" INVALID (HTML content) -- IGNORED", location);
              return false;
            } else if (line.startsWith("module:")) {
              module = line.substring("module:".length());
            } else if (SourceVersion.isName(line, getSourceVersion())) {
              externalTargets.putIfAbsent(line, new ExternalTarget(baseUri, module));
            } else if (!line.isEmpty()) {
              config.getLog().print(Kind.WARNING, this,
                  "Package name at \"{0}\":{1} INVALID -- IGNORED", location, line);
            }
          }
        }
        return true;
      } catch (Exception ex) {
        return false;
      }
    }

    private Optional<URI> resolveExternalLink(PackageElement package_) {
      return resolveExternalLink(package_, package_, FILENAME__PACKAGE_SUMMARY);
    }

    private Optional<URI> resolveExternalLink(PackageElement package_, Element element,
        String pageName) {
      if (externalTargets == null) {
        synchronized (this) {
          externalTargets = new HashMap<>();
          externalLinks.forEach(this::loadElementList);
        }
      }

      URI baseUri;
      String moduleName;
      String packageName = package_.getQualifiedName().toString();
      ExternalTarget target = externalTargets.get(packageName);
      // Registered link?
      if (target != null) {
        baseUri = target.baseUri();
        moduleName = target.module();
      }
      // Automatic Java platform link.
      else {
        baseUri = getJavaPlatformBaseUri();

        ModuleElement module = config.getEnv().getElementUtils().getModuleOf(element);
        if (module == null || module.isUnnamed() || config.getEnv().isIncluded(element)) {
          config.getLog().print(Kind.WARNING, this,
              "Link for {0} NOT FOUND (not in external Java platform)", element);
          return Optional.empty();
        }
        moduleName = module.getQualifiedName().toString();
        if (!anyThat(moduleName, String::startsWith, "java.", "jdk.")) {
          config.getLog().print(Kind.WARNING, this,
              "Link for {0} NOT FOUND (not in Java platform)", element);
          return Optional.empty();
        }
      }
      return Optional.of(baseUri.resolve(moduleName + (moduleName.isEmpty() ? EMPTY : SLASH)
          + packageName.replace(DOT, SLASH) + SLASH + pageName + FILE_EXTENSION__HTML));
    }

    private Optional<URI> resolveExternalLink(TypeElement type) {
      PackageElement package_ = config.getEnv().getElementUtils().getPackageOf(type);
      return resolveExternalLink(package_, type,
          sqnd(type.getQualifiedName().toString(), package_.getQualifiedName().toString()));
    }

    private Optional<URI> resolveLocalLink(PackageElement package_, String localName) {
      final String destinationDirectory = config.getOutputDirectory().toString();
      final String packagePath = package_.getQualifiedName().toString().replace(DOT, SLASH);
      final String htmlFileName = localName + FILE_EXTENSION__HTML;

      Path file;
      if (isRegularFile(file = Path.of(destinationDirectory, packagePath, htmlFileName)))
        return Optional.of(file.toUri());

      String moduleName = toElse(config.getEnv().getElementUtils().getModuleOf(package_),
          $ -> $.getQualifiedName().toString(), EMPTY);
      if (!moduleName.isEmpty() && isRegularFile(file = Path.of(destinationDirectory, moduleName,
          packagePath, htmlFileName)))
        return Optional.of(file.toUri());
      else
        return Optional.empty();
    }
  }

  /**
   * Log interceptor.
   * <p>
   * See implementation note at {@link #println(String)}.
   * </p>
   *
   * @author Stefano Chizzolini
   */
  private static class LogWriterInterceptor extends PrintWriter {
    private final PrintWriter base;
    private final JadaConfig config;
    private @Nullable Pattern outputFileRegex;
    private boolean writable = true;

    public LogWriterInterceptor(PrintWriter base, JadaConfig config) {
      super(new ByteArrayOutputStream(0));

      this.base = base;
      this.config = config;
    }

    @Override
    public PrintWriter append(char c) {
      if (isWritable()) {
        base.append(c);
      }
      return this;
    }

    @Override
    public PrintWriter append(CharSequence csq) {
      if (isWritable()) {
        base.append(csq);
      }
      return this;
    }

    @Override
    public PrintWriter append(CharSequence csq, int start, int end) {
      if (isWritable()) {
        base.append(csq, start, end);
      }
      return this;
    }

    @Override
    public boolean checkError() {
      return base.checkError();
    }

    @Override
    public void close() {
      base.close();
    }

    @Override
    public void flush() {
      base.flush();
    }

    @Override
    public PrintWriter format(Locale l, String format, Object... args) {
      if (isWritable()) {
        base.format(l, format, args);
      }
      return this;
    }

    @Override
    public PrintWriter format(String format, Object... args) {
      if (isWritable()) {
        base.format(format, args);
      }
      return this;
    }

    @Override
    public void print(boolean b) {
      if (isWritable()) {
        base.print(b);
      }
    }

    @Override
    public void print(char c) {
      if (isWritable()) {
        base.print(c);
      }
    }

    @Override
    public void print(char[] s) {
      if (isWritable()) {
        base.print(s);
      }
    }

    @Override
    public void print(double d) {
      if (isWritable()) {
        base.print(d);
      }
    }

    @Override
    public void print(float f) {
      if (isWritable()) {
        base.print(f);
      }
    }

    @Override
    public void print(int i) {
      if (isWritable()) {
        base.print(i);
      }
    }

    @Override
    public void print(long l) {
      if (isWritable()) {
        base.print(l);
      }
    }

    @Override
    public void print(Object obj) {
      if (isWritable()) {
        base.print(obj);
      }
    }

    @Override
    public void print(String s) {
      if (isWritable()) {
        base.print(s);
      }
    }

    @Override
    public PrintWriter printf(Locale l, String format, Object... args) {
      if (isWritable()) {
        base.printf(l, format, args);
      }
      return this;
    }

    @Override
    public PrintWriter printf(String format, Object... args) {
      if (isWritable()) {
        base.printf(format, args);
      }
      return this;
    }

    @Override
    public void println() {
      if (isWritable()) {
        base.println();
      }
    }

    @Override
    public void println(boolean x) {
      if (isWritable()) {
        base.println(x);
      }
    }

    @Override
    public void println(char x) {
      if (isWritable()) {
        base.println(x);
      }
    }

    @Override
    public void println(char[] x) {
      if (isWritable()) {
        base.println(x);
      }
    }

    @Override
    public void println(double x) {
      if (isWritable()) {
        base.println(x);
      }
    }

    @Override
    public void println(float x) {
      if (isWritable()) {
        base.println(x);
      }
    }

    @Override
    public void println(int x) {
      if (isWritable()) {
        base.println(x);
      }
    }

    @Override
    public void println(long x) {
      if (isWritable()) {
        base.println(x);
      }
    }

    @Override
    public void println(Object x) {
      if (isWritable()) {
        base.println(x);
      }
    }

    /**
     * @implNote Since Javadoc API apparently doesn't expose its output context (that is,
     *           currently-generated documentation file path), we are forced to infer it from log
     *           entries (this is crucial, for example, on
     *           {@linkplain Taglet#toString(List, Element) tag rendering}, to build relative paths
     *           for linking).
     *           <p>
     *           <span class="important">IMPORTANT: As generated documentation file paths are logged
     *           at {@link Kind#NOTE} level, in order to intercept the corresponding log
     *           notifications the quiet mode MUST be suppressed (that is, the
     *           {@linkplain JadaConfig#OPTION__QUIET quiet option} MUST NOT be passed to the base
     *           doclet); once intercepted, the {@link #isWritable() writable} flag (which,
     *           conversely, is {@linkplain JadaConfig#setQuiet(boolean) aware of the quiet option})
     *           will be queried to decide whether to actually log or drop it.</span>
     *           </p>
     */
    @Override
    public void println(String x) {
      if (outputFileRegex == null) {
        //noinspection ConstantValue
        if (config.getEnv() != null) {
          Path overviewOutputFile = null;
          try {
            overviewOutputFile = config.getOverviewOutputFile();
          } catch (Exception ex) {
            /*
             * NOP: During doclet bootstrap, output paths cannot be resolved.
             */
          }
          if (overviewOutputFile != null) {
            outputFileRegex = Pattern.compile("("
                /*
                 * Documentation root path.
                 *
                 * NOTE: Documentation paths are assumed to be rooted at the output directory.
                 */
                + Pattern.quote(requireNonNull(overviewOutputFile.getParent(),
                    "overviewOutputFile.parent").toString())
                /*
                 * Documentation sub-path.
                 *
                 * NOTE: Documentation sub-paths (that is, under the output directory) are assumed
                 * not to have whitespace inside.
                 */
                + "\\S*?"
                + ")"
                /*
                 * Trailing waste.
                 *
                 * NOTE: In the log entry, the documentation path can be followed by whitespace or
                 * punctuation, or any other character, provided that it is separated from the path
                 * by whitespace.
                 */
                + "(?:[\\s\\p{Punct}]*|\\s+.+)$");
          }
        }
      }
      // Detect current documentation file path!
      if (outputFileRegex != null) {
        Matcher m = outputFileRegex.matcher(x);
        if (m.find()) {
          config.currentOutputFile = Paths.get(m.group(1));
        }
      }

      if (isWritable()) {
        base.println(x);
      }
    }

    @Override
    public void write(char[] buf) {
      if (isWritable()) {
        base.write(buf);
      }
    }

    @Override
    public void write(char[] buf, int off, int len) {
      if (isWritable()) {
        base.write(buf, off, len);
      }
    }

    @Override
    public void write(int c) {
      if (isWritable()) {
        base.write(c);
      }
    }

    @Override
    public void write(String s) {
      if (isWritable()) {
        base.write(s);
      }
    }

    @Override
    public void write(String s, int off, int len) {
      if (isWritable()) {
        base.write(s, off, len);
      }
    }

    private boolean isWritable() {
      return writable;
    }
  }

  /**
   * {@link #isDebug() debug} option.
   */
  public static final String OPTION__DEBUG =
      "--debug";
  /**
   * {@link Jada#getBase() jada.base} option.
   */
  public static final String OPTION__BASE_DOCLET =
      "--jada-doclet";
  /**
   * {@link #getExtensions() extensions} option.
   */
  public static final String OPTION__DOCLET_EXTENSIONS =
      "--jada-exts";
  /**
   * {@link #getExternalLinkTarget() externalLinkTarget} option.
   */
  public static final String OPTION__EXTERNAL_LINK_TARGET =
      "--jada-external-link-target";
  /**
   * {@link #getFileOptimizationFilter() fileOptimizationFilter} option.
   */
  public static final String OPTION__FILE_OPTIMIZATION_FILTER =
      "--jada-file-optimize-filter";
  /**
   * {@link #isHelp() help} option.
   */
  public static final String OPTION__HELP =
      "--help";
  /**
   * Extra-help option.
   */
  public static final String OPTION__HELP_EXTRA =
      "--help-extra";
  /**
   * {@link #getInputEncoding() inputEncoding} option.
   */
  public static final String OPTION__INPUT_ENCODING =
      "-encoding";
  /**
   * Online external link option.
   *
   * @see #resolveLink(TypeElement)
   */
  public static final String OPTION__LINK =
      "-link";
  /**
   * Offline external link option.
   *
   * @see #resolveLink(TypeElement)
   */
  public static final String OPTION__LINK_OFFLINE =
      "-linkoffline";
  /**
   * {@link #getLogLevel() logLevel} option.
   */
  public static final String OPTION__LOG_LEVEL =
      "--log-level";
  /**
   * {@link #getOutputDirectory() outputDirectory} option.
   */
  public static final String OPTION__OUTPUT_DIR =
      "-d";
  /**
   * {@link #getOutputEncoding() outputEncoding} option.
   */
  public static final String OPTION__OUTPUT_ENCODING =
      "-docencoding";
  /**
   * {@link #isQuiet() quiet} option.
   */
  public static final String OPTION__QUIET =
      "-quiet";
  /**
   * {@linkplain #getResourceDirectories() Resource directory} option.
   */
  public static final String OPTION__RESOURCE_DIR =
      "--jada-dir";
  /**
   * Packages source path option (short name).
   */
  public static final String OPTION__SOURCE_PATH =
      "-sourcepath";
  /**
   * Packages source path option (long name).
   */
  public static final String OPTION__SOURCE_PATH__L =
      "--source-path";
  /**
   * {@link #isVerbose() verbose} option.
   */
  public static final String OPTION__VERBOSE =
      "-verbose";

  /**
   * {@link #isWarningRejected() warningRejected} option.
   */
  static final String OPTION__REJECT_WARNINGS =
      "-Xwerror";
  @SuppressWarnings("NotNullFieldNotInitialized")
  private List<Attachment> attachments;
  private @Nullable Path currentOutputFile;
  private boolean debug;
  @SuppressWarnings("NotNullFieldNotInitialized")
  private Map<String, JadaExtension> extensions;
  private ExternalLinkTarget externalLinkTarget = ExternalLinkTarget.TOP;
  private final FileInclusionFilter fileOptimizationFilter = new FileInclusionFilter();
  private boolean help;
  @SuppressWarnings("NotNullFieldNotInitialized")
  private Jada jada;
  @SuppressWarnings("NotNullFieldNotInitialized")
  private LinkManager linkManager;
  private @Nullable LogWriterInterceptor logInterceptor;
  @SuppressWarnings("NotNullFieldNotInitialized")
  private Map<String, JadaOperation<?>> operations;
  private @MonotonicNonNull @Nullable Path overviewOutputFile;
  @SuppressWarnings("NotNullFieldNotInitialized")
  private Map<String, List<String>> pageContents;
  @SuppressWarnings("NotNullFieldNotInitialized")
  private List<Path> resourceDirectories;
  @SuppressWarnings("NotNullFieldNotInitialized")
  private Map<String, Taglet> taglets;

  private boolean warningRejected;

  /**
   * <span class="warning">(For internal use only)</span>
   */
  @SuppressWarnings("NullAway")
  protected JadaConfig() {
  }

  @SuppressWarnings("this-escape")
  protected JadaConfig(Jada jada, Locale locale, Reporter reporter) {
    super(locale, reporter);

    this.jada = jada;

    attachments = new ArrayList<>();
    resourceDirectories = new ArrayList<>();

    pageContents = new HashMap<>();
    {
      pageContents.put("head", new ArrayList<>());
      pageContents.put("body", new ArrayList<>());
    }

    extensions = new LinkedHashMap<>();
    operations = new LinkedHashMap<>();
    taglets = new HashMap<>();

    // Log interceptor.
    {
      String reporterFqn = fqn(reporter);
      WriterKind writerKind = switch (reporterFqn) {
        case "jdk.javadoc.internal.tool.Messager" ->
            /*
             * NOTE: JDK 11 writes diagnostic notes to NOTICE writer.
             */
            WriterKind.NOTICE;
        case "jdk.javadoc.internal.tool.JavadocLog" ->
            /*
             * NOTE: JDK 17 writes diagnostic notes to STDERR writer, despite what `JavadocLog` API
             * states ("javadoc API, and `Reporter` in particular, does not specify the use of
             * streams, and provides no support for identifying or specifying streams. JDK-8267204.
             * The current implementation/workaround is to write errors and warnings to error stream
             * and notes to output stream").
             */
            WriterKind.STDERR;
        default -> throw unexpected("reporterFqn", reporterFqn);
      };

      var log = (Log) reporter;
      log.setWriter(writerKind, logInterceptor = new LogWriterInterceptor(log.getWriter(writerKind),
          this));
    }

    linkManager = new LinkManager(this);
  }

  /**
   * Adds a {@linkplain #getAttachments() file attachment}.
   */
  public JadaConfig addAttachment(Attachment attachment) {
    attachments.add(attachment);
    return this;
  }

  /**
   * Adds {@linkplain #getPageContents() page content} to the generated pages.
   * <p>
   * NOTE: Graphical contents, which require dedicated placement onto the page, should be added via
   * post-processing instead, for example:
   * </p>
   * <pre class="lang-java"><code>
   * getOperation(JadaFileProcess.class).addProcessor(new MyPostProcessor());</code></pre>
   * <p>
   * where {@code MyPostProcessor} stands in for a custom processor injecting content into processed
   * pages.
   * </p>
   *
   * @param location
   *          Either {@code "head"} or {@code "body"}.
   * @see #addScriptAttachment(Attachment)
   * @see #addStylesheetAttachment(Attachment)
   */
  public JadaConfig addPageContent(String location, String content) {
    List<String> contents = pageContents.get(location);
    if (contents == null)
      throw wrongArgOpt("location", location, null, pageContents.keySet());

    contents.add(content);
    return this;
  }

  /**
   * Adds a script {@linkplain #getAttachments() attachment}.
   *
   * @see #addScriptInline(String)
   */
  public JadaConfig addScriptAttachment(Attachment script) {
    addAttachment(script);
    addPageContent("head", """
        <script type="text/javascript" src="{@docRoot}/%s"></script>"""
        .formatted(script.getTarget()));
    return this;
  }

  /**
   * Adds a script inside the page.
   *
   * @param script
   *          Script content.
   * @see #addScriptAttachment(Attachment)
   */
  public JadaConfig addScriptInline(String script) {
    addPageContent("body", """
        <script type="text/javascript">%s</script>"""
        .formatted(script));
    return this;
  }

  /**
   * Adds a stylesheet {@linkplain #getAttachments() attachment}.
   */
  public JadaConfig addStylesheetAttachment(Attachment stylesheet) {
    addAttachment(stylesheet);
    addPageContent("head", """
        <link rel="stylesheet" type="text/css" href="{@docRoot}/%s" title="Style">"""
        .formatted(stylesheet.getTarget()));
    return this;
  }

  /**
   * Additional resources to attach to Javadoc output.
   *
   * @see #getResourceDirectories()
   */
  public List<Attachment> getAttachments() {
    return attachments;
  }

  @Override
  public JadaConfig getConfig() {
    return this;
  }

  /**
   * Latest documentation output file processed.
   *
   * @implNote Unfortunately, the {@link Doclet} architecture doesn't seem to provide a way to
   *           associate processed documentation elements to their respective output files: this is
   *           extremely inconvenient, especially to resolve relative links between files (such as
   *           on {@linkplain Taglet#toString(List, Element) tag rendering}). As a workaround, the
   *           diagnostic log is intercepted for paths of generated files, relaying them here.
   */
  public @Nullable Path getCurrentOutputFile() {
    return currentOutputFile;
  }

  /**
   * Gets the extension of the given type.
   */
  @SuppressWarnings("unchecked")
  public <T extends JadaExtension> @Nullable T getExtension(Class<T> type) {
    return (T) extensions.get(fqn(type));
  }

  /**
   * Selected doclet extensions.
   * <p>
   * CLI option: {@value #OPTION__DOCLET_EXTENSIONS}
   * </p>
   */
  public @ReadOnly Map<String, JadaExtension> getExtensions() {
    return unmodifiableMap(extensions);
  }

  /**
   * Where to display external Javadoc links.
   * <p>
   * The default behavior ensures that external links are not accidentally opened in nested frames,
   * as it may still happen in modern Javadoc (despite classic frame support was dropped in JDK 13)
   * when hosting services wrap Javadoc static pages into their own frames.
   * </p>
   * <p>
   * CLI option: {@value #OPTION__EXTERNAL_LINK_TARGET}
   * </p>
   * <p>
   * Default: {@link ExternalLinkTarget#TOP}
   * </p>
   */
  public ExternalLinkTarget getExternalLinkTarget() {
    return externalLinkTarget;
  }

  /**
   * Path filter for Javadoc tool output files to be
   * {@linkplain org.pdfclown.jada.core.proc.FileOptimizer optimized}.
   * <p>
   * Paths can be expressed as globs (with {@code "**"}, {@code '*'} and {@code '?'} wildcards),
   * matched against relative paths expressed as resource names — this mechanism emulates <a href=
   * "https://maven.apache.org/plugins/maven-resources-plugin/examples/include-exclude.html">file
   * filters commonly used by Apache Maven plugins</a>.
   * </p>
   * <p>
   * CLI option: {@value #OPTION__FILE_OPTIMIZATION_FILTER} (repeatable)
   * </p>
   *
   * @implNote Resource names are used to ensure portability across filesystems.
   */
  public FileInclusionFilter getFileOptimizationFilter() {
    return fileOptimizationFilter;
  }

  /**
   * Source directories, which the doclet will scan to generate the documentation.
   */
  @Override
  public @ReadOnly List<Path> getInputDirectories() {
    return unmodifiableList(super.getInputDirectories());
  }

  /**
   * {@inheritDoc}
   * <p>
   * CLI option: {@value #OPTION__INPUT_ENCODING}
   * </p>
   */
  @Override
  public @Nullable String getInputEncoding() {
    return super.getInputEncoding();
  }

  @Override
  public Jada getJada() {
    return jada;
  }

  /**
   * {@inheritDoc}
   * <p>
   * CLI option: {@value #OPTION__LOG_LEVEL}
   * </p>
   */
  @Override
  public LogLevel getLogLevel() {
    return super.getLogLevel();
  }

  /**
   * Gets the operation of the given type.
   */
  @SuppressWarnings("unchecked")
  public <T extends JadaOperation<?>> @Nullable T getOperation(Class<T> type) {
    return (T) operations.get(fqn(type));
  }

  /**
   * Operations.
   */
  public Map<String, JadaOperation<?>> getOperations() {
    return operations;
  }

  /**
   * Destination directory, in which the doclet will generate the documentation.
   * <p>
   * CLI option: {@value #OPTION__OUTPUT_DIR}
   * </p>
   * <p>
   * Default: current directory.
   * </p>
   */
  @Override
  public Path getOutputDirectory() {
    return super.getOutputDirectory();
  }

  /**
   * {@inheritDoc}
   * <p>
   * CLI option: {@value #OPTION__OUTPUT_ENCODING}
   * </p>
   */
  @Override
  public @Nullable String getOutputEncoding() {
    return super.getOutputEncoding();
  }

  /**
   * Gets the documentation file path associated to the coordinates.
   */
  public Path getOutputFile(String fileName, String packageName, @Nullable String moduleName) {
    try {
      var fm = getEnv().getJavaFileManager();

      JavaFileManager.Location location = moduleName != null
          ? fm.getLocationForModule(DocumentationTool.Location.DOCUMENTATION_OUTPUT, moduleName)
          : DocumentationTool.Location.DOCUMENTATION_OUTPUT;

      if (!fm.hasLocation(location))
        throw runtime("Location unavailable: {}", location);

      return Path.of(fm.getFileForOutput(location, packageName, fileName, null).toUri());
    } catch (IOException ex) {
      throw runtime(ex);
    }
  }

  /**
   * Rendering format.
   * <p>
   * Corresponds to the filename extension without leading dot.
   * </p>
   *
   * @return {@code "html"}
   */
  public String getOutputFormat() {
    return "html";
  }

  /**
   * Gets the documentation page path associated to the element.
   */
  public Path getOutputPage(Element element) {
    /*
     * NOTE: Since the public Javadoc API doesn't expose `DocPath`-related facilities, we have to
     * hack our way to manually infer file paths associated to documented elements.
     */
    String moduleName;
    String packageName = null;
    String pageName = null;
    {
      Element container = element;
      if (element instanceof ModuleElement) {
        packageName = EMPTY;
        pageName = FILENAME__MODULE_SUMMARY;
      } else if (element instanceof PackageElement) {
        pageName = FILENAME__PACKAGE_SUMMARY;
      } else {
        container = LangModels.currentType(element);
      }

      FQName fqName = LangModels.fqName(container);
      moduleName = fqName.moduleName;
      if (packageName == null) {
        packageName = fqName.packageName;
      }
      if (pageName == null) {
        pageName = fqName.localName;
      }
    }
    return getOutputPage(requireNonNull(pageName, "pageName"),
        requireNonNull(packageName, "packageName"), moduleName);
  }

  /**
   * Gets the documentation page path associated to the coordinates.
   */
  public Path getOutputPage(String pageName, String packageName, @Nullable String moduleName) {
    return getOutputFile(pageName + DOT + getOutputFormat(), packageName, moduleName);
  }

  /**
   * Overview file path.
   */
  public Path getOverviewOutputFile() {
    if (overviewOutputFile == null) {
      overviewOutputFile = getOutputPage("index", EMPTY, null);
    }
    return overviewOutputFile;
  }

  /**
   * Page contents to insert into the generated pages.
   *
   * @see #addPageContent(String, String)
   */
  public Map<String, List<String>> getPageContents() {
    return pageContents;
  }

  /**
   * Gets the Jada resource for the name.
   * <p>
   * In case multiple instances are associated to the name, the first one is returned.
   * </p>
   *
   * @param name
   *          Resource name (that is, relative path under {@linkplain #getResourceDirectories()
   *          resource directories}).
   * @see #getResources(String)
   */
  public Optional<Path> getResource(String name) {
    return getResources(name).findFirst();
  }

  /**
   * Jada resource directories.
   * <p>
   * These resources are meant to be consumed during the javadoc tool execution.
   * </p>
   * <p>
   * Each resource directory is expected to contain these subdirectories:
   * </p>
   * <ul>
   * <li>{@code attach} — resources automatically attached to Javadoc output (additional resources
   * can be dynamically specified as {@linkplain #getAttachments() attachments}). Subdirectories:
   * <ul>
   * <li>{@code common} — resources common to any output</li>
   * <li>{@code java%JAVA_VERSION%} — resources bound to specific javadoc tool versions. Supported
   * version identifiers:
   * <ul>
   * <li>{@code java11} — for Java 11-16</li>
   * <li>{@code java17} — for Java 17+</li>
   * </ul>
   * </li>
   * </ul>
   * </li>
   * <li>{@code ext} — {@linkplain JadaExtension extension}-specific resources under respective
   * subdirectories {@linkplain JadaExtension#getName() named after the corresponding extension}
   * (for example, <code>ext/JadaBiblio</code> for JadaBiblio extension)</li>
   * <li>{@code hooks} — scripts for Jada execution phases ({@code onMainProcess},
   * {@code onPostProcess}); their files are named after the corresponding phase (for example,
   * {@code onMainProcess.groovy}); their language has to be Groovy</li>
   * </ul>
   * <p>
   * Resources under these directories are identified by their relative paths (<b>resource
   * name</b>); as a consequence, <i>a resource name may match multiple resource instances, ordered
   * by decreasing priority corresponding to the position of their respective resource directory in
   * this list</i>. This definition provides sort of inheritance line, useful in case of shared
   * resource artifacts: depending on resource type-specific semantics, a higher-priority resource
   * instance may replace (for example, project logo image) or augment (for example, a collection of
   * bibliographic entries may expand a shared collection or even override its entries) a
   * lower-priority one; in the context of script hooks, the ancestor script can be invoked via
   * {@link JadaScriptContext#callSuper() self.callSuper()} method.
   * </p>
   * <p>
   * CLI option: {@value #OPTION__RESOURCE_DIR} (repeatable)
   * </p>
   *
   * @see #getAttachments()
   */
  public List<Path> getResourceDirectories() {
    return resourceDirectories;
  }

  /**
   * Gets the Jada resources for the name.
   *
   * @param name
   *          Resource name (that is, relative path under {@linkplain #getResourceDirectories()
   *          resource directories}).
   * @see #getResource(String)
   */
  public Stream<Path> getResources(String name) {
    return resourceDirectories.stream()
        .map($ -> $.resolve(name))
        .filter(Files::exists);
  }

  @SuppressWarnings("unchecked")
  public <T extends Taglet> @Nullable T getTaglet(Class<T> type) {
    return (T) taglets.get(fqn(type));
  }

  /**
   * {@linkplain #registerTaglet(Taglet) Registered} taglets.
   */
  public @ReadOnly Map<String, Taglet> getTaglets() {
    return unmodifiableMap(taglets);
  }

  /**
   * Whether executing in debug mode.
   * <p>
   * Useful to generate diagnostic data and preserve temporary files which would be cleaned up on
   * normal execution.
   * </p>
   * <p>
   * CLI option: {@value #OPTION__DEBUG}
   * </p>
   */
  public boolean isDebug() {
    return debug;
  }

  /**
   * Whether the doclet synopsis is requested to display (instead of the regular documentation
   * generation).
   */
  public boolean isHelp() {
    return help;
  }

  /**
   * {@inheritDoc}
   * <p>
   * This flag can be enabled only if {@link #isHelp() help} and {@link #isDebug() debug} are
   * disabled.
   * </p>
   * <p>
   * CLI option: {@value #OPTION__QUIET}
   * </p>
   */
  @Override
  public boolean isQuiet() {
    return super.isQuiet();
  }

  /**
   * {@inheritDoc}
   * <p>
   * This flag is locked by {@linkplain #isDebug() debug mode} (that is, whenever {@code debug} is
   * enabled, this is too).
   * </p>
   * <p>
   * CLI option: {@value #OPTION__VERBOSE}
   * </p>
   */
  @Override
  public boolean isVerbose() {
    return super.isVerbose();
  }

  /**
   * Registers a post-processing operation.
   */
  public JadaConfig registerOperation(JadaOperation<?> operation) {
    operations.put(fqn(operation), operation);
    operation.init(this);

    getLog().print(Kind.NOTE, this, JadaMessage.ELEMENT_REGISTERED, P__OPERATION,
        Logger.sourceName(operation));
    return this;
  }

  /**
   * Registers a taglet.
   */
  public JadaConfig registerTaglet(Taglet taglet) {
    taglets.put(fqn(taglet), taglet);
    return this;
  }

  /**
   * Resolves the link to the Javadoc of a package. {@jada.reuseDoc}
   * <p>
   * This resolution mechanism supports both local and external links; if the element is not found
   * locally, it falls back to registered external links (see CLI options); in case of Java platform
   * element, it falls back to implicit link resolution, to mimic automatic platform links
   * introduced in JDK 16.
   * </p>
   * <p>
   * CLI options: {@value #OPTION__LINK}, {@value #OPTION__LINK_OFFLINE}
   * </p>
   * {@jada.reuseDoc END}
   */
  public Optional<URI> resolveLink(PackageElement package_) {
    return Stream.of(
        FILENAME__PACKAGE_SUMMARY,
        FILENAME__MODULE_SUMMARY)
        .map($ -> linkManager.resolveLocalLink(package_, $))
        .filter(Optional::isPresent).map(Optional::get).findFirst()
        .or(() -> linkManager.resolveExternalLink(package_));
  }

  /**
   * Resolves the link to the Javadoc of a type. {@jada.doc}
   * <p>
   * This resolution mechanism supports both local and external links; if the element is not found
   * locally, it falls back to registered external links (see CLI options); in case of Java platform
   * element, it falls back to implicit link resolution, to mimic automatic platform links
   * introduced in JDK 16.
   * </p>
   * <p>
   * CLI options: {@value #OPTION__LINK}, {@value #OPTION__LINK_OFFLINE}
   * </p>
   * {@jada.doc END}
   */
  public Optional<URI> resolveLink(TypeElement type) {
    PackageElement package_ = getEnv().getElementUtils().getPackageOf(type);
    return linkManager.resolveLocalLink(package_, sqnd(type.getQualifiedName().toString(),
        package_.getQualifiedName().toString()))
        .or(() -> linkManager.resolveExternalLink(type));
  }

  /**
   * Sets {@link #isDebug() debug}.
   */
  public JadaConfig setDebug(boolean value) {
    debug = value;
    if (debug) {
      setVerbose(true);
    }
    return this;
  }

  /**
   * @implNote Features like the {@linkplain #isHelp() command synopsis display} or the
   *           {@linkplain #isDebug() debug mode} depend on the log level; as a consequence, such
   *           functionality takes priority over arbitrary level tuning, which limits its
   *           applicability. For leniency, inapplicable values are silently ignored.
   */
  @Override
  public SystemConfig setLogLevel(LogLevel value) {
    if ((!debug || value.compareTo(LOG_LEVEL__VERBOSE) <= 0 /*
                                                             * NOTE: In order to display all the
                                                             * messages for debugging, log level
                                                             * MUST be at most verbose
                                                             */)
        && (!help || value.compareTo(LOG_LEVEL__NORMAL) <= 0 /*
                                                              * NOTE: In order to let the javadoc
                                                              * command synopsis being emitted, log
                                                              * level MUST be at most normal
                                                              */)) {
      super.setLogLevel(value);

      if (logInterceptor != null) {
        logInterceptor.writable = !isQuiet();
      }
    }
    return this;
  }

  @Override
  protected Logger creareLogger(Reporter reporter) {
    return new JadaLogger(this, reporter);
  }

  void addExtension(JadaExtension e) {
    extensions.put(fqn(e), e);
  }

  void addExternalLink(String rawBaseUri, String rawListBaseUri) {
    linkManager.register(rawBaseUri, rawListBaseUri);
  }

  void addInputDirectory(File e) {
    super.getInputDirectories().add(e.toPath());
  }

  /**
   * @implNote Resource directories are prioritized in inverse order of insertion (the later, the
   *           higher).
   */
  void addResourceDirectory(Path e) {
    resourceDirectories.add(0, normal(e));
  }

  void clearExtensions() {
    extensions.clear();
  }

  /**
   * Whether logged warnings are assimilated to errors, thus causing execution failure.
   */
  boolean isWarningRejected() {
    return warningRejected;
  }

  boolean removeExtension(JadaExtension e) {
    return extensions.remove(fqn(e)) != null;
  }

  /**
   * Sets {@link #getExternalLinkTarget() externalLinkTarget}.
   */
  void setExternalLinkTarget(ExternalLinkTarget value) {
    externalLinkTarget = requireNonNull(value);
  }

  /**
   * Sets {@link #isHelp() help}.
   *
   * @implNote In order to let the javadoc command synopsis being emitted, {@code help} has priority
   *           over {@link #isQuiet() quiet}: if {@code help} is requested, {@code quiet} is
   *           disabled.
   */
  void setHelp(boolean value) {
    help = value;
    if (help && isQuiet()) {
      setQuiet(false);
    }
  }

  /**
   * Sets {@link #isWarningRejected () warningRejected}.
   */
  void setWarningsRejected(boolean value) {
    warningRejected = value;
  }
}
