# ultron-alquiler-inmuebles-backend

Backend GraphQL del sistema de alquiler de inmuebles. Sigue la misma arquitectura de personas del sistema de gestión de activos: `Persona` es la identidad compartida y `Cliente`, `Funcionario`, `Propietario` y `Proveedor` se apoyan en ella.

## Requisitos

- Java 21
- PostgreSQL
- Base `alquileres`, usuario `ultron`, contraseña `ultron`

```sql
CREATE USER ultron WITH PASSWORD 'ultron';
CREATE DATABASE alquileres OWNER ultron;
```

## Arranque

```bash
./mvnw spring-boot:run
```

- GraphQL: `http://localhost:8082/graphql`
- GraphiQL: `http://localhost:8082/graphiql`
- Login: `POST http://localhost:8082/api/auth/login`
- Health: `GET http://localhost:8082/api/health`

Usuario inicial: `ADMIN` / `Admin123!`

Un usuario se vincula a un funcionario o a un propietario, nunca a los dos.

Los inmuebles se registran como terreno o lote. Las categorías de casa, pastura y bosque las crea el usuario. Cada parte alquilable (casa, pastura, mecanizada) tiene precio y puede rentarse a un cliente con periodicidad mensual, semestral o anual. La pantalla de cobros lista las deudas pendientes de ese cliente y registra el cobro de las seleccionadas.
