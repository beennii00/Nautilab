/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package poiupv;

import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.ComboBoxListCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import poiupv.Poi;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.stage.Modality;
import model.User;
import javafx.scene.Cursor;
import javafx.geometry.Rectangle2D;

/**
 *
 * @author jsoler
 */
public class FXMLDocumentController implements Initializable {

    
    private final HashMap<String, Poi> hm = new HashMap<>();
    private ObservableList<Poi> data;
    
    private Group zoomGroup;
    @FXML
    private Button marcarBoton;
    @FXML
    private Button trazarLineaBoton;
    @FXML
    private Button trazarArcoBoton;
    @FXML
    private Button escribirBoton;
    @FXML
    private Button borrarTodoBoton;
    
    private User usuario;
    
    private ListView<Poi> map_listview;
    private List<Circle> selectedCircles = new ArrayList<>();
    private boolean modoLineaActivo = false;
    private Point2D primerPunto = null; 
    @FXML
    private ScrollPane map_scrollpane;
    @FXML
    private Slider zoom_slider;
    @FXML
    private MenuButton map_pin;
    @FXML
    private MenuItem pin_info;
    @FXML
    private SplitPane splitPane;
    @FXML
    private Label mousePosition;
    @FXML
    private Pane mapaPane;
    private boolean modoMarcarActivo = false;
    @FXML
    private ColorPicker color_Picker;
    @FXML
    private Label coordTooltip;
    @FXML
    private Button borrarMarcaBoton;
    @FXML
    private ComboBox<String> grosorComboBox;
    
    private boolean modoEscrituraActivo = false;
    
    
    private User usuarioConectado;
    
    @FXML
    private ImageView fotoPerfil;
    @FXML
    private Label menuUsuario;
    
    private Line lineaTemporal = null;
    private boolean modoArcoActivo = false;
    private Arc arcoTemporal = null;
    private Point2D centroArco = null;
    
    @FXML
    private ComboBox<Integer> tamañoTextoComboBox;
    private List<TextField> textosEscritos = new ArrayList<>();
    private TextField textFieldSeleccionado = null;
    private Button medirBoton;
    private boolean modoMedirActivo = false;
    private Point2D puntoInicioMedida = null;
    private Line lineaMedicion = null;
    private Group compasGroup = null;
    private Circle puntaA = null;
    private Circle puntaB = null;
    private Line lineaCompas = null;
    private boolean modoCompasActivo = false;
    @FXML
    private Button compasBoton;
    
    private Button bPreguntas;
    
    private Stage stageC;
    
    private int aciertos;
    private int fallos;
    private boolean modoLatLongActivo = false;
    private FXMLDocumentController docController;
    @FXML
    private Button latLongBoton;
        
    @FXML
    void zoomIn(ActionEvent event) {
        
        double sliderVal = zoom_slider.getValue();
        zoom_slider.setValue(sliderVal += 0.1);
    }

    @FXML
    void zoomOut(ActionEvent event) {
        double sliderVal = zoom_slider.getValue();
        zoom_slider.setValue(sliderVal + -0.1);
    }
    
    private void zoom(double scaleValue) {
        
        double scrollH = map_scrollpane.getHvalue();
        double scrollV = map_scrollpane.getVvalue();
        
        zoomGroup.setScaleX(scaleValue);
        zoomGroup.setScaleY(scaleValue);
        
        map_scrollpane.setHvalue(scrollH);
        map_scrollpane.setVvalue(scrollV);
    }
    
    
    public void setUsuario(User o){ 
        usuario = o;
        if(usuario != null){
            menuUsuario.setText(usuario.getNickName());
            fotoPerfil.setImage(usuario.getAvatar());
        }
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        double radius = fotoPerfil.getFitWidth() / 2.0;

        Circle clip = new Circle(radius, radius, radius);  
        fotoPerfil.setClip(clip);
        
        zoom_slider.setMin(0.5);
        zoom_slider.setMax(1.5);
        zoom_slider.setValue(1.0);
        zoom_slider.valueProperty().addListener((o, oldVal, newVal) -> zoom((Double) newVal));

        
        grosorComboBox.getItems().addAll("resources/fucck.png", "/resources/893454-200.png", "/resources/1143439-200.png");
        grosorComboBox.setCellFactory(c -> new ImagenTabCell());
        grosorComboBox.setButtonCell(new ImagenTabCell());
    
        tamañoTextoComboBox.getItems().addAll(12, 14, 16, 18, 20, 24, 28, 32);
        tamañoTextoComboBox.setValue(14);
        tamañoTextoComboBox.setOnAction(e -> {
            if (textFieldSeleccionado != null) {
                int nuevoTam = tamañoTextoComboBox.getValue();
                String colorHex = toRgbString(color_Picker.getValue());
                textFieldSeleccionado.setStyle("-fx-font-size: " + nuevoTam + "px; -fx-text-fill: " + colorHex + "; -fx-control-inner-background: white;");
            }
        });
    
        color_Picker.setOnAction(e -> {
            if (textFieldSeleccionado != null) {
                int nuevoTam = tamañoTextoComboBox.getValue();
                String colorHex = toRgbString(color_Picker.getValue());
                textFieldSeleccionado.setStyle("-fx-font-size: " + nuevoTam + "px; -fx-text-fill: " + colorHex + "; -fx-control-inner-background: white;");
            } else {
                for (Circle c : selectedCircles) {
                    c.setFill(color_Picker.getValue());
                }
            }
        });
    
        Group contentGroup = new Group();
        zoomGroup = new Group();
        contentGroup.getChildren().add(zoomGroup);
        mapaPane = new Pane();
        mapaPane.getChildren().add(map_scrollpane.getContent());
        zoomGroup.getChildren().add(mapaPane);
        map_scrollpane.setContent(contentGroup);
        Button transportador = new Button();
        transportador.getStyleClass().add("transportador");
        zoomGroup.getChildren().add(transportador);
        transportador.setLayoutX(100);
        transportador.setLayoutY(100);
    
        transportador.setOnMousePressed(e -> {
            Point2D offset = new Point2D(e.getX(), e.getY());
            transportador.setUserData(offset);
            e.consume();
        });
    transportador.setOnMouseDragged(e -> {
        Point2D offset = (Point2D) transportador.getUserData();

        Point2D mouseInZoomGroup = zoomGroup.sceneToLocal(e.getSceneX(), e.getSceneY());

        transportador.setLayoutX(mouseInZoomGroup.getX() - offset.getX());
        transportador.setLayoutY(mouseInZoomGroup.getY() - offset.getY());

        e.consume();
    });
    
    
    mapaPane.setOnMouseClicked(e -> {
        if (modoLatLongActivo) {
            
            Point2D pos = mapaPane.sceneToLocal(e.getSceneX(), e.getSceneY());

            Line horizontal = new Line(0, pos.getY(), mapaPane.getWidth(), pos.getY());
            horizontal.setStroke(Color.RED);
            horizontal.setStrokeWidth(1.5);

            Line vertical = new Line(pos.getX(), 0, pos.getX(), mapaPane.getHeight());
            vertical.setStroke(Color.BLUE);
            vertical.setStrokeWidth(1.5);

            mapaPane.getChildren().add(vertical);
            mapaPane.getChildren().add(horizontal);
            
            System.out.println("Latitud (Y): " + pos.getY());
            System.out.println("Longitud (X): " + pos.getX());

            modoLatLongActivo = false;
            latLongBoton.setStyle("");
            mapaPane.setCursor(Cursor.DEFAULT);
        }
        if (modoMarcarActivo) return;
        for (Circle c : selectedCircles) {
            c.setStroke(Color.BLACK);
            c.setStrokeWidth(1);
        }
        selectedCircles.clear();

        if (modoEscrituraActivo) {
            añadirTexto(e);
        }
        if (modoCompasActivo) {
    if (compasGroup == null) {
        Point2D pos = mapaPane.sceneToLocal(e.getSceneX(), e.getSceneY());

        puntaA = new Circle(pos.getX(), pos.getY(), 6, Color.BLUE);
        puntaB = new Circle(pos.getX(), pos.getY(), 6, Color.BLUE);
        lineaCompas = new Line(pos.getX(), pos.getY(), pos.getX(), pos.getY());
        lineaCompas.setStrokeWidth(2);
        lineaCompas.setStroke(Color.DARKBLUE);

        compasGroup = new Group(lineaCompas, puntaA, puntaB);
        zoomGroup.getChildren().add(compasGroup); 
        compasGroup.setOnScroll(ev -> {
        double rotation = compasGroup.getRotate();
        compasGroup.setRotate(rotation + ev.getDeltaY() * 0.1); 
    ev.consume();
});
        puntaB.setOnMouseDragged(ev -> {
    Point2D nueva = zoomGroup.sceneToLocal(ev.getSceneX(), ev.getSceneY());
    puntaB.setCenterX(nueva.getX());
    puntaB.setCenterY(nueva.getY());
    lineaCompas.setEndX(nueva.getX());
    lineaCompas.setEndY(nueva.getY());
    ev.consume();
});


puntaA.setOnMouseDragged(ev -> {
    Point2D centro = new Point2D(puntaB.getCenterX(), puntaB.getCenterY());
    Point2D raton = zoomGroup.sceneToLocal(ev.getSceneX(), ev.getSceneY());

    double dx = puntaA.getCenterX() - centro.getX();
    double dy = puntaA.getCenterY() - centro.getY();
    double radio = Math.hypot(dx, dy); 

    double ndx = raton.getX() - centro.getX();
    double ndy = raton.getY() - centro.getY();
    double angle = Math.atan2(ndy, ndx);

    double nuevaX = centro.getX() + radio * Math.cos(angle);
    double nuevaY = centro.getY() + radio * Math.sin(angle);

    puntaA.setCenterX(nuevaX);
    puntaA.setCenterY(nuevaY);
    lineaCompas.setStartX(nuevaX);
    lineaCompas.setStartY(nuevaY);

    ev.consume();
});

        compasGroup.setOnMousePressed(ev -> {
        Point2D mouseLocal = zoomGroup.sceneToLocal(ev.getSceneX(), ev.getSceneY());
        compasGroup.setUserData(mouseLocal);
        ev.consume();
        });

        compasGroup.setOnMouseDragged(ev -> {
        Point2D old = (Point2D) compasGroup.getUserData();
        Point2D current = zoomGroup.sceneToLocal(ev.getSceneX(), ev.getSceneY());


        double dx = current.getX() - old.getX();
        double dy = current.getY() - old.getY();

        puntaA.setCenterX(puntaA.getCenterX() + dx);
        puntaA.setCenterY(puntaA.getCenterY() + dy);
        puntaB.setCenterX(puntaB.getCenterX() + dx);
        puntaB.setCenterY(puntaB.getCenterY() + dy);
        lineaCompas.setStartX(puntaA.getCenterX());
        lineaCompas.setStartY(puntaA.getCenterY());
        lineaCompas.setEndX(puntaB.getCenterX());
        lineaCompas.setEndY(puntaB.getCenterY());

        compasGroup.setUserData(current);
        ev.consume();
        });

        modoCompasActivo = false;
        compasBoton.setStyle("");
        mapaPane.setCursor(Cursor.DEFAULT);
        }
        e.consume();
        }
        
        });
        


    mapaPane.setOnMousePressed(e -> {
        if (modoLineaActivo) {
            Point2D inicio = mapaPane.sceneToLocal(e.getSceneX(), e.getSceneY());
            lineaTemporal = new Line(inicio.getX(), inicio.getY(), inicio.getX(), inicio.getY());
            lineaTemporal.setStroke(color_Picker.getValue());
            lineaTemporal.setStrokeWidth(obtenerGrosorDesdeComboBox());
            mapaPane.getChildren().add(lineaTemporal);
            e.consume();
        }
        if (modoArcoActivo) {
        map_scrollpane.setPannable(false);
        centroArco = mapaPane.sceneToLocal(e.getSceneX(), e.getSceneY());

        arcoTemporal = new Arc();
        arcoTemporal.setCenterX(centroArco.getX());
        arcoTemporal.setCenterY(centroArco.getY());
        arcoTemporal.setStartAngle(0);
        arcoTemporal.setLength(90); 
        arcoTemporal.setType(ArcType.OPEN);
        arcoTemporal.setFill(null);
        arcoTemporal.setStroke(color_Picker.getValue());
        arcoTemporal.setStrokeWidth(obtenerGrosorDesdeComboBox());

        mapaPane.getChildren().add(arcoTemporal);
        e.consume();
        
        }
    });

    mapaPane.setOnMouseDragged(e -> {
        if (modoLineaActivo && lineaTemporal != null) {
            Point2D actual = mapaPane.sceneToLocal(e.getSceneX(), e.getSceneY());
            lineaTemporal.setEndX(actual.getX());
            lineaTemporal.setEndY(actual.getY());
            e.consume();
        }
        if (modoArcoActivo && arcoTemporal != null && centroArco != null) {
        Point2D actual = mapaPane.sceneToLocal(e.getSceneX(), e.getSceneY());

        double dx = actual.getX() - centroArco.getX();
        double dy = actual.getY() - centroArco.getY();
        double radio = Math.sqrt(dx * dx + dy * dy);

        arcoTemporal.setRadiusX(radio);
        arcoTemporal.setRadiusY(radio);

        double angle = Math.toDegrees(Math.atan2(-dy, dx)); 
        arcoTemporal.setStartAngle(angle);
        }
        
    });

    mapaPane.setOnMouseReleased(e -> {
        if (modoLineaActivo && lineaTemporal != null) {
            lineaTemporal = null;
            modoLineaActivo = false;
            trazarLineaBoton.setStyle("");
            mapaPane.setCursor(Cursor.DEFAULT);
            e.consume();
        }
        if (modoArcoActivo && arcoTemporal != null) {
        map_scrollpane.setPannable(true);
        arcoTemporal = null;
        centroArco = null;
        modoArcoActivo = false;
        trazarArcoBoton.setStyle("");
        mapaPane.setCursor(Cursor.DEFAULT);
        e.consume();
        }
        
    });

        map_scrollpane.setContent(contentGroup);
    }
    private void añadirTexto(MouseEvent e) {
    Point2D coords = mapaPane.sceneToLocal(e.getSceneX(), e.getSceneY());
    Label editableLabel = new Label("Texto");
    editableLabel.setLayoutX(coords.getX());
    editableLabel.setLayoutY(coords.getY());
    int fontSize = tamañoTextoComboBox.getValue();
    String colorHex = toRgbString(color_Picker.getValue());
    editableLabel.setStyle("-fx-font-size: " + fontSize + "px; -fx-text-fill: " + colorHex + ";");

    editableLabel.setOnMouseClicked(ev -> {
        if (ev.getClickCount() == 2) {
            TextField editor = new TextField(editableLabel.getText());
            textFieldSeleccionado = editor;
            editor.setLayoutX(editableLabel.getLayoutX());
            editor.setLayoutY(editableLabel.getLayoutY());
            editor.setStyle("-fx-font-size: " + fontSize + "px; -fx-text-fill: " + colorHex + "; -fx-control-inner-background: white;");

            editor.setOnAction(ae -> finishEdit(editor, editableLabel));
            editor.focusedProperty().addListener((obs, oldVal, newVal) -> {
                if (!newVal) {
                    finishEdit(editor, editableLabel);
                    textFieldSeleccionado = null;
                }
            });

            mapaPane.getChildren().remove(editableLabel);
            mapaPane.getChildren().add(editor);
            editor.requestFocus();
        }
    });

    mapaPane.getChildren().add(editableLabel);
    modoEscrituraActivo = false;
    escribirBoton.setStyle("");
    mapaPane.setCursor(Cursor.DEFAULT);
    }
    @FXML
    private void showPosition(MouseEvent event) {
        mousePosition.setText("sceneX: " + (int) event.getSceneX() + ", sceneY: " + (int) event.getSceneY() + "\n"
                + "         X: " + (int) event.getX() + ",          Y: " + (int) event.getY());
    }

    private void closeApp(ActionEvent event) {
        ((Stage) zoom_slider.getScene().getWindow()).close();
    }

    @FXML
    private void about(ActionEvent event) {
        Alert mensaje = new Alert(Alert.AlertType.INFORMATION);
        Stage dialogStage = (Stage) mensaje.getDialogPane().getScene().getWindow();
        dialogStage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));
        mensaje.setTitle("Acerca de");
        mensaje.setHeaderText("IPC - 2025");
        mensaje.showAndWait();
    }

    @FXML
    private void addPoi(MouseEvent event) {
    Point2D localCoords = mapaPane.sceneToLocal(event.getSceneX(), event.getSceneY());
    double x = localCoords.getX();
    double y = localCoords.getY();

    if (modoMarcarActivo) {
        Circle punto = new Circle(5);
        punto.setFill(color_Picker.getValue());
        punto.setStroke(Color.BLACK);
        punto.setStrokeWidth(1);
        punto.setLayoutX(x);
        punto.setLayoutY(y);
        punto.setMouseTransparent(true);
        punto.setOnMouseEntered(e -> {
            coordTooltip.setText("X: " + x + ", Y: " + y);
            coordTooltip.setLayoutX(x + 10);
            coordTooltip.setLayoutY(y - 20);
            coordTooltip.setVisible(true);
        });

        punto.setOnMouseExited(e -> coordTooltip.setVisible(false));

        punto.setOnMouseClicked(e -> {
            e.consume(); 
            if (modoLatLongActivo) {
                dibujarLineasLatLong(punto);
                modoLatLongActivo = false;
                latLongBoton.setStyle("");
                mapaPane.setCursor(Cursor.DEFAULT);
                return;
            }

            if (!selectedCircles.contains(punto)) {
                selectedCircles.add(punto);
                punto.setStroke(Color.BLUE);
                punto.setStrokeWidth(3);
            } else {
                selectedCircles.remove(punto);
                punto.setStroke(Color.BLACK);
                punto.setStrokeWidth(1);
            }
            actualizarEstadoBotonBorrar();
        });
        punto.setMouseTransparent(modoLatLongActivo);
        mapaPane.getChildren().add(punto);

    } else if (modoLineaActivo) {
        if (primerPunto == null) {
            primerPunto = new Point2D(x, y);
        } else {
            Point2D segundoPunto = new Point2D(x, y);

            Line linea = new Line(primerPunto.getX(), primerPunto.getY(), segundoPunto.getX(), segundoPunto.getY());

            String valor = grosorComboBox.getValue();
            if (valor != null && !valor.isEmpty()) {
                try {
                    linea.setStrokeWidth(Double.parseDouble(valor));
                } catch (NumberFormatException e) {
                    linea.setStrokeWidth(2.0);
                }
            } else {
                linea.setStrokeWidth(2.0);
            }

            linea.setStroke(Color.BLACK);
            mapaPane.getChildren().add(linea);
            primerPunto = null; 
        }
    }    
    }
    
    @FXML
    private void marcarPunto(ActionEvent event) {
        boolean activar = !modoMarcarActivo;
    desactivarTodosLosModos();

    if (activar) {
        modoMarcarActivo = true;
        marcarBoton.setStyle("-fx-background-color: #cce5ff;");
    }
    }

    @FXML
    private void borrarMarcaSeleccionada(ActionEvent event) {
        for (Circle c : selectedCircles) {
            mapaPane.getChildren().remove(c);
        }
        selectedCircles.clear();
        actualizarEstadoBotonBorrar();
    }
    
    private void actualizarEstadoBotonBorrar() {
        borrarMarcaBoton.setDisable(selectedCircles.isEmpty());
    }

    @FXML
    private void activarModoLinea(ActionEvent event) {
        boolean activar = !modoLineaActivo;
        desactivarTodosLosModos();

        if (activar) {
            modoLineaActivo = true;
            trazarLineaBoton.setStyle("-fx-background-color: #cce5ff;");
            mapaPane.setCursor(Cursor.CROSSHAIR);
        }
    }

    @FXML
    private void trazarArco(ActionEvent event) {
        boolean activar = !modoArcoActivo;
    desactivarTodosLosModos();

    if (activar) {
        modoArcoActivo = true;
        trazarArcoBoton.setStyle("-fx-background-color: #cce5ff;");
        mapaPane.setCursor(Cursor.CROSSHAIR);
    } else {
        centroArco = null;
        arcoTemporal = null;
    }
    }

    @FXML
    private void escribirTexto(ActionEvent event) {
        boolean activar = !modoEscrituraActivo;
    desactivarTodosLosModos();

    if (activar) {
        modoEscrituraActivo = true;
        escribirBoton.setStyle("-fx-background-color: #cce5ff;");
        mapaPane.setCursor(Cursor.TEXT);
    }
    }

    @FXML
    private void borrarTodo(ActionEvent event) {
        Node imagenBase = mapaPane.getChildren().get(0);
        mapaPane.getChildren().clear();
        mapaPane.getChildren().add(imagenBase);
    }

    @FXML
    private void activarModoCompas(ActionEvent event) {
        boolean activar = !modoCompasActivo;
    desactivarTodosLosModos();

    if (activar) {
        modoCompasActivo = true;
        compasBoton.setStyle("-fx-background-color: #cce5ff;");
        mapaPane.setCursor(Cursor.CROSSHAIR);
    } else {
        modoCompasActivo = false;
        compasBoton.setStyle("");
        mapaPane.setCursor(Cursor.DEFAULT);
    }
    }

    @FXML
    private void onMapaClicked(MouseEvent event) {
        if (modoEscrituraActivo) {
        double x = event.getX();
        double y = event.getY();

        int fontSize = tamañoTextoComboBox.getValue();
        Color fxColor = color_Picker.getValue();
        String colorHex = toRgbString(fxColor);

        Label editableLabel = new Label("Texto");
        editableLabel.setLayoutX(x);
        editableLabel.setLayoutY(y);
        editableLabel.setStyle("-fx-font-size: " + fontSize + "px; -fx-text-fill: " + colorHex + ";");

        editableLabel.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                TextField editor = new TextField(editableLabel.getText());
                editor.setLayoutX(editableLabel.getLayoutX());
                editor.setLayoutY(editableLabel.getLayoutY());

                editor.setStyle("-fx-font-size: " + fontSize + "px; " +
                "-fx-text-fill: " + colorHex + "; " +
                "-fx-control-inner-background: white;");

                editor.setOnAction(ev -> finishEdit(editor, editableLabel));
                editor.focusedProperty().addListener((obs, oldVal, newVal) -> {
                    if (!newVal) {
                        finishEdit(editor, editableLabel);
                    }
                });

                mapaPane.getChildren().remove(editableLabel);
                mapaPane.getChildren().add(editor);
                editor.requestFocus();
            }
        });

        mapaPane.getChildren().add(editableLabel);
        modoEscrituraActivo = false;
        escribirBoton.setStyle(""); 
        mapaPane.setCursor(Cursor.DEFAULT);
    }
    }

    

    @FXML
    private void activarModoLatLong(ActionEvent event) {
        boolean activar = !modoLatLongActivo;
        desactivarTodosLosModos();
        if (activar) {
            modoLatLongActivo = true;
            latLongBoton.setStyle("-fx-background-color: #cce5ff;");
            mapaPane.setCursor(Cursor.CROSSHAIR);
        }
        
    }

    class ImagenTabCell extends ComboBoxListCell <String> {
        private ImageView view = new ImageView();
        private Image imagen;
        @Override
        public void updateItem(String t, boolean bln) {
            super.updateItem(t, bln);
            if (t == null || bln) {
                setText(null);
                setGraphic(null);
            } else {
                imagen = new Image(t,25,25,true,true);
                view.setImage(imagen);
                setGraphic(view);
                setText(null);
            }
        }
    }
    private void finishEdit(TextField editor, Label label) {
        String nuevoTexto = editor.getText();
    int nuevoTam = tamañoTextoComboBox.getValue(); 
    String colorHex = toRgbString(color_Picker.getValue());

    label.setText(nuevoTexto);
    label.setLayoutX(editor.getLayoutX());
    label.setLayoutY(editor.getLayoutY());

    label.setStyle("-fx-font-size: " + nuevoTam + "px; " +
                   "-fx-text-fill: " + colorHex + ";");

    mapaPane.getChildren().remove(editor);
    mapaPane.getChildren().add(label);
    }
    
    private String toRgbString(Color c) {
    return "rgb(" + 
           ((int)(c.getRed()*255)) + "," + 
           ((int)(c.getGreen()*255)) + "," + 
           ((int)(c.getBlue()*255)) + ")";
}
    private double obtenerGrosorDesdeComboBox() {
        String valor = grosorComboBox.getValue();
        if (valor == null) return 2.0; 

        switch (valor) {
            case "resources/fucck.png":
                return 10.0;
            case "/resources/893454-200.png":
                return 6.0;
            case "/resources/1143439-200.png":
                return 2.0;
            default:
                return 2.0;
        }
    }
    
    private void desactivarTodosLosModos() {
        modoMarcarActivo = false;
        modoLineaActivo = false;
        modoArcoActivo = false;
        modoEscrituraActivo = false;
        modoCompasActivo = false;
        modoLatLongActivo = false;
        compasBoton.setStyle("");
        marcarBoton.setStyle("");
        trazarLineaBoton.setStyle("");
        trazarArcoBoton.setStyle("");
        escribirBoton.setStyle("");
        latLongBoton.setStyle("");
        
        mapaPane.setCursor(Cursor.DEFAULT);
        actualizarTransparenciaPuntos();
    }
    private Stage mainStage;

    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }
    private void actualizarTransparenciaPuntos() {
        for (Node node : mapaPane.getChildren()) {
            if (node instanceof Circle) {
                node.setMouseTransparent(modoLatLongActivo);
            }
        }
    }
    private void dibujarLineasLatLong(Circle punto) {
    double centerX = punto.getLayoutX();
    double centerY = punto.getLayoutY();

    double anchoMapa = mapaPane.getWidth();
    double altoMapa = mapaPane.getHeight();

    Line vertical = new Line(centerX, 0, centerX, altoMapa);
    Line horizontal = new Line(0, centerY, anchoMapa, centerY);

    vertical.setStroke(Color.BLUE);
    vertical.setStrokeWidth(1.5);
    horizontal.setStroke(Color.RED);
    horizontal.setStrokeWidth(1.5);

    vertical.setMouseTransparent(true);
    horizontal.setMouseTransparent(true);

    mapaPane.getChildren().addAll(vertical, horizontal);
}


}