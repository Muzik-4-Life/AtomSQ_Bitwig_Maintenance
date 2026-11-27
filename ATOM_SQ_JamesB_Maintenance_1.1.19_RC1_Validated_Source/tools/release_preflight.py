#!/usr/bin/env python3
"""Read-only structural check for the assembled .bwextension, no third-party modules."""
import sys, zipfile
from pathlib import Path
if len(sys.argv) != 2:
    sys.exit('Usage: python tools/release_preflight.py path/to/AtomSQ_JamesB_Maintenance_X.bwextension')
p=Path(sys.argv[1])
required={
    'com/presonus/AtomSQExtension.class',
    'com/presonus/AtomSQExtensionDefinition.class',
    'com/presonus/handler/DisplayMode.class',
    'com/presonus/compat/EditorFeatures.class',
    'com/presonus/compat/EncoderFeedback.class',
    'com/presonus/compat/EncoderFeedback$1.class',
    'com/presonus/compat/AdaptiveJog.class',
    'com/presonus/compat/SafeMidiOut.class',
    'com/presonus/compat/InstDeleteRecovery.class',
    'com/presonus/compat/RemotePageNavigation.class',
    'META-INF/licenses/GPL-3.0.txt',
    'META-INF/licenses/Bitwig-Framework-MIT.txt',
    'META-INF/services/com.bitwig.extension.ExtensionDefinition',
}
with zipfile.ZipFile(p) as z:
    names=set(z.namelist())
    corrupt=z.testzip()
    missing=sorted(required-names)
    proprietary=sorted(n for n in names if n.startswith('com/bitwig/extension/controller/api/') and n.endswith('.class'))
    if missing or corrupt or proprietary:
        print('FAIL',p)
        if missing: print('missing',missing)
        if corrupt: print('corrupt member',corrupt)
        if proprietary: print('API implementation classes included',proprietary)
        sys.exit(1)
    count=sum(n.endswith('.class') for n in names)
    print(f'PASS: {p.name}, {count} classes, licences, registration and inner callback present')
