# Holocrón Galáctico

App Android en **Kotlin + Jetpack Compose + MVVM** que consume **SWAPI** para explorar personajes y películas de Star Wars.
Taller Práctico Final — Programación para Dispositivos Móviles, Universidad de Caldas.

> **Instrucciones (borra este bloque al entregar):** reemplaza cada `[OBSERVED: ...]` con lo que viste en el navegador
> (copiado tal cual), y cada `[SCREENSHOT: ...]` por `![descripción](screenshots/archivo.png)`. No completes nada que no hayas observado.

## API usada

- **Base URL:** `https://swapi.dev/api/` [OBSERVED: si usaste el espejo `https://swapi.py4e.com/api/`, indícalo aquí y explica por qué]
- **Cambiar al espejo:** una sola línea, `BASE_URL` en `data/remote/RetrofitClient.kt`.

## Pantallas

| Home | Personajes | Detalle | Películas |
|---|---|---|---|
| [SCREENSHOT: home.png] | [SCREENSHOT: personajes.png] | [SCREENSHOT: detalle_luke.png] | [SCREENSHOT: peliculas.png] |

## Cómo ejecutar

1. Abrir el proyecto en Android Studio y sincronizar Gradle.
2. Ejecutar en un emulador o dispositivo con Android 8.0+ (minSdk 26) e internet.
3. Pruebas unitarias (mappers y formato): `./gradlew :app:testDebugUnitTest`.

---

## Contrato de la API

URLs exploradas en el navegador: `people/`, `people/?page=9`, `people/?search=sky`, `people/?search=xyz`, `people/1/`, `people/17/`, `films/`.

### 1. Campos de `people` que usa la app

| Campo JSON | Tipo en el JSON (valores observados) | Campo y tipo en el dominio |
|---|---|---|
| `name` | [OBSERVED: tipo y ejemplo] | `nombre: String` |
| `height` | [OBSERVED: tipo y ejemplos, p. ej. un valor normal y uno "unknown" si lo encontraste] | `alturaCm: Int?` |
| `mass` | [OBSERVED: tipo y ejemplos: un valor normal, uno "unknown", uno con coma] | `masaKg: Double?` |
| `birth_year` | [OBSERVED] | `anioNacimiento: String?` |
| `gender` | [OBSERVED: valores distintos que viste, p. ej. para un droide] | `genero: String?` |
| `homeworld` | [OBSERVED: tipo y ejemplo] | `planetaNatal: String?` (nombre obtenido con `planets/{id}/`) |
| `films` | [OBSERVED: tipo y ejemplo] | `peliculas: List<String>` (títulos obtenidos con `films/{id}/`) |
| `url` | [OBSERVED: tipo y ejemplo] | `id: Int` (extraído con `idDesdeUrl()`) |

Campos de `films` usados: `title`, `episode_id`, `director`, `release_date`, `url` → [OBSERVED: tipo de `episode_id` en el JSON, ¿número o texto?]

**En la app, `null` significa "desconocido"** y la UI lo muestra como "Desconocido" (`ui/Formato.kt`).

### 2. Paginación: `people/?page=9`

- Valor de `next`: [OBSERVED: valor exacto]
- Valor de `count` y número de resultados en esa página: [OBSERVED]
- Qué significa para mi paginación: [Tu conclusión: ¿cómo sabe la app que no hay más páginas? → `hayMas = next != null` en `toPaginaPersonajes()`]

Búsqueda: `people/?search=sky` → [OBSERVED: `count`, nombres devueltos y `next`]. `people/?search=xyz` → [OBSERVED: respuesta completa]

[SCREENSHOT: navegador_search_xyz.png]

### 3. Ids: `people/17/`

- Código HTTP: [OBSERVED: código y cuerpo de la respuesta]
- Conclusión sobre los ids: [Tu conclusión: ¿son consecutivos? ¿por qué no se puede usar la posición en la lista como id?]

[SCREENSHOT: navegador_people_17.png]

### 4. Orden de `films/`

- Orden en que llegan (`episode_id`): [OBSERVED: secuencia exacta]
- Orden en la app: por número de episodio, ascendente. Se ordena en `StarWarsRepository.obtenerPeliculas()`, no en la UI.

---

## Arquitectura

UI (Compose + ViewModel con `StateFlow`) → Repository (`Result<T>`) → ApiService (Retrofit) + Mappers (DTO → dominio).
`data/` no importa nada de `ui/`. Detalle en `INVESTIGACION.md` (Tema 1).

### Ajustes respecto al enunciado (y por qué)

- **Versiones:** todo lo de `androidx.lifecycle` usa la versión de la plantilla (2.11.0), declarado en `gradle/libs.versions.toml`.
- **Datos desconocidos:** `"unknown"`/`"n/a"` también aparecen en `birth_year`, `gender` y en el nombre del planeta 28; por eso esos campos son `String?` y el mapper usa `limpioONull()`.
- **Búsqueda paginada:** la búsqueda también trae `next`; `buscarPersonajes(texto, pagina)` devuelve `PaginaPersonajes` y "Cargar más" sirve para lista y búsqueda.
- **Errores de dominio:** el Repository traduce `IOException`/`HttpException` a `ErrorHolocron` (`data/model/ErrorHolocron.kt`), así la UI no importa Retrofit; `aMensajeUsuario()` (`ui/MensajesError.kt`) da mensajes sin términos técnicos.
- **Concurrencia en la lista:** `PersonajesViewModel` guarda el `Job` en curso y lo cancela antes de lanzar otra operación; la página solo avanza si la petición tuvo éxito; `reintentar()` repite la última operación que falló.
- **Pruebas:** el Checkpoint 3.4 está como pruebas JUnit en `app/src/test`.
- **Bonus — Opción D:** `DetalleViewModel` lee el `id` de la ruta con `SavedStateHandle` y carga en `init` (ver `ANALISIS.md`).
