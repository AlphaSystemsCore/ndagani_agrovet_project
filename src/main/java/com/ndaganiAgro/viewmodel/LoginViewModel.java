package com.ndaganiAgro.viewmodel;

import com.ndaganiAgro.model.Role;
import com.ndaganiAgro.model.User;
import com.ndaganiAgro.service.UserService;
import javafx.beans.property.*;

// ViewModel only: holds state. No SQL. No FXML.
public class LoginViewModel {
    public final StringProperty username = new SimpleStringProperty("");
    public final StringProperty password = new SimpleStringProperty("");
    public final ObjectProperty<Role> role  = new SimpleObjectProperty<>(Role.CASHIER);
    public final BooleanProperty loginDisabled = new SimpleBooleanProperty(false);
    public final StringProperty status = new SimpleStringProperty("");
    public final StringProperty loginButtonText = new SimpleStringProperty("Login");

    private final UserService userService = new UserService();

    /** Returns logged-in user or null. Never throws. */
    public User attemptLogin() {
        try {
            User u = userService.login(username.get(), password.get(), role.get());
            status.set("");
            return u;
        } catch (IllegalStateException locked) {
            long s = Long.parseLong(locked.getMessage().split(":")[1]);
            status.set("Too many failed attempts. Wait " + s + "s.");
            return null;
        } catch (Exception e) {
            status.set(e.getMessage());
            return null;
        }
    }
}