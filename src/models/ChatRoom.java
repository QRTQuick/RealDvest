package models;

import com.google.gson.*;
import com.google.gson.annotations.JsonAdapter;

import java.lang.reflect.Type;
import java.util.*;

@JsonAdapter(ChatRoom.ChatRoomDeserializer.class)
public class ChatRoom {
    private String id;
    private String name;
    private String createdBy;
    private String inviteCode;
    private Map<String, Boolean> members;
    private long createdAt;

    public ChatRoom() {
        this.id = UUID.randomUUID().toString();
        this.members = new HashMap<>();
        this.createdAt = System.currentTimeMillis();
        this.inviteCode = generateInviteCode();
    }

    public ChatRoom(String name, String createdBy) {
        this();
        this.name = name;
        this.createdBy = createdBy;
    }

    private static String generateInviteCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public Map<String, Boolean> getMembers() {
        if (members == null) members = new HashMap<>();
        return members;
    }

    public void setMembers(Map<String, Boolean> members) {
        this.members = members;
    }

    public void addMember(String userId) {
        if (members == null) members = new HashMap<>();
        members.put(userId, true);
    }

    public boolean isMember(String userId) {
        return members != null && members.containsKey(userId);
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "ChatRoom{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", inviteCode='" + inviteCode + '\'' +
                '}';
    }

    /**
     * Custom deserializer to handle both old (List/String) and new (Map) members formats
     */
    public static class ChatRoomDeserializer implements JsonDeserializer<ChatRoom> {
        @Override
        public ChatRoom deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            JsonObject obj = json.getAsJsonObject();
            ChatRoom room = new ChatRoom();

            if (obj.has("id")) room.setId(obj.get("id").getAsString());
            if (obj.has("name")) room.setName(obj.get("name").getAsString());
            if (obj.has("createdBy")) room.setCreatedBy(obj.get("createdBy").getAsString());
            if (obj.has("inviteCode")) room.setInviteCode(obj.get("inviteCode").getAsString());
            if (obj.has("createdAt")) room.setCreatedAt(obj.get("createdAt").getAsLong());

            // Handle members in multiple formats
            if (obj.has("members")) {
                JsonElement membersEl = obj.get("members");
                Map<String, Boolean> members = new HashMap<>();

                if (membersEl.isJsonObject()) {
                    // New format: {"userId": true}
                    JsonObject membersObj = membersEl.getAsJsonObject();
                    for (String key : membersObj.keySet()) {
                        members.put(key, true);
                    }
                } else if (membersEl.isJsonArray()) {
                    // Old format: ["userId1", "userId2"]
                    JsonArray membersArr = membersEl.getAsJsonArray();
                    for (JsonElement elem : membersArr) {
                        members.put(elem.getAsString(), true);
                    }
                } else if (membersEl.isJsonPrimitive()) {
                    // Fallback: single string
                    members.put(membersEl.getAsString(), true);
                }

                room.setMembers(members);
            }

            return room;
        }
    }
}
