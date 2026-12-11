package tools.cevi.auth;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import io.quarkus.security.jpa.Roles;
import io.quarkus.security.jpa.UserDefinition;
import io.quarkus.security.jpa.Username;
import io.quarkus.security.jpa.Password;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
@UserDefinition
public class User extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private int id;
    @Username
    public String username;
    @Password
    public String password;
    @Roles
    public String role;

    /**
     * Adds a new user to the database
     *
     * @param username the username
     * @param password the unencrypted password (it will be encrypted with bcrypt)
     * @param role     the comma-separated roles
     */
    public static void add(String username, String password, String role) {
        User user = new User();
        user.username = username;
        // UC-006 BR-002: only an irreversible hash of the password is stored
        user.password = BcryptUtil.bcryptHash(password.toCharArray());
        user.role = role;
        user.persist();
    }

    @Override
    public String toString() {
        // The bcrypt hash is deliberately not part of this string: the codebase logs entities by
        // concatenating them into a message, so anything printed here ends up in the log files.
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", password='***'" +
                ", role='" + role + '\'' +
                '}';
    }
}