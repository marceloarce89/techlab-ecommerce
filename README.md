# Proyecto Final - TechLab E-commerce

Proyecto final del curso Back-End Java de Talento Tech Buenos Aires, Comisión 26138.

El proyecto consiste en una API REST desarrollada con Spring Boot para gestionar un sistema básico de e-commerce. Permite administrar categorías, productos, usuarios, favoritos y pedidos. También incluye un frontend simple en HTML, CSS y JavaScript para probar las operaciones principales desde el navegador.

---

## Tecnologías utilizadas

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Hibernate
- Hibernate Validator
- MySQL
- Maven
- HTML
- CSS
- JavaScript

---

## Descripción del proyecto

El sistema permite gestionar productos de un e-commerce. Cada producto pertenece a una categoría, tiene precio, stock, descripción e imagen opcional mediante URL.

Además, se pueden registrar usuarios, agregar productos favoritos y crear pedidos con una o varias líneas. Cada línea representa un producto y una cantidad.

Cuando un pedido se confirma, el sistema valida el stock disponible y descuenta las unidades correspondientes.

El proyecto también cuenta con manejo centralizado de errores, validaciones y configuración CORS.

---

## Funcionalidades principales

### Categorías

- Crear categorías.
- Listar categorías.
- Buscar categoría por ID.
- Editar categorías.
- Eliminar categorías.

### Productos

- Crear productos.
- Listar productos.
- Buscar productos por ID.
- Buscar productos por nombre.
- Editar productos.
- Eliminar productos.
- Controlar precio y stock.
- Mostrar productos con stock bajo.

### Usuarios

- Crear usuarios.
- Listar usuarios.
- Buscar usuario por ID.
- Editar usuarios.
- Eliminar usuarios.

### Favoritos

- Agregar productos favoritos a un usuario.
- Quitar productos favoritos.
- Validar que no se agregue dos veces el mismo producto.
- Validar que no se agreguen productos sin stock.

### Pedidos

- Crear pedidos.
- Agregar una o varias líneas al pedido.
- Calcular subtotal por línea.
- Calcular total del pedido.
- Confirmar pedido.
- Descontar stock al confirmar.
- Cancelar pedido.
- Enviar pedido.
- Entregar pedido.
- Ver historial de pedidos por usuario.

---

## Estructura del proyecto

```text
src/main/java/com/techlab/
├── config/
│   └── CorsConfig.java
├── controller/
│   ├── CategoriaController.java
│   ├── HomeController.java
│   ├── PedidoController.java
│   ├── ProductoController.java
│   └── UsuarioController.java
├── dto/
│   ├── CategoriaRequest.java
│   ├── LineaPedidoRequest.java
│   ├── PedidoRequest.java
│   ├── ProductoRequest.java
│   └── UsuarioRequest.java
├── exception/
│   ├── CategoriaNoEncontradaException.java
│   ├── ErrorResponse.java
│   ├── GlobalExceptionHandler.java
│   ├── PedidoNoEncontradoException.java
│   ├── ProductoNoEncontradoException.java
│   ├── StockInsuficienteException.java
│   └── UsuarioNoEncontradoException.java
├── model/
│   ├── Categoria.java
│   ├── EstadoPedido.java
│   ├── LineaPedido.java
│   ├── Pedido.java
│   ├── Producto.java
│   └── Usuario.java
├── repository/
│   ├── CategoriaRepository.java
│   ├── PedidoRepository.java
│   ├── ProductoRepository.java
│   └── UsuarioRepository.java
├── service/
│   ├── CategoriaService.java
│   ├── PedidoService.java
│   ├── ProductoService.java
│   └── UsuarioService.java
└── TechlabEcommerceApplication.java
```

---

## Frontend

El proyecto incluye un frontend básico ubicado en:

```text
src/main/resources/static/
```

Estructura:

```text
static/
├── index.html
├── pages/
│   └── admin.html
└── script/
    └── admin.js
```

El frontend permite probar las operaciones principales desde el navegador.

Para abrirlo:

```text
http://localhost:8080/
```

O directamente:

```text
http://localhost:8080/pages/admin.html
```

Desde el panel se pueden administrar categorías, productos, usuarios, favoritos, pedidos, historial y stock bajo.

---

## Base de datos

El proyecto utiliza MySQL.

Crear una base de datos llamada:

```sql
CREATE DATABASE techlab_ecommerce;
```

En este proyecto se usó MySQL desde XAMPP con el usuario `root` y contraseña vacía.

---

## Configuración

Archivo:

```text
src/main/resources/application.properties
```

Configuración usada:

```properties
spring.application.name=techlab-ecommerce

spring.datasource.url=jdbc:mysql://localhost:3306/techlab_ecommerce?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.open-in-view=false

server.port=8080
```

---

## Cómo ejecutar el proyecto

1. Abrir XAMPP.
2. Iniciar MySQL.
3. Crear la base de datos `techlab_ecommerce`.
4. Abrir el proyecto en VS Code o IntelliJ.
5. Ejecutar la clase principal:

```text
TechlabEcommerceApplication.java
```

También se puede ejecutar desde terminal con:

```bash
mvn spring-boot:run
```

Luego abrir en el navegador:

```text
http://localhost:8080/
```

---

## Endpoints principales

### Categorías

```text
GET     /api/categorias
GET     /api/categorias/{id}
POST    /api/categorias
PUT     /api/categorias/{id}
DELETE  /api/categorias/{id}
```

### Productos

```text
GET     /api/productos
GET     /api/productos/{id}
GET     /api/productos/buscar?nombre=texto
GET     /api/productos/categoria/{categoriaId}
POST    /api/productos
PUT     /api/productos/{id}
PATCH   /api/productos/{id}/precio?precio=1500
PATCH   /api/productos/{id}/stock?stock=20
DELETE  /api/productos/{id}
```

### Usuarios

```text
GET     /api/usuarios
GET     /api/usuarios/{id}
POST    /api/usuarios
PUT     /api/usuarios/{id}
DELETE  /api/usuarios/{id}
```

### Favoritos

```text
GET     /api/usuarios/{id}/favoritos
POST    /api/usuarios/{usuarioId}/favoritos/{productoId}
DELETE  /api/usuarios/{usuarioId}/favoritos/{productoId}
```

### Pedidos

```text
GET     /api/pedidos
GET     /api/pedidos/{id}
GET     /api/pedidos/usuario/{usuarioId}
POST    /api/pedidos
PATCH   /api/pedidos/{id}/confirmar
PATCH   /api/pedidos/{id}/cancelar
PATCH   /api/pedidos/{id}/enviar
PATCH   /api/pedidos/{id}/entregar
PATCH   /api/pedidos/{id}/estado?estado=CONFIRMADO
DELETE  /api/pedidos/{id}
```

---

## Ejemplos de uso

### Crear categoría

Endpoint:

```text
POST /api/categorias
```

Body:

```json
{
  "nombre": "Bebidas",
  "descripcion": "Productos líquidos y bebidas en general"
}
```

---

### Crear producto

Endpoint:

```text
POST /api/productos
```

Body:

```json
{
  "nombre": "Agua mineral",
  "descripcion": "Botella de agua mineral de 2 litros",
  "precio": 1200.0,
  "imagenUrl": "",
  "stock": 20,
  "categoriaId": 1
}
```

El campo `imagenUrl` es opcional. Permite guardar una URL de imagen del producto.

---

### Crear usuario

Endpoint:

```text
POST /api/usuarios
```

Body:

```json
{
  "nombre": "Marcelo",
  "email": "marcelo@test.com"
}
```

---

### Agregar favorito

Endpoint:

```text
POST /api/usuarios/1/favoritos/2
```

En este ejemplo se agrega el producto con ID 2 como favorito del usuario con ID 1.

---

### Crear pedido

Endpoint:

```text
POST /api/pedidos
```

Body:

```json
{
  "usuarioId": 1,
  "lineas": [
    {
      "productoId": 2,
      "cantidad": 2
    }
  ]
}
```

El pedido se crea en estado `PENDIENTE`.

---

### Confirmar pedido

Endpoint:

```text
PATCH /api/pedidos/1/confirmar
```

Al confirmar el pedido, el sistema valida el stock y descuenta las unidades de los productos.

---

## Estados del pedido

Los pedidos pueden tener los siguientes estados:

```text
PENDIENTE
CONFIRMADO
ENVIADO
ENTREGADO
CANCELADO
```

Flujo normal:

```text
PENDIENTE → CONFIRMADO → ENVIADO → ENTREGADO
```

También se puede cancelar un pedido si corresponde.

---

## Validaciones

El proyecto usa Hibernate Validator para validar los datos recibidos.

Ejemplos de validaciones:

- El nombre de la categoría es obligatorio.
- El nombre del producto es obligatorio.
- El precio debe ser mayor a cero.
- El stock no puede ser negativo.
- El email del usuario debe tener formato válido.
- El pedido debe tener al menos una línea.
- La cantidad de una línea debe ser mayor a cero.

También hay validaciones de negocio, por ejemplo:

- No se puede confirmar un pedido sin productos.
- No se puede confirmar un pedido si no hay stock suficiente.
- No se puede agregar dos veces el mismo producto a favoritos.
- No se puede agregar a favoritos un producto sin stock.

---

## Manejo de errores

El proyecto tiene manejo centralizado de errores con `@RestControllerAdvice`.

La clase encargada es:

```text
GlobalExceptionHandler.java
```

Esto permite devolver respuestas más claras cuando ocurre un error.

Ejemplo de error controlado:

```json
{
  "fecha": "2026-07-06T20:00:00",
  "estado": 404,
  "error": "Recurso no encontrado",
  "mensaje": "No se encontró el producto con ID 999.",
  "ruta": "/api/productos/999",
  "errores": null
}
```

---

## Decisiones de diseño

Se usaron DTOs para recibir los datos desde el frontend o desde Thunder Client.

Los DTOs están en el paquete:

```text
dto
```

Ejemplos:

```text
ProductoRequest
CategoriaRequest
UsuarioRequest
PedidoRequest
LineaPedidoRequest
```

Esto permite recibir datos JSON sin exponer directamente todos los métodos de las entidades.

Las entidades del paquete `model` mantienen sus atributos privados y usan métodos de negocio para modificar datos importantes.

Ejemplos:

```text
actualizarDatos
actualizarPrecio
actualizarStock
descontarStock
agregarProductoFavorito
quitarProductoFavorito
confirmar
cancelar
enviar
entregar
```

---

## Relaciones entre entidades

El proyecto usa relaciones JPA.

### Producto y Categoría

Un producto pertenece a una categoría.

```text
Producto → Categoria
@ManyToOne
```

### Pedido y Usuario

Un pedido pertenece a un usuario.

```text
Pedido → Usuario
@ManyToOne
```

### Pedido y Línea de Pedido

Un pedido tiene una o varias líneas.

```text
Pedido → LineaPedido
@OneToMany
```

### Usuario y Productos Favoritos

Un usuario puede tener varios productos favoritos y un producto puede estar como favorito de varios usuarios.

```text
Usuario ↔ Producto
@ManyToMany
```

---

## Requisitos cumplidos

### Requisitos mínimos

- API REST con Spring Boot.
- Endpoints GET, POST, PUT y DELETE.
- Persistencia con MySQL.
- Uso de JPA.
- Organización en paquetes `controller`, `service`, `repository` y `model`.
- Proyecto listo para subir a GitHub con README.

### Requisitos intermedios

- Dos entidades relacionadas con `@ManyToOne`.
- Validaciones con Hibernate Validator.
- Excepciones personalizadas.
- CORS configurado.

### Requisitos avanzados

- Tercera entidad con relación `@ManyToMany`.
- Validación de negocio sobre la relación de favoritos.
- Manejo centralizado de excepciones con `@ControllerAdvice`.

---

## Pruebas sugeridas

Para probar el proyecto desde el frontend:

1. Crear una categoría.
2. Crear un producto asociado a esa categoría.
3. Crear un usuario.
4. Agregar un producto a favoritos.
5. Crear un pedido con ese usuario y producto.
6. Confirmar el pedido.
7. Verificar que el stock bajó.
8. Enviar el pedido.
9. Entregar el pedido.
10. Ver el historial de pedidos por usuario.
11. Revisar productos con stock bajo.

---

## Notas finales

El frontend incluido es básico y tiene como objetivo probar el funcionamiento de la API REST.

No se agregó login, seguridad, pagos reales ni integración con servicios externos porque no forman parte del alcance pedido para este proyecto.

El foco del proyecto está en la API REST, la persistencia con MySQL, las validaciones, el manejo de errores y la lógica de negocio del e-commerce.