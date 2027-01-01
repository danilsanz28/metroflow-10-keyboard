# MetroFlow 10

Teclado para Android inspirado en Windows 10 Mobile: teclas planas, color de acento y el punto flotante para mover el cursor. Es software libre y no pide permiso de internet.

*An open-source Android keyboard inspired by Windows 10 Mobile. No internet permission. Based on [HeliBoard](https://github.com/HeliBorg/HeliBoard).*

[Página del proyecto](https://danilsanz28.github.io/metroflow-10-keyboard/) · [Descargas](https://github.com/danilsanz28/metroflow-10-keyboard/releases) · [Informar de un problema](https://github.com/danilsanz28/metroflow-10-keyboard/issues)

MetroFlow 10 es una versión modificada de HeliBoard. Es un proyecto independiente, sin relación con HeliBoard ni con Microsoft.

## Qué añade a HeliBoard

- **Estilo Windows 10 Mobile:** teclas planas y rectas, con la fuente Selawik. Al pulsar una tecla, se llena con el color de acento.
- **49 colores de acento:** se eligen en una pantalla de colores como la de Windows 10 Mobile.
- **Temas propios:** oscuro, AMOLED, claro, carmesí y esmeralda.
- **Punto de control del cursor:** está en el cruce de la Z, la X y la fila inferior. Se arrastra para mover el cursor en cualquier dirección y, con Mayús, para seleccionar texto. Se puede ocultar en Apariencia.
- **Diccionarios incluidos:** español, inglés, portugués, italiano y wayuunaiki.

## Qué conserva de HeliBoard

- Sugerencias, corrección ortográfica y diccionarios adicionales
- Escritura multilingüe
- Historial del portapapeles
- Modo de una mano, teclado dividido y teclado numérico
- [Distribuciones de teclas personalizables](layouts.md)
- Copia de seguridad de ajustes y palabras aprendidas
- Escritura deslizante, solo si añades una biblioteca externa de código cerrado; no viene incluida

La [wiki de HeliBoard](https://github.com/HeliBorg/HeliBoard/wiki) explica estas funciones. Hay más diccionarios en [su repositorio](https://codeberg.org/Helium314/aosp-dictionaries).

## Privacidad

La app no declara el permiso de internet, así que Android no le permite conectarse a la red. Puedes comprobarlo en el [manifiesto](app/src/main/AndroidManifest.xml). Los permisos que pide son:

| Permiso | Para qué |
|---|---|
| Leer y escribir el diccionario personal | Usar y guardar tus palabras |
| Vibración | Respuesta al pulsar teclas |
| Aviso de arranque | Prepararse al encender el teléfono |

## Instalación

Necesitas Android 5.0 o superior en dispositivos de 32 o 64 bits (`armeabi-v7a`, `arm64-v8a` o `x86_64`).

1. Descarga el APK desde la [página de versiones](https://github.com/danilsanz28/metroflow-10-keyboard/releases).
2. Ábrelo y permite la instalación si Android lo pide.
3. Activa MetroFlow 10 en los ajustes de teclado de Android y selecciónalo como teclado actual.

Android avisa de que un teclado puede leer lo que escribes. Ese aviso aparece con cualquier teclado que instales.

## Compilar

Necesitas JDK 17 y el SDK de Android con estos paquetes: `platforms;android-37.0`, `build-tools;36.0.0` y `ndk;28.0.13004108`. Define `JAVA_HOME` y `ANDROID_HOME`, y ejecuta:

```bash
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/`. Se instala como «MetroFlow 10 (Debug)», aparte de la versión normal.

## Contribuir

Los errores y las propuestas sobre MetroFlow 10 van en [las incidencias de este repositorio](https://github.com/danilsanz28/metroflow-10-keyboard/issues). No informes a HeliBoard de un problema de MetroFlow 10, salvo que también ocurra en la versión original de HeliBoard.

[CONTRIBUTING.md](CONTRIBUTING.md) viene de HeliBoard y sirve como guía de la estructura del código.

## Licencias

MetroFlow 10, como versión modificada de HeliBoard y OpenBoard, se distribuye bajo la [GNU General Public License v3.0](LICENSE). Si distribuyes la app o una versión modificada, debes ofrecer también su código fuente bajo la misma licencia.

- **Teclado de AOSP:** el código original usa la [licencia Apache 2.0](LICENSE-Apache-2.0).
- **Icono:** es el de HeliBoard, bajo [Creative Commons BY-SA 4.0](LICENSE-CC-BY-SA-4.0).
- **Fuente Selawik:** © 2015 Microsoft Corporation, bajo la [SIL Open Font License 1.1](docs/fonts/LICENSE-Selawik.txt).
- **Diccionario de wayuunaiki (`main_guc.dict`):** compilado a partir de los textos libres de [Wikipeetia süka wayuunaiki](https://guc.wikipedia.org), bajo [Creative Commons BY-SA 4.0](LICENSE-CC-BY-SA-4.0).

Windows es una marca de Microsoft.

## Créditos

MetroFlow 10 existe gracias a [HeliBoard](https://github.com/HeliBorg/HeliBoard) y a [quienes contribuyen a él](https://github.com/HeliBorg/HeliBoard/graphs/contributors). Estos son los créditos de HeliBoard:

- Icono de [Fabian OvrWrt](https://github.com/FabianOvrWrt), con contribuciones de [The Eclectic Dyslexic](https://github.com/the-eclectic-dyslexic)
- [OpenBoard](https://github.com/openboard-team/openboard)
- [Teclado de AOSP](https://android.googlesource.com/platform/packages/inputmethods/LatinIME/)
- [LineageOS](https://review.lineageos.org/admin/repos/LineageOS/android_packages_inputmethods_LatinIME)
- [Simple Keyboard](https://github.com/rkkr/simple-keyboard)
- [Indic Keyboard](https://gitlab.com/indicproject/indic-keyboard)
- [FlorisBoard](https://github.com/florisboard/florisboard/)

HeliBoard recibe financiación de [NGI Mobifree Fund](https://nlnet.nl/mobifree), un fondo de [NLnet](https://nlnet.nl) con apoyo del programa [Next Generation Internet](https://ngi.eu) de la Comisión Europea. Esa financiación corresponde a HeliBoard, no a MetroFlow 10.
