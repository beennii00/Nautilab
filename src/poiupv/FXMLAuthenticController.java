/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package poiupv;

import java.io.File;
import java.io.IOException;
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
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.converter.LocalDateStringConverter;
import model.NavDAOException;
import model.Navigation;
import model.User;



public class FXMLAuthenticController implements Initializable {
    private Navigation nav;
    
    private User usuario;
    
    private BooleanProperty validUserName;
    private BooleanProperty validName;
    private BooleanProperty validPassword;
    
    private ChangeListener<String> listenerUserName;
    private ChangeListener<String> listenerPassword;
    @FXML
    private TextField nameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label passwordError;
    @FXML
    private Button bIniSesion;
    @FXML
    private Hyperlink linkRegistro;

    private void checkUserName() {
        String userName = nameField.getText();
        boolean isValid = User.checkNickName(userName); 
        validUserName.set(isValid); 
        showError(isValid, nameField, passwordError); 
    }

    private void checkPassword() {
        String password = passwordField.getText();
        boolean isValid = !password.equals("");
        validPassword.set(isValid);
    }
    private void showError(boolean isValid, Node field, Node errorMessage){
        errorMessage.setVisible(!isValid);
        field.setStyle(((isValid) ? "" : "-fx-background-color: #FCE5E0"));
    }
    
    
    public User getUsuario(){ return usuario; }
    private void setUsuario(User o){ usuario = o; }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        usuario = null;
        
        try {
            nav = Navigation.getInstance();
        } catch (NavDAOException ex) {
            Logger.getLogger(FXMLAuthenticController.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        validUserName = new SimpleBooleanProperty(false);
        validUserName.setValue(Boolean.FALSE);
        
        validPassword = new SimpleBooleanProperty(false);
        validPassword.setValue(Boolean.FALSE);
        
        validName = new SimpleBooleanProperty(false);
        validName.setValue(Boolean.FALSE);
        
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
        
        listenerPassword = (a, b, c) -> checkPassword();
                       passwordField.textProperty().addListener(listenerPassword);
        
        
        BooleanBinding validFields = Bindings.and(validUserName, validPassword);
        
        bIniSesion.disableProperty().bind(Bindings.not(validFields)); 
        
    }
    
    @FXML
    private void iniciarSesion(ActionEvent event) {
        String nombre = nameField.getText();
        String password = passwordField.getText();
        User usuarioAux = null;
        
        if(nav.exitsNickName(nombre)){
            usuarioAux = nav.authenticate(nombre, password);
        }
        
        if(usuarioAux != null){
            passwordError.setVisible(false);
            setUsuario(usuarioAux);
            
            nameField.getScene().getWindow().hide();
            
        } else {
            passwordError.setVisible(true);
        }
    }
    
    @FXML
    private void toRegister(ActionEvent e) throws IOException{
        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/poiupv/FXMLRegister.fxml"));
        Parent root = cargador.load();
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Registrarse");
        stage.initModality(Modality.APPLICATION_MODAL);
        linkRegistro.getScene().getWindow().hide();
        stage.show();
    }
    
}