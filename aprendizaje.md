# Registro de aprendizaje del grupo

## Entrega 1: eco en texto plano

- Comportamiento que añadimos o contrato que evolucionamos: se conserva el eco
  de la plantilla (`GET/POST/PUT/DELETE /books[/{id}]` en texto plano) y se
  documenta en el README.
- Test y rojo observado (distinguir compilación/configuración de comportamiento):
  no hay TDD propio que presentar: el eco venía implementado. Ejecutamos la
  semilla `BookCheckpoint01Test` para comprobar el entorno (Java 25 y wrapper).
- Cambio mínimo y resultado verde: `mvnw.cmd test` → 6 tests verdes
  (5 del eco + el test de contexto).
- Refactorización: no procede en esta entrega.
- Decisiones sobre capas y contrato HTTP: una única clase `BookController`;
  respuesta `text/plain`; el código 200 del eco es provisional y cambia al
  introducir JSON.
- Contribuciones, revisión y siguiente paso: Alvaro-Escalona prepara las
  entregas 1–3; José Luis continúa con las entregas 4–6 sobre esta base.

## Entrega 2: CRUD JSON en memoria

- Comportamiento que añadimos o contrato que evolucionamos: `GET/POST/PUT/DELETE
  /books[/{id}]` pasan de eco en texto plano a CRUD JSON. El alta y la
  modificación reciben `BookRequestDTO`; todas las respuestas devuelven
  `BookResponseDTO` (nunca el modelo `Book`).
- Test y rojo observado (distinguir compilación/configuración de comportamiento):
  `BookCheckpoint02Test` compila (usa JSON, no importa DTOs) y falla por
  comportamiento: `406` en `GET /books` con `Accept: application/json` y
  `Content type [text/plain] is not compatible with [application/json]` al crear.
- Cambio mínimo y resultado verde: `Book` (record) en `model`, `BookRequestDTO`
  y `BookResponseDTO` (records) en `dto`, mapa en memoria + `AtomicLong` para los
  ids y los cinco métodos del controlador. `mvnw.cmd test` → 4 tests verdes.
- Refactorización: helper `toResponse(Book)` para centralizar el mapeo
  modelo → DTO; sin más deuda en el controlador en esta etapa.
- Decisiones sobre capas y contrato HTTP: los DTOs son records para obtener
  `equals`/`hashCode` (la entrega 4 los compara con Mockito); el id lo decide la
  aplicación; `DELETE` devuelve `200` sin cuerpo. Pendiente: con id inexistente
  respondemos `200` vacío; lo sustituirán las excepciones de la entrega 5.
- Contribuciones, revisión y siguiente paso: implementado por Alvaro-Escalona;
  pendiente de revisión por José Luis. Siguiente: entrega 3 (`ResponseEntity`).

## Entrega 3: `ResponseEntity`

- Comportamiento que añadimos o contrato que evolucionamos: el controlador
  devuelve `ResponseEntity`; el alta pasa de `200` a `201 Created` con cabecera
  `Location: /books/{id}` y el borrado de `200` a `204 No Content`. `GET`, `PUT`
  y `DELETE` de un id inexistente responden `404`.
- Test y rojo observado (distinguir compilación/configuración de comportamiento):
  `BookCheckpoint03Test` falla por comportamiento con
  `Status expected:<201> but was:<200>` en sus tres escenarios. La semilla 2 se
  sustituye porque el contrato del POST cambió.
- Cambio mínimo y resultado verde: `ResponseEntity.ok/created/notFound/noContent`
  en los cinco métodos; `Location` construida como `URI.create("/books/" + id)`.
  `mvnw.cmd test` → 6 tests verdes (3 de la semilla, 2 propios y el de contexto).
- Refactorización: se mantiene el helper `toResponse(Book)` y se centraliza en el
  controlador la construcción de la respuesta; no se adelanta la capa de
  servicio (entrega 4).
- Decisiones sobre capas y contrato HTTP: `Location` relativa al recurso real,
  no una URL inventada; `204` sin cuerpo al borrar; `404` para id inexistente
  sin payload todavía. La semántica HTTP vive en el controlador, que es la capa
  que la conoce.
- Contribuciones, revisión y siguiente paso: implementado por Alvaro-Escalona;
  pendiente de revisión por José Luis. Añadida prueba propia `BookApiFlowTest`
  del flujo real sin mocks, que debe seguir verde en las entregas 4–6.
  Siguiente: entrega 4 (extraer `BookService`).

## Entrega 4: extraer el servicio

- Comportamiento que añadimos o contrato que evolucionamos: la lógica del CRUD
  sale de `BookController` y pasa a `com.example.catalog.service.BookService`
  (`@Service`). El controlador recibe el servicio por constructor y solo delega;
  conserva los códigos `200/201/204/404` de la entrega 3.
- Test y rojo observado (distinguir compilación/configuración de comportamiento):
  `BookCheckpoint04Test` no compila porque aún no existe el paquete `service` ni
  `BookService`. Tras crear la firma, la semilla comprueba la delegación con
  `@MockitoBean`; el rojo real era el controlador con el mapa propio.
- Cambio mínimo y resultado verde: `Map<Long, Book>` y `AtomicLong` se mueven al
  servicio, que implementa `list`, `get`, `create`, `update` y `delete`.
  `create` devuelve el `BookResponseDTO` generado (el controlador usa su `id`
  para `Location`) y nunca `null`. Añadidas pruebas propias `BookServiceTest`
  con almacenamiento real: alta, listado ordenado, ids independientes,
  modificación, borrado y casos de id inexistente.
- Refactorización: el mapeo `Book → BookResponseDTO` queda en el servicio; el
  controlador ya no importa el modelo interno.
- Decisiones sobre capas y contrato HTTP: el servicio no conoce
  `ResponseEntity`, `URI` ni códigos HTTP. Para no perder el `404` del borrado
  inexistente se lanza temporalmente `NoSuchElementException`, traducida por un
  handler local; la entrega 5 la sustituye por una excepción de aplicación.
- Contribuciones, revisión y siguiente paso: implementado por José Luis
  (`jyuanib`); pendiente de revisión por Álvaro. Siguiente: entrega 5
  (excepciones propias).

## Entrega 5: excepciones propias y mapeo local

- Comportamiento que añadimos o contrato que evolucionamos: `get`, `update` y
  `delete` de un id inexistente lanzan `BookNotFoundException`; `create` y
  `update` rechazan datos inválidos con `InvalidBookException`. El controlador
  las traduce a `404` y `400` con handlers locales, y desaparecen los `null` y
  el `NoSuchElementException` provisional de la entrega 4.
- Test y rojo observado (distinguir compilación/configuración de comportamiento):
  `BookCheckpoint05Test` no compila porque aún no existen las dos excepciones en
  `service`. Al crearlas, la semilla MVC exige que el controlador traduzca los
  `throw` del servicio mockeado a los códigos HTTP correctos.
- Cambio mínimo y resultado verde: ambas excepciones extienden
  `RuntimeException` con constructor `(String message)`; el servicio valida
  isbn/título/autor no vacíos y año no negativo, y usa un `find(id)` privado que
  lanza `BookNotFoundException`. Ampliadas `BookServiceTest` con los casos de
  id inexistente, entrada inválida y no persistencia tras un rechazo.
- Refactorización: la comprobación de existencia se centraliza en `find(id)`;
  el controlador vuelve a ser solo delegación más traducción HTTP local.
- Decisiones sobre capas y contrato HTTP: las excepciones son de aplicación y
  no conocen Spring ni HTTP; los mensajes explican el motivo. El mapeo sigue
  siendo local en esta entrega; la entrega 6 lo mueve al advice global.
- Contribuciones, revisión y siguiente paso: implementado por José Luis
  (`jyuanib`); pendiente de revisión por Álvaro. Siguiente: entrega 6
  (`@RestControllerAdvice`).

## Entrega 6: advice global y validación

- Comportamiento que añadimos o contrato que evolucionamos: se crea
  `GlobalExceptionHandler` con `@RestControllerAdvice` y se retiran los
  handlers locales del controlador. Todos los errores responden
  `{error, message, timestamp}`: `NOT_FOUND/404`, `BAD_REQUEST/400`,
  `VALIDATION_ERROR/400`, JSON ilegible `BAD_REQUEST/400` e
  `INTERNAL_ERROR/500` con `Unexpected error`. `BookRequestDTO` valida con
  `@NotBlank` (isbn, title, author) y `@Min(0)` (year) al activar `@Valid`.
- Test y rojo observado (distinguir compilación/configuración de comportamiento):
  `BookCheckpoint06Test` no compila porque no existe
  `com.example.catalog.web.GlobalExceptionHandler`; tras crearlo, la semilla
  MVC comprueba el payload de cada situación y que la validación no llama al
  servicio.
- Cambio mínimo y resultado verde: `ErrorResponse` (record) centraliza el
  cuerpo; el advice cubre excepciones de aplicación, validación de argumentos,
  JSON ilegible y el caso inesperado. El controlador queda con `@Valid` y
  delegación.
- Refactorización: todo el formato de error y la traducción HTTP salen del
  controlador; el `timestamp` se genera en cada respuesta con `Instant.now()`.
- Decisiones sobre capas y contrato HTTP: mensajes útiles en errores
  esperables, mensaje genérico en el 500 para no filtrar detalles internos;
  JSON ilegible se considera `400 BAD_REQUEST`; el DTO de entrada lleva las
  restricciones y el servicio conserva una validación defensiva.
- Contribuciones, revisión y siguiente paso: implementado por José Luis
  (`jyuanib`); pendiente de revisión por Álvaro. Siguiente: cierre
  (pruebas de contrato, README y evidencias).

## Cierre de la práctica

- Comportamiento que añadimos o contrato que evolucionamos: se añaden pruebas
  MockMvc del contrato completo (`BookContractMockMvcTest`) y se documentan en
  el README los verbos, códigos, `Location`, DTOs y errores JSON. Se completan
  `equipo.md` y `declaracion-uso-ia.md`.
- Test y rojo observado (distinguir compilación/configuración de comportamiento):
  no hay rojo nuevo: las pruebas de contrato describen el comportamiento ya
  implementado en las entregas 4–6 y sirven de regresión junto a las semillas.
- Cambio mínimo y resultado verde: pruebas de colección, alta con `Location`,
  consulta, modificación conservando id, borrado `204`, `404` en GET/PUT/DELETE,
  validación `400` y JSON ilegible `400`. Suite completa en verde.
- Refactorización: las pruebas se reparten por responsabilidad: servicio real,
  flujo CRUD real y contrato HTTP; la semilla de la entrega activa se conserva
  sin editar.
- Decisiones sobre capas y contrato HTTP: documentadas en el README; el cuerpo
  de error es uniforme y el 500 no filtra detalles internos.
- Contribuciones, revisión y siguiente paso: cierre realizado por José Luis
  (`jyuanib`) tras revisar las entregas 1–3 de Álvaro; pendiente la revisión de
  Álvaro sobre las entregas 4–6 antes de entregar.

- Comportamiento que añadimos o contrato que evolucionamos:
- Test y rojo observado (distinguir compilación/configuración de comportamiento):
- Cambio mínimo y resultado verde:
- Refactorización:
- Decisiones sobre capas y contrato HTTP:
- Contribuciones, revisión y siguiente paso:
