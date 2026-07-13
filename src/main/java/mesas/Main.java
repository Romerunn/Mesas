package mesas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import mesas.basededatos.ConexionBD;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Asegurar que haya una conexion y un esquema
        ConexionBD.getInstancia();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/VistaPrincipal.fxml")); // getClass() es una instancia de la clase Main. loader contiene la informacion del fxml de forma binaria.

        Parent root = loader.load(); // Parent es la clase raiz que contiene jerarquicamente a los nodos del fxml. .load() carga el fxml.
        
        Scene scene = new Scene(root, 1024, 768);
        
        primaryStage.setTitle("Gestor de Mesas");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1032);
        primaryStage.setMinHeight(774);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
