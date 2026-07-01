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
        // Asegurar que la base de datos se inicializa al arrancar
        ConexionBD.getInstancia();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/VistaPrincipal.fxml"));
        Parent root = loader.load();
        
        Scene scene = new Scene(root, 1024, 768);
        
        primaryStage.setTitle("Gestor de Mesas");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1024);
        primaryStage.setMinHeight(768);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
