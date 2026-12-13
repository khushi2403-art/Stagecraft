package com.stagecraft;

import com.stagecraft.storage.DataContainer;
import com.stagecraft.storage.DataManager;
import com.stagecraft.ui.LoginMenu;
import com.stagecraft.util.ConsoleUI;

/**
 * Main application entry point for the StageCraft Film & Production Management System.
 * Bootstraps persistence and launches the Role-Based Authentication Portal.
 */
public class Main {
    public static void main(String[] args) {
        ConsoleUI.printAppBanner();

        // Load persisted records or initialize default demonstration dataset
        DataContainer container = DataManager.loadData();

        // Launch Role-Based Login & Access Control Portal
        LoginMenu loginMenu = new LoginMenu(container);
        loginMenu.start();
    }
}
