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
import java.util.ArrayList;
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
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.converter.LocalDateStringConverter;
import model.Answer;
import model.NavDAOException;
import model.Navigation;
import model.Problem;
import model.User;

public class FXMLPreguntasController implements Initializable {
    private Navigation nav;
    private List<Problem> listaProblemas;
    private List<Answer> listaRespuestas;
    
    private int[] buffer;
    
    private FXMLMenuController menuController;
    
    private Problem problema;
    
    private BooleanProperty comprobarActivo;
    private BooleanProperty borrarSeleccionActivo;
    
    private boolean acertar;
    private int numProblema = 0;
    
    @FXML
    private Label enunciadoPregunta;
    @FXML
    private RadioButton respuesta1;
    @FXML
    private RadioButton respuesta2;
    @FXML
    private RadioButton respuesta3;
    @FXML
    private RadioButton respuesta4;
    @FXML
    private ToggleGroup respuestas;
    @FXML
    private Button bComprobar;
    @FXML
    private Button bBorrarSeleccion;
    private Stage menuStage;
    private Stage docStage;
    public static int numRandom(int max){
        int r = (int) ((max + 1) * Math.random());
        return r;
    }
    @FXML
    private Button bSalir;
    
    
    
    public void setNumProblema(int n){
        
        if(n == -1) numProblema = numRandom(listaProblemas.size() - 1);
        else numProblema = n;
        
        problema = listaProblemas.get(numProblema);
        listaRespuestas = problema.getAnswers();
        
        enunciadoPregunta.setText(problema.getText());
        
        int i = numRandom(3);
        
        for(int j = 0; j < 4; j++){
            buffer[j] = i;
            i++;
            if(i == 4) i = 0;
        }
        
        respuesta1.setText(listaRespuestas.get(buffer[0]).getText());
        respuesta2.setText(listaRespuestas.get(buffer[1]).getText());
        respuesta3.setText(listaRespuestas.get(buffer[2]).getText());
        respuesta4.setText(listaRespuestas.get(buffer[3]).getText());
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            nav = Navigation.getInstance();
        } catch (NavDAOException ex) {
            Logger.getLogger(FXMLPreguntasController.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        listaProblemas = nav.getProblems();
        
        respuesta1.setDisable(false);
        respuesta2.setDisable(false);
        respuesta3.setDisable(false);
        respuesta4.setDisable(false);
        
        acertar = false;
        
        buffer = new int[4];
        
        comprobarActivo = new SimpleBooleanProperty(false);
        bComprobar.disableProperty().bind(comprobarActivo);
        
        borrarSeleccionActivo = new SimpleBooleanProperty(false);
        bBorrarSeleccion.disableProperty().bind(borrarSeleccionActivo);
        
        bComprobar.disableProperty().bind(Bindings.not(Bindings.or(respuesta1.selectedProperty(), respuesta2.selectedProperty())
                                                        .or(respuesta3.selectedProperty()).or(respuesta4.selectedProperty())));
        
        bComprobar.sceneProperty().addListener((o, ov, nv) -> {
            if(nv != null){
                bComprobar.getScene().windowProperty().addListener((o1, ov1, nv1) -> {
                    Stage st = (Stage) bComprobar.getScene().getWindow();
                    st.setOnCloseRequest(e -> {
                        salirPregunta();
                    });
                });
            }
        });
        
        
    }

    @FXML
    private void comprobarPregunta(ActionEvent event) {
        bComprobar.disableProperty().unbind();
        bComprobar.disableProperty().set(true);
        
        int resCorrecta;
        RadioButton opcionCorrecta, opcionElegida;
        if(listaRespuestas.get(buffer[0]).getValidity()){ resCorrecta = 1; opcionCorrecta = respuesta1; }
        else if(listaRespuestas.get(buffer[1]).getValidity()){ resCorrecta = 2; opcionCorrecta = respuesta2; }
        else if(listaRespuestas.get(buffer[2]).getValidity()){ resCorrecta = 3; opcionCorrecta = respuesta3; }
        else{ resCorrecta = 4; opcionCorrecta = respuesta4; }
        
        if(respuesta1.selectedProperty().get()) opcionElegida = respuesta1;
        else if(respuesta2.selectedProperty().get()) opcionElegida = respuesta2;
        else if(respuesta3.selectedProperty().get()) opcionElegida = respuesta3;
        else opcionElegida = respuesta4;
        
        if(opcionCorrecta.isSelected()) acertar = true;
        else opcionElegida.setStyle("-fx-text-fill: red;");
        
        opcionCorrecta.setStyle("-fx-text-fill: green;");
        
        respuesta1.setDisable(true); respuesta1.setOpacity(1);
        respuesta2.setDisable(true); respuesta2.setOpacity(1);
        respuesta3.setDisable(true); respuesta3.setOpacity(1);
        respuesta4.setDisable(true); respuesta4.setOpacity(1);
        
        comprobarActivo.set(true);
        borrarSeleccionActivo.set(true);
    }

    @FXML
    private void borrarSeleccion(ActionEvent event) {
        respuestas.getSelectedToggle().setSelected(false);
    }

    @FXML
    private void salir(ActionEvent event) {
        salirPregunta();
    }
    
    public void setMenuController(FXMLMenuController o) {
        this.menuController = o;
    }
    
    public void setDocStage(Stage o) {
        this.docStage = o;
    }
    
    public void setMenuStage(Stage o) {
        this.menuStage = o;
    }
    
    private void salirPregunta(){
        if(!comprobarActivo.get()){
            Alert alerta = new Alert(AlertType.CONFIRMATION);
            alerta.setTitle("Salir sin guardar");
            alerta.setHeaderText("¡Cuidado!");
            alerta.setContentText("Está a punto de salir sin guardar su respuesta, ¿Está seguro?");
            
            Optional<ButtonType> resultado = alerta.showAndWait();
            
            if(resultado.isPresent() && resultado.get() == ButtonType.OK) {
                Stage preguntasSt = (Stage) bSalir.getScene().getWindow();
                preguntasSt.close();
                if (docStage != null) {
                    docStage.close();
                }
                menuStage.show();
            }
            
        } else {
            menuController.sumarAciertoFallo(acertar);
            Stage preguntasSt = (Stage) bSalir.getScene().getWindow();
            preguntasSt.close();
            if (docStage != null) {
                docStage.close();
            }
            menuStage.show();
        }
    }
}