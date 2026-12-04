# Pastelería Dulce Antojo — Caso Práctico 2

Curso: Desarrollo de Aplicaciones Web y Patrones — Universidad Fidélitas

## Paquete base

El paquete base del proyecto es `com.casopractico.caso02`, donde se encuentra la clase principal `Caso02Application`. Dentro de él están los subpaquetes `controller` para los controladores, `domain` para las entidades, `repository` para los repositorios JPA y `service` para las interfaces de los servicios, con sus implementaciones en `service.impl`.


## Tecnologías

- Java 21 y Spring Boot 4.1.1
- Spring Web, Spring Data JPA, Spring Security, Validation y Spring Mail
- Thymeleaf con thymeleaf-extras-springsecurity6
- MySQL y Bootstrap 5

## Configuración

1. **Base de datos:** ejecute el script del caso en MySQL. Crea la base pasteleria_ventas y el usuario usuario_caso_practico_02 con clave 123456.
2. **Correo:** las credenciales se leen de variables de entorno, no están en el repositorio:


3. **Ejecución:**

   Ejecuta en la clase "Caso02Application"

   La aplicación queda en http://localhost:8087

## Credenciales de prueba

| Usuario | Clave | Rol |
|---|---|---|
| admin | Admin123* | ADMIN |
| cliente | Cliente123* | CLIENTE |

## Funcionalidades

- **Catálogo y consultas:** CRUD de categorías y postres con modales; consulta derivada (postres activos por categoría), consulta JPQL (postres disponibles por rango de precio) y consulta SQL nativa (reporte de ventas por postre, solo ADMIN).
- **Seguridad:** inicio de sesión propio con BCrypt, roles ADMIN y CLIENTE, rutas protegidas desde la tabla `ruta` y página de acceso denegado.
- **Registro:** formulario público con validaciones; la cuenta se activa con un enlace con token enviado por correo.
- **Carrito y pedidos:** carrito en sesión con validación de existencias; el pedido se guarda con sus detalles en una transacción, conserva el precio histórico y descuenta existencias. Cada cliente ve solo sus pedidos.

## Prueba de Correo de activación

![Correo de activación recibido](docs/captura.png)
