<p align="center">
  <img src="docs/icon.png" width="120" alt="Icono de Amatl">
</p>

<h1 align="center">Amatl.</h1>

<p align="center"><em>Lee con calma. Subraya lo que importa.</em></p>

<p align="center">
  <a href="LICENSE"><img alt="Licencia MIT" src="https://img.shields.io/badge/licencia-MIT-8A7C66"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-8A7C66">
  <a href="https://github.com/Gusdlcj/amatl/releases"><img alt="Última versión" src="https://img.shields.io/github/v/release/Gusdlcj/amatl?color=8A7C66"></a>
</p>

**Amatl** es un lector de libros para Android, gratuito, de código abierto y sin anuncios. Está pensado para leer con calma: una biblioteca personal, un lector limpio y las herramientas justas para subrayar, anotar y mantener el hábito.

El nombre viene del náhuatl: *amatl* es el papel, y también el papel amate, una tradición artesanal de Mesoamérica.

> *English version below.*

## Capturas

<table>
  <tr>
    <td><img src="docs/screenshots/01-inicio.jpg" width="200" alt="Inicio"></td>
    <td><img src="docs/screenshots/02-biblioteca.jpg" width="200" alt="Biblioteca"></td>
    <td><img src="docs/screenshots/03-lector.jpg" width="200" alt="Lector"></td>
    <td><img src="docs/screenshots/04-ajustes-lectura.jpg" width="200" alt="Ajustes de lectura"></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/05-notas.jpg" width="200" alt="Notas"></td>
    <td><img src="docs/screenshots/06-perfil.jpg" width="200" alt="Perfil"></td>
    <td><img src="docs/screenshots/07-temporizador.jpg" width="200" alt="Temporizador"></td>
    <td><img src="docs/screenshots/08-oscuro.jpg" width="200" alt="Modo oscuro"></td>
  </tr>
</table>

## Qué hace

- **Biblioteca en estantería.** Importa tus libros EPUB, PDF y CBZ buscándolos en el teléfono. Portadas, búsqueda, filtros (en lectura, terminados, pendientes) y orden.
- **Lector.** Tamaño de letra, interlineado, márgenes, alineación, varias tipografías (entre ellas Literata), temas claro, crema, sepia, oscuro y AMOLED, giro de pantalla y efecto de página. Lectura en voz alta en EPUB.
- **Subrayados y notas.** En EPUB y en PDF, con varios colores. Los PDF escaneados se reconocen con OCR en el teléfono.
- **Diccionario.** Wikcionario en línea y diccionarios StarDict sin conexión, para consultar mientras lees.
- **Hábito de lectura.** Racha, meta diaria, historial, medallas, temporizador de sesiones y un recordatorio diario con una frase.
- **IA opcional.** Descripciones y recomendaciones de tus libros con Google Gemini, usando tu propia clave.
- **Español e inglés.**
- **A tu gusto.** Modo claro, oscuro o AMOLED, y tres iconos para la aplicación.

## Privacidad

Consulta la [política de privacidad completa](PRIVACY.md).

- Amatl **no tiene servidores, cuentas, anuncios ni analíticas**. Tus libros, notas y estadísticas se guardan solo en tu teléfono.
- La **IA es opcional**. Si agregas una clave de Gemini, se guarda cifrada con Android Keystore y las consultas salen directamente del teléfono a Google. Se envían el título, el autor y un fragmento corto del libro. El «modo token seguro» envía un fragmento más corto.
- El **diccionario en línea** consulta Wikcionario con la palabra que buscas.
- **Permisos:** acceso a todos los archivos (para encontrar tus libros), notificaciones (recordatorio y temporizador), internet (IA y diccionario en línea), servicio en primer plano (lectura en voz alta) e inicio del sistema (reprogramar el recordatorio).

## Instalación

1. Descarga el APK de la última versión en [Releases](https://github.com/Gusdlcj/amatl/releases).
2. Ábrelo en tu teléfono y permite instalar aplicaciones de esta fuente cuando Android lo pida.
3. Requiere Android 8.0 o superior.

### Verificar la descarga

Cada versión incluye un archivo `.sha256`. Para comprobar que el APK no cambió:

~~~
sha256sum -c amatl-1.0.0.apk.sha256
~~~

Todas las versiones se firman con la misma llave. Su huella SHA-256 es:

~~~
DE:55:F6:F4:03:EE:21:99:E7:84:68:96:F6:62:71:68:7D:78:33:A7:7F:50:29:E3:D5:07:56:70:10:D4:E0:8C
~~~

Puedes compararla con la del APK: `apksigner verify --print-certs amatl-1.0.0.apk` (viene con las herramientas de compilación de Android; muestra la huella en minúsculas y sin dos puntos).

### Actualizaciones con Obtainium

[Obtainium](https://github.com/ImranR98/Obtainium) instala y actualiza aplicaciones directamente desde los Releases de GitHub. Para usarlo con Amatl: abre Obtainium, toca «Agregar aplicación», pega `https://github.com/Gusdlcj/amatl` y confirma. Te avisará cuando haya una versión nueva.

## Compilar

Necesitas JDK 17 y el SDK de Android (API 34).

```
gradle assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/`. El proyecto también se compila con GitHub Actions (`.github/workflows`).

**Tecnología:** Kotlin, Jetpack Compose, WebView para EPUB, ML Kit (OCR), Android Keystore.

## Android y el código abierto

Google exigirá que las apps instaladas en dispositivos Android certificados provengan de desarrolladores verificados, también las que se distribuyen fuera de Google Play. Amatl se distribuye como APK y defiende la libertad de instalar software libre. Más información en [keepandroidopen.org](https://keepandroidopen.org/es/).

## Hoja de ruta

- Catálogo de libros de dominio público de Project Gutenberg (hay una versión anterior en la etiqueta `gutenberg-v0`).
- Lista de marcadores.
- Editar el título de un libro.
- Lectura en voz alta con resaltado en PDF.
- Versión para F-Droid (requiere reemplazar ML Kit, una librería propietaria).

## Contribuir

Los reportes de errores y las sugerencias son bienvenidos en [Issues](https://github.com/Gusdlcj/amatl/issues).

## Créditos y licencias

- Código: [MIT](LICENSE).
- Tipografías: Literata y DM Sans (SIL OFL 1.1), Roboto Slab (Google Fonts).
- Reconocimiento de texto: ML Kit de Google.
- Definiciones: Wikcionario y Reader Dict.
- Bibliotecas: Jetpack Compose y AndroidX (Apache 2.0).
- Los símbolos de la estantería y del temporizador están dibujados para Amatl.

---

# Amatl (English)

**Amatl** is a free, open-source, ad-free book reader for Android, made for reading calmly: a personal library, a clean reader and just the right tools to highlight, take notes and keep a reading habit.

*Amatl* is the Nahuatl word for paper, and also for amate paper, a handcraft tradition of Mesoamerica.

**Features:** a shelf-style library for EPUB, PDF and CBZ; a reader with adjustable type, margins, alignment, themes (light, cream, sepia, dark, AMOLED) and read-aloud for EPUB; highlights and notes in EPUB and PDF (with on-device OCR); online and offline (StarDict) dictionaries; streaks, daily goal, history, medals, a reading timer and a daily reminder; optional AI descriptions with your own Google Gemini key; Spanish and English.

**Privacy:** no servers, accounts, ads or analytics. Your books, notes and stats stay on your phone. The optional AI key is stored encrypted with Android Keystore, and requests go straight from your phone to Google.

**Install:** download the APK from [Releases](https://github.com/Gusdlcj/amatl/releases). Requires Android 8.0+.

**Verify and update:** every release includes a `.sha256` file (`sha256sum -c amatl-1.0.0.apk.sha256`). All releases are signed with the same key, whose SHA-256 fingerprint is `DE:55:F6:F4:03:EE:21:99:E7:84:68:96:F6:62:71:68:7D:78:33:A7:7F:50:29:E3:D5:07:56:70:10:D4:E0:8C`. You can also install and update Amatl with [Obtainium](https://github.com/ImranR98/Obtainium) by adding `https://github.com/Gusdlcj/amatl`.

**Build:** JDK 17 and Android SDK 34, then `gradle assembleDebug`.

**License:** MIT.
