#!/usr/bin/env bash
#
# Signs the release APK with the release key of the owner (default key alias: "release").
#
#   scripts/sign-release.sh <keystore.jks> [key alias]
#
# Build the unsigned APK first:  mise x -- ./gradlew clean assembleRelease
#
# The script asks for the passwords itself. It never saves them, and it never reads a password file.
# So only the person who knows the passwords can make a release.
#
# Output in build/release/:
#   strum-meter-<version>.apk   the signed APK
#   SHA256SUMS                  the SHA-256 checksum of the APK
#
set -euo pipefail

fail() { echo "Error: $*" >&2; exit 1; }

[[ $# -ge 1 ]] || fail "usage: scripts/sign-release.sh <keystore.jks> [key alias]"
[[ -f "$1" ]] || fail "keystore not found: $1"
# An absolute path, because the next line changes the directory.
KEYSTORE="$(realpath -- "$1")"
ALIAS="${2:-release}"
UNSIGNED="app/build/outputs/apk/release/app-release-unsigned.apk"
OUT_DIR="build/release"

cd "$(dirname "$0")/.."

[[ -f "$UNSIGNED" ]] || fail "no unsigned APK. Run first: mise x -- ./gradlew clean assembleRelease"

SDK="${ANDROID_HOME:-$HOME/Android/Sdk}"
BUILD_TOOLS="$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -1)"
[[ -n "$BUILD_TOOLS" ]] || fail "no Android build-tools in $SDK/build-tools"
for tool in zipalign apksigner aapt2; do
    [[ -x "$BUILD_TOOLS/$tool" ]] || fail "$tool not found in $BUILD_TOOLS"
done

VERSION="$("$BUILD_TOOLS/aapt2" dump badging "$UNSIGNED" | sed -n "s/.*versionName='\([^']*\)'.*/\1/p")"
[[ -n "$VERSION" ]] || fail "cannot read the version from $UNSIGNED"
SIGNED="$OUT_DIR/strum-meter-$VERSION.apk"

mkdir -p "$OUT_DIR"
ALIGNED="$(mktemp --suffix=.apk)"
trap 'rm -f "$ALIGNED"' EXIT

echo "==> Version $VERSION"
echo "==> Aligning (16 KB pages for the native library)"
"$BUILD_TOOLS/zipalign" -f -P 16 4 "$UNSIGNED" "$ALIGNED"

echo "==> Signing with key '$ALIAS' from $KEYSTORE"
echo "    apksigner asks for the keystore password, and for the key password if it is different."
"$BUILD_TOOLS/apksigner" sign --ks "$KEYSTORE" --ks-key-alias "$ALIAS" --out "$SIGNED" "$ALIGNED"
rm -f "$SIGNED.idsig"

echo "==> Verifying"
"$BUILD_TOOLS/zipalign" -c -P 16 4 "$SIGNED" || fail "the signed APK is not aligned"
VERIFY="$("$BUILD_TOOLS/apksigner" verify --verbose --print-certs "$SIGNED")"
echo "$VERIFY" | grep -E "Verified using v[23] scheme.*true" >/dev/null || fail "no v2 or v3 signature"
echo "$VERIFY" | grep -qx "Number of signers: 1" || fail "the APK must have exactly one signer"
# The format depends on the apksigner version: "Signer #1 certificate ..." or "V3.0 Signer: certificate ...".
CERT_SHA256="$(echo "$VERIFY" | sed -n 's/^.*[Ss]igner.* certificate SHA-256 digest: //p' | head -1)"
[[ -n "$CERT_SHA256" ]] || fail "cannot read the certificate SHA-256"

(cd "$OUT_DIR" && sha256sum "$(basename "$SIGNED")" > SHA256SUMS)

echo
echo "Done."
echo "  APK:                      $SIGNED"
echo "  APK SHA-256:              $(cut -d' ' -f1 "$OUT_DIR/SHA256SUMS")"
echo "  Certificate SHA-256:      $CERT_SHA256"
echo
echo "The certificate SHA-256 is the same for all releases that use this key. It goes into the README."
