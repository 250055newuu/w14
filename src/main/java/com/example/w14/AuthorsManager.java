package com.example.w14;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuthorsManager extends Application {
    private TableView<Author> tableView = new TableView<>();
    private TextField firstNameField = new TextField();
    private TextField lastNameField = new TextField();

    @Override
    public void start(Stage primaryStage) {
        TableColumn<Author, Integer> idCol = new TableColumn<>("AuthorID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("authorID"));
        TableColumn<Author, String> fnCol = new TableColumn<>("FirstName");
        fnCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        TableColumn<Author, String> lnCol = new TableColumn<>("LastName");
        lnCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        tableView.getColumns().addAll(idCol, fnCol, lnCol);

        Button addButton = new Button("Add");
        addButton.setOnAction(e -> executeUpdate("INSERT INTO Authors (FirstName, LastName) VALUES (?, ?)", firstNameField.getText(), lastNameField.getText()));

        Button updateButton = new Button("Update");
        updateButton.setOnAction(e -> {
            Author selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) executeUpdate("UPDATE Authors SET FirstName=?, LastName=? WHERE AuthorID=?", firstNameField.getText(), lastNameField.getText(), selected.getAuthorID());
        });

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> {
            Author selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) executeUpdate("DELETE FROM Authors WHERE AuthorID=?", selected.getAuthorID());
        });

        HBox controls = new HBox(10, new Label("First:"), firstNameField, new Label("Last:"), lastNameField, addButton, updateButton, deleteButton);
        VBox root = new VBox(10, tableView, controls);
        root.setPadding(new Insets(15));

        loadAuthors();
        primaryStage.setTitle("AuthorsManager");
        primaryStage.setScene(new Scene(root, 550, 400));
        primaryStage.show();
    }

    private void loadAuthors() {
        List<Author> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT * FROM Authors")) {
            while (rs.next()) list.add(new Author(rs.getInt("AuthorID"), rs.getString("FirstName"), rs.getString("LastName")));
            tableView.getItems().setAll(list);
        } catch (SQLException e) { System.out.println("Database error: " + e.getMessage()); }
    }

    private void executeUpdate(String sql, Object... params) {
        try (Connection conn = DatabaseUtil.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) pstmt.setObject(i + 1, params[i]);
            pstmt.executeUpdate();
            firstNameField.clear(); lastNameField.clear();
            loadAuthors();
        } catch (SQLException e) { System.out.println("Database error: " + e.getMessage()); }
    }

    public static void main(String[] args) { launch(args); }
}