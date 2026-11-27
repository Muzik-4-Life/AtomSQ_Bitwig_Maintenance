# Changelog — JamesB Maintenance branch

The maintained extension is a community modification of JamesB-VS's original work, not an official upstream update. Historic 1.1.x version descriptions below summarise development progression; only tested milestones are identified as such.

## v1.1.19 RC1 — 26 November 2026
- Prepared full editable Java source, standalone build scripts, matched release-candidate binary, licence notices and community documentation.
- Identified/pinned upstream commit `850ce138276d5192c8bcaed0a9b4c2424310eb0f`.
- Removed an obsolete `EDITOR v1.1.10 active` Bitwig popup.
- Updated extension version string to `1.1.19-rc1`. No MIDI mappings, mode logic, knob handling or display timing changes from the hardware-tested full-source preview.
- **Requires separate hardware confirmation before public release.**

## v1.1.18 — 26 November 2026
- Improved display formatting of negative signs and units in parameter feedback.
- Reconstructed a complete editable Java project from the original source and maintenance helpers; full-source SourcePreview tested successfully on one ATOM SQ configuration.

## v1.1.17
- Fixed packaging omission of the feedback observer's anonymous callback class; live parameter names and values verified by a hardware tester.

## v1.1.16
- Switched transient feedback from a raw MIDI listener to Bitwig Remote Control value observers.

## v1.1.14–1.1.15
- Added Remote Control page name on the hardware display and initial transient encoder-feedback feature.

## v1.1.12–1.1.13
- After INST device deletion, reselect an available surviving device; added SHIFT + INST-page Remote Controls navigation.

## v1.1.5–1.1.11
- Introduced EDITOR six-button layout (NOTE UP, NOTE DOWN, COPY, NUDGE LEFT, NUDGE RIGHT, DEL 2X).
- Restored immediate MIDI output at startup (eliminating maintenance-induced LED blinking), while retaining screen text deduplication and adaptive large encoder jogging.
- Kept original JamesB transport, modes and device operations.

Earlier incremental binaries were experimental. This is the first candidate release produced from a complete, independently buildable Java source tree.
