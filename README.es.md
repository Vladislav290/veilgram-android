# Veilgram para Android

[English](README.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [Беларуская](README.be.md) · [Deutsch](README.de.md) · **Español** · [Français](README.fr.md)

Un cliente no oficial de Telegram: tranquilo, privado y de código abierto. También hay una [versión para Windows](https://github.com/Vladislav290/veilgram-desktop).

## El primer inicio

Después de entrar, la aplicación pregunta lo principal en un minuto: tema, fuente, privacidad, velocidad. Los anuncios, las historias, la pestaña Noticias, las ofertas de Premium y las funciones de IA ya no están desde el principio. Todo se puede volver a activar.

## Qué hace

**Tu teléfono sigue siendo tuyo**
- La tarjeta SIM no se lee: ni el número, ni el operador, ni cuántas hay
- En lugar del modelo, la versión del sistema, el idioma y la zona horaria, Telegram recibe un dispositivo inventado. Puedes escribir el tuyo: Veilgram → Dispositivo
- La aplicación no pide acceso a contactos ni llamadas. No hay ningún registro con tu ID en las cuentas del teléfono
- No se comunica de dónde se instaló ni lo rápido que es el teléfono, y las miniaplicaciones ven el mismo dispositivo inventado
- Sin telemetría. Los servicios internos están cerrados para otras aplicaciones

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
- Menú de ajustes corto, forma de los avatares, las pestañas de más se pueden ocultar

**Velocidad y batería**
- Los archivos se descargan por 4 u 8 conexiones. Un cliente normal sin Premium usa 2
- Ahorro de energía: parcial o completo

**Actualizaciones**
- La aplicación encuentra sola la versión nueva y la instala solo si está firmada con nuestra clave

Los ajustes están en Ajustes → Veilgram. Nuestras pantallas están en siete idiomas y siguen el idioma de Telegram.

## Lo que no puede hacer

Telegram siempre ve el número de la cuenta y la dirección IP, así funciona el servicio. La IP la oculta una VPN. En la versión de Android todavía no hay Tor. Los mensajes que se autodestruyen se marcan como abiertos, como siempre.

## Instalación

[Releases](https://github.com/Vladislav290/veilgram-android/releases/latest), Android 7 o posterior. `arm64-v8a` sirve para casi todos los teléfonos, `armeabi-v7a` para los antiguos, `x86_64` y `x86` para emuladores y Chromebook, `universal` para todos, pero ocupa más.

## De qué está hecho

[Mercurygram](https://github.com/Mercurygram/Mercurygram) 13.4.6.0.6, hecho a su vez con [Telegram para Android](https://github.com/DrKLO/Telegram). Aquí solo están las diferencias. Cómo compilarlo se explica en la [versión en inglés](README.md#what-it-is-made-of). Fuentes con licencia OFL, código con GPL-2.0.

## Quién lo ha hecho

[Vladislav](https://github.com/Vladislav290): idea, decisiones de diseño, pruebas. Claude (Anthropic): código, temas, textos.
