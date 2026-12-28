package edu.upc.dsa.db.orm.dao;


import edu.upc.dsa.db.orm.model.Jugadores;

import java.util.List;

public interface IEmployeeDAO {

    int addPlayer(String username, String email, String pass);
    Jugadores getPlayer(int playerID);
    void updatePlayer(int playerID, String username, String email, String pass, int money);
    void deletePlayer(int playerID);
    List<Jugadores> getPlayers();
}
