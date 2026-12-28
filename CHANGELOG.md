## v0.6.0 (2026-12-27)

### BREAKING CHANGE

- `Objects::sqnd` removed from public API
- resource directory changed from `resources` to `resource-files` (JDK convention since version 22)

### Feat

- **core**:
  - add inline script injection
  - use `_top` as default target of external Javadoc links

### Fix

- **core**:
  - improve `Objects::sqnd`
  - reimplement resource directory selection (`JadaResourceAttach`)
  - use `resource-files` as javadoc resource directory
- **uml**:
  - fix package diagram references
  - fix postprocess insertion of class diagrams

### Refactor

- **core**:
  - internalize `Objects::sqnd`
- **uml**:
  - consolidate `Type`
- improve exception handling

## v0.5.0 (2026-12-15)

### BREAKING CHANGE

- - `Type::updateGenericTypeVariables` renamed as `updateTypeParameters`
  - `TypeName::getGenerics` renamed as `getTypeParameters`
- `JadaMocks` renamed as `JadaTests`
- `Parameters` renamed as `ParameterList`, `UmlCharacters` renamed as `UmlLiteral`
- `TypeName::getPackageName` is no more nullable
- `UmlConfig::resolveExternalLinkToType` replaced by `JadaConfig::resolveLink`
- script hooks directory (`scripts`) renamed as `hooks`

### Feat

- **core**:
  - reimplement and generalize link resolution
  - rename `JadaMocks` as `JadaTests`
- **uml**:
  - add tooltip (title) to diagram links
  - add zoom tooltip to svg-pan-zoom GUI
  - improve property rendering
  - normalize class names
- add `jada-test` module

### Fix

- **deps**:
  - bump net.sourceforge.plantuml:plantuml-asl from 1.2026.6 to 1.2026.10 (#24)
  - bump net.sourceforge.plantuml:plantuml-asl from 1.2026.2 to 1.2026.6 (#16)
  - bump org.pdfclown:pdfclown-common-base from 0.7.0 to 0.8.0
  - bump org.pdfclown:pdfclown-common-base to 0.10.0
  - bump testcontainers.version from 1.21.4 to 2.0.5
- **ext**:
  - fix compilation unit resolution for `@reuseDoc` tag
- **uml**:
  - fix invalid (empty) property name detection
  - normalize `TypeName::getPackageName`
  - reconcile codebase with upstream project (commit 6374a7c)
  - reconcile codebase with upstream project (commit 787aef6)

### Refactor

- **build**:
  - improve `JadaDebug`
- **core**:
  - rename script hooks directory
- **uml**:
  - normalize code
  - normalize generics API
- clean up code

## v0.4.1 (2026-05-14)

### Fix

- **core**:
  - fix copyright comments preservation in `FileOptimizer`

## v0.4.0 (2026-05-12)

### BREAKING CHANGE

- `--jada-file-optimize-exclude` CLI argument replaced with `--jada-file-optimize-filter`

### Feat

- **core**:
  - replace `--jada-file-optimize-exclude` CLI argument with `--jada-file-optimize-filter`

### Fix

- **deps**:
  - bump net.sourceforge.plantuml:plantuml-asl from 1.2025.10 to 1.2026.2 (#12)
  - bump org.pdfclown:pdfclown-common-base from 0.6.0 to 0.7.0
  - bump org.pdfclown:pdfclown-common-base from 0.5.0 to 0.6.0
- **uml**:
  - reconcile codebase with upstream project (commit 43cd08a)
  - reconcile codebase with upstream project (commit 9bd5908)
  - reconcile codebase with upstream project (commit ca9cac7)
- update code to org.pdfclown:pdfclown-common-base dependency change (commit 22d00c9)
- update code to org.pdfclown:pdfclown-common-base dependency change (commit 5e2be86)
- update code to org.pdfclown:pdfclown-common-base dependency change (commit 5f02c68)
- update code to org.pdfclown:pdfclown-common-base dependency change (commit a186f7e)
- update code to org.pdfclown:pdfclown-common-base dependency change (commit bcd0be3)

### Refactor

- **core**:
  - remove temporary pdfclown-common code
- remove `@SuppressWarnings` for potential nulls
- remove redundant `NonNull` annotations
- specify `ExpectedGeneration` type parameter

## v0.3.0 (2026-02-26)

### BREAKING CHANGE

- `JadaScriptExtension` removed (see `JadaScriptContext` instead).

### Feat

- **core**:
  - replace script extensions with script hooks

### Fix

- **core**:
  - support generic argument placeholders (`MessageManager`)
- **ext**:
  - fix infinite loop exception (`DocReuseTagletProcessor`)
- harmonize lists in messages

## v0.2.2 (2026-01-17)

### Fix

- **build**:
  - fix Javadoc classpath (`JadaDebug`)
- **core**:
  - fix `JadaScriptExtension` classpath
- **deps**:
  - bump org.pdfclown:pdfclown-common-base from 0.4.0 to 0.5.0 (#10)
- **maven**:
  - improve `ProcessSourceMojo`
- **uml**:
  - reconcile codebase with upstream project (commit 355c127)

## v0.2.1 (2026-01-11)

### Fix

- **deps**:
  - bump org.pdfclown:pdfclown-common-base from 0.3.0 to 0.4.0 (#8)
  - bump org.pdfclown:pdfclown-common-base from 0.2.2 to 0.3.0 (#7)

### Refactor

- **core**:
  - simplify script loading code
- normalize derived fields

## v0.2.0 (2025-12-30)

### Feat

- **core**:
  - support incremental `--jada-exts` option

### Fix

- **deps**:
  - bump net.sourceforge.plantuml:plantuml-asl from 1.2024.7 to 1.2025.10 (#4)
  - bump org.apache.commons:commons-compress from 1.27.1 to 1.28.0 (#3)
  - bump org.pdfclown:pdfclown-common-base from 0.2.1 to 0.2.2 (#6)
- **uml**:
  - fix touch input for UML diagrams

## v0.1.3 (2025-12-22)

### Fix

- **deps**:
  - bump org.pdfclown:pdfclown-common-* from 0.2.0 to 0.2.1

## v0.1.2 (2025-12-22)

### Fix

- **core**:
  - fix `@docRoot` in files at Javadoc root directory
  - fix `@docRoot` in files at Javadoc root directory/2

## v0.1.1 (2025-12-22)

### Fix

- **deps**:
  - bump org.pdfclown:pdfclown-common-* to 0.2.0

## v0.1.0 (2025-12-22)
