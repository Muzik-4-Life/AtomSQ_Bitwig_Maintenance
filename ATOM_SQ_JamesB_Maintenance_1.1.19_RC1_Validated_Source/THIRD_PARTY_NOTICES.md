# Third-party code and build dependency notes

**JamesB-VS original controller source:** GNU General Public License v3, see root `LICENSE.md`. Upstream repository: <https://github.com/JamesB-VS/AtomSQ_Bitwig>, commit `850ce138276d5192c8bcaed0a9b4c2424310eb0f`.

**Bitwig extension framework source:** MIT licence, included in source under `src/main/java/com/bitwig/extensions`, with full notice retained at `src/main/java/com/bitwig/extensions/LICENSE`; the binary includes the framework classes and bundles its MIT notice.

**Bitwig Java controller API:** The project *compiles against* `extension-api-25.jar` supplied independently by the developer's Bitwig environment. This API binary is not included in source downloads or compiled `.bwextension` distribution. Confirm compatibility with your installed Bitwig version before use.

The full combined controller distribution is offered under the GPL terms described in `LICENSE.md`, with third-party MIT notices preserved. No new licence is asserted for Bitwig's separately supplied API dependency.
