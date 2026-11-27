# Changes compared with JamesB-VS source

The original ATOM SQ source files and original licence remain included and credited. Maintenance changes are clearly marked and readable:

- `src/main/java/com/presonus/AtomSQExtension.java`: SafeMidiOut wrapper, observer registration, adaptive jog, six EDITOR bindings, instrument device-delete recovery, SHIFT + remote page navigation, removed two per-flush diagnostics, safe native-mode exit.
- `src/main/java/com/presonus/handler/DisplayMode.java`: EDITOR page labels and device/page/parameter centre-line feedback, retaining original SysEx display builder.
- `src/main/java/com/presonus/AtomSQExtensionDefinition.java`: maintenance preview version ID and required Bitwig API level 21.
- `src/main/java/com/presonus/compat/*.java`: all seven individually readable maintenance helpers, GPL compatible and including code comments.
- `tests/`: offline behaviour and package class-loading regression checks.
- `build.sh` / `build.cmd`: clean source-only build and finished-archive tests.

Previous development archives patched compiled Java class files incrementally. **This candidate instead builds all controller and framework classes from editable Java source.** Some old, unused compiled-only helper classes are omitted, as documented in `docs/RECONSTRUCTION_AUDIT.md`.
