/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;



import java.io.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import modelo.Producto;
import models.ItemCarrito;

/**
 * FXML Controller class
 *
 * @author Franco
 */
public class MainViewController implements Initializable {
    
    private static final String RUTA_DAT = "C:\\Users\\Franco\\Desktop\\Facultad\\Progra 2\\Java\\SegundoParcial\\src\\models\\productos.dat";
    
    private static final String RUTA_TICKET = "C:\\Users\\Franco\\Desktop\\Facultad\\Progra 2\\Java\\SegundoParcial\\src\\models\\ticket.txt";

    @FXML
    private Button btnAgregarAlCarrito;

    @FXML
    private Button btnConfirmarCompra;

    @FXML
    private ListView<String> lvCarrito;

    @FXML
    private TableColumn<Producto, String> tcNombre;

    @FXML
    private TableColumn<Producto, Double> tcPrecio;

    @FXML
    private TableColumn<Producto, Integer> tcStock;

    @FXML
    private TableView<Producto> tvProductos;
    
    @FXML
    private Label lblMensaje;

    @FXML
    private TextField txtCantidad;
    
    private final ObservableList<Producto> listaProductos = FXCollections.observableArrayList();
    
    private final List<ItemCarrito> carrito = new ArrayList<>();
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        tcNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        
        tcPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        
        tcStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        tvProductos.setItems(listaProductos);
        
        cargarProductosDesdeArchivo();
        
    }
    
    private void cargarProductosDesdeArchivo(){
        File arhivo = new File(RUTA_DAT);
        
        try(ObjectInputStream ois  = new ObjectInputStream(new FileInputStream(arhivo))){
            
            Object obj = ois.readObject();
            
            List<Producto> productosLeidos = (List<Producto>) obj;
            
            listaProductos.setAll(productosLeidos);
            
            lblMensaje.setText("Productos Cargados correctamente.");
            
        }catch (IOException | ClassNotFoundException | ClassCastException e){
            
            System.out.println(e.getMessage());
            
            lblMensaje.setText("Errror al leer el archivo de productos: " + e.getMessage());
            
        }
    }
    
    @FXML
    private void agregarAlCarrito(){
        
        Producto seleccionado = tvProductos.getSelectionModel().getSelectedItem();
        
        if(seleccionado == null){
            
            lblMensaje.setText("Error no tiene seleccionado ningun archivo.");
            
        }
        
        int cantidad = 0;
        
        try{
            
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
            
        }catch(NumberFormatException e){
            
            lblMensaje.setText("La cantidad debe ser un numero entero valido,");
            
        }
        
        if (cantidad <= 0){
            
            lblMensaje.setText("La cantidad debe ser mayor a 0");
        }
        
        int cantidadYaEnCarrito = obtenerCantidadEnCarrito(seleccionado);
        
        
        ItemCarrito itemExistente = buscarItemCarrito(seleccionado);
        
        
        
        if (cantidad  + cantidadYaEnCarrito <= seleccionado.getStock()){
            System.out.println("hola");
            
            if(itemExistente != null){
            
                itemExistente.sumarCantidad(cantidad);
                lblMensaje.setText("Producto Añadido al carrito");
            
            }else{
            
                carrito.add(new ItemCarrito(seleccionado, cantidad));
                lblMensaje.setText("Producto Añadido al carrito");
            
            }
                        
        }else{
            lblMensaje.setText("No hay stock suficiende de: " + seleccionado.getNombre());

        }
        
        actualizarListViewCarrito();
        
        
        
        txtCantidad.clear();
        
    }
    
    @FXML
    private void confirmarCompra(){
        
        if(carrito.isEmpty()){
            
            lblMensaje.setText("El carrito esta vacio.");
            
        }
        
        double total = calcularTotalCompra();
        
        try{
            
            generarTicket(total);
            
        }catch(IOException e){
            
            lblMensaje.setText("Error al generar ticket " + e.getMessage());
            
        }
        
        actualizarStockProductos();
        
        carrito.clear();
        
        actualizarListViewCarrito();
        
        tvProductos.refresh();
        
        lblMensaje.setText(String.format(Locale.US, "Compra confirmada. Total: $%.2f. Ticket generado.", total));
        
    }
    
    private void generarTicket(double total) throws IOException{
        
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RUTA_TICKET))){
            
            for (ItemCarrito item : carrito){
                
                String linea = String.format(Locale.US, "%s - %d - %.2f",
                        
                        item.getProducto().getNombre(), item.getCantidad(), item.getSubtotal());
                
                bw.write(linea);
                
                bw.newLine();
                
            }
            
            bw.write(String.format(Locale.US, "TOTAL A PAGAR: $%.2f", total));
            
            bw.newLine();
            
        }
        
    }
    
    private double calcularTotalCompra(){
        
        double total = 0;
        
        for(ItemCarrito item : carrito){
            
            total += item.getSubtotal();
            
        }
        
        return total;
        
    }
    
    private ItemCarrito buscarItemCarrito(Producto producto) {
        
        for (ItemCarrito item : carrito) {
            
            if (item.getProducto() == producto) {
                
                return item;
                
            }
        }
        
        return null;
        
    }
    
    private int obtenerCantidadEnCarrito(Producto producto) {
        
        ItemCarrito item = buscarItemCarrito(producto);
        
        return item == null ? 0 : item.getCantidad();
        
    }
    
    private void actualizarStockProductos() {
        
        for (ItemCarrito item : carrito) {
            
            Producto producto = item.getProducto();
            
            producto.setStock(producto.getStock() - item.getCantidad());
            
        }
        
    }
    
    private void actualizarListViewCarrito(){
        
        ObservableList<String> textos = FXCollections.observableArrayList();
        
        for (ItemCarrito item : carrito){
            
            textos.add(item.toDisplayString());
            
        }
        
        lvCarrito.setItems(textos);
        
    }
    
    
}
