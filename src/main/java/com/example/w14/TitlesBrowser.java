package com.example.w14;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.*;

public class TitlesBrowser extends Application {
    private TableView<AuthorBook> table = new TableView<>();
    private TextField searchInput = new TextField();

    @Override
    public void start(Stage stage) {

        TableColumn<AuthorBook, String> col1 = new TableColumn<>("First Name");
        col1.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFirstName()));

        TableColumn<AuthorBook, String> col2 = new TableColumn<>("Last Name");
        col2.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLastName()));

        TableColumn<AuthorBook, String> col3 = new TableColumn<>("ISBN");
        col3.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getIsbn()));

        TableColumn<AuthorBook, String> col4 = new TableColumn<>("Book Title");
        col4.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTitle()));
        col4.setMinWidth(250);

        table.getColumns().addAll(col1, col2, col3, col4);

        Button btn = new Button("Search Authors");
        btn.setOnAction(e -> refreshData(searchInput.getText() + "%"));

        searchInput.setOnAction(e -> btn.fire());

        HBox top = new HBox(10, new Label("Search Last Name:"), searchInput, btn);
        VBox root = new VBox(10, top, table);
        root.setPadding(new Insets(20));

        refreshData("%");

        Scene scene = new Scene(root, 750, 450);
        stage.setScene(scene);
        stage.setTitle("Titles Browser Application");
        stage.show();
    }

    private void refreshData(String filter) {
        table.getItems().clear();
        String sql = "SELECT a.FirstName, a.LastName, t.ISBN, t.Title " +
                "FROM Authors a " +
                "JOIN AuthorISBN ai ON a.AuthorID = ai.AuthorID " +
                "JOIN Titles t ON ai.ISBN = t.ISBN " +
                "WHERE a.LastName LIKE ? ORDER BY a.LastName ASC";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, filter);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                table.getItems().add(new AuthorBook(
                        rs.getString("FirstName"),
                        rs.getString("LastName"),
                        rs.getString("ISBN"),
                        rs.getString("Title")
                ));
            }
        } catch (SQLException ex) {
            System.out.println("Connection Failed! Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}