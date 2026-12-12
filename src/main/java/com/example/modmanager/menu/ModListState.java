package com.example.modmanager.menu;

import com.example.modmanager.model.Mod;
import com.example.modmanager.model.ModCollection;

import java.io.IOException;
import java.util.List;

final class ModListState implements MenuState {
    private int selected;

    @Override
    public void display(ModMenu menu) {
        List<Mod> mods = menu.getMods();
        if (mods.isEmpty()) {
            System.out.println("\nNo ZIP mods found in " + menu.getConfig().getModsDirectory().toAbsolutePath());
            System.out.println("Press any key to return.");
        } else {
            selected = Math.max(0, Math.min(selected, mods.size() - 1));
            System.out.println("\n=== Mods ===");
            for (int i = 0; i < mods.size(); i++) {
                Mod mod = mods.get(i);
                String marker = i == selected ? ">" : " ";
                System.out.printf("%s [%s] %s%n", marker, mod.isEnabled() ? "x" : " ", mod.getDisplayName());
            }
            System.out.println("Arrow keys: navigate | Space: toggle | Enter: options | b: back | q: save and exit");
        }
        try {
            switch (menu.readKey()) {
                case UP -> selected = Math.max(0, selected - 1);
                case DOWN -> selected = Math.min(Math.max(0, mods.size() - 1), selected + 1);
                case SPACE -> { if (!mods.isEmpty()) mods.get(selected).setEnabled(!mods.get(selected).isEnabled()); }
                case ENTER, RIGHT -> { if (!mods.isEmpty()) menu.setState(new OptionMenuState(mods.get(selected))); }
                case BACK -> menu.returnToMain();
                case QUIT -> menu.stop();
                default -> { }
            }
        } catch (IOException exception) {
            menu.stopWithError(exception);
        }
    }
}
