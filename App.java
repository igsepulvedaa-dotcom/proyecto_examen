package cl.duoc.verdeurbano;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/cl/duoc/verdeurbano/view/main-view.fxml")
        );
        Scene scene = new Scene(loader.load());
        stage.setTitle("VerdeUrbano | Gestión de solicitudes");
        stage.setScene(scene);
        stage.setMinWidth(1040);
        stage.setMinHeight(775);
        stage.show();
    }
}
