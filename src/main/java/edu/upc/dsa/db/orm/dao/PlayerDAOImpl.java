package edu.upc.dsa.db.orm.dao;

import edu.upc.dsa.db.orm.FactorySession;
import edu.upc.dsa.db.orm.Session;
import edu.upc.dsa.db.orm.model.*;

import java.util.List;

public class PlayerDAOImpl implements IPlayerDAO {

    int userId;

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int addPlayer(String username, String email, String pass) {
        Session session = null;
        try {
            session = FactorySession.openSession();
            Jugadores player = new Jugadores(username, email, pass);
            int playerID = session.save(player);
            if (playerID == 0)
            {
                throw new RuntimeException("ID not created");
            }
            player.setId(playerID);
            return playerID;
        }
        finally {
            if (session != null) session.close();
        }
    }


    public Jugadores getPlayer(int playerID) {
        Session session = null;
        try {
            session = FactorySession.openSession();
            for (Jugadores player : session.findAll(Jugadores.class)) {
                if (player.getId() == playerID) return player;
            }
            return null;
        }
        finally {
            if (session != null) session.close();
        }
    }


    public void updatePlayer(int playerID, String username, String email, String pass, double money) {
        Jugadores player = this.getPlayer(playerID);
        if (player == null) throw new IllegalArgumentException("Player not found: " + playerID);
        player.setUsername(username);
        player.setEmail(email);
        player.setPassword(pass);
        player.setDinero(money);

        Session session = null;
        try {
            session = FactorySession.openSession();
            session.update(player);
        }
        finally {
            if (session != null) session.close();
        }
    }


    public void deletePlayer(int playerID) {
        Jugadores player = this.getPlayer(playerID);
        if (player == null) return;
        Session session = null;
        try {
            session = FactorySession.openSession();
            session.delete(player);
        }
        finally {
            if (session != null) session.close();
        }

    }


    public List<Jugadores> getPlayers() {
        Session session = null;
        List<Jugadores> playerList = null;
        try {
            session = FactorySession.openSession();
            playerList = session.findAll(Jugadores.class);
        }
        finally {
            if (session != null) session.close();
        }
        return playerList;
    }
}


