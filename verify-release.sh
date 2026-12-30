#!/bin/sh
set -eu
cd "$(dirname "$0")"
tools="${ANDROID_HOME:?Set ANDROID_HOME}/build-tools/35.0.0"
apk=${1:?Pass the path to the signed direct APK}
export LINKS=${2:?Pass the path to the public assetlinks.json}
"$tools/zipalign" -c -P 16 4 "$apk"
signing=$("$tools/apksigner" verify --verbose --print-certs "$apk")
badging=$("$tools/aapt" dump badging "$apk")
manifest=$("$tools/aapt" dump xmltree "$apk" AndroidManifest.xml)
export signing badging manifest
export RELEASE_JSON="${3:-}"
python3 - <<'PY'
import json, os, re
from pathlib import Path
package = re.search(r"package: name='([^']+)'", os.environ['badging'])[1]
labels = re.findall(r"^application-label[^:]*:'([^']*)'", os.environ['badging'], re.M)
if set(labels) != {'pDiablo'}:
    raise SystemExit('Unexpected Android launcher label')
if not re.search(r'"android\.support\.customtabs\.trusted\.DISPLAY_MODE"[^\n]*\n[^\n]*"sticky-immersive"', os.environ['manifest']):
    raise SystemExit('Android immersive mode missing')
sha = re.search('Signer #1 certificate SHA-256 digest: ([0-9a-fA-F]+)', os.environ['signing'])[1]
fingerprint = bytes.fromhex(sha).hex(':').upper()
links = json.loads(Path(os.environ['LINKS']).read_text())
for link in links:
    target = link['target']
    if ('delegate_permission/common.handle_all_urls' in link['relation']
            and target.get('namespace') == 'android_app'
            and target.get('package_name') == package
            and fingerprint in target['sha256_cert_fingerprints']):
        print('Verified', package, fingerprint)
        break
else:
    raise SystemExit('APK does not match site/.well-known/assetlinks.json')
if os.environ.get('RELEASE_JSON'):
    version = re.search(r"versionCode='([1-9][0-9]{0,8})' versionName='([0-9]{1,5}(?:\.[0-9]{1,5}){2})'", os.environ['badging'])
    if package != 'me.pdiablo.poker.test' or not version:
        raise SystemExit('Unexpected package or version for direct distribution')
    result = dict(applicationId=package, versionCode=int(version[1]), versionName=version[2])
    Path(os.environ['RELEASE_JSON']).write_text(json.dumps(result, indent=2) + '\n')
PY
