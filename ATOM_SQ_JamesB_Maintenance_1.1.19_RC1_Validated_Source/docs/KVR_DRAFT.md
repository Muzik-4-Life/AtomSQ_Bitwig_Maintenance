# KVR forum post — suggested text (review before publishing)

**Title:** ATOM SQ + Bitwig: JamesB extension maintenance build v1.1.19 RC1 (source included)

I've been working on an updated version of JamesB-VS's PreSonus ATOM SQ controller extension for Bitwig. First, full credit to James Bell (JamesB-VS) for the original GPL-3.0 extension: https://github.com/JamesB-VS/AtomSQ_Bitwig

The maintenance build adds:
- Adaptive Arranger navigation with the large encoder (step size follows zoom)
- A usable six-button EDITOR page: note up/down, copy, nudge left/right and two-press Delete
- Remote Controls page switching via SHIFT + INST page 1 buttons 5/6
- Instrument/page names and short parameter name/value feedback on the ATOM SQ screen
- Fixes for startup LED blinking and device selection after deletion

**Status:** v1.1.19 RC1 has been tested successfully on one Windows / Bitwig / ATOM SQ setup. The tested user reports all main features working. It has **not** been independently verified across other Bitwig versions, operating systems or ATOM SQ firmware. Feedback and additional testing are welcome.

**Important:** EDITOR DEL 2X acts on Bitwig's *current selection*, which may be a clip or device, not just a note. INST page 2 DELETE deletes a device. Please try it on a disposable project first.

Both the `.bwextension` and complete editable Java source/build scripts are included in the download, with GPL-3.0 licence and Bitwig framework MIT notice. This is an independent community modification, not an official JamesB-VS, PreSonus or Bitwig release.

**Download:** [add publicly accessible attachment / release link here]

If you try it, please mention your Bitwig version, OS and ATOM SQ firmware along with any issues.
