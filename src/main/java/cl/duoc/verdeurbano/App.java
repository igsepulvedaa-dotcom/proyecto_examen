package cl.duoc.verdeurbano;

import cl.duoc.verdeurbano.controller.MainController;
import cl.duoc.verdeurbano.dao.SolicitudMySQLDAO;
import cl.duoc.verdeurbano.repository.SolicitudRepository;
import cl.duoc.verdeurbano.repository.SolicitudRepositoryImpl;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Arranque: el Repository se comparte entre las dos ventanas. */
public final class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/cl/duoc/verdeurbano/view/main-view.fxml"));
        Parent raiz = loader.load();
        SolicitudRepository repo = new SolicitudRepositoryImpl(new SolicitudMySQLDAO());
        MainController controller = loader.getController();
        controller.setRepository(repo);

        stage.setTitle("VerdeUrbano | Solicitudes de jardinería");
        stage.setScene(new Scene(raiz));
        stage.setMinWidth(950);
        stage.setMinHeight(580);
        stage.show();
    }
}
