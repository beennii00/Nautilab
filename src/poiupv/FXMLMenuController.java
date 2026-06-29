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
import java.util.Optional;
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
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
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
import poiupv.FXMLDocumentController;
import javafx.scene.shape.Circle;



public class FXMLMenuController implements Initializable {
    private Navigation nav;
    
    private User usuario;
    
    private BooleanProperty validUserName;
    private BooleanProperty validName;
    private BooleanProperty validPassword;
    
    private ChangeListener<String> listenerUserName;
    private ChangeListener<String> listenerPassword;
    
    private TextField nameField;
    private PasswordField passwordField;
    private Label passwordError;
    private Hyperlink linkRegistro;
    @FXML
    private ImageView fotoPerfil;
    @FXML
    private Label nombreUsuario;
    @FXML
    private Button preguntaButton;
    @FXML
    private Button modificarButton;
    @FXML
    private Button resultadosButton;
    @FXML
    private Button cerrarSesionButton;
    
    private FXMLMenuController docController;
   
    private int aciertos;
    private int fallos;
    private Stage stagePrincipal;
    private Stage menuStage;
    
    public User getUsuario(){ return usuario; }
    public void setUsuario(User o){ usuario = o; }
    public void setController(FXMLMenuController o){
        docController = o;
    }
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        Circle clip = new Circle(30,30, 33);
        fotoPerfil.setClip(clip);
        
        
        aciertos = 0;
        fallos = 0;
        
        
        preguntaButton.sceneProperty().addListener((o, ov, nv) -> {
            if(nv != null){
                preguntaButton.getScene().windowProperty().addListener((o1, ov1, nv1) -> {
                    Stage st = (Stage) preguntaButton.getScene().getWindow();
                    st.setOnCloseRequest(e -> {
                        Alert alerta = new Alert(AlertType.CONFIRMATION);
                        alerta.setHeaderText("¿Seguro que quiere salir?");
                        alerta.setContentText("Se guardará el progreso de la sesión de hoy");
                        var res = alerta.showAndWait();
                        
                        if(res.isPresent() && res.get() == ButtonType.OK)guardarSesion();
                        else e.consume();
                    });
                });
            }
        });
    }


    @FXML
    private void proponerPregunta(ActionEvent event) throws IOException{
        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/poiupv/FXMLElegirPreguntas.fxml"));
        Parent root = cargador.load();
        FXMLElegirPreguntasController controlador2 = cargador.getController();
        controlador2.setMenuController(this);
        Stage currentStage = (Stage) preguntaButton.getScene().getWindow();
        controlador2.setMenuStage(currentStage);
        controlador2.setUsuario(usuario);
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Escoger un problema");
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
    }

    @FXML
    private void modificarPerfil(ActionEvent event) throws IOException {
        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/poiupv/FXMLModificarPerfil.fxml"));
        Parent root = cargador.load();
        FXMLModificarPerfilController controladorMP = cargador.getController();
        controladorMP.setUser(usuario);
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Modificar perfil");
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
        
        fotoPerfil.setImage(usuario.getAvatar());
    }

    @FXML
    private void mostrarResultados(ActionEvent event) throws IOException {
        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/poiupv/FXMLResultados.fxml"));
        Parent root = cargador.load();
        FXMLResultadosController controlador2 = cargador.getController();
        controlador2.setUsuario(usuario);
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Mostrar resultados de " + usuario.getNickName());
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.show();
    }

    @FXML
    private void cerrarSesion(ActionEvent event) throws IOException{
        guardarSesion();
        
        Parent root = FXMLLoader.load(getClass().getResource("FXMLInicio.fxml"));
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setTitle("¡Bienvenido a Nautilab!");
        stage.setScene(scene);
        
        
        Stage st = (Stage) preguntaButton.getScene().getWindow();
        st.close();
        
        stage.show();
    }

    public void guardarSesion(){
        usuario.addSession(aciertos, fallos);
        usuario = null;
    }
    
    
    public void cargarDatosUsuario() {
        nombreUsuario.setText(usuario.getNickName());
        fotoPerfil.setImage(usuario.getAvatar());
    }
    
    public void sumarAciertoFallo(boolean acierto){
        if(acierto) aciertos++;
        else fallos++;
    }
    
    public void setStagePrincipal(Stage stage) {
        this.stagePrincipal = stage;
    }
    
    
    public void setMenuStage(Stage stage) {
        this.menuStage = stage;
    }
    
    
}