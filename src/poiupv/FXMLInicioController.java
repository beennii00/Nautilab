/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poiupv;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.User;

/**
 *
 * @author eriks
 */
public class FXMLInicioController {

    @FXML
    private Button bIniSesion;
    @FXML
    private Button btRegistrarse;
    
    @FXML
    private void iniciarSesion(ActionEvent e) throws IOException{
        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/poiupv/FXMLAuthentic.fxml"));
        Parent root = cargador.load();
        FXMLAuthenticController controlador2 = cargador.getController();
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Inicio de sesión");
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
        
        User usuarioAuxiliar = controlador2.getUsuario();
        
        if(usuarioAuxiliar != null){
            Stage stage2 = (Stage) bIniSesion.getScene().getWindow();
            FXMLLoader cargador2 = new FXMLLoader(getClass().getResource("/poiupv/FXMLMenu.fxml"));
            Parent root2 = cargador2.load();
            Scene scene2 = new Scene(root2);
            
            FXMLMenuController controladorDoc = cargador2.getController();
            
            controladorDoc.setUsuario(usuarioAuxiliar);
            controladorDoc.cargarDatosUsuario();
            
            
            stage2.setScene(scene2);
            stage2.setTitle("Navegador");
            stage2.setMaximized(false);
            stage2.show();
        }
    }
    
    @FXML
    private void registrarse(ActionEvent e) throws IOException{
        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/poiupv/FXMLRegister.fxml"));
        Parent root = cargador.load();
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Registrarse");
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.show();
    }
    
    
}
