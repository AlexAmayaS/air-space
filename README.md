# AIR SPACE

AIR SPACE es un videojuego arcade de naves espaciales para Android, desarrollado en **Kotlin** con **Jetpack Compose**. El jugador controla un interceptor, esquiva formaciones enemigas, recoge mejoras y se enfrenta a jefes mientras avanza por oleadas de dificultad progresiva.

## Identidad visual
- Nombre: **Air Space**.
- Paleta de interfaz: negro, blanco y rojo.
- Escenario: espacio oscuro con estrellas blancas y rojas en movimiento.
- Nave: interceptor de silueta compacta, alas estabilizadoras y propulsor animado.
- Enemigos: siluetas alienígenas angulares diferenciadas por tipo.

## Tecnología
- Kotlin, Android SDK y Jetpack Compose.
- Canvas para renderizado.
- DataStore Preferences para récords e historial.
- ToneGenerator / AudioTrack para efectos y música sintetizada.

## Abrir en Android Studio
1. Clona o descarga este repositorio.
2. Abre la carpeta raíz en Android Studio.
3. Espera la sincronización de Gradle.
4. Ejecuta la configuración `app` en un emulador o dispositivo Android.

## Estructura
- `app/src/main/java/com/nayher/galaga/ui`: interfaz y gráficos.
- `controller`: reglas, oleadas y colisiones.
- `model`: modelos y estados.
- `audio`: efectos y música.
- `data`: persistencia.
- `docs/HISTORIAS_DE_USUARIO.md`: 12 historias, tareas y código de referencia.
