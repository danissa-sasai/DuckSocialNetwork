package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.domain.User;
import org.example.domain.duck.Duck;
import org.example.domain.duck.DuckType;
import org.example.dto.DuckFilterDTO;
import org.example.service.Service;
import org.example.service.SocialNetworkService;
import org.example.utils.paging.Page;
import org.example.utils.paging.Pageable;

import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class DuckController {
    private SocialNetworkService service;
    ObservableList<User> model = FXCollections.observableArrayList();
    //ObservableList <- lista ce notifica automat GUI -ul atunci cand se schimba continutul ei
    //FXCollections.observableArrayList = metoda ce creeaza o implementare de ObservableList bazata pe un ArrayList,
    // dar cu notificari integrate.

    private final DuckFilterDTO duckFilter = new DuckFilterDTO();

    private int pageSize = 3;
    private int currentPage = 0;
    private int totalNumberOfElements = 0;

    @FXML
    TableView<User> tableView;

    @FXML
    TableColumn<User,String> tableColumnUsername;

    @FXML
    TableColumn<User, DuckType> tableColumnType;

    @FXML
    TableColumn<User,String> tableColumnSpeed;

    @FXML
    TableColumn<User,String> tableColumnStamina;

    @FXML
    ComboBox<DuckType> comboBoxType;

    @FXML
    Button buttonPrevious;

    @FXML
    Button buttonNext;

    @FXML
    Label labelPageNumber;

    private void initYearsCombo() {
        var duckTypes = new ArrayList<DuckType>();

        for(var type : DuckType.values())
            duckTypes.add(type);

        comboBoxType.getItems().setAll(duckTypes);
    }

    public void setService(SocialNetworkService service) {
        System.out.println("Setting service in DuckController");
        this.service = service;
        initModel();
    }

    private void initTypeComboBox() {
        var duckTypes = new ArrayList<DuckType>();
        duckTypes.add(null);
        for(var type : DuckType.values())
            duckTypes.add(type);

        comboBoxType.getItems().setAll(duckTypes);
    }

    @FXML //aici se fac toate chestile care au traba cu javafx
    public void initialize() {
        initTypeComboBox();
        tableColumnUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        tableColumnType.setCellValueFactory(new PropertyValueFactory<>("type"));
        tableColumnSpeed.setCellValueFactory(new PropertyValueFactory<>("speed"));
        tableColumnStamina.setCellValueFactory(new PropertyValueFactory<>("stamina"));

        tableView.setItems(model);

        comboBoxType.getSelectionModel().selectedItemProperty().addListener(o ->{
            DuckType selectedType = comboBoxType.getSelectionModel().getSelectedItem();
            duckFilter.setType(selectedType);
            //System.out.println("Selected Duck Type: " + selectedType);
            currentPage = 0;
            initModel();
        });
    }

    private void initModel() {
        Page<User> page = service.findAllOnPage(new Pageable(currentPage, pageSize),duckFilter);

        int maxPage = (int) Math.ceil(1.0 * page.getTotalNumberOfElements() / pageSize) - 1;
        if(maxPage < 0)
            maxPage = 0;

        if(currentPage > maxPage){
            currentPage = maxPage;
            page =  service.findAllOnPage(new Pageable(currentPage, pageSize),duckFilter);
        }

        totalNumberOfElements = page.getTotalNumberOfElements();
        buttonPrevious.setDisable(currentPage == 0);
        buttonNext.setDisable((currentPage + 1) * pageSize >= totalNumberOfElements);

        var ducks = StreamSupport.stream(page.getElementsOnPage().spliterator(), false)
                .collect(Collectors.toList());
        model.setAll(ducks);

        labelPageNumber.setText("Page " + (currentPage + 1) + " of " + (maxPage + 1));
    }

    public void onNextPage(ActionEvent actionEvent) {
        currentPage ++;
        initModel();
    }

    public void onPreviousPage(ActionEvent actionEvent) {
        currentPage --;
        initModel();
    }


}
