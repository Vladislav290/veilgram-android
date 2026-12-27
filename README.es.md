<p align="center"><img src="docs/images/banner.svg" alt="Veilgram" width="100%"></p>

[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Беларуская](README.be.md) · [Deutsch](README.de.md) · **Español** · [Français](README.fr.md)

Un cliente no oficial de Telegram: tranquilo, privado y de código abierto. También hay una [versión para Windows](https://github.com/Vladislav290/veilgram-desktop).

| Primer inicio | Todos nuestros ajustes | Temas | Fuentes |
| :---: | :---: | :---: | :---: |
| <img src="docs/images/screen-welcome.png" alt="Primer inicio" width="200"> | <img src="docs/images/screen-hub.png" alt="Todos nuestros ajustes" width="200"> | <img src="docs/images/screen-theme.png" alt="Temas" width="200"> | <img src="docs/images/screen-font.png" alt="Fuentes" width="200"> |
| **Modo fantasma** | **Dispositivo inventado** | **Privacidad** | **Tor** |
| <img src="docs/images/screen-ghost.png" alt="Modo fantasma" width="200"> | <img src="docs/images/screen-device.png" alt="Dispositivo inventado" width="200"> | <img src="docs/images/screen-privacy.png" alt="Privacidad" width="200"> | <img src="docs/images/screen-tor.png" alt="Tor" width="200"> |

## El primer inicio

Después de entrar, la aplicación pregunta lo principal en un minuto: tema, fuente, privacidad, velocidad. Los anuncios, las historias, la pestaña Noticias, las ofertas de Premium y las funciones de IA ya no están desde el principio. Todo se puede volver a activar.

## Qué hace

**Tu teléfono sigue siendo tuyo**
- La tarjeta SIM no se lee: ni el número, ni el operador, ni cuántas hay
- En lugar del modelo, la versión del sistema, el idioma y la zona horaria, Telegram recibe un dispositivo inventado. Puedes escribir el tuyo: Veilgram → Dispositivo
- La aplicación no pide acceso a contactos ni llamadas. No hay ningún registro con tu ID en las cuentas del teléfono
- No se comunica de dónde se instaló ni lo rápido que es el teléfono, y las miniaplicaciones ven el mismo dispositivo inventado
- Sin telemetría. Los servicios internos están cerrados para otras aplicaciones

**Tor incluido**
- No hay que instalar nada: Tor, Snowflake, obfs4 y WebTunnel ya están en la aplicación. Veilgram → Tor
- Por él van la entrada y los mensajes. Mientras Tor está activado pero aún sin conexión, los mensajes no lo evitan

**Modo fantasma**
- Sin confirmaciones de lectura, sin «en línea», sin «escribiendo», sin vistas de historias. Cada cosa por separado

**Chats**
- Los mensajes eliminados y editados se guardan
- De los enlaces se quitan las marcas de rastreo, y los enlaces t.me pueden preguntar antes de abrirse
- Los borradores pueden quedarse en el teléfono y la vista previa de enlaces se puede desactivar
- Carpetas sin los límites de Telegram, más chats fijados, búsqueda con operadores
- Caja fuerte cifrada para notas, entrada con código QR, orden de las cuentas

**Aspecto**
- Temas: Lavanda, Violeta, AMOLED, Medianoche, Atardecer y los colores del fondo (Material You, Android 12+)
- Fuentes Onest, Golos, Inter, Rubik o la del teléfono, tres grosores, tres tamaños
- Ajustes en Material 3: filas como tarjetas separadas, iconos en tonos suaves, interruptores nuevos
- Tres pestañas: chats, ajustes, perfil. Menú de ajustes corto, forma de los avatares, las pestañas de más se pueden ocultar

**Velocidad y batería**
- Los archivos se descargan por 4 u 8 conexiones. Un cliente normal sin Premium usa 2
- Ahorro de energía: parcial o completo

**Actualizaciones**
- La aplicación encuentra sola la versión nueva y la instala solo si está firmada con nuestra clave

Los ajustes están en Ajustes → Veilgram. Nuestras pantallas están en siete idiomas y siguen el idioma de Telegram.

## Lo que no puede hacer

Telegram siempre ve el número de la cuenta y la dirección IP, así funciona el servicio. Tor oculta la IP para los mensajes, pero las fotos, los vídeos y los archivos se cargan directamente. Para todo a la vez la oculta una VPN. Los mensajes que se autodestruyen se marcan como abiertos, como siempre.

## Instalación

[Releases](https://github.com/Vladislav290/veilgram-android/releases/latest), Android 7 o posterior. `arm64-v8a` sirve para casi todos los teléfonos, `armeabi-v7a` para los antiguos, `x86_64` y `x86` para emuladores y Chromebook, `universal` para todos, pero ocupa más.

## De qué está hecho

[Mercurygram](https://github.com/Mercurygram/Mercurygram) 13.4.6.0.6, hecho a su vez con [Telegram para Android](https://github.com/DrKLO/Telegram). Aquí solo están las diferencias. Cómo compilarlo se explica en la [versión en inglés](README.md#what-it-is-made-of). Fuentes con licencia OFL, código con GPL-2.0.

## Quién lo ha hecho

[Vladislav](https://github.com/Vladislav290): idea, decisiones de diseño, pruebas. Claude (Anthropic): código, temas, textos.
