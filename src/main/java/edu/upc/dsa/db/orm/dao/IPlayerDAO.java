package edu.upc.dsa.db.orm.dao;


import edu.upc.dsa.db.orm.model.Jugadores;

import java.util.List;

public interface IPlayerDAO {

    int addPlayer(String username, String email, String pass);
    Jugadores getPlayer(int playerID);
    void updatePlayer(int playerID, String username, String email, String pass, double money);
    void deletePlayer(int playerID);
    List<Jugadores> getPlayers();
}
