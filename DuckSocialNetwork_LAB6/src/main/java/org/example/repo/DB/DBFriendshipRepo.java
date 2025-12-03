package org.example.repo.DB;

import org.example.domain.Friendship;
import org.example.repo.Repo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBFriendshipRepo implements Repo<Friendship> {
    private final String url;
    private final String username;
    private final String password;
    Connection connection;

    /**
     * user repository constructor
     * @param url - the link to the database
     * @param username - the username needed for logging into the database
     * @param password - the password for authentification
     */
    public DBFriendshipRepo(String url, String username, String password) throws SQLException {
        this.url = url;
        this.username = username;
        this.password = password;

        this.connection = DriverManager.getConnection(this.url, this.username, this.password);
    }

    @Override
    public void add(Friendship friendship) {
        String sql_command = "INSERT INTO friendships(user1, user2) VALUES(?,?) RETURNING id;";
        try(PreparedStatement statement = connection.prepareStatement(sql_command)){
            statement.setLong(1, friendship.getUser1());
            statement.setLong(2, friendship.getUser2());

            var result_id = statement.executeQuery();
            if(result_id.next()){
                Long id = result_id.getLong("id");
                friendship.setId(id);
            }
        }catch (SQLException e){
            throw new RuntimeException(e);
        }

    }

    @Override
    public void delete(Long id) {
        String sql_command = "DELETE FROM friendships WHERE id = ?;";
        try(PreparedStatement statement = connection.prepareStatement(sql_command)){
            statement.setLong(1, id);
            statement.executeUpdate();
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
        catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Friendship> getAll() {
        List<Friendship> friendships = new ArrayList<>();

        String sql = "SELECT * FROM friendships;";
        try(PreparedStatement statement = connection.prepareStatement(sql)){
            var result = statement.executeQuery();
            while (result.next()){
                long id = result.getLong("id");
                long user1 = result.getLong("user1");
                long user2 = result.getLong("user2");
                Friendship friendship = new Friendship(user1,user2);
                friendship.setId(id);

                friendships.add(friendship);
            }
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
        return friendships;
    }

    @Override
    public Friendship getById(Long id) {
        String sql = "SELECT * FROM friendships WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            ResultSet result = statement.executeQuery();
            if (result.next()) {
                long idFriendship = result.getLong("id");
                long idUser1 = result.getLong("user1");
                long idUser2 = result.getLong("user2");

                Friendship friendship = new Friendship(idUser1,idUser2);
                friendship.setId(idFriendship);
                return friendship;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while searching for the friendship!", e);
        }
        return null;
    }
}
