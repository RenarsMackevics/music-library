package application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.cell.PropertyValueFactory;

public class MainController {

    @FXML
    private Button btn_add;

    @FXML
    private TableColumn<Guitar, String> c_body;

    @FXML
    private TableColumn<Guitar, String> c_note;

    @FXML
    private TableColumn<Guitar, String> c_neck;

    @FXML
    private TableColumn<Guitar, String> c_pickup;

    @FXML
    private TableColumn<Guitar, Integer> c_price;

    @FXML
    private ComboBox<String> combo_body;

    @FXML
    private ComboBox<String> combo_neck;

    @FXML
    private ComboBox<String> combo_pickups;

    @FXML
    private ImageView img_body;

    @FXML
    private ImageView img_conf_body;

    @FXML
    private ImageView img_conf_neck;

    @FXML
    private ImageView img_conf_pickups;

    @FXML
    private ImageView img_neck;

    @FXML
    private ImageView img_pickups;

    @FXML
    private TableView<Guitar> table;

    @FXML
    private TextArea txt_conf_area;

    @FXML
    private TextArea txt_notes;

    @FXML
    private Button btn_proceed;

    @FXML
    private Button btn_delete;

    @FXML
    private TextField txt_total;

    @FXML
    private TextField conf_neck;

    @FXML
    private TextField conf_pickups;

    @FXML
    private TextField conf_body;

    @FXML
    private TextField conf_price;

    @FXML
    private Button preview;

    private ObservableList<Guitar> guitarList = FXCollections.observableArrayList();

    public void initialize() {

        ObservableList<String> Guitar_Bodies = FXCollections.observableArrayList("Blue", "Black", "Pink", "White");
        combo_body.setItems(Guitar_Bodies);

        ObservableList<String> Guitar_Necks = FXCollections.observableArrayList(
                "Maple(Roasted-Rosewood)", "Maple roasted", "Maple(Rosewood)", "Maple");
        combo_neck.setItems(Guitar_Necks);

        ObservableList<String> Guitar_Pickups = FXCollections.observableArrayList(
                "Black-HSS", "Black-SSS", "White-HSS", "White-SSS", "tortoise-HHS", "tortoise-SSS");
        combo_pickups.setItems(Guitar_Pickups);

        c_body.setCellValueFactory(new PropertyValueFactory<>("body"));
        c_neck.setCellValueFactory(new PropertyValueFactory<>("neck"));
        c_pickup.setCellValueFactory(new PropertyValueFactory<>("pickups"));
        c_price.setCellValueFactory(new PropertyValueFactory<>("price"));
        c_note.setCellValueFactory(new PropertyValueFactory<>("note"));

        table.setItems(guitarList);

        table.setOnMouseClicked(e -> {
            Guitar selectedGuitar = table.getSelectionModel().getSelectedItem();
            if (selectedGuitar != null) {
                img_conf_body.setImage(new Image(getClass().getResourceAsStream(selectedGuitar.getBody() + ".png")));
                img_conf_neck.setImage(new Image(getClass().getResourceAsStream(selectedGuitar.getNeck() + ".png")));
                img_conf_pickups.setImage(new Image(getClass().getResourceAsStream(selectedGuitar.getPickups() + ".png")));
                txt_conf_area.setText(selectedGuitar.getNote());
                conf_body.setText(selectedGuitar.getBody());
                conf_neck.setText(selectedGuitar.getNeck());
                conf_pickups.setText(selectedGuitar.getPickups());
                conf_price.setText("$" + selectedGuitar.getPrice());
            }
        });

        loadGuitarsFromDatabase();
    }

    @FXML
    public void Preview() {
        String body = combo_body.getValue();
        String neck = combo_neck.getValue();
        String pickups = combo_pickups.getValue();

        if (body != null) {
            img_body.setImage(new Image(getClass().getResourceAsStream(body + ".png")));
        }
        if (neck != null) {
            img_neck.setImage(new Image(getClass().getResourceAsStream(neck + ".png")));
        }
        if (pickups != null) {
            img_pickups.setImage(new Image(getClass().getResourceAsStream(pickups + ".png")));
        }

        txt_total.setText("Total Price: $" + calculatePrice(body, neck, pickups));
    }

    @FXML
    public void Add() {
        String body = combo_body.getValue();
        String neck = combo_neck.getValue();
        String pickups = combo_pickups.getValue();
        String note = txt_notes.getText();

        if (body == null || neck == null || pickups == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Missing Data");
            alert.setHeaderText(null);
            alert.setContentText("Please select body, neck, and pickups.");
            alert.showAndWait();
            return;
        }

        int price = calculatePrice(body, neck, pickups);

        String sql = "INSERT INTO guitars (body, neck, pickups, price, note) VALUES (?, ?, ?, ?, ?)";

        try (var conn = DBConnection.connect();
             var pst = conn.prepareStatement(sql)) {

            pst.setString(1, body);
            pst.setString(2, neck);
            pst.setString(3, pickups);
            pst.setInt(4, price);
            pst.setString(5, note);

            pst.executeUpdate();

            loadGuitarsFromDatabase();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Guitar Added");
            alert.setHeaderText(null);
            alert.setContentText("Your guitar has been saved to the database.");
            alert.showAndWait();

            combo_body.setValue(null);
            combo_neck.setValue(null);
            combo_pickups.setValue(null);
            txt_notes.clear();
            txt_total.clear();
            img_body.setImage(null);
            img_neck.setImage(null);
            img_pickups.setImage(null);

        } catch (Exception ex) {
            ex.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText(null);
            alert.setContentText("Could not save guitar.");
            alert.showAndWait();
        }
    }

    @FXML
    public void Delete() {
        Guitar selectedGuitar = table.getSelectionModel().getSelectedItem();

        if (selectedGuitar == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("No Selection");
            alert.setHeaderText(null);
            alert.setContentText("Please select a guitar to delete.");
            alert.showAndWait();
            return;
        }

        String sql = "DELETE FROM guitars WHERE id = ?";

        try (var conn = DBConnection.connect();
             var pst = conn.prepareStatement(sql)) {

            pst.setInt(1, selectedGuitar.getId());
            pst.executeUpdate();

            loadGuitarsFromDatabase();

            conf_body.clear();
            conf_neck.clear();
            conf_pickups.clear();
            conf_price.clear();
            txt_conf_area.clear();
            img_conf_body.setImage(null);
            img_conf_neck.setImage(null);
            img_conf_pickups.setImage(null);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Guitar Deleted");
            alert.setHeaderText(null);
            alert.setContentText("The selected guitar has been deleted from the database.");
            alert.showAndWait();

        } catch (Exception ex) {
            ex.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText(null);
            alert.setContentText("Could not delete guitar.");
            alert.showAndWait();
        }
    }

    private void loadGuitarsFromDatabase() {
        guitarList.clear();

        String sql = "SELECT * FROM guitars ORDER BY id";

        try (var conn = DBConnection.connect();
             var pst = conn.prepareStatement(sql);
             var rs = pst.executeQuery()) {

            while (rs.next()) {
                Guitar guitar = new Guitar(
                        rs.getInt("id"),
                        rs.getString("body"),
                        rs.getString("neck"),
                        rs.getString("pickups"),
                        rs.getInt("price"),
                        rs.getString("note")
                );

                guitarList.add(guitar);
            }

        } catch (Exception ex) {
            ex.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText(null);
            alert.setContentText("Could not load guitars from database.");
            alert.showAndWait();
        }
    }

    private int calculatePrice(String body, String neck, String pickups) {
        int total = 0;

        if (body != null) {
            switch (body) {
                case "Blue":
                    total += 100;
                    break;
                case "Black":
                    total += 150;
                    break;
                case "White":
                    total += 200;
                    break;
                case "Pink":
                    total += 250;
                    break;
                default:
                    total += 150;
            }
        }

        if (neck != null) {
            switch (neck) {
                case "Maple":
                    total += 150;
                    break;
                case "Maple roasted":
                    total += 180;
                    break;
                case "Maple(Rosewood)":
                    total += 200;
                    break;
                case "Maple(Roasted-Rosewood)":
                    total += 230;
                    break;
                default:
                    total += 120;
            }
        }

        if (pickups != null) {
            if (pickups.contains("SSS")) {
                total += 100;
            } else if (pickups.contains("HSS")) {
                total += 120;
            } else if (pickups.contains("HHS")) {
                total += 140;
            } else {
                total += 80;
            }
        }

        return total;
    }
}