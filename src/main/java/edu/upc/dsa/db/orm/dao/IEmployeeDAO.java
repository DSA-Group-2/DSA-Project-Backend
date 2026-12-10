package edu.upc.dsa.db.orm.dao;


import edu.upc.dsa.db.orm.model.Jugadores;

import java.util.List;

public interface IEmployeeDAO {

    public int addPlayer(String username, String email, String pass);
    public Jugadores getPlayer(int ID);
    public void updatePlayer(int ID, String username, String email, String pass, int money);
    public void deletePlayer(int ID);
    public List<Jugadores> getEmployees();
}
