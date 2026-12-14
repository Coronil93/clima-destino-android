# ClimaDestino

[![CI](https://github.com/Coronil93/clima-destino-android/actions/workflows/ci.yml/badge.svg)](https://github.com/Coronil93/clima-destino-android/actions/workflows/ci.yml)

App Android para buscar una ciudad y ver el tiempo que hace allí. Hecha en Kotlin y Jetpack Compose.

## API

Uso [Open-Meteo](https://open-meteo.com/): es gratuita, no necesita clave y tiene búsqueda de lugares (Geocoding API) y tiempo actual (Forecast API). Los datos tienen licencia CC BY 4.0 y la app muestra la atribución.

## Cómo ejecutarla

Requiere Android Studio y JDK 25. Funciona desde Android 8.0 (`minSdk` 26).

1. Clona el repositorio y ábrelo en Android Studio.
2. Ejecuta la configuración `app`.

Los tests se lanzan con `./gradlew test` y también se ejecutan en GitHub Actions en cada pull request.

## Arquitectura

MVVM y Clean Architecture en cuatro módulos: `app`, `presentation`, `domain` y `data`. Las dependencias apuntan a `domain` (`presentation → domain ← data`), que es Kotlin puro.
Cada pantalla tiene un único `UiState` inmutable expuesto con `StateFlow`. Los errores viajan entre capas como `Result`, y la inyección de dependencias es con Hilt.

## Cancelación

La búsqueda usa `flatMapLatest`: cada texto nuevo cancela la búsqueda anterior, incluida la petición HTTP. Hay un debounce de 300 ms y no se busca con menos de 3 caracteres. El estado de carga se emite antes del debounce, así que en cuanto el usuario escribe desaparecen los resultados anteriores y nunca se muestra uno antiguo.
En el detalle, un reintento cancela la carga anterior. Al capturar errores siempre relanzo `CancellationException` para no convertir una cancelación en un error.

## Caché

`MemoryCache<K, V>` en memoria, con TTL de 3 minutos: si el resultado sigue siendo válido se devuelve sin red, y si ha caducado se pide de nuevo y se actualiza. Tiene un límite de entradas (LRU), un `Mutex` para el acceso concurrente y un reloj inyectado para poder testear la caducidad.
La búsqueda también guarda cada lugar por su id, así que al abrir el detalle solo se pide el tiempo.

## Tests

JUnit 4, mockito-kotlin, kotlinx-coroutines-test y Turbine.

- Domain: casos de uso con repositorios mockeados.
- Data: caché (uso, caducidad y LRU), repositorios y mappers.
- Presentation: ViewModels (cancelación, debounce y estados) y mappers de UI.

## Qué mejoraría

- Caché en disco para usar la app sin conexión.
- Hora local del destino en el detalle.