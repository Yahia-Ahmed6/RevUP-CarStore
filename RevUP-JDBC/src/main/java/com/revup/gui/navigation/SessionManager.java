package com.revup.gui.navigation;

import com.revup.model.User;

/** Remembers who is logged in. Cleared on logout. */
public class SessionManager {

    private static User currentUser;

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static void clear() {
        currentUser = null;
    }

    public static boolean isManager() {
        return currentUser != null && "MANAGER".equals(currentUser.getRole());
    }

    public static boolean isSalesEmployee() {
        return currentUser != null && "SALES_EMPLOYEE".equals(currentUser.getRole());
    }
}
