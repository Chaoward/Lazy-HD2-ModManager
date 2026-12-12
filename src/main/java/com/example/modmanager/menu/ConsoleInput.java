package com.example.modmanager.menu;

import java.io.IOException;
import java.io.Reader;

/** Small key reader that recognizes ANSI arrows, Space, Enter, and text fallbacks. */
final class ConsoleInput {
    enum Key { UP, DOWN, LEFT, RIGHT, SPACE, ENTER, BACK, QUIT, BROWSE, INSTALL, OTHER }

    private final Reader reader;

    ConsoleInput(Reader reader) {
        this.reader = reader;
    }

    Key readKey() throws IOException {
        int value = reader.read();
        if (value < 0) {
            return Key.QUIT;
        }
        if (value == ' ') {
            return Key.SPACE;
        }
        if (value == '\n' || value == '\r') {
            return Key.ENTER;
        }
        if (value == 'q' || value == 'Q') {
            return Key.QUIT;
        }
        if (value == '1') return Key.BROWSE;
        if (value == '2') return Key.INSTALL;
        if (value == 'b' || value == 'B' || value == 27) {
            if (value == 27) {
                int bracket = reader.read();
                int direction = bracket == '[' ? reader.read() : -1;
                return switch (direction) {
                    case 'A' -> Key.UP;
                    case 'B' -> Key.DOWN;
                    case 'C' -> Key.RIGHT;
                    case 'D' -> Key.LEFT;
                    default -> Key.BACK;
                };
            }
            return Key.BACK;
        }
        if (value == 'w' || value == 'W') return Key.UP;
        if (value == 's' || value == 'S') return Key.DOWN;
        return Key.OTHER;
    }
}
