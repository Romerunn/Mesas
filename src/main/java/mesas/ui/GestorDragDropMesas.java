package mesas.ui;

import javafx.scene.Node;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.FlowPane;

import java.util.ArrayList;
import java.util.List;

public class GestorDragDropMesas {

    public static void configurarDragAndDrop(FlowPane panel, Node nodo, Runnable onReorder) {
        nodo.setOnDragDetected(event -> {
            Dragboard db = nodo.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();
            content.putString(String.valueOf(panel.getChildren().indexOf(nodo)));
            db.setContent(content);
            event.consume();
        });

        nodo.setOnDragOver(event -> {
            if (event.getGestureSource() != nodo && event.getDragboard().hasString()) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        nodo.setOnDragEntered(event -> {
            if (event.getGestureSource() != nodo && event.getDragboard().hasString()) {
                nodo.setOpacity(0.5);
            }
        });

        nodo.setOnDragExited(event -> {
            nodo.setOpacity(1.0);
        });

        nodo.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasString()) {
                int origenIdx = Integer.parseInt(db.getString());
                int destinoIdx = panel.getChildren().indexOf(nodo);

                List<Node> nodos = new ArrayList<>(panel.getChildren());
                Node movido = nodos.remove(origenIdx);
                nodos.add(destinoIdx, movido);
                
                panel.getChildren().setAll(nodos);
                
                if (onReorder != null) {
                    onReorder.run();
                }
                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });
    }
}
