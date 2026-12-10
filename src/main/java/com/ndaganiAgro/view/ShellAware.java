package com.ndaganiAgro.view;

/**
 * Any center-panel controller that wants to push messages to the
 * dashboard's bottom status bar implements this interface.
 *
 * The dashboard shell calls {@link #setShell(DashboardNavigationController)}
 * right after loading the page into the center StackPane, so pages can
 * call {@code shell.setStatus("...")} at any time.
 */
public interface ShellAware {
    void setShell(DashboardNavigationController shell);
}