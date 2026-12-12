package com.example.modmanager.menu;

import com.example.modmanager.model.Mod;

import java.io.IOException;
import java.util.List;

final class OptionMenuState implements MenuState {
    private final Mod parent;
    private int selected;

    OptionMenuState(Mod parent) {
        this.parent = parent;
    }

    @Override
    public void display(ModMenu menu) {
        List<Mod> options = parent.getChildren();
        System.out.println("\n=== Options: " + parent.getDisplayName() + " ===");
        if (options.isEmpty()) {
            System.out.println("This mod has no sub-directory options.");
        } else {
            selected = Math.max(0, Math.min(selected, options.size() - 1));
            for (int i = 0; i < options.size(); i++) {
                Mod option = options.get(i);
                System.out.printf("%s [%s] %s%n", i == selected ? ">" : " ", option.isEnabled() ? "x" : " ", option.getDisplayName());
            }
        }
        System.out.println("Arrow keys: navigate | Space: toggle | Enter: open nested option | b: back | q: save and exit");
        try {
            switch (menu.readKey()) {
                case UP -> selected = Math.max(0, selected - 1);
                case DOWN -> selected = Math.min(Math.max(0, options.size() - 1), selected + 1);
                case SPACE -> { if (!options.isEmpty()) options.get(selected).setEnabled(!options.get(selected).isEnabled()); }
                case ENTER, RIGHT -> { if (!options.isEmpty() && !options.get(selected).isLeaf()) menu.setState(new OptionMenuState(options.get(selected))); }
                case BACK -> {
                    menu.saveNow();
                    menu.setState(new ModListState());
                }
                case QUIT -> menu.stop();
                default -> { }
            }
        } catch (IOException exception) {
            menu.stopWithError(exception);
        }
    }
}
