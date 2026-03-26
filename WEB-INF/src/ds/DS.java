package ds;

import java.sql.Connection;
import java.sql.DriverManager;

public class DS {
    private String driver;
    private String url;
    private String login;
    private String password;

    public DS() {
        this.driver = "org.postgresql.Driver";
        this.url = "jdbc:postgresql://localhost:5432/but2";
        this.login = "ethanseulinetu";
        this.password = "moi";
    }

    public Connection getConnection() {
        try {
            Class.forName(driver);
            return DriverManager.getConnection(url, login, password);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getDriver() {
        return driver;
    }
}
