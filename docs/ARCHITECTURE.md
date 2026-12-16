# Arquitectura de AIR SPACE

```mermaid
flowchart TD
    A[MainActivity] --> B[GalagaGameScreen - Jetpack Compose]
    B --> C[GameManager]
    C --> D[GameModels]
    B --> E[GameAudio]
    B --> F[ScoreRepository]
    F --> G[Android DataStore]
```

- Interfaz: escenario, nave, enemigos, proyectiles, HUD, menús y pantallas.
- GameManager: movimiento, disparos, colisiones, oleadas, jefes y puntuación.
- Modelos: jugador, enemigos, proyectiles, mejoras y estados.
- Audio: efectos y música arcade sintetizada.
- Persistencia: récords y estadísticas locales.

## Identidad visual
Negro, blanco y rojo; espacio oscuro con estrellas; nave interceptora y enemigos de silueta angular original.

## Verificación en Android
- [ ] Sincronizar Gradle y compilar.
- [ ] Verificar controles táctiles.
- [ ] Probar colisiones, vidas y mejoras.
- [ ] Probar jefes y progresión.
- [ ] Verificar pausa, victoria y derrota.
- [ ] Confirmar persistencia al reiniciar la app.
