/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poiupv;

import java.net.URL;
import java.time.LocalDate;
import static java.time.temporal.ChronoUnit.YEARS;
import java.util.ResourceBundle;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.User;

/**
 *
 * @author eriks
 */
public class FXMLModificarPerfilController implements Initializable{
    
    @FXML
    private Label emailError;
    @FXML
    private TextField emailField;
    @FXML
    private TextField passwordField;
    @FXML
    private Label passwordError;
    @FXML
    private TextField repPasswordField;
    @FXML
    private Label repPasswordError;
    @FXML
    private DatePicker dateField;
    @FXML
    private Label dateError;
    @FXML
    private Button bAccept;
    @FXML
    private Button bCancel;
    @FXML
    private TextField nameField;
    @FXML
    private ImageView imageUser;
    @FXML
    private Button bFoto;
    private User user;
    FileChooser chooser = new FileChooser();
    
    private BooleanProperty validUserName;
    private BooleanProperty validEmail;
    private BooleanProperty validPassword;
    private BooleanProperty confirmPasswords;
    private BooleanProperty validDate;
    
    private ChangeListener<String> listenerEmail;
    private ChangeListener<String> listenerPassword;
    private ChangeListener<String> listenerPassword2;
    private ChangeListener<LocalDate> listenerDate;
    @FXML
    private Label nameError;
    
    public User getUser(){
        return user;
    }
    
    public void setUser(User u){
        this.user = u;
        if(user != null){
            nameField.setText(user.getNickName());
            emailField.setText(user.getEmail());
            passwordField.setText(user.getPassword());
            repPasswordField.setText(user.getPassword());
            dateField.setValue(user.getBirthdate());
            imageUser.setImage(user.getAvatar());
        }
        
    }
    
    public void initialize(URL url, ResourceBundle rb){
        
        System.out.println("Inicializado");
        
        validEmail = new SimpleBooleanProperty(false);
        validEmail.setValue(Boolean.FALSE);
        
        validUserName = new SimpleBooleanProperty(false);
        validUserName.setValue(Boolean.FALSE);
        
        validPassword = new SimpleBooleanProperty(false);
        validPassword.setValue(Boolean.FALSE);
        
        confirmPasswords = new SimpleBooleanProperty(false);
        confirmPasswords.setValue(Boolean.FALSE);
        
        validDate = new SimpleBooleanProperty(false);
        validDate.setValue(Boolean.FALSE);
        
        emailField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                checkEmail();
                if (!validEmail.get()) {
                    if (listenerEmail == null) {
                        listenerEmail = (a, b, c) -> checkEmail();
                        emailField.textProperty().addListener(listenerEmail);
                    }
                }
            }
        });
        
        passwordField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if(!newVal){
                checkPassword();
                if(!validPassword.get()){
                    if(listenerPassword == null){
                        listenerPassword = (a, b, c) -> checkPassword();
                        passwordField.textProperty().addListener(listenerPassword);
                    }
                }
            }
        });
        
        repPasswordField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if(!newVal){
                checkPasswordsMatch();
                if(!confirmPasswords.get()){
                    if(listenerPassword2 == null){
                        listenerPassword2 = (a, b, c) -> checkPassword();
                        repPasswordField.textProperty().addListener(listenerPassword2);
                    }
                }
            }
        });
        
        dateField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if(!newVal){
                checkDate();
                if(!validDate.get()){
                    if(listenerDate == null){
                        listenerDate = (a, b, c) -> checkPassword();
                        dateField.valueProperty().addListener(listenerDate);
                    }
                }
            }
        });
        
        bCancel.setOnAction( (event) -> {
            bCancel.getScene().getWindow().hide();
        });
    }
 
    @FXML
    private void botonAceptar(ActionEvent e){
        user.setEmail(emailField.getText());
        user.setPassword(passwordField.getText());
        user.setBirthdate(dateField.getValue());
        user.setAvatar(imageUser.getImage());
        
        bAccept.getScene().getWindow().hide();
    }
    
     @FXML
    private void botonCambiaImagen(ActionEvent event) {
        
        imageUser.setImage(new Image(chooser.showOpenDialog(new Stage()).toURI().toString()));
    }
    
    private void checkEmail() {
        String email = emailField.getText();
        boolean isValid = User.checkEmail(email);
        validEmail.set(isValid); 
        showError(isValid, emailField, emailError); 
    }

    //
    private void checkPassword() {
        String password = passwordField.getText();
        boolean isValid = User.checkPassword(password);
        validPassword.set(isValid); 
        showError(isValid, passwordField, passwordError); 
    }
    
    private void checkPasswordsMatch() {
        boolean match = passwordField.getText().equals(repPasswordField.getText());
        confirmPasswords.set(match);
        showError(match, repPasswordField, repPasswordError);
    }
    
    private void checkDate(){
        LocalDate value = dateField.getValue();
        boolean isValid = value.isBefore(LocalDate.now().minus(16, YEARS));
        validDate.set(isValid);
        showError(isValid, dateField, dateError);
    }
    
    private void showError(boolean isValid, Node field, Node errorMessage){
        errorMessage.setVisible(!isValid);
        field.setStyle(((isValid) ? "" : "-fx-background-color: #FCE5E0"));
    }
}
