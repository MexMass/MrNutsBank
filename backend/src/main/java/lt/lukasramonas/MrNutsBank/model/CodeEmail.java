package lt.lukasramonas.MrNutsBank.model;

import jakarta.persistence.*;
import lt.lukasramonas.MrNutsBank.util.Enum.CodeEmailType;

import java.util.Date;

@Entity
@Table(name = "code_email")
public class CodeEmail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private Date expiryDate;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    @Enumerated(EnumType.STRING)
    private CodeEmailType type;

    public CodeEmail() {
    }

    public CodeEmail(String code, Date expiryDate, User user, CodeEmailType type) {
        this.code = code;
        this.expiryDate = expiryDate;
        this.user = user;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public CodeEmailType getType() {
        return type;
    }

    public void setType(CodeEmailType type) {
        this.type = type;
    }
}