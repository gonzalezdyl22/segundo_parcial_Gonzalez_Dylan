/*
 * NOTA PARA EL PROFE:

   Añadi una funcionalidad extra a mi codigo, al terminar con todo vi que faltaba
   un boton que permita eliminar algo seleccionado del carrito, es simplemente algo
   que se me ocurrio en el momento, y decidi añadirlo, espero eso no cause problemas
   en mi correccion, Saludos profe.

 */

package vista;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import modelo.Producto;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.util.ArrayList;

public class Main extends Application {

    private ArrayList<Producto> listaProductos = new ArrayList<>();
    private TableView<Producto> tablaProductos = new TableView<>();
    private ListView<String> carritoLista = new ListView<>();
    private TextField txtCantidad = new TextField();
    private ArrayList<Producto> productosEnCarrito = new ArrayList<>();
    private ArrayList<Integer> cantidadesEnCarrito = new ArrayList<>();
    private Label lblTotal = new Label("Total parcial: $0.00");

    @Override
    public void start(Stage escenarioPrincipal) {
        leerArchivoDat();

        Label lblProductos = new Label("Productos");
        
        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        TableColumn<Producto, Double> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));

        TableColumn<Producto, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        tablaProductos.getColumns().addAll(colNombre, colPrecio, colStock);
        tablaProductos.getItems().addAll(listaProductos);

        VBox cajaIzquierda = new VBox(5, lblProductos, tablaProductos);

        Label lblCant = new Label("Cant:");
        txtCantidad.setPrefWidth(50);
        Button btnAgregar = new Button("Agregar");

        HBox cajaCantidad = new HBox(5, lblCant, txtCantidad);
        VBox cajaMedio = new VBox(10, cajaCantidad, btnAgregar);
        cajaMedio.setPadding(new Insets(50, 10, 10, 10));

        Label lblCarrito = new Label("Carrito");
        Button btnConfirmar = new Button("Confirmar compra");
        Button btnEliminar = new Button("Eliminar del carrito");

        HBox cajaBotonesCarrito = new HBox(10, btnConfirmar, btnEliminar);
        VBox cajaDerecha = new VBox(5, lblCarrito, carritoLista, lblTotal, cajaBotonesCarrito);

        HBox layoutPrincipal = new HBox(20, cajaIzquierda, cajaMedio, cajaDerecha);
        layoutPrincipal.setPadding(new Insets(20));

        btnAgregar.setOnAction(e -> accionAgregarAlCarrito());
        btnConfirmar.setOnAction(e -> accionConfirmarCompra());
        btnEliminar.setOnAction(e -> accionEliminarDelCarrito());

        Scene escena = new Scene(layoutPrincipal, 750, 400);
        escenarioPrincipal.setTitle("Sistema de Ventas - Segundo Parcial");
        escenarioPrincipal.setScene(escena);
        escenarioPrincipal.show();
    }

    private void accionAgregarAlCarrito() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta("Error", "Por favor, seleccioná un producto de la tabla.");
            return;
        }

        int cantidad = 0;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText());
        } catch (NumberFormatException ex) {
            mostrarAlerta("Error", "La cantidad debe ser un número válido.");
            return;
        }

        if (cantidad <= 0) {
            mostrarAlerta("Error", "La cantidad debe ser mayor a 0.");
            return;
        }

        if (cantidad > seleccionado.getStock()) {
            mostrarAlerta("Error", "No hay stock suficiente. Stock disponible: " + seleccionado.getStock());
            return;
        }

        productosEnCarrito.add(seleccionado);
        cantidadesEnCarrito.add(cantidad);

        carritoLista.getItems().add(seleccionado.getNombre() + " ------------- " + cantidad);
        
        txtCantidad.setText("");
        actualizarTotal();
    }

    private void accionEliminarDelCarrito() {
        int indiceSeleccionado = carritoLista.getSelectionModel().getSelectedIndex();

        if (indiceSeleccionado == -1) {
            mostrarAlerta("Error", "Por favor, seleccioná un producto del carrito para eliminar.");
            return;
        }

        productosEnCarrito.remove(indiceSeleccionado);
        cantidadesEnCarrito.remove(indiceSeleccionado);
        carritoLista.getItems().remove(indiceSeleccionado);
        
        actualizarTotal();
    }

    private void accionConfirmarCompra() {
        if (productosEnCarrito.isEmpty()) {
            mostrarAlerta("Error", "El carrito está vacío.");
            return;
        }

        double total = 0.0;
        StringBuilder ticket = new StringBuilder();
        ticket.append("Nombre producto\tCantidad\tSubtotal\n");

        for (int i = 0; i < productosEnCarrito.size(); i++) {
            Producto p = productosEnCarrito.get(i);
            int cant = cantidadesEnCarrito.get(i);
            double subtotal = p.getPrecio() * cant;
            total += subtotal;

            ticket.append(p.getNombre()).append("\t").append(cant).append("\t$").append(String.format("%.2f", subtotal)).append("\n");

            p.setStock(p.getStock() - cant);
        }
        
        ticket.append("\nTOTAL A PAGAR: $").append(String.format("%.2f", total));

        try {
            PrintWriter writer = new PrintWriter("ticket.txt");
            writer.print(ticket.toString());
            writer.close();
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo generar el ticket.");
            return;
        }

        try {
            FileOutputStream archivo = new FileOutputStream("productos.dat");
            ObjectOutputStream escritorObjetos = new ObjectOutputStream(archivo);
            escritorObjetos.writeObject(listaProductos);
            escritorObjetos.close();
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo actualizar el archivo de productos.");
            return;
        }

        productosEnCarrito.clear();
        cantidadesEnCarrito.clear();
        carritoLista.getItems().clear();
        tablaProductos.refresh();
        actualizarTotal();

        Alert exito = new Alert(Alert.AlertType.INFORMATION);
        exito.setTitle("Éxito");
        exito.setHeaderText(null);
        exito.setContentText("Compra confirmada. Ticket generado y stock actualizado.");
        exito.showAndWait();
    }

    private void actualizarTotal() {
        double total = 0.0;
        for (int i = 0; i < productosEnCarrito.size(); i++) {
            total += productosEnCarrito.get(i).getPrecio() * cantidadesEnCarrito.get(i);
        }
        lblTotal.setText("Total parcial: $" + String.format("%.2f", total));
    }

    private void leerArchivoDat() {
        try {
            FileInputStream archivo = new FileInputStream("productos.dat");
            ObjectInputStream lectorObjetos = new ObjectInputStream(archivo);
            listaProductos = (ArrayList<Producto>) lectorObjetos.readObject();
            lectorObjetos.close();
        } catch (Exception e) {
            System.out.println("Error al leer el archivo.");
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}