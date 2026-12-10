package com.ndaganiAgro.view;

import com.ndaganiAgro.model.User;

/** Any center-panel controller that needs the logged-in user implements this. */
public interface UserAware {
    void setCurrentUser(User user);
}