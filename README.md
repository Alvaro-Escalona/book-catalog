# Book Catalog — plantilla de la práctica de grupo

**DWES · 2.º DAW · 2026/2027 · Spring Boot 4.1.1 · Java 25 · Maven Wrapper 3.9.11.**

Construid una API REST de catálogo de libros en seis entregas progresivas.
**Book Catalog se realiza en grupo y representa el 20 % de UD2a.** Se empieza
cuando el profesor cierre Mini Tasks individual; publicar la plantilla no
adelanta esa fecha. Battleship continúa siendo el code-along de clase.

## 1. Crear el repositorio del grupo

1. Una persona usa **Use this template → Create a new repository** en esta
   plantilla, elige un nombre para el grupo y añade al resto como colaboradores.
2. Cada integrante clona el mismo repositorio y trabaja con su propia cuenta.
3. Conservad contribuciones identificables: un slice propio por integrante y
   revisión de otro cambio. No compartáis credenciales.
4. En Moodle se entrega el mismo enlace al repositorio y al issue de entrega.
   Los seis checkpoints son una sola práctica, no seis notas independientes.

No hace falta GitHub Classroom ni crear un fork para este procedimiento.
El código inicial solo resuelve el eco de la entrega 1; **no incluye la solución
de las entregas 2–6**. Entender el código proporcionado no equivale a haberlo
desarrollado con TDD: aplicad rojo–verde–refactor a los comportamientos nuevos.

## 2. Arranque y comprobación inicial

Necesitáis **JDK 25**, configurado también en IntelliJ. Desde la raíz:

```bash
java -version
./mvnw test
./mvnw spring-boot:run
```

En Windows: `mvnw.cmd test` y `mvnw.cmd spring-boot:run`. No hace falta Maven
global. La primera ejecución necesita conexión para descargar Maven/dependencias.
El puerto es 8080; detened Battleship si lo está utilizando.

```bash
curl http://localhost:8080/books
# GET /books
```

No se incorpora JPA, H2 ni seguridad: esta práctica usa **almacenamiento en
memoria** y se reinicia al parar la aplicación. Persistencia, autenticación,
migraciones y OpenAPI se trabajan en sus tramos correspondientes del módulo.

## 3. Activar los tests de cada entrega

La entrega 1 está activa y verde. Antes de empezar otra etapa:

```bash
java classroom/ActivarEntrega.java 2
./mvnw test
```

Cambiad `2` por `1`–`6`. El programa se ejecuta con Java 25 en Linux y Windows.
Sustituye **solo** los archivos semilla `BookCheckpoint01Test.java`…`06` de esta
práctica; conserva los tests propios que tengan otros nombres. Si habéis editado
una semilla, primero guardad el cambio como un test propio para no perderlo: el
activador comprueba los contenidos y se detiene si detecta modificaciones.
Al convertir una semilla en un test propio, cambiad **el nombre del archivo y
el de la clase** para que no duplique la clase que activa el checkpoint.

Las semillas futuras viven en `classroom/tests-seed/`, fuera de `src/test`:
**no las copiéis todas juntas**. El eco de texto de entrega 1 y el JSON de entrega
2 son contratos sucesivos, no expectativas simultáneas. Lo mismo ocurre con
POST `200` en entrega 2 frente a `201` desde entrega 3.

Tras activar una entrega nueva, los tests deben revelar lo que falta. Si aún no
existen los DTOs o la firma del servicio exigidos, cread primero su estructura
mínima para compilar; después observad el rojo de comportamiento e implementad.
Conservad en Git la historia de las etapas y mantened vuestros tests propios
adaptados al contrato vigente. No hay perfiles Maven ocultos.

## 4. Contrato y progresión

El contrato completo, tipos y criterios de cada checkpoint están en
`classroom/entregas.md`. Resumen:

| Entrega | Objetivo | Resultado observable |
|---|---|---|
| 1 | Leer, ejecutar y explicar el eco proporcionado | Cinco rutas devuelven texto |
| 2 | Modelo, DTOs y CRUD en memoria | Entrada/salida JSON; éxito `200` |
| 3 | Semántica HTTP con `ResponseEntity` | Crear `201 + Location`, borrar `204` |
| 4 | Servicio y delegación | Controlador delgado; tests con `@MockitoBean` |
| 5 | Excepciones propias y mapeo local | Recurso inexistente `404`, rechazo `400` |
| 6 | Advice global y error uniforme | JSON `error`, `message`, `timestamp` |

Los tests son una semilla, no toda la evaluación: añadid pruebas relevantes,
documentad el contrato de vuestro slice y explicad las decisiones. Al cerrar cada
etapa, suite verde y commit `Entrega X: ...`. La CI ejecuta la suite que hayáis
activado y los tests propios, no solamente el eco inicial.

## 5. Evidencias dentro del repositorio

El repositorio distribuido incluye `enunciado.md`, `orientacion-hasta-sesion-5.md`,
`rubrica.md` y `ra-ce.md`, además de plantillas `equipo.md`, `aprendizaje.md` y
`declaracion-uso-ia.md`. Completadlas y documentad los endpoints con ejemplos HTTP.
La rúbrica y los RA/CE de esta edición son los vigentes: no hay ponderaciones
alternativas por cada etapa ni se piden capturas como evidencia principal.

La **sesión 5 de Battleship** enseña el advice que se aplica a la **entrega 6 de
Book Catalog**. No confundir los dos números. Al acabar, cada integrante debe
poder ejecutar y defender su slice, sus pruebas y su contribución en Git.

## 6. Contrato HTTP del grupo

Documentamos aquí las decisiones de contrato a medida que avanzamos; el
historial de Git conserva la evolución de cada entrega.

### Entrega 3: semántica HTTP con `ResponseEntity`

El controlador devuelve `ResponseEntity` para expresar el código y las cabeceras
de cada operación. El alta responde `201 Created` con `Location: /books/{id}`
(URI relativa al recurso recién creado) y el borrado `204 No Content` sin cuerpo.
Un `id` inexistente responde `404` en `GET`, `PUT` y `DELETE`.

| Verbo | Ruta | Código | Cuerpo / cabeceras |
|---|---|---:|---|
| GET | `/books` | 200 | array JSON de `BookResponseDTO` |
| GET | `/books/{id}` | 200 / 404 | `BookResponseDTO` o sin cuerpo |
| POST | `/books` | 201 | `BookResponseDTO` + `Location: /books/{id}` |
| PUT | `/books/{id}` | 200 / 404 | `BookResponseDTO` actualizado, mismo `id` |
| DELETE | `/books/{id}` | 204 / 404 | sin cuerpo |

Entrada JSON de `POST`/`PUT`:

```json
{"isbn":"978-1","title":"DDD","author":"Evans","year":2003}
```

Decisiones y evidencia:

- Las pruebas siguen el `Location` devuelto; no suponen ids precargados.
- `DELETE` no devuelve representación: `204` en lugar de `200`.
- El `404` aún no tiene cuerpo de error: la entrega 5 lo sustituye por
  excepciones propias y la entrega 6 por el payload JSON uniforme.
- Prueba propia `BookApiFlowTest`: recorre el CRUD real sin mocks (alta,
  consulta, modificación, borrado y recursos independientes) y se conserva en
  las entregas siguientes.

### Entrega 4: servicio y controlador delgado

`BookService` (`@Service`) concentra el almacenamiento en memoria, el contador
de ids y las reglas del catálogo. `BookController` lo recibe por constructor y
solo delega: no guarda estado ni conoce el modelo interno. El servicio no
importa `ResponseEntity`, `URI` ni códigos HTTP. La semilla MVC lo sustituye
con `@MockitoBean`; las pruebas propias `BookServiceTest` lo ejercitan con
almacenamiento real (alta, listado, ids, modificación, borrado y errores).

### Entrega 5: excepciones de aplicación

- `BookNotFoundException(String)` (`RuntimeException`) cuando el id no existe.
- `InvalidBookException(String)` (`RuntimeException`) cuando los datos se
  rechazan (isbn, título o autor vacíos, año negativo o petición sin datos).

El servicio las lanza y el controlador las traduce a `404` y `400`. Las
excepciones no conocen Spring ni HTTP. En esta entrega el mapeo era local; la
entrega 6 lo centraliza.

### Entrega 6: advice global y validación

`GlobalExceptionHandler` (`@RestControllerAdvice`) sustituye los handlers
locales. `BookRequestDTO` se valida con `@Valid`: `@NotBlank` en isbn, title y
author, `@Min(0)` en year. El cuerpo de error es siempre
`{error, message, timestamp}` (`ErrorResponse`), con `timestamp` generado en
cada respuesta mediante `Instant.now()`.

| Situación | HTTP | `error` | `message` |
|---|---:|---|---|
| `BookNotFoundException` | 404 | `NOT_FOUND` | el de la excepción |
| `InvalidBookException` | 400 | `BAD_REQUEST` | el de la excepción |
| `MethodArgumentNotValidException` | 400 | `VALIDATION_ERROR` | campos y restricciones incumplidas |
| JSON ilegible | 400 | `BAD_REQUEST` | mensaje genérico de petición ilegible |
| Fallo inesperado | 500 | `INTERNAL_ERROR` | `Unexpected error` (sin detalles internos) |

Ejemplo de error:

```json
{"error":"NOT_FOUND","message":"Book not found: 42","timestamp":"2026-12-09T10:15:30.123Z"}
```

### Contrato final del grupo

| Verbo | Ruta | Éxito | Errores | Cuerpo de éxito |
|---|---|---:|---|---|
| GET | `/books` | 200 | — | array de `BookResponseDTO` |
| GET | `/books/{id}` | 200 | 404 | `BookResponseDTO` |
| POST | `/books` | 201 + `Location` | 400 | `BookResponseDTO` creado |
| PUT | `/books/{id}` | 200 | 400 / 404 | `BookResponseDTO` actualizado, mismo id |
| DELETE | `/books/{id}` | 204 | 404 | sin cuerpo |

**Verbos.** `GET` es seguro y de solo lectura; `POST` crea un recurso nuevo (no
es idempotente y el id lo decide la aplicación); `PUT` reemplaza la representación
completa del recurso identificado por la URL (es idempotente y conserva el id);
`DELETE` elimina el recurso y no devuelve representación.

**Códigos.** `200` para consulta y modificación correctas; `201` al crear;
`204` al borrar sin cuerpo; `400` para datos inválidos o JSON ilegible; `404`
para un id inexistente; `500` solo para fallos inesperados.

**`Location`.** Se devuelve `/books/{id}` como URI relativa al recurso recién
creado. Es utilizable tal cual por el cliente y las pruebas la siguen en lugar
de suponer ids precargados.

**DTOs.** `BookRequestDTO` es la entrada (con las restricciones de validación),
`BookResponseDTO` la salida pública y `ErrorResponse` el cuerpo de error. Son
records: inmutables y con `equals`/`hashCode` generados, lo que también permite
compararlos en Mockito. El modelo `Book` no sale del servidor.

**Errores JSON.** Un único formato para todos los fallos permite al cliente
distinguir por `error` y mostrar `message`; el `timestamp` ayuda a correlacionar
la respuesta con los logs. En el `500` nunca se expone la excepción interna.

Pruebas propias del cierre: `BookServiceTest` (servicio real),
`BookApiFlowTest` (flujo CRUD real) y `BookContractMockMvcTest` (contrato HTTP:
verbos, códigos, `Location`, DTOs y errores).

## 7. Equipo

Las contribuciones y revisiones de cada integrante se registran en
[`equipo.md`](equipo.md); el uso de IA se declara en
[`declaracion-uso-ia.md`](declaracion-uso-ia.md).
