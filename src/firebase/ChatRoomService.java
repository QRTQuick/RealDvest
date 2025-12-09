package firebase;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import models.ChatRoom;
import okhttp3.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ChatRoomService {
    private static final String DB_BASE = "https://realdvest-default-rtdb.firebaseio.com/";
    private static ChatRoomService instance;
    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();

    private ChatRoomService() {}

    public static synchronized ChatRoomService getInstance() {
        if (instance == null) instance = new ChatRoomService();
        return instance;
    }

    /**
     * Create a new chat room
     */
    public boolean createChatRoom(ChatRoom room, String idToken) throws IOException {
        String url = DB_BASE + "chatRooms/" + room.getId() + ".json";
        if (idToken != null) url += "?auth=" + idToken;

        String json = gson.toJson(room);
        RequestBody rb = RequestBody.create(json.getBytes(), okhttp3.MediaType.parse("application/json; charset=utf-8"));
        Request req = new Request.Builder().url(url).put(rb).build();

        try (Response resp = client.newCall(req).execute()) {
            return resp.isSuccessful();
        }
    }

    /**
     * Get chat room by invite code
     */
    public ChatRoom getChatRoomByCode(String inviteCode, String idToken) throws IOException {
        String url = DB_BASE + "chatRooms.json";
        if (idToken != null) url += "?auth=" + idToken;

        Request req = new Request.Builder().url(url).get().build();
        try (Response resp = client.newCall(req).execute()) {
            if (!resp.isSuccessful()) return null;
            String s = Objects.requireNonNull(resp.body()).string();
            if (s == null || s.equals("null") || s.trim().isEmpty()) return null;

            JsonObject rooms = gson.fromJson(s, JsonObject.class);
            for (String key : rooms.keySet()) {
                ChatRoom room = gson.fromJson(rooms.get(key), ChatRoom.class);
                if (room.getInviteCode().equals(inviteCode)) {
                    return room;
                }
            }
            return null;
        }
    }

    /**
     * Add user to chat room
     */
    public boolean addUserToRoom(String roomId, String userId, String idToken) throws IOException {
        String url = DB_BASE + "chatRooms/" + roomId + "/members/" + userId + ".json";
        if (idToken != null) url += "?auth=" + idToken;

        RequestBody rb = RequestBody.create("true".getBytes(), okhttp3.MediaType.parse("application/json; charset=utf-8"));
        Request req = new Request.Builder().url(url).put(rb).build();

        try (Response resp = client.newCall(req).execute()) {
            return resp.isSuccessful();
        }
    }

    /**
     * Get all chat rooms for a user
     */
    public List<ChatRoom> getUserChatRooms(String userId, String idToken) throws IOException {
        String url = DB_BASE + "chatRooms.json";
        if (idToken != null) url += "?auth=" + idToken;

        Request req = new Request.Builder().url(url).get().build();
        List<ChatRoom> userRooms = new ArrayList<>();
        
        try (Response resp = client.newCall(req).execute()) {
            if (!resp.isSuccessful()) return userRooms;
            String s = Objects.requireNonNull(resp.body()).string();
            if (s == null || s.equals("null") || s.trim().isEmpty()) return userRooms;

            JsonObject rooms = gson.fromJson(s, JsonObject.class);
            for (String key : rooms.keySet()) {
                try {
                    ChatRoom room = gson.fromJson(rooms.get(key), ChatRoom.class);
                    if (room.isMember(userId) || (room.getCreatedBy() != null && room.getCreatedBy().equals(userId))) {
                        userRooms.add(room);
                    }
                } catch (Exception e) {
                    System.err.println("Error deserializing room: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            return userRooms;
        }
    }

    /**
     * Delete a room and all its messages.
     */
    public boolean deleteRoom(String roomId, String idToken) throws IOException {
        // Delete room from chatRooms
        String url = DB_BASE + "chatRooms/" + roomId + ".json";
        if (idToken != null) url += "?auth=" + idToken;

        Request req = new Request.Builder().url(url).delete().build();
        try (Response resp = client.newCall(req).execute()) {
            if (!resp.isSuccessful()) return false;
        }

        // Delete all messages in the room
        String messagesUrl = DB_BASE + "rooms/" + roomId + "/messages.json";
        if (idToken != null) messagesUrl += "?auth=" + idToken;

        Request msgReq = new Request.Builder().url(messagesUrl).delete().build();
        try (Response resp = client.newCall(msgReq).execute()) {
            return resp.isSuccessful();
        }
    }
}
