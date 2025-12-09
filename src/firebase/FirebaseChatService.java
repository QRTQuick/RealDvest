package firebase;

import com.google.gson.*;
import models.Message;
import models.UserSession;
import okhttp3.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Basic chat service using Firebase Realtime Database REST API.
 * Sends messages to /messages.json and reads /messages.json
 */
public class FirebaseChatService {

    // Firebase Realtime Database URL
    private static final String DB_BASE = "https://realdvest-default-rtdb.firebaseio.com/";

    private static FirebaseChatService instance;
    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new GsonBuilder().create();

    private FirebaseChatService() {}

    public static synchronized FirebaseChatService getInstance() {
        if (instance == null) instance = new FirebaseChatService();
        return instance;
    }

    /**
     * Send a message to room-specific path: /rooms/{roomId}/messages
     * @param msg Message to send (must have roomId set)
     * @return true if ok
     */
    public boolean sendMessage(Message msg) throws IOException {
        if (msg.getRoomId() == null || msg.getRoomId().isEmpty()) {
            System.err.println("Error: Message has no roomId");
            return false;
        }
        
        String url = DB_BASE + "rooms/" + msg.getRoomId() + "/messages.json";
        String idToken = UserSession.getIdToken();
        if (idToken != null) url += "?auth=" + idToken;

        String json = gson.toJson(msg);
        System.out.println("Sending message to: " + url);
        System.out.println("Message JSON: " + json);
        RequestBody rb = RequestBody.create(json.getBytes(), okhttp3.MediaType.parse("application/json; charset=utf-8"));
        Request req = new Request.Builder().url(url).post(rb).build();

        try (Response resp = client.newCall(req).execute()) {
            System.out.println("SendMessage response: " + resp.code() + " - " + resp.message());
            if (resp.isSuccessful()) {
                String respBody = resp.body().string();
                System.out.println("SendMessage success: " + respBody);
            }
            return resp.isSuccessful();
        }
    }

    /**
     * Fetch all messages from /messages node and convert to list.
     */
    public List<Message> fetchMessages() throws IOException {
        String url = DB_BASE + "messages.json";
        String idToken = UserSession.getIdToken();
        if (idToken != null) url += "?auth=" + idToken;

        Request req = new Request.Builder().url(url).get().build();
        try (Response resp = client.newCall(req).execute()) {
            if (!resp.isSuccessful()) return new ArrayList<>();
            String s = resp.body().string();
            if (s == null || s.equals("null") || s.trim().isEmpty()) return new ArrayList<>();

            // The data returns an object keyed by pushed-id; deserialize map -> list
            JsonElement je = JsonParser.parseString(s);
            if (!je.isJsonObject()) return new ArrayList<>();

            JsonObject root = je.getAsJsonObject();
            List<Message> output = new ArrayList<>();
            for (Map.Entry<String, JsonElement> e : root.entrySet()) {
                try {
                    Message m = gson.fromJson(e.getValue(), Message.class);
                    output.add(m);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            return output;
        }
    }

    /**
     * Fetch messages for a specific room.
     */
    public List<Message> fetchMessagesForRoom(String roomId) throws IOException {
        if (roomId == null || roomId.isEmpty()) {
            System.err.println("fetchMessagesForRoom: roomId is null or empty!");
            return new ArrayList<>();
        }
        
        String url = DB_BASE + "rooms/" + roomId + "/messages.json";
        String idToken = UserSession.getIdToken();
        if (idToken != null) url += "?auth=" + idToken;

        System.out.println("fetchMessagesForRoom: Fetching from URL: " + url);
        Request req = new Request.Builder().url(url).get().build();
        try (Response resp = client.newCall(req).execute()) {
            System.out.println("fetchMessagesForRoom: " + roomId + " - status " + resp.code());
            if (!resp.isSuccessful()) {
                System.out.println("fetchMessagesForRoom failed: " + resp.code() + " - " + resp.message());
                return new ArrayList<>();
            }
            String s = resp.body().string();
            System.out.println("fetchMessagesForRoom response: " + (s == null ? "null" : s.substring(0, Math.min(100, s.length()))));
            if (s == null || s.equals("null") || s.trim().isEmpty()) {
                System.out.println("No messages found for room " + roomId);
                return new ArrayList<>();
            }

            JsonElement je = JsonParser.parseString(s);
            if (!je.isJsonObject()) {
                System.out.println("Response is not a JSON object");
                return new ArrayList<>();
            }

            JsonObject root = je.getAsJsonObject();
            List<Message> output = new ArrayList<>();
            for (String key : root.keySet()) {
                try {
                    Message m = gson.fromJson(root.get(key), Message.class);
                    if (m != null) {
                        output.add(m);
                        System.out.println("Parsed message: " + m.getSender() + " - " + m.getText());
                    }
                } catch (Exception ex) {
                    System.err.println("Error parsing message: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
            System.out.println("fetchMessagesForRoom: returning " + output.size() + " messages for room " + roomId);
            return output;
        }
    }
}