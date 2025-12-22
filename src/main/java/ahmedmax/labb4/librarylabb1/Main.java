package ahmedmax.labb4.librarylabb1;

import ahmedmax.labb4.librarylabb1.view.LibController;
import ahmedmax.labb4.librarylabb1.model.BookDb;
import ahmedmax.labb4.librarylabb1.view.BooksPane;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        BookDb db = new BookDb();
        BooksPane booksPane = new BooksPane(db);

        Scene scene = new Scene(booksPane, 800, 600);
        stage.setTitle("Bibliotek - Labb1");
        stage.setScene(scene);

        stage.setOnCloseRequest(event ->{
            booksPane.showAlertAndWait("Programmet avslutas...", Alert.AlertType.INFORMATION);
        });

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}