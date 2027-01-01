#!/bin/sh
# Genera build/display-skins.apk. Usa ANDROID_HOME o, si no existe, la carpeta .sdk.
set -e
cd "$(dirname "$0")"
if [ -z "$JAVA_HOME" ] && [ -x /usr/libexec/java_home ]; then JAVA_HOME=$(/usr/libexec/java_home); export JAVA_HOME; fi
J="${JAVA_HOME:+$JAVA_HOME/bin/}"
SDK="${ANDROID_HOME:-.sdk}"; [ -d .sdk/build-tools ] && SDK=.sdk
BT="$SDK/build-tools/35.0.0"; JAR="$SDK/platforms/android-34/android.jar"; KS=keystore/skins.p12
[ -f "$JAR" ] && [ -x "$BT/aapt2" ] || { echo "Falta el SDK de Android: mira Build en el README." >&2; exit 1; }
rm -rf build; mkdir -p build/clases build/dex build/r build/apk/assets/skins keystore; chmod 700 keystore
if [ ! -f "$KS" ]; then
  umask 077
  openssl rand -hex 24 > keystore/clave.txt
  "${J}keytool" -genkeypair -keystore "$KS" -storetype PKCS12 -alias skins -keyalg RSA \
    -keysize 3072 -validity 10000 -dname "CN=Display Skins" -storepass:file keystore/clave.txt
fi
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link --java build/r -I "$JAR" --manifest AndroidManifest.xml -o build/base.apk build/res.zip
"${J}javac" -Xlint:all,-options,-deprecation,-serial --release 11 -cp "$JAR" -d build/clases $(find src build/r -name '*.java')
"$BT/d8" --release --min-api 31 --lib "$JAR" --output build/dex $(find build/clases -name '*.class')
cp skins/*.zip build/apk/assets/skins/
(cd build/apk/assets/skins && ls *.zip > index.txt)
(cd build/apk && zip -q -0 ../base.apk assets/skins/*)
(cd build/dex && zip -q ../base.apk classes.dex)
"$BT/zipalign" -f 4 build/base.apk build/alineada.apk
"$BT/apksigner" sign --ks "$KS" --ks-pass file:keystore/clave.txt --out build/display-skins.apk build/alineada.apk
"$BT/apksigner" verify build/display-skins.apk
ls -l build/display-skins.apk
