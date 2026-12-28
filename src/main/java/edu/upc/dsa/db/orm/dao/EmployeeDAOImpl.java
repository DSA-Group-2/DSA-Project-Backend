package edu.upc.dsa.db.orm.dao;

import edu.upc.dsa.db.orm.FactorySession;
import edu.upc.dsa.db.orm.Session;
import edu.upc.dsa.db.orm.model.*;

import java.util.List;

public class EmployeeDAOImpl implements IEmployeeDAO {

    int userId;

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int addPlayer(String username, String email, String pass) {
        Session session = null;
        int playerID = 0;
        try {
            session = FactorySession.openSession();
            Jugadores player = new Jugadores(username, email, pass);
            playerID = session.save(player);
            if (playerID == 0)
            {
                throw new RuntimeException("ID not created");
            }
            player.setId(playerID);
        }
        catch (Exception e) {
            // LOG
        }
        finally {
            session.close();
        }

        return playerID;
    }


    public Jugadores getPlayer(int playerID) {
        Session session = null;
        Jugadores player = null;
        try {
            session = FactorySession.openSession();
            player = (Jugadores) session.get(Jugadores.class, playerID);
        }
        catch (Exception e) {
            // LOG
        }
        finally {
            session.close();
        }

        return player;
    }


    public void updatePlayer(int playerID, String username, String email, String pass, int money) {
        Jugadores player  = this.getPlayer(playerID);
        player.setUsername(username);
        player.setEmail(email);
        player.setPassword(pass);
        player.setDinero(money);

        Session session = null;
        try {
            session = FactorySession.openSession();
            session.update(player);
        }
        catch (Exception e) {
            // LOG
        }
        finally {
            session.close();
        }
    }


    public void deletePlayer(int playerID) {
        Jugadores player = this.getPlayer(playerID);
        Session session = null;
        try {
            session = FactorySession.openSession();
            session.delete(player);
        }
        catch (Exception e) {
            // LOG
        }
        finally {
            session.close();
        }

    }


    public List<Jugadores> getPlayers() {
        Session session = null;
        List<Jugadores> playerList = null;
        try {
            session = FactorySession.openSession();
            playerList = session.findAll(Jugadores.class);
        }
        catch (Exception e) {
            // LOG
        }
        finally {
            session.close();
        }
        return playerList;
    }
}


