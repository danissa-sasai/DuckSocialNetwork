package org.example;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

import org.example.controller.DuckController;
import org.example.domain.Friendship;
import org.example.domain.User;
import org.example.domain.duck.Duck;
import org.example.domain.event.Event;
import org.example.domain.flock.Flock;
import org.example.repo.DB.DBEventRepo;
import org.example.repo.DB.DBFlockRepo;
import org.example.repo.DB.DBFriendshipRepo;
import org.example.repo.DB.DBUserRepo;
import org.example.repo.Repo;
import org.example.repo.UserRepo;
import org.example.service.Service;
import org.example.service.SocialNetworkService;
import org.example.validators.ValidationStrategy;
import org.example.validators.Validator;
import org.example.validators.ValidatorFactory;


public class HelloApplication extends Application {
    DBUserRepo userRepo;
    Repo<Friendship> repoFriendships;
    Repo<Flock<? extends Duck>> repoFlocks;
    Repo<Event> repoEvents;
    SocialNetworkService service;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException, SQLException {
        String username="postgres";
        String password="danissa";
        String url="jdbc:postgresql://localhost:5432/DuckSocialNetwork";

        this.userRepo = new DBUserRepo(url, username, password);
        this.repoFriendships = new DBFriendshipRepo(url, username, password);
        this.repoFlocks = new DBFlockRepo(url, username, password);
        this.repoEvents = new DBEventRepo(url, username, password);

        ValidatorFactory factory = ValidatorFactory.getInstance();
        Validator userValidator = factory.createValidator(ValidationStrategy.USER);
        Validator friendValidator = factory.createValidator(ValidationStrategy.FRIENDSHIP);

        this.service = new SocialNetworkService(
                userRepo,
                repoFriendships,
                repoFlocks,
                repoEvents,
                userValidator,
                friendValidator
        );
        initView(primaryStage); //<-stiu de ce crapa (nu mai crapa yey  )

        primaryStage.setWidth(615);
        primaryStage.show();
    }

    private void initView(Stage primaryStage) throws IOException {

        //FXMLLoader fxmlLoader = new FXMLLoader();
        //fxmlLoader.setLocation(getClass().getResource("com/example/guiex1/views/UtilizatorView.fxml"));
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/ducks_view.fxml"));

        AnchorPane userLayout = fxmlLoader.load();
        primaryStage.setScene(new Scene(userLayout));

        DuckController userController = fxmlLoader.getController();
        userController.setService(service);

    }

}

