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

public class RegisterController {
	

	    @FXML
	    private Button btn_register;

	    @FXML
	    private Hyperlink link;

	    @FXML
	    private PasswordField txt_reg_password;

	    @FXML
	    private TextField txt_reg_user;
	    
	    
	    public void initialize() {
	    	
	    	btn_register.setOnAction(e -> {
	    		
	    		String username = txt_reg_user.getText();
	    		String password = txt_reg_password.getText();
	    		
	    		  if (username.isEmpty() || password.isEmpty()) {
	    		        Alert alert = new Alert(AlertType.ERROR);
	    		        alert.setTitle("Input Error");
	    		        alert.setHeaderText("Missing information");
	    		        alert.setContentText("Username and password cannot be empty.");
	    		        alert.showAndWait();
	    		        return;
	    		    }
	    		
	    		String sql = "INSERT INTO users (username, password) VALUES ( ? , ?)";
	    		
	    		try {
	    			var conn = DBConnection.connect();
	    			var pst = conn.prepareStatement(sql);
	    			
	    			pst.setString(1, username);
	    			pst.setString(2, password);
	    			
	    			pst.executeUpdate();
	    			
	    			Alert alert = new Alert(AlertType.INFORMATION);
	    			alert.setTitle("Success");
	    			alert.setHeaderText("Registration complete");
	    			alert.setContentText("Your account was created successfully.");
	    			alert.showAndWait();
	    			
	    			
	    		} catch (java.sql.SQLException  ex) {
	    			ex.printStackTrace();
	    			
	    			Alert alert = new Alert(AlertType.ERROR);
	    	        alert.setTitle("Registration Failed");

	    	        if ("23505".equals(ex.getSQLState())) {
	    	            alert.setHeaderText("Username or password already exists");
	    	            alert.setContentText("Please choose another username.");
	    	        } else {
	    	            alert.setHeaderText("Database error");
	    	            alert.setContentText("Could not create account.");
	    	        }

	    	        alert.showAndWait();
	    			
	    		}
	    		
	    	
	    		
	    	});
	    	
	    	link.setOnAction(e -> {
	    		
	    		 Stage newstage = new Stage();
	    	        try {
	    	            Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
	    	            Scene scene = new Scene(root); 
	    	            newstage.setScene(scene);
	    	            newstage.show();
	    	            
	    	            Stage currentStage = (Stage) link.getScene().getWindow();
	    	            currentStage.close();

	    	        } catch (Exception ex) {
	    	            ex.printStackTrace();
	    	        }


	    		
	    	});
	    }
	    
	    

	


}
