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

## Entrega N

- Comportamiento que añadimos o contrato que evolucionamos:
- Test y rojo observado (distinguir compilación/configuración de comportamiento):
- Cambio mínimo y resultado verde:
- Refactorización:
- Decisiones sobre capas y contrato HTTP:
- Contribuciones, revisión y siguiente paso:
