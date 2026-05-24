package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

public class Main extends Application {

    private TableView<Libro> tablaLibros;
    private TableView<Prestamo> tablaPrestamos;

    private TextField campoTitulo;
    private TextField campoAutor;
    private TextField campoGenero;
    private TextField campoAnio;
    private TextField campoBusqueda;

    private ComboBox<Usuario> comboUsuarios;

    @Override
    public void start(Stage stage) {

        Database.crearTablas();
        Database.insertarDatosIniciales();

        TabPane tabPane = new TabPane();

        Tab tabLibros = new Tab("Libros", crearVistaLibros());
        Tab tabPrestamos = new Tab("Préstamos", crearVistaPrestamos());
        Tab tabInformes = new Tab("Informes", crearVistaInformes());

        tabLibros.setClosable(false);
        tabPrestamos.setClosable(false);
        tabInformes.setClosable(false);

        tabPane.getTabs().addAll(tabLibros, tabPrestamos, tabInformes);

        Scene scene = new Scene(tabPane, 950, 650);

        stage.setTitle("Gestión de Biblioteca Escolar");
        stage.setScene(scene);
        stage.show();
    }

    private VBox crearVistaLibros() {

        Label tituloVista = new Label("Gestión de libros");
        tituloVista.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        campoBusqueda = new TextField();
        campoBusqueda.setPromptText("Buscar por título, autor o género");
        campoBusqueda.setPrefWidth(300);

        Button botonBuscar = new Button("Buscar");
        Button botonLimpiarBusqueda = new Button("Limpiar");

        botonBuscar.setOnAction(event -> actualizarTablaLibros());
        botonLimpiarBusqueda.setOnAction(event -> {
            campoBusqueda.clear();
            actualizarTablaLibros();
        });

        HBox zonaBusqueda = new HBox(10, campoBusqueda, botonBuscar, botonLimpiarBusqueda);
        zonaBusqueda.setStyle("-fx-alignment: center;");

        tablaLibros = new TableView<>();

        TableColumn<Libro, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Libro, String> colTitulo = new TableColumn<>("Título");
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));

        TableColumn<Libro, String> colAutor = new TableColumn<>("Autor");
        colAutor.setCellValueFactory(new PropertyValueFactory<>("autor"));

        TableColumn<Libro, String> colGenero = new TableColumn<>("Género");
        colGenero.setCellValueFactory(new PropertyValueFactory<>("genero"));

        TableColumn<Libro, Integer> colAnio = new TableColumn<>("Año");
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anio"));

        TableColumn<Libro, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colId.setPrefWidth(60);
        colTitulo.setPrefWidth(230);
        colAutor.setPrefWidth(200);
        colGenero.setPrefWidth(140);
        colAnio.setPrefWidth(80);
        colEstado.setPrefWidth(120);

        tablaLibros.getColumns().addAll(colId, colTitulo, colAutor, colGenero, colAnio, colEstado);
        actualizarTablaLibros();

        campoTitulo = new TextField();
        campoTitulo.setPromptText("Título");

        campoAutor = new TextField();
        campoAutor.setPromptText("Autor");

        campoGenero = new TextField();
        campoGenero.setPromptText("Género");

        campoAnio = new TextField();
        campoAnio.setPromptText("Año");

        Button botonAgregar = new Button("Agregar libro");
        Button botonActualizar = new Button("Actualizar libro");
        Button botonEliminar = new Button("Eliminar libro");
        Button botonLimpiar = new Button("Limpiar formulario");

        botonAgregar.setOnAction(event -> agregarLibro());
        botonActualizar.setOnAction(event -> actualizarLibro());
        botonEliminar.setOnAction(event -> eliminarLibro());
        botonLimpiar.setOnAction(event -> limpiarFormularioLibro());

        tablaLibros.getSelectionModel().selectedItemProperty().addListener((obs, antiguo, libro) -> {
            if (libro != null) {
                campoTitulo.setText(libro.getTitulo());
                campoAutor.setText(libro.getAutor());
                campoGenero.setText(libro.getGenero());
                campoAnio.setText(String.valueOf(libro.getAnio()));
            }
        });

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);

        formulario.add(new Label("Título:"), 0, 0);
        formulario.add(campoTitulo, 1, 0);

        formulario.add(new Label("Autor:"), 0, 1);
        formulario.add(campoAutor, 1, 1);

        formulario.add(new Label("Género:"), 2, 0);
        formulario.add(campoGenero, 3, 0);

        formulario.add(new Label("Año:"), 2, 1);
        formulario.add(campoAnio, 3, 1);

        formulario.add(botonAgregar, 0, 2);
        formulario.add(botonActualizar, 1, 2);
        formulario.add(botonEliminar, 2, 2);
        formulario.add(botonLimpiar, 3, 2);

        formulario.setStyle("-fx-alignment: center;");

        VBox root = new VBox(15, tituloVista, zonaBusqueda, tablaLibros, formulario);
        root.setStyle("-fx-padding: 20; -fx-alignment: center;");

        return root;
    }

    private VBox crearVistaPrestamos() {

        Label tituloVista = new Label("Gestión de préstamos");
        tituloVista.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        comboUsuarios = new ComboBox<>();
        comboUsuarios.setItems(Database.cargarUsuarios());
        comboUsuarios.setPromptText("Selecciona un usuario");
        comboUsuarios.setPrefWidth(250);

        Button botonPrestar = new Button("Registrar préstamo");
        Button botonDevolver = new Button("Devolver libro seleccionado");

        botonPrestar.setOnAction(event -> registrarPrestamo());
        botonDevolver.setOnAction(event -> devolverPrestamo());

        HBox zonaAcciones = new HBox(10, comboUsuarios, botonPrestar, botonDevolver);
        zonaAcciones.setStyle("-fx-alignment: center;");

        tablaPrestamos = new TableView<>();

        TableColumn<Prestamo, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Prestamo, String> colLibro = new TableColumn<>("Libro");
        colLibro.setCellValueFactory(new PropertyValueFactory<>("tituloLibro"));

        TableColumn<Prestamo, String> colUsuario = new TableColumn<>("Usuario");
        colUsuario.setCellValueFactory(new PropertyValueFactory<>("nombreUsuario"));

        TableColumn<Prestamo, String> colFechaPrestamo = new TableColumn<>("Fecha préstamo");
        colFechaPrestamo.setCellValueFactory(new PropertyValueFactory<>("fechaPrestamo"));

        TableColumn<Prestamo, String> colFechaDevolucion = new TableColumn<>("Fecha devolución");
        colFechaDevolucion.setCellValueFactory(new PropertyValueFactory<>("fechaDevolucion"));

        TableColumn<Prestamo, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colId.setPrefWidth(60);
        colLibro.setPrefWidth(220);
        colUsuario.setPrefWidth(180);
        colFechaPrestamo.setPrefWidth(140);
        colFechaDevolucion.setPrefWidth(150);
        colEstado.setPrefWidth(100);

        tablaPrestamos.getColumns().addAll(colId, colLibro, colUsuario, colFechaPrestamo, colFechaDevolucion, colEstado);
        actualizarTablaPrestamos();

        Label aviso = new Label("Para registrar un préstamo, selecciona primero un libro disponible en la pestaña Libros.");
        aviso.setStyle("-fx-text-fill: #555555;");

        VBox root = new VBox(15, tituloVista, aviso, zonaAcciones, tablaPrestamos);
        root.setStyle("-fx-padding: 20; -fx-alignment: center;");

        return root;
    }

    private VBox crearVistaInformes() {

        Label tituloVista = new Label("Informes y estadísticas");
        tituloVista.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        ListView<String> listaInformes = new ListView<>();
        listaInformes.setPrefHeight(350);

        Button botonMasPrestados = new Button("Libros más prestados");
        Button botonPrestamosMes = new Button("Préstamos por mes");
        Button botonAvisos = new Button("Préstamos activos");

        botonMasPrestados.setOnAction(event -> listaInformes.setItems(Database.informeLibrosMasPrestados()));
        botonPrestamosMes.setOnAction(event -> listaInformes.setItems(Database.informePrestamosPorMes()));
        botonAvisos.setOnAction(event -> listaInformes.setItems(Database.avisosPrestamosActivos()));

        HBox botones = new HBox(10, botonMasPrestados, botonPrestamosMes, botonAvisos);
        botones.setStyle("-fx-alignment: center;");

        VBox root = new VBox(15, tituloVista, botones, listaInformes);
        root.setStyle("-fx-padding: 20; -fx-alignment: center;");

        return root;
    }

    private void agregarLibro() {
        if (!validarFormularioLibro()) {
            return;
        }

        String sql = "INSERT INTO libros (titulo, autor, genero, anio, disponible) VALUES (?, ?, ?, ?, 1)";

        try (Connection conn = Database.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, campoTitulo.getText());
            ps.setString(2, campoAutor.getText());
            ps.setString(3, campoGenero.getText());
            ps.setInt(4, Integer.parseInt(campoAnio.getText()));

            ps.executeUpdate();

            actualizarTablaLibros();
            limpiarFormularioLibro();
            mostrarAlerta("Libro agregado", "El libro se ha añadido correctamente.");

        } catch (SQLException e) {
            mostrarAlerta("Error", "No se pudo agregar el libro: " + e.getMessage());
        }
    }

    private void actualizarLibro() {
        Libro libro = tablaLibros.getSelectionModel().getSelectedItem();

        if (libro == null) {
            mostrarAlerta("Sin selección", "Debes seleccionar un libro para actualizar.");
            return;
        }

        if (!validarFormularioLibro()) {
            return;
        }

        String sql = "UPDATE libros SET titulo = ?, autor = ?, genero = ?, anio = ? WHERE id = ?";

        try (Connection conn = Database.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, campoTitulo.getText());
            ps.setString(2, campoAutor.getText());
            ps.setString(3, campoGenero.getText());
            ps.setInt(4, Integer.parseInt(campoAnio.getText()));
            ps.setInt(5, libro.getId());

            ps.executeUpdate();

            actualizarTablaLibros();
            limpiarFormularioLibro();
            mostrarAlerta("Libro actualizado", "El libro se ha actualizado correctamente.");

        } catch (SQLException e) {
            mostrarAlerta("Error", "No se pudo actualizar el libro: " + e.getMessage());
        }
    }

    private void eliminarLibro() {
        Libro libro = tablaLibros.getSelectionModel().getSelectedItem();

        if (libro == null) {
            mostrarAlerta("Sin selección", "Debes seleccionar un libro para eliminar.");
            return;
        }

        String comprobarPrestamos = "SELECT COUNT(*) FROM prestamos WHERE libro_id = ? AND estado = 'Activo'";
        String eliminar = "DELETE FROM libros WHERE id = ?";

        try (Connection conn = Database.conectar();
             PreparedStatement psComprobar = conn.prepareStatement(comprobarPrestamos)) {

            psComprobar.setInt(1, libro.getId());
            ResultSet rs = psComprobar.executeQuery();

            if (rs.next() && rs.getInt(1) > 0) {
                mostrarAlerta("No permitido", "No se puede eliminar un libro que tiene un préstamo activo.");
                return;
            }

            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar eliminación");
            confirmacion.setHeaderText("Eliminar libro");
            confirmacion.setContentText("¿Seguro que quieres eliminar el libro seleccionado?");

            confirmacion.showAndWait().ifPresent(respuesta -> {
                if (respuesta == ButtonType.OK) {
                    try (Connection conn2 = Database.conectar();
                         PreparedStatement psEliminar = conn2.prepareStatement(eliminar)) {

                        psEliminar.setInt(1, libro.getId());
                        psEliminar.executeUpdate();

                        actualizarTablaLibros();
                        limpiarFormularioLibro();

                    } catch (SQLException e) {
                        mostrarAlerta("Error", "No se pudo eliminar el libro: " + e.getMessage());
                    }
                }
            });

        } catch (SQLException e) {
            mostrarAlerta("Error", "No se pudo comprobar el libro: " + e.getMessage());
        }
    }

    private void registrarPrestamo() {
        Libro libro = tablaLibros.getSelectionModel().getSelectedItem();
        Usuario usuario = comboUsuarios.getValue();

        if (libro == null) {
            mostrarAlerta("Sin libro", "Debes seleccionar un libro en la pestaña Libros.");
            return;
        }

        if (!libro.isDisponible()) {
            mostrarAlerta("Libro no disponible", "El libro seleccionado ya está prestado.");
            return;
        }

        if (usuario == null) {
            mostrarAlerta("Sin usuario", "Debes seleccionar un usuario.");
            return;
        }

        String insertarPrestamo = """
                INSERT INTO prestamos (libro_id, usuario_id, fecha_prestamo, fecha_devolucion, estado)
                VALUES (?, ?, ?, NULL, 'Activo')
                """;

        String actualizarLibro = "UPDATE libros SET disponible = 0 WHERE id = ?";

        try (Connection conn = Database.conectar()) {

            conn.setAutoCommit(false);

            try (PreparedStatement psPrestamo = conn.prepareStatement(insertarPrestamo);
                 PreparedStatement psLibro = conn.prepareStatement(actualizarLibro)) {

                psPrestamo.setInt(1, libro.getId());
                psPrestamo.setInt(2, usuario.getId());
                psPrestamo.setString(3, LocalDate.now().toString());
                psPrestamo.executeUpdate();

                psLibro.setInt(1, libro.getId());
                psLibro.executeUpdate();

                conn.commit();

                actualizarTablaLibros();
                actualizarTablaPrestamos();

                mostrarAlerta("Préstamo registrado", "El préstamo se ha registrado correctamente.");

            } catch (SQLException e) {
                conn.rollback();
                mostrarAlerta("Error", "No se pudo registrar el préstamo: " + e.getMessage());
            }

        } catch (SQLException e) {
            mostrarAlerta("Error de conexión", "No se pudo conectar con la base de datos: " + e.getMessage());
        }
    }

    private void devolverPrestamo() {
        Prestamo prestamo = tablaPrestamos.getSelectionModel().getSelectedItem();

        if (prestamo == null) {
            mostrarAlerta("Sin selección", "Debes seleccionar un préstamo.");
            return;
        }

        if (!prestamo.getEstado().equals("Activo")) {
            mostrarAlerta("Préstamo cerrado", "Este préstamo ya está devuelto.");
            return;
        }

        String buscarLibro = """
                SELECT l.id
                FROM libros l
                INNER JOIN prestamos p ON l.id = p.libro_id
                WHERE p.id = ?
                """;

        String cerrarPrestamo = "UPDATE prestamos SET estado = 'Devuelto', fecha_devolucion = ? WHERE id = ?";
        String liberarLibro = "UPDATE libros SET disponible = 1 WHERE id = ?";

        try (Connection conn = Database.conectar()) {

            conn.setAutoCommit(false);

            try (PreparedStatement psBuscar = conn.prepareStatement(buscarLibro);
                 PreparedStatement psCerrar = conn.prepareStatement(cerrarPrestamo);
                 PreparedStatement psLiberar = conn.prepareStatement(liberarLibro)) {

                psBuscar.setInt(1, prestamo.getId());
                ResultSet rs = psBuscar.executeQuery();

                if (rs.next()) {
                    int libroId = rs.getInt("id");

                    psCerrar.setString(1, LocalDate.now().toString());
                    psCerrar.setInt(2, prestamo.getId());
                    psCerrar.executeUpdate();

                    psLiberar.setInt(1, libroId);
                    psLiberar.executeUpdate();

                    conn.commit();

                    actualizarTablaLibros();
                    actualizarTablaPrestamos();

                    mostrarAlerta("Devolución registrada", "El libro se ha marcado como devuelto.");
                }

            } catch (SQLException e) {
                conn.rollback();
                mostrarAlerta("Error", "No se pudo devolver el libro: " + e.getMessage());
            }

        } catch (SQLException e) {
            mostrarAlerta("Error de conexión", "No se pudo conectar con la base de datos: " + e.getMessage());
        }
    }

    private boolean validarFormularioLibro() {
        if (campoTitulo.getText().isEmpty() || campoAutor.getText().isEmpty()
                || campoGenero.getText().isEmpty() || campoAnio.getText().isEmpty()) {

            mostrarAlerta("Campos vacíos", "Debes rellenar todos los campos del libro.");
            return false;
        }

        try {
            int anio = Integer.parseInt(campoAnio.getText());

            if (anio <= 0) {
                mostrarAlerta("Año incorrecto", "El año debe ser mayor que 0.");
                return false;
            }

        } catch (NumberFormatException e) {
            mostrarAlerta("Año incorrecto", "El año debe ser un número válido.");
            return false;
        }

        return true;
    }

    private void actualizarTablaLibros() {
        String filtro = campoBusqueda == null ? "" : campoBusqueda.getText();
        tablaLibros.setItems(Database.cargarLibros(filtro));
    }

    private void actualizarTablaPrestamos() {
        if (tablaPrestamos != null) {
            tablaPrestamos.setItems(Database.cargarPrestamos());
        }
    }

    private void limpiarFormularioLibro() {
        campoTitulo.clear();
        campoAutor.clear();
        campoGenero.clear();
        campoAnio.clear();
        tablaLibros.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}