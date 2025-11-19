package serverEndPoint;

import java.net.Socket;

public class ConnectedClientInfo {

    private Socket connectionSocket;
    private int idInDB;
    private boolean isAdmin;  // New field to track if the client is an admin

    private ConnectedClientInfo() {
        connectionSocket = new Socket();
    }

    public ConnectedClientInfo(Socket connectionSocket) {
        this();
        setConnectionSocket(connectionSocket);
    }

    public synchronized Socket getConnectionSocket() {
        return connectionSocket;
    }

    public synchronized void setConnectionSocket(Socket connectionSocket) {
        if (connectionSocket == null) return;
        this.connectionSocket = connectionSocket;
    }

    public int getIdInDB() {
        return idInDB;
    }

    public void setIdInDB(int idInDB) {
        this.idInDB = idInDB;
    }

    // New getter and setter methods for the isAdmin field
    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }
}
