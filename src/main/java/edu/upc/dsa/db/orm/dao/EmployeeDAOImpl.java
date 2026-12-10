package edu.upc.dsa.db.orm.dao;

import edu.upc.dsa.db.orm.FactorySession;
import edu.upc.dsa.db.orm.Session;
import edu.upc.dsa.db.orm.model.*;

import java.util.List;

public class EmployeeDAOImpl implements IEmployeeDAO {


    public int addPlayer(String username, String email, String pass) {
        Session session = null;
        int playerID = 0;
        try {
            session = FactorySession.openSession();
            Jugadores player = new Jugadores(username, email, pass);
            playerID = session.save(player);
            if (playerID == 0)
            {
                throw new Exception("ID not created");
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


    public List<Jugadores> getEmployees() {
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

    /*

    public void customQuery(xxxx) {
        Session session = null;
        List<Employee> employeeList=null;
        try {
            session = FactorySession.openSession();
            Connection c = session.getConnection();
            c.createStatement("SELECT * ")

        }
*/
    public static void main(String[] args) {
        EmployeeDAOImpl impl = new EmployeeDAOImpl();
        impl.addPlayer("Mondongo", "mondongo@gmail.com", "1234");
    }
}


