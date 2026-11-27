# Source changes versus JamesB-VS

Upstream: `https://github.com/JamesB-VS/AtomSQ_Bitwig`, commit `850ce138276d5192c8bcaed0a9b4c2424310eb0f`.

- `com.presonus.AtomSQExtension`: Maintenance integration for safe MIDI output, adaptive timeline jog, EDITOR mode, device-delete recovery, SHIFT+INST remote page navigation, parameter feedback observers and startup display updates.
- `com.presonus.AtomSQExtensionDefinition`: Maintenance candidate version string and API metadata (minimum runtime API 21; compiled with API 25).
- `com.presonus.handler.DisplayMode`: EDITOR labels and INST display feedback, reusing the existing SysEx text builder.
- `com.presonus.compat.AdaptiveJog`: Zoom-dependent musical transport steps.
- `com.presonus.compat.EditorFeatures`: Six EDITOR button operations and confirmed context-sensitive deletion.
- `com.presonus.compat.EncoderFeedback`: Transient formatted parameter name/value feedback.
- `com.presonus.compat.InstDeleteRecovery`: One-shot device cursor recovery after deleting the selected device.
- `com.presonus.compat.RemotePageDisplay`: Shows Remote Controls page next to the instrument name.
- `com.presonus.compat.RemotePageNavigation`: SHIFT-modified previous/next Remote Controls page actions.
- `com.presonus.compat.SafeMidiOut`: Direct MIDI output and duplicate display SysEx suppression, without the previously introduced two-second output startup queue.
- `build.sh`, `build.cmd`, `tests/`, and release documentation are maintenance additions.

All original source files and the relevant GPL and MIT notices remain included. No previous compiled extension is used as a build input.
