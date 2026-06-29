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
import java.time.LocalDateTime;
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
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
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
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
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
import model.Session;
import model.User;



public class FXMLResultadosController implements Initializable {
    private Navigation nav;
    private User usuario;
    
    private ObservableList<Session> datos;
    
    private FilteredList<Session> datosFiltrados;
    
    private BooleanProperty filtroAplicado;
    
    @FXML
    private Label textoSesiones;
    @FXML
    private ListView<Session> listView;
    @FXML
    private DatePicker datePicker;
    @FXML
    private Button bQuitar;
    @FXML
    private Button bFiltrar;    

    public void setUsuario(User o){ 
        usuario = o;
        if(usuario != null){
            textoSesiones.setText("Sesiones de " + usuario.getNickName());
            
            List<Session> sesiones = usuario.getSessions();
            
            datos.addAll(sesiones);
            
            
        }
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            nav = Navigation.getInstance();
        } catch (NavDAOException ex) {
            Logger.getLogger(FXMLResultadosController.class.getName()).log(Level.SEVERE, null, ex);
        }
        datos = listView.getItems();
        
        datosFiltrados = new FilteredList(datos, s -> true);
        listView.setItems(datosFiltrados);
        
        filtroAplicado = new SimpleBooleanProperty(false);
        
        listView.setCellFactory(c -> new celdaSesion());
        
        bFiltrar.disableProperty().bind(Bindings.or(datePicker.valueProperty().isNull(), filtroAplicado));
        datePicker.disableProperty().bind(filtroAplicado);
        bQuitar.disableProperty().bind(Bindings.not(filtroAplicado));
    }

    @FXML
    private void filtrar(ActionEvent event) {
        filtroAplicado.set(true);
        
        LocalDate filtro = datePicker.getValue();
        
        datosFiltrados.setPredicate(c -> {
            LocalDate datoFiltrado = (LocalDate) c.getTimeStamp().toLocalDate();
            if(filtro.isEqual(datoFiltrado) || filtro.isBefore(datoFiltrado)) return true;
            else return false;
        });
    }

    @FXML
    private void quitarFiltro(ActionEvent event) {
        filtroAplicado.set(false);
        datePicker.setValue(null);
        datosFiltrados.setPredicate(c -> true);
    }

    @FXML
    private void salir(ActionEvent event) {
        Stage st = (Stage) bQuitar.getScene().getWindow();
        st.close();
    }
    
    class celdaSesion extends ListCell<Session> {
            
        @Override
        protected void updateItem(Session t, boolean bln) {
            super.updateItem(t, bln);
            if (t == null || bln) {
                setText(null);
            } else {
                LocalDateTime fecha = t.getTimeStamp();
                int aciertos = t.getHits();
                int fallos = t.getFaults();
                setText(fecha + " - Aciertos: " + aciertos + ", Fallos: " + fallos);
            }
        }
    }
}