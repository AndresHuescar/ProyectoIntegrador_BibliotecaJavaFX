# Proyecto Integrador - Gestión de Biblioteca Escolar

## Descripción

Este proyecto es una aplicación de escritorio desarrollada con JavaFX para gestionar una biblioteca escolar.

La aplicación permite gestionar libros, usuarios y préstamos mediante una interfaz gráfica conectada a una base de datos SQLite usando JDBC.

El sistema permite realizar operaciones CRUD sobre libros, registrar préstamos, devolver libros, buscar libros por título, autor o género y generar informes estadísticos mediante consultas SQL.

## Tecnologías utilizadas

- Java
- JavaFX
- Maven
- SQLite
- JDBC
- IntelliJ IDEA

## Funcionalidades principales

- Visualización de libros en un `TableView`.
- CRUD completo de libros:
  - Agregar libros.
  - Consultar libros.
  - Actualizar libros.
  - Eliminar libros.
- Búsqueda de libros por título, autor o género.
- Gestión de usuarios de biblioteca.
- Registro de préstamos de libros.
- Devolución de libros prestados.
- Control de disponibilidad de libros.
- Validación de campos en formularios.
- Manejo de errores mediante alertas.
- Informes estadísticos:
  - Libros más prestados.
  - Préstamos por mes.
  - Préstamos activos.

## Base de datos

La aplicación utiliza una base de datos SQLite llamada:

```text
biblioteca.db
```

La base de datos se crea automáticamente al ejecutar el programa.

## Tablas utilizadas

### libros

| Campo | Tipo | Descripción |
|---|---|---|
| id | INTEGER | Identificador del libro |
| titulo | TEXT | Título del libro |
| autor | TEXT | Autor del libro |
| genero | TEXT | Género del libro |
| anio | INTEGER | Año de publicación |
| disponible | INTEGER | Indica si el libro está disponible |

### usuarios

| Campo | Tipo | Descripción |
|---|---|---|
| id | INTEGER | Identificador del usuario |
| nombre | TEXT | Nombre del usuario |
| correo | TEXT | Correo electrónico |
| rol | TEXT | Rol del usuario |

### prestamos

| Campo | Tipo | Descripción |
|---|---|---|
| id | INTEGER | Identificador del préstamo |
| libro_id | INTEGER | Libro prestado |
| usuario_id | INTEGER | Usuario que toma el libro |
| fecha_prestamo | TEXT | Fecha del préstamo |
| fecha_devolucion | TEXT | Fecha de devolución |
| estado | TEXT | Estado del préstamo |

## Consultas SQL usadas

El proyecto utiliza consultas simples y complejas.

Ejemplos:

- `SELECT` para mostrar libros.
- `INSERT` para añadir libros y préstamos.
- `UPDATE` para actualizar libros y marcar devoluciones.
- `DELETE` para eliminar libros.
- `INNER JOIN` para relacionar préstamos con libros y usuarios.
- `GROUP BY` para generar estadísticas.
- `COUNT` para contar préstamos.
- `ORDER BY` para ordenar resultados.

## Estructura del proyecto

```text
ProyectoIntegrador_BibliotecaJavaFX
 ├── pom.xml
 ├── biblioteca.db
 └── src
     └── main
         └── java
             └── org
                 └── example
                     ├── Main.java
                     ├── Database.java
                     ├── Libro.java
                     ├── Usuario.java
                     └── Prestamo.java
```

## Cómo ejecutar el proyecto

Para ejecutar el proyecto desde IntelliJ IDEA:

1. Abrir el proyecto en IntelliJ IDEA.
2. Sincronizar el archivo `pom.xml` con Maven.
3. Abrir el panel de Maven.
4. Ejecutar:

```bash
mvn javafx:run
```

También se puede ejecutar desde la terminal con:

```bash
mvn javafx:run
```

## Uso de la aplicación

En la pestaña **Libros** se pueden añadir, modificar, eliminar y buscar libros.

En la pestaña **Préstamos** se puede registrar un préstamo seleccionando un libro disponible y un usuario. También se pueden devolver préstamos activos.

En la pestaña **Informes** se pueden consultar estadísticas de libros más prestados, préstamos por mes y préstamos activos.

## Autor

Andrés Huéscar Fernández
