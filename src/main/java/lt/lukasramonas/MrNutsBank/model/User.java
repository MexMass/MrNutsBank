package lt.lukasramonas.MrNutsBank.model;

public class User {

    private Long id;
    private String name;
    private String username;
    private String password;
    private String bio;

    public User(Long id, String name, String username, String password, String bio) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.password = password;
        this.bio = bio;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}
