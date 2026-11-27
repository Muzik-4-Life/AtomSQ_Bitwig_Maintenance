# Hardware validation summary — 1.1.19 RC1

**Test date:** 26 November 2026. **Scope:** one physical PreSonus ATOM SQ connected to Bitwig on Windows. This is user-reported hardware validation, not a multi-platform certification. Precise Bitwig version and controller firmware were not recorded.

## Reported passing on the exact release-candidate binary

- [x] Extension loads normally; no reported startup blinking or errors
- [x] All six EDITOR commands: pitch up/down, copy, nudge left/right, two-press delete
- [x] INST device Copy/Delete and automatic selection of the surviving device
- [x] SHIFT + INST previous/next Remote Controls page switching
- [x] Eight encoder parameter mappings and temporary parameter name/value display (returns to instrument/page text)
- [x] Adaptive Arranger rotary navigation; user reported testing all functions
- [x] No reported regression to the original controller modes on the tested machine

The user stated *“tested it all already nexus and it all works”* after the individual RC1 checks. This reports observed behaviour; it does not establish compatibility with every plugin, device state, firmware version or Bitwig release.

## Still unverified beyond this system

- [ ] macOS/Linux setup and MIDI device detection
- [ ] Multiple Bitwig versions / Windows configurations
- [ ] Second independent ATOM SQ hardware tester
- [ ] Exact Bitwig version and ATOM SQ firmware inventory for the initial tester

**Safety note:** EDITOR `DEL 2X` invokes Bitwig's context-sensitive Remove action. INST page 2 DELETE removes the selected device. Back up projects and test on disposable material first.

**Release distinction:** This is a hardware-tested **release candidate / community test build**, not an official PreSonus, JamesB-VS or Bitwig release.
