package com.example.modmanager.menu;

import java.io.IOException;

final class MainMenuState implements MenuState {
    @Override
    public void display(ModMenu menu) {
        System.out.println("\n=== Mod Manager ===");
        System.out.println("1. Browse mods");
        System.out.println("2. Install enabled mods");
        System.out.println("q. Exit");
        System.out.print("Select an option: ");
        try {
            switch (menu.readKey()) {
                case BROWSE, ENTER, RIGHT -> menu.setState(new ModListState());
                case INSTALL -> {
                    int count = menu.install();
                    System.out.println("Installed " + count + " file(s).");
                    menu.pause();
                }
                case QUIT, BACK -> menu.stop();
                default -> { }
            }
        } catch (IOException exception) {
            menu.stopWithError(exception);
        }
    }
}
