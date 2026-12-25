package com.betaversion.antiesp;

import java.util.Locale;

final class ServerCommandGuard {
    private ServerCommandGuard() {
    }

    static String normalize(String command) {
        String normalized = command.trim();
        if (normalized.startsWith("/")) {
            normalized = normalized.substring(1).trim();
        }
        return normalized;
    }

    static boolean isAntiEspCommand(String command) {
        String normalized = normalize(command);
        int separator = normalized.indexOf(' ');
        String label = separator < 0 ? normalized : normalized.substring(0, separator);
        int namespaceSeparator = label.lastIndexOf(':');
        if (namespaceSeparator >= 0) {
            label = label.substring(namespaceSeparator + 1);
        }
        return label.toLowerCase(Locale.ROOT).equals("antiesp");
    }
}
