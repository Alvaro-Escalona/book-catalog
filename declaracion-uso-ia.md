# Declaración de uso de IA

Completar por todos los integrantes, también si no se ha usado IA. No pegar
credenciales ni datos personales de terceros.

| Integrante | Herramienta/modelo o «no utilizada» | Uso concreto | Archivos/commits afectados | Cómo se verificó y qué se aprendió |
|---|---|---|---|---|
| Álvaro Escalona | Asistente de IA en OpenCode | Implementación asistida de las entregas 1–3: modelo y DTOs, CRUD JSON en memoria, `ResponseEntity`, `Location`, `204` y prueba propia `BookApiFlowTest` | `BookController`, `dto/`, `model/`, `BookApiFlowTest`; commits `Entrega 1`, `Entrega 2` y `Entrega 3` | Ejecutada la suite con `mvnw.cmd test` tras cada entrega; revisados los cambios contra las semillas y el contrato, y comprendido el papel de cada capa |
| José Luis | SubQ (agente de código) | Apoyo para implementar las entregas 4–6: extracción de `BookService`, excepciones, advice global, validación, pruebas y documentación | `BookService`, `BookController`, `GlobalExceptionHandler`, `ErrorResponse`, `BookRequestDTO`, `BookServiceTest`, `BookContractMockMvcTest`, README y evidencias; commits `Entrega 4`, `Entrega 5`, `Entrega 6` y cierre | Ejecutada la suite completa con `mvnw.cmd test` tras cada entrega; revisado cada cambio contra las semillas y el contrato, y comprendido el papel de cada capa |

Cada integrante debe comprender y poder defender sus cambios. La IA puede
ayudar a interpretar errores y conceptos; no sustituye la autoría ni justifica
copiar una solución completa sin entenderla.
