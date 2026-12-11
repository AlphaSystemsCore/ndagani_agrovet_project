package com.ndaganiAgro.view;

import com.ndaganiAgro.model.User;

public interface UserAware {
    void setCurrentUser(User user);
}