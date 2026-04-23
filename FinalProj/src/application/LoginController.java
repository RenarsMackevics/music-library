package application;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
	
	 @FXML
	    private Button btn_login;

	    @FXML
	    private PasswordField txt_password;

	    @FXML
	    private TextField txt_usr;
	    
	    @FXML
	    private Hyperlink ToRegister;
	    
	    
	    public void initialize() {
	    	
	    	btn_login.setOnAction(e -> {

	    	    String username = txt_usr.getText().trim();
	    	    String password = txt_password.getText().trim();

	    	    if (username.isEmpty() || password.isEmpty()) {
	    	        Alert alert = new Alert(AlertType.ERROR);
	    	        alert.setTitle("Login Failed");
	    	        alert.setHeaderText("Missing information");
	    	        alert.setContentText("Username and password cannot be empty.");
	    	        alert.showAndWait();
	    	        return;
	    	    }

	    	    String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

	    	    try (var conn = DBConnection.connect();
	    	         var pst = conn.prepareStatement(sql)) {

	    	        pst.setString(1, username);
	    	        pst.setString(2, password);

	    	        var rs = pst.executeQuery();

	    	        if (rs.next()) {
	    	            Parent root = FXMLLoader.load(getClass().getResource("Main.fxml"));
	    	            Stage currentStage = (Stage) btn_login.getScene().getWindow();
	    	            currentStage.setScene(new Scene(root));
	    	        } else {
	    	            Alert alert = new Alert(AlertType.ERROR);
	    	            alert.setTitle("Login Failed");
	    	            alert.setHeaderText("Wrong credentials");
	    	            alert.setContentText("Username or password is incorrect.");
	    	            alert.showAndWait();
	    	        }

	    	    } catch (java.sql.SQLException ex) {
	    	        ex.printStackTrace();

	    	        Alert alert = new Alert(AlertType.ERROR);
	    	        alert.setTitle("Database Error");
	    	        alert.setHeaderText("Could not connect to database");
	    	        alert.setContentText("Please try again.");
	    	        alert.showAndWait();

	    	    } catch (Exception ex) {
	    	        ex.printStackTrace();

	    	        Alert alert = new Alert(AlertType.ERROR);
	    	        alert.setTitle("Error");
	    	        alert.setHeaderText("Unexpected error");
	    	        alert.setContentText("Something went wrong.");
	    	        alert.showAndWait();
	    	    }
	    	});
	    	
	    	ToRegister.setOnAction(e -> {
	    		
	    		 try {
	                 Parent root = FXMLLoader.load(getClass().getResource("Register.fxml"));

	                 Stage currentStage = (Stage) ToRegister.getScene().getWindow();
	                 currentStage.setScene(new Scene(root));

	             } catch (Exception ex) {
	                 ex.printStackTrace();
	             }
	    		 
	    	});
	    	
	    	
	    	
	    }
	    	
	    
	    
	    
	    
	    
	    
	

}
