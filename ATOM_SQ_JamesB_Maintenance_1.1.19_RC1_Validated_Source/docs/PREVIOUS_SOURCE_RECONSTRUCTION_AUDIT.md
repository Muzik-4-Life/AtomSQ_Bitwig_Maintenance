> HISTORICAL PRE-HARDWARE-TEST REPORT: This document records the initial SourcePreview audit. The preview was subsequently hardware-tested by the user. For current v1.1.19 RC1 status, consult README.md and docs/RELEASE_VALIDATION.md.

# Independent source reconstruction audit — 26 Nov 2026

## Source provenance

- Original: user-supplied `AtomSQ_Bitwig-main.zip`, from JamesB-VS / James Bell's public GitHub repository.
- 38 original Java source files: controller, display, device handlers, `com.bitwig.extensions.framework`, and supporting utilities.
- Added 7 editable maintenance Java classes, recovered from development archives.
- Integrations performed in **source**, not through compiled-class bytecode patching.
- Source preview builds with **no `.bwextension` input** and no included Bitwig API binary.

## Baseline comparison

Comparison was performed against the actual hardware-tested `AtomSQ_JamesB_Maintenance_1.1.18.bwextension`:

| Aspect | Assessment |
|---|---|
| Controller public/private methods | Same set of **243** methods including synthetic lambda methods |
| DisplayMode methods | Same set of **27** methods |
| Normalized method/field references in controller | All matched except two INST navigation lambda callbacks, which differ in argument evaluation order but invoke the same helper with the same values |
| Normalized method/field references in DisplayMode | All matched |
| Required Bitwig API version | **21**, matching verified binary; source is compiled using API **25** library |
| Source preview Java class files | **50** |
| Verified maintenance binary Java class files | **53** |
| Original legacy class files not generated | `PlayheadJog.class`, `SafeMidiOut$Pending.class`, `SafeMidiOut$Send.class`; not referenced by the tested controller/display implementation |
| Primary intended difference | Reported extension version is `1.1.18-src-test` to avoid confusing this untested preview with stable v1.1.18 |

**Important:** method-reference parity is a strong static check but does not guarantee identical state transitions, MIDI timing or hardware behaviour. The native hardware test is mandatory.

## Offline build and test results

- JDK 21 compiler targeting Java 17, with external Bitwig `extension-api-25.jar`.
- Full source compiled; Java bytecode verified by executing tests with `-Xverify:all` against the **packaged JAR** rather than loose classes.
- `SourceRegression`: **47** checks for six EDITOR label packets, adaptive jog thresholds and bounds, SysEx dedup/shutdown, Remote Controls page rendering and core/inner class loading.
- `Smoke118`: **34** checks for Remote Control value observer feedback, page/device changes, timeout, Unicode minus and units.
- Registration file and GPL/MIT notices included in generated extension archive.

## Still outstanding for publication

1. Test the independently built preview on the physical ATOM SQ with Bitwig, retaining v1.1.18 as fallback.
2. Verify exact upstream Git commit/branch and review copyright/attribution notices.
3. Review Bitwig API dependency redistribution terms; current package **does not bundle that JAR**.
4. Confirm installation/rollback instructions and test across more than one Bitwig version if possible.
5. Review logs and check actual runtime CPU/MIDI traffic, rather than claiming optimisation from compilation alone.
