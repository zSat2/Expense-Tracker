package com.expensetracker;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class ExpenseTrackerApplication extends Application {

    private ConfigurableApplicationContext applicationContext;

    @Override
    public void init() {
        applicationContext = new SpringApplicationBuilder(ExpenseTrackerConfig.class)
                .run();
    }

    @Override
    public void start(Stage stage) throws Exception {
        String stylesheet = getClass().getResource("/styles/styles.css").toExternalForm();
        
        // Create the main scene
        FXMLLoader mainLoader = new FXMLLoader(getClass().getResource("/fxml/main-view.fxml"));
        mainLoader.setControllerFactory(applicationContext::getBean);
        Parent mainRoot = mainLoader.load();
        Scene mainScene = new Scene(mainRoot);
        mainScene.getStylesheets().add(stylesheet);

        // Create the history scene
        FXMLLoader historyLoader = new FXMLLoader(getClass().getResource("/fxml/history-view.fxml"));
        historyLoader.setControllerFactory(applicationContext::getBean);
        Parent historyRoot = historyLoader.load();
        Scene historyScene = new Scene(historyRoot);
        historyScene.getStylesheets().add(stylesheet);

        // Create menu bar
        MenuBar menuBar = new MenuBar();
        Menu viewMenu = new Menu("View");
        MenuItem mainMenuItem = new MenuItem("Main Dashboard");
        MenuItem historyMenuItem = new MenuItem("History & Reports");

        mainMenuItem.setOnAction(e -> stage.setScene(mainScene));
        historyMenuItem.setOnAction(e -> stage.setScene(historyScene));
        
        viewMenu.getItems().addAll(mainMenuItem, historyMenuItem);
        menuBar.getMenus().add(viewMenu);

        // Add menu bar to both scenes
        ((VBox) mainRoot).getChildren().add(0, menuBar);
        ((VBox) historyRoot).getChildren().add(0, menuBar);
        
        stage.setTitle("Personal Expense Tracker");
        stage.setScene(mainScene);
        stage.show();
    }

    @Override
    public void stop() {
        applicationContext.close();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
    }
}