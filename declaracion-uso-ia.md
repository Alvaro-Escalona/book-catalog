# Declaración de uso de IA

Completar por todos los integrantes, también si no se ha usado IA. No pegar
credenciales ni datos personales de terceros.

| Integrante | Herramienta/modelo o «no utilizada» | Uso concreto | Archivos/commits afectados | Cómo se verificó y qué se aprendió |
|---|---|---|---|---|
| Álvaro Escalona | Asistente de IA en OpenCode | Implementación asistida de las entregas 1–3: modelo `Book` y DTOs como records, CRUD JSON en memoria con ids generados, `ResponseEntity` con `201` + `Location` y `204`, `404` para ids inexistentes y prueba propia `BookApiFlowTest` | `BookController`, `dto/`, `model/`, `BookApiFlowTest`; commits `Entrega 1`, `Entrega 2` y `Entrega 3` | Activada cada semilla con `ActivarEntrega` y ejecutada la suite (`mvnw.cmd test`) antes de commitear; contraste del contrato HTTP con su semilla y de la evolución texto→JSON y `200`→`201` |
| José Luis | SubQ (agente de código) | Apoyo para implementar las entregas 4–6: extracción de `BookService`, excepciones, advice global, validación, pruebas y documentación | `BookService`, `BookController`, `GlobalExceptionHandler`, `ErrorResponse`, `BookRequestDTO`, `BookServiceTest`, `BookContractMockMvcTest`, README y evidencias; commits `Entrega 4`, `Entrega 5`, `Entrega 6` y cierre | Ejecutada la suite completa con `mvnw.cmd test` tras cada entrega; revisado cada cambio contra las semillas y el contrato, y comprendido el papel de cada capa |

Cada integrante debe comprender y poder defender sus cambios. La IA puede
ayudar a interpretar errores y conceptos; no sustituye la autoría ni justifica
copiar una solución completa sin entenderla.
