/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.ui;

import birrwise.service.AuthService;
import birrwise.service.BudgetService;
import birrwise.service.FileManager;
import birrwise.service.TransactionService;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Starts the program and switches between the Login Scene and the Main Scene. */
public class BirrWiseApp extends Application {
    private Stage stage;
    private FileManager files;
    private AuthService auth;
    private TransactionService transactions; // belongs to the logged in user
    private BudgetService budget;            // belongs to the logged in user
    private MainView mainView;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        files = new FileManager("data");
        auth = new AuthService(files);
        stage.setTitle("BirrWise - Income and Expense Tracker");
        showLogin();
        stage.show();
    }

    public void showLogin() {
        auth.logOut();
        showScene(new LoginView(this).build());
    }

    /** Called after a successful log in or sign up. */
    public void showMain() {
        String username = auth.getCurrentUser().getUsername();
        transactions = new TransactionService(files, username);
        budget = new BudgetService(files, username);
        mainView = new MainView(this);
        showScene(mainView.build());
    }

    private void showScene(Parent root) {
        Scene scene = new Scene(root, 1000, 650);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        stage.setScene(scene);
    }

    public Stage getStage() {
        return stage;
    }

    public AuthService getAuth() {
        return auth;
    }

    public TransactionService getTransactions() {
        return transactions;
    }

    public BudgetService getBudget() {
        return budget;
    }

    public MainView getMainView() {
        return mainView;
    }
}
