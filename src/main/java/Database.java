package org.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class Database {

    private static final String URL = "jdbc:sqlite:biblioteca.db";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void crearTablas() {
        String tablaLibros = """
                CREATE TABLE IF NOT EXISTS libros (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    titulo TEXT NOT NULL,
                    autor TEXT NOT NULL,
                    genero TEXT NOT NULL,
                    anio INTEGER NOT NULL,
                    disponible INTEGER NOT NULL DEFAULT 1
                );
                """;

        String tablaUsuarios = """
                CREATE TABLE IF NOT EXISTS usuarios (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL,
                    correo TEXT NOT NULL,
                    rol TEXT NOT NULL
                );
                """;

        String tablaPrestamos = """
                CREATE TABLE IF NOT EXISTS prestamos (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    libro_id INTEGER NOT NULL,
                    usuario_id INTEGER NOT NULL,
                    fecha_prestamo TEXT NOT NULL,
                    fecha_devolucion TEXT,
                    estado TEXT NOT NULL,
                    FOREIGN KEY (libro_id) REFERENCES libros(id),
                    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
                );
                """;

        try (Connection conn = conectar();
             Statement st = conn.createStatement()) {

            st.execute(tablaLibros);
            st.execute(tablaUsuarios);
            st.execute(tablaPrestamos);

        } catch (SQLException e) {
            System.out.println("Error al crear las tablas: " + e.getMessage());
        }
    }

    public static void insertarDatosIniciales() {
        try (Connection conn = conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM libros")) {

            if (rs.next() && rs.getInt(1) == 0) {
                st.executeUpdate("INSERT INTO libros (titulo, autor, genero, anio, disponible) VALUES ('El Quijote', 'Miguel de Cervantes', 'Novela', 1605, 1)");
                st.executeUpdate("INSERT INTO libros (titulo, autor, genero, anio, disponible) VALUES ('La Celestina', 'Fernando de Rojas', 'Teatro', 1499, 1)");
                st.executeUpdate("INSERT INTO libros (titulo, autor, genero, anio, disponible) VALUES ('1984', 'George Orwell', 'Ciencia ficción', 1949, 1)");
                st.executeUpdate("INSERT INTO libros (titulo, autor, genero, anio, disponible) VALUES ('Don Juan Tenorio', 'José Zorrilla', 'Teatro', 1844, 1)");

                st.executeUpdate("INSERT INTO usuarios (nombre, correo, rol) VALUES ('Andrés Huéscar', 'andres@educa.jcyl.es', 'Alumno')");
                st.executeUpdate("INSERT INTO usuarios (nombre, correo, rol) VALUES ('María López', 'maria@educa.jcyl.es', 'Alumna')");
                st.executeUpdate("INSERT INTO usuarios (nombre, correo, rol) VALUES ('Profesor Biblioteca', 'profesor@educa.jcyl.es', 'Administrador')");
            }

        } catch (SQLException e) {
            System.out.println("Error al insertar datos iniciales: " + e.getMessage());
        }
    }

    public static ObservableList<Libro> cargarLibros(String filtro) {
        ObservableList<Libro> libros = FXCollections.observableArrayList();

        String sql = """
                SELECT id, titulo, autor, genero, anio, disponible
                FROM libros
                WHERE titulo LIKE ? OR autor LIKE ? OR genero LIKE ?
                ORDER BY id DESC
                """;

        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String busqueda = "%" + filtro + "%";
            ps.setString(1, busqueda);
            ps.setString(2, busqueda);
            ps.setString(3, busqueda);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                libros.add(new Libro(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("genero"),
                        rs.getInt("anio"),
                        rs.getInt("disponible") == 1
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error al cargar libros: " + e.getMessage());
        }

        return libros;
    }

    public static ObservableList<Usuario> cargarUsuarios() {
        ObservableList<Usuario> usuarios = FXCollections.observableArrayList();

        String sql = "SELECT id, nombre, correo, rol FROM usuarios ORDER BY nombre";

        try (Connection conn = conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                usuarios.add(new Usuario(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("correo"),
                        rs.getString("rol")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error al cargar usuarios: " + e.getMessage());
        }

        return usuarios;
    }

    public static ObservableList<Prestamo> cargarPrestamos() {
        ObservableList<Prestamo> prestamos = FXCollections.observableArrayList();

        String sql = """
                SELECT p.id, l.titulo, u.nombre, p.fecha_prestamo, p.fecha_devolucion, p.estado
                FROM prestamos p
                INNER JOIN libros l ON p.libro_id = l.id
                INNER JOIN usuarios u ON p.usuario_id = u.id
                ORDER BY p.id DESC
                """;

        try (Connection conn = conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                prestamos.add(new Prestamo(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("nombre"),
                        rs.getString("fecha_prestamo"),
                        rs.getString("fecha_devolucion"),
                        rs.getString("estado")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error al cargar préstamos: " + e.getMessage());
        }

        return prestamos;
    }

    public static ObservableList<String> informeLibrosMasPrestados() {
        ObservableList<String> informe = FXCollections.observableArrayList();

        String sql = """
                SELECT l.titulo, COUNT(p.id) AS total
                FROM libros l
                INNER JOIN prestamos p ON l.id = p.libro_id
                GROUP BY l.id, l.titulo
                ORDER BY total DESC
                """;

        try (Connection conn = conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                informe.add(rs.getString("titulo") + " → " + rs.getInt("total") + " préstamo/s");
            }

        } catch (SQLException e) {
            informe.add("Error al generar informe: " + e.getMessage());
        }

        if (informe.isEmpty()) {
            informe.add("Todavía no hay préstamos registrados.");
        }

        return informe;
    }

    public static ObservableList<String> informePrestamosPorMes() {
        ObservableList<String> informe = FXCollections.observableArrayList();

        String sql = """
                SELECT substr(fecha_prestamo, 1, 7) AS mes, COUNT(*) AS total
                FROM prestamos
                GROUP BY substr(fecha_prestamo, 1, 7)
                ORDER BY mes DESC
                """;

        try (Connection conn = conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                informe.add(rs.getString("mes") + " → " + rs.getInt("total") + " préstamo/s");
            }

        } catch (SQLException e) {
            informe.add("Error al generar informe: " + e.getMessage());
        }

        if (informe.isEmpty()) {
            informe.add("Todavía no hay estadísticas mensuales.");
        }

        return informe;
    }

    public static ObservableList<String> avisosPrestamosActivos() {
        ObservableList<String> avisos = FXCollections.observableArrayList();

        String sql = """
                SELECT l.titulo, u.nombre, p.fecha_prestamo
                FROM prestamos p
                INNER JOIN libros l ON p.libro_id = l.id
                INNER JOIN usuarios u ON p.usuario_id = u.id
                WHERE p.estado = 'Activo'
                ORDER BY p.fecha_prestamo ASC
                """;

        try (Connection conn = conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                avisos.add("Pendiente: " + rs.getString("titulo") + " prestado a " + rs.getString("nombre") + " desde " + rs.getString("fecha_prestamo"));
            }

        } catch (SQLException e) {
            avisos.add("Error al cargar avisos: " + e.getMessage());
        }

        if (avisos.isEmpty()) {
            avisos.add("No hay préstamos activos.");
        }

        return avisos;
    }
}