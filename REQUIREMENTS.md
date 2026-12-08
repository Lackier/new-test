# Checklist de requerimientos

> Este archivo se actualiza a medida que se avanza.

Stack decidido: Java 17 + Spring Boot 2.7.x, MySQL (H2 solo en tests), Actuator, Docker, Postman

## 1. Endpoints REST
- [x] GET /employees
- [x] GET /employees/{id}
- [x] POST /employees (uno o varios)
- [x] PUT /employees/{id} (full o parcial)
- [x] DELETE /employees/{id}
- [x] GET /employees/search?name=

## 2. Modelo "Empleado"
- [x] Primer nombre
- [x] Segundo nombre
- [x] Apellido paterno
- [x] Apellido materno
- [x] Edad
- [x] Sexo
- [x] Fecha de nacimiento (dd-MM-yyyy)
- [x] Puesto
- [x] Fecha de alta (timestamp automático)
- [x] Estado activo/inactivo

## 3. Requisitos técnicos
- [x] Java 17
- [x] Spring Boot 2.7.x
- [x] Spring Data JPA / Hibernate
- [x] MySQL (H2 para pruebas)
- [x] JSON request/response
- [x] Excepciones customizadas
- [x] Swagger / OpenAPI
- [x] Pruebas unitarias JUnit 5 + Mockito
- [x] Logs configurados vía YAML

## 4. Buenas prácticas
- [x] POO / SOLID
- [x] Programación funcional (streams, etc.)
- [x] Arquitectura por capas (microservicio)
- [x] Validaciones de datos
- [x] HTTP status correctos
- [x] Código limpio
- [x] Constantes
- [x] Git Flow (develop + master, repo en GitHub)

## 5. Extras opcionales (según selección del usuario)
- [x] Actuator (health check)
- [x] Docker
- [x] Postman Collection
- [x] Spring Security (HTTP Basic en /v1/employees/**)
- [x] CI/CD (solo CI: GitHub Actions corre `mvn test` en push/PR a master/develop; no hay CD/deploy)
- [x] Registro de headers en logs

## 6. Entregables
- [x] Código fuente
- [x] README de instalación, ejecución y pruebas
- [ ] Evidencias de funcionamiento
- [x] Dockerfile/Jenkinsfile
