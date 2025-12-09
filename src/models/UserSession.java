package models;

public class UserSession {
    private static String uid;
    private static String email;
    private static String idToken;

    public static void set(String userId, String userEmail, String token) {
        uid = userId;
        email = userEmail;
        idToken = token;
    }

    public static String getUid() { return uid; }
    public static String getLocalId() { return uid; }
    public static String getEmail() { return email; }
    public static String getIdToken() { return idToken; }

    public static void clear() {
        uid = null;
        email = null;
        idToken = null;
    }
}