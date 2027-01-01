#!/bin/sh
# Pruebas sin Android: firma, paquetes manipulados, carga en una pantalla simulada, imagen de arranque y las skins de verdad.
set -e
cd "$(dirname "$0")"
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
javac -encoding UTF-8 -d "$T" test/es/screenmate/skins/PielTest.java src/es/screenmate/skins/Piel.java src/es/screenmate/skins/Pantalla.java src/es/screenmate/skins/Bloque.java src/es/screenmate/skins/Marcha.java src/es/screenmate/skins/Datos.java
java -cp "$T" es.screenmate.skins.PielTest skins
