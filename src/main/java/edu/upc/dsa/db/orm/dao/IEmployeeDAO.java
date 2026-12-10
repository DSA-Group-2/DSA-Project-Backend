package edu.upc.dsa.db.orm.dao;


import edu.upc.dsa.db.orm.model.Jugadores;

import java.util.List;

public interface IEmployeeDAO {

    public int addPlayer(String username, String email, String pass);
    public Jugadores getPlayer(int playerID);
    public void updatePlayer(int playerID, String username, String email, String pass, int money);
    public void deletePlayer(int playerID);
    public List<Jugadores> getEmployees();
}
