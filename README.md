# Backend PETSALUD - OpenAPI y HATEOAS

Backend de la Clinica Veterinaria PETSALUD (Spring Boot 3.3, Java 17). Endpoints documentados con OpenAPI (springdoc) y respuestas con enlaces HATEOAS (`EntityModel` / `CollectionModel`).

## Ejecutar

Con MySQL: configurar usuario y clave en `src/main/resources/application.properties` y ejecutar:

```
mvn spring-boot:run
```

Sin MySQL (H2 en memoria con datos de prueba):

```
mvn spring-boot:run -Dspring-boot.run.useTestClasspath=true -Dspring-boot.run.profiles=local
```

Usuarios de prueba (perfil local): `cliente@petsalud.cl`, `vet@petsalud.cl`, `admin@petsalud.cl`, clave `1234`.

## Documentacion

- Swagger UI: http://localhost:8080/swagger-ui.html (boton Authorize, Basic Auth)
- JSON OpenAPI: http://localhost:8080/v3/api-docs (copia en `docs/api-docs.json`)
- Coleccion Postman: `docs/PETSALUD.postman_collection.json`

## Endpoints principales

| Recurso | Endpoints | Enlaces HATEOAS |
|---|---|---|
| Citas | `GET/POST /api/citas`, `GET /api/citas/{id}` | self, citas, mascota, expedientes, citas-veterinario, actualizar-estado, cancelar |
| Ventas | `GET/POST /api/ventas`, `GET /api/ventas/{id}` | self, ventas, ventas-usuario, productos |
| Expedientes | `GET/POST /api/expedientes`, `GET /api/expedientes/{id}` | self, expedientes, mascota, citas-mascota |
| Mascotas | `/api/mascotas` | self, citas, expedientes, mascotas-propietario |
| Productos | `/api/productos` | self, productos, misma-categoria |
| Recompensas | `/api/recompensas` | self, recompensas-usuario, eliminar |

## Pruebas

```
mvn test
```

`HateoasControllerTest` valida enlaces, codigos 201/404/401 y que `/v3/api-docs` sea publico.

Con Newman: `newman run docs/PETSALUD.postman_collection.json`
