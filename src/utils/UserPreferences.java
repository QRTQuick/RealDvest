package utils;

import java.io.*;
import java.util.*;

/**
 * Manages saved user login preferences (stores recently logged-in users)
 */
public class UserPreferences {
    private static final String PREFS_FILE = "user_prefs.txt";
    private static List<String> savedUsers = new ArrayList<>();

    static {
        loadSavedUsers();
    }

    public static void saveUser(String email) {
        if (!savedUsers.contains(email)) {
            savedUsers.add(0, email); // Add to front
            if (savedUsers.size() > 5) {
                savedUsers.remove(savedUsers.size() - 1); // Keep only 5 most recent
            }
            persistUsers();
        }
    }

    public static List<String> getSavedUsers() {
        return new ArrayList<>(savedUsers);
    }

    public static void removeUser(String email) {
        savedUsers.remove(email);
        persistUsers();
    }

    private static void loadSavedUsers() {
        try {
            File file = new File(PREFS_FILE);
            if (file.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        if (!line.isEmpty()) {
                            savedUsers.add(line);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading user preferences: " + e.getMessage());
        }
    }

    private static void persistUsers() {
        try {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(PREFS_FILE))) {
                for (String user : savedUsers) {
                    writer.write(user);
                    writer.newLine();
                }
            }
        } catch (Exception e) {
            System.err.println("Error saving user preferences: " + e.getMessage());
        }
    }
}
