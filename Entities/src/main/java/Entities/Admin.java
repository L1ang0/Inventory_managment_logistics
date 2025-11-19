package Entities;

import java.io.Serializable;

public class Admin implements Serializable {

    private int id;
    private String login;
    private String password;
    private int profileId; // ID профиля, связанного с администратором

    public Admin() {
        login = "";
        password = "";
    }

    public Admin(int id, String login, String password, int profileId) {
        this.id = id;
        this.login = login;
        this.password = password;
        this.profileId = profileId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getProfileId() {
        return profileId;
    }

    public void setProfileId(int profileId) {
        this.profileId = profileId;
    }
}
