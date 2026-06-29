/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package poiupv;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import static java.time.temporal.ChronoUnit.YEARS;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.converter.LocalDateStringConverter;
import model.NavDAOException;
import model.Navigation;
import model.User;

public class FXMLRegisterController implements Initializable {

    FileChooser chooser = new FileChooser();
    private String path;
    private Navigation nav;
    
    @FXML
    private Label emailError;
    @FXML
    private TextField emailField;
 
    private BooleanProperty validUserName;
    private BooleanProperty existsUserName;
    private BooleanProperty validEmail;
    private BooleanProperty validPassword;
    private BooleanProperty confirmPasswords;
    private BooleanProperty validDate;
    
    private ChangeListener<String> listenerUserName;
    private ChangeListener<String> listenerEmail;
    private ChangeListener<String> listenerPassword;
    private ChangeListener<String> listenerPassword2;
    private ChangeListener<LocalDate> listenerDate;
    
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

    LocalDateStringConverter localDateStringConverter = new LocalDateStringConverter() {
        @Override
        public LocalDate fromString(String value) {
            try {
                return super.fromString(value);
            } catch (Exception e) {
                System.out.println("Exception in fromString");
                return LocalDate.now();
            }
        }
        @Override
        public String toString(LocalDate value) {
            return super.toString(value);
        }
    };
    @FXML
    private Button bAccept;
    @FXML
    private Button bCancel;
    @FXML
    private TextField nameField;
    @FXML
    private Label nameError;
    @FXML
    private ImageView imageUser;
    @FXML
    private Button bChangeFoto1;
    
    
    private void checkUserName() {
        String userName = nameField.getText();
        boolean isValid = User.checkNickName(userName); 
        validUserName.set(isValid); 
        boolean exists = !nav.exitsNickName(userName); 
        existsUserName.set(exists); 
        if(!exists) nameError.setText("Este nombre ya está en uso, elija otro");
            else if(!isValid) nameError.setText("El nombre debe tener entre 6 y 15 carácteres o dígitos sin espacios");
        showError((isValid && exists), nameField, nameError); 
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

    //=========================================================
    // you must initialize here all related with the object 
    @Override
    public void initialize(URL url, ResourceBundle rb) {
       
        try {
            nav = Navigation.getInstance();
        } catch (NavDAOException ex) {
            Logger.getLogger(FXMLRegisterController.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
        path = "src";
        chooser.setInitialDirectory(new File(path));
        
        
        validEmail = new SimpleBooleanProperty(false);
        validEmail.setValue(Boolean.FALSE);
        
        validUserName = new SimpleBooleanProperty(false);
        validUserName.setValue(Boolean.FALSE);
        
        existsUserName = new SimpleBooleanProperty(false);
        existsUserName.setValue(Boolean.FALSE);
        
        validPassword = new SimpleBooleanProperty(false);
        validPassword.setValue(Boolean.FALSE);
        
        confirmPasswords = new SimpleBooleanProperty(false);
        confirmPasswords.setValue(Boolean.FALSE);
        
        validDate = new SimpleBooleanProperty(false);
        validDate.setValue(Boolean.FALSE);
        
        nameField.focusedProperty().addListener((obs, oldVal, newVal) -> {
           if(!newVal){
               checkUserName();
               if(!validUserName.get()){
                   if(listenerUserName == null){
                       listenerUserName = (a, b, c) -> checkUserName();
                       nameField.textProperty().addListener(listenerUserName);
                   }
               }
           } 
        });
        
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
        
        dateField.setConverter(localDateStringConverter);
        
        BooleanBinding validFields = Bindings.and(validEmail, validPassword)
                                                .and(confirmPasswords)
                                                    .and(validDate)
                                                        .and(validUserName)
                                                            .and(existsUserName);
        
        bAccept.disableProperty().bind(Bindings.not(validFields)); 

        bCancel.setOnAction( (event)->{
            bCancel.getScene().getWindow().hide();
        });
    }

    @FXML
    private void botonAceptar(ActionEvent event) throws NavDAOException {
        nav.registerUser(nameField.getText(), emailField.getText(), passwordField.getText(), imageUser.getImage(), dateField.getValue());
        System.out.println(nav.authenticate(nameField.getText(), passwordField.getText()));
        
        nameField.clear();
        emailField.clear();
        passwordField.clear();
        repPasswordField.clear();
        dateField.setValue(null);

        validEmail.setValue(Boolean.FALSE);
        validPassword.setValue(Boolean.FALSE);
        confirmPasswords.setValue(Boolean.FALSE);
        validDate.setValue(Boolean.FALSE);
        
        bAccept.getScene().getWindow().hide();
    }

    @FXML
    private void botonCambiaImagen(ActionEvent event) {
        
        imageUser.setImage(new Image(chooser.showOpenDialog(new Stage()).toURI().toString()));
    }

}