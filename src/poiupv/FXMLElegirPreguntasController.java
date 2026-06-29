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
import javafx.collections.ObservableList;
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
import javafx.scene.control.ListView;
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


public class FXMLElegirPreguntasController implements Initializable {
    private Navigation nav;
    private List<Problem> listaProblemas;
    private ObservableList<String> data;
    
    private FXMLMenuController menuController;
    @FXML
    private ListView<String> listView;
    @FXML
    private Button bProblemaSel;
    private Stage menuStage;
    private Stage documentStage;
    private User usuario;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            nav = Navigation.getInstance();
        } catch (NavDAOException ex) {
            Logger.getLogger(FXMLElegirPreguntasController.class.getName()).log(Level.SEVERE, null, ex);
        }

        listaProblemas = nav.getProblems();
        data = listView.getItems();
        for(int i = 0; i < listaProblemas.size(); i++) data.add(listaProblemas.get(i).getText());
        
        bProblemaSel.disableProperty().bind(listView.getSelectionModel().selectedItemProperty().isNull());
    }

    @FXML
    private void azar(ActionEvent event) throws IOException {
        abrirProblema(-1);
    }

    @FXML
    private void seleccionado(ActionEvent event) throws IOException {
        abrirProblema(listView.getSelectionModel().getSelectedIndex());
    }

    @FXML
    private void salir(ActionEvent event) {
        Stage st = (Stage) bProblemaSel.getScene().getWindow();
        st.close();
    }
    
    private void abrirProblema(int indiceProblema) throws IOException{
        FXMLLoader cargadorDoc = new FXMLLoader(getClass().getResource("/poiupv/FXMLDocument.fxml"));
        Parent rootDoc = cargadorDoc.load();
        FXMLDocumentController controladorDoc = cargadorDoc.getController();
        controladorDoc.setUsuario(usuario);

        Scene sceneDoc = new Scene(rootDoc);
        Stage stageDoc = new Stage();
        stageDoc.setScene(sceneDoc);
        stageDoc.setTitle("Documento principal");
        stageDoc.setMaximized(true);
        controladorDoc.setMainStage(stageDoc); 
        stageDoc.show();
        
        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/poiupv/FXMLPreguntas.fxml"));
        Parent root = cargador.load();
        FXMLPreguntasController controlador2 = cargador.getController();
        controlador2.setMenuStage(menuStage);
        controlador2.setMenuController(menuController);
        controlador2.setDocStage(stageDoc);
        controlador2.setNumProblema(indiceProblema);
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Problema " + (indiceProblema + 1));
        
        Stage st = (Stage) bProblemaSel.getScene().getWindow();
        st.close();
        
        menuStage.hide();
        
        stage.show();
    }
    
    public void setMenuController(FXMLMenuController o) {
        menuController = o;
    }        

    
    public void setMenuStage(Stage stage) {
        this.menuStage = stage;
    }
    
    public void setDocumentStage(Stage stage) {
        this.documentStage = stage;
    }
    
    public User getUsuario(){ return usuario; }
    public void setUsuario(User o){ usuario = o; }
}