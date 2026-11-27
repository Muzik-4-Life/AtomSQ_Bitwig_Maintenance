# PreSonus ATOM SQ for Bitwig — JamesB Maintenance v1.1.19 RC1

**Hardware-validated community release candidate (RC1), suitable for limited community testing; not a broadly verified stable release.** This is a community-maintained modification of JamesB-VS / James Bell's original ATOM SQ controller extension for Bitwig Studio.

## What this is

The extension keeps JamesB's original transport, mode layers, keyboard and pad handling, display, device controls and endless encoders. The maintenance changes add adaptive Arranger jogging, an EDITOR mode, Remote Controls page switching, contextual parameter feedback and display/device-selection fixes. **It is not an official PreSonus, Bitwig or JamesB-VS release.**

**Hardware validation:** On 26 November 2026, the maintainer/tester installed **this exact v1.1.19 RC1 binary** on a Windows Bitwig / ATOM SQ system and reported successful start-up and working controls including EDITOR operations, INST device copy/delete and automatic reselection, Remote Control page switching, eight encoder mappings and temporary value/name feedback, adaptive Arranger jog and normal LED startup. This is **one self-reported configuration**, not a multi-system or multi-Bitwig-version compatibility guarantee. Exact Bitwig build and ATOM SQ firmware were not recorded.

## Install and rollback (Windows)

1. Close Bitwig.
2. Make a copy of any working `.bwextension` **outside** Bitwig's Extensions folder (for example in a separate backup folder).
3. Remove older JamesB Maintenance or SourcePreview copies from `%USERPROFILE%\Documents\Bitwig Studio\Extensions`. Keep only one version of this extension. It retains the original driver's UUID.
4. Copy `AtomSQ_JamesB_Maintenance_1.1.19.bwextension` into that Extensions folder.
5. Start Bitwig and open **Settings > Controllers** to load/select the ATOM SQ extension. Recheck the MIDI port mapping if required.

To roll back, close Bitwig, move this RC1 file out of the Extensions folder and restore the last working SourcePreview / v1.1.18 extension. Your songs and plugin presets do not need conversion.

For macOS and Linux extension folders, see [Bitwig's official instructions](https://www.bitwig.com/support/technical_support/how-do-i-add-a-controller-extension-or-script-17/). This maintenance branch has been verified with a Windows ATOM SQ configuration; macOS and Linux detection is **not tested**.

## Physical controls added or improved

| Mode / control | Behaviour |
| --- | --- |
| Large encoder in Arranger | Navigate musical time in zoom-dependent increments (4 bars / 1 bar / beat / sixteenth-note, depending on zoom) |
| EDITOR button 1 / 2 | Move selected notes up / down one semitone via Bitwig actions |
| EDITOR button 3 | COPY: duplicate the current Bitwig selection |
| EDITOR button 4 / 5 | Nudge selected events backward / forward one grid step |
| EDITOR button 6 | DEL 2X: press twice deliberately (roughly 0.25–3 seconds apart) to invoke Bitwig's **context-sensitive** Remove action |
| INST page 2 COPY / DELETE | Duplicate / delete the selected **device**; deleting the active device should reselect a surviving device where available |
| SHIFT + INST page 1 buttons 5 / 6 | Previous / next Remote Controls page; without SHIFT these retain original **device-reordering** functions |
| INST display | Show selected instrument and Remote Controls page; briefly show the most recently changed parameter name / value |

**Warning:** EDITOR `DEL 2X` is *not* note-only. It deletes whatever Bitwig currently has selected (which could be a note, clip, device or other selection). INST page 2 DELETE removes an instrument/device, not a clip or track. Test with a disposable project first.

Remote Controls page switching needs configured device/preset pages. Many third-party plugins start with only one page; users can add more using Bitwig's Remote Controls Editor. Changes made through automation or Bitwig's GUI may also trigger the short encoder-value feedback.

## Build from complete source

- **JDK 17 or newer** (javac, java, jar on PATH)
- Obtain `extension-api-25.jar` separately from the Bitwig development environment. This third-party API JAR is **not redistributed** in this package.
- No previous `.bwextension`, Maven, Gradle, Node or Python is required for compilation.

Windows Command Prompt:

```cmd
set "BITWIG_API_JAR=C:\path\to\extension-api-25.jar"
build.cmd
```

Linux/macOS shell:

```sh
export BITWIG_API_JAR=/path/to/extension-api-25.jar
./build.sh
```

A finished `.bwextension` appears in `dist/`, and tests run against that finished archive. The build scripts delete and replace **only** local `build/` and `dist/` folders within the extracted source project; back up anything you placed there. Bitwig itself is never touched by a source build.

## Origins, licensing and provenance

- **Original:** [JamesB-VS/AtomSQ_Bitwig](https://github.com/JamesB-VS/AtomSQ_Bitwig), James Bell (2023), under GNU GPL v3.0; pinned source commit [`850ce138276d5192c8bcaed0a9b4c2424310eb0f`](https://github.com/JamesB-VS/AtomSQ_Bitwig/commit/850ce138276d5192c8bcaed0a9b4c2424310eb0f).
- **Bundled Bitwig Java framework source:** MIT, with its notice retained in `src/main/java/com/bitwig/extensions/LICENSE`.
- **Maintenance changes:** 2026 community adaptation based on the original source; described in `CHANGELOG.md` and `docs/CHANGES_FROM_UPSTREAM.md`.
- **Licence:** See `LICENSE.md`, `NOTICE.md` and `THIRD_PARTY_NOTICES.md`. The code is provided without warranty.

Full source, build scripts and tests accompany this release candidate, so other developers can modify and rebuild it. This hardware-tested RC1 is offered for community testing. Broader compatibility must not be inferred from one setup; report problems with your Bitwig version, OS, ATOM SQ firmware and reproduction steps.
