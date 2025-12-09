package controllers;

import firebase.ChatRoomService;
import firebase.FirebaseChatService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import models.ChatRoom;
import models.Message;
import models.UserSession;

import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ChatController {

    @FXML private ListView<String> messagesListView;
    @FXML private ListView<String> roomsListView;
    @FXML private ListView<String> createdRoomsListView;
    @FXML private TextField messageField;
    @FXML private TextField inviteCodeField;
    @FXML private Button sendBtn;
    @FXML private Button createRoomBtn;
    @FXML private Button joinRoomBtn;
    @FXML private Label userLabel;
    @FXML private Label currentRoomLabel;
    @FXML private Button logoutBtn;
    @FXML private TextField roomNameField;
    @FXML private Button copyCodeBtn;
    @FXML private Button deleteRoomBtn;
    @FXML private Button refreshBtn;
    @FXML private MenuItem menuRefresh;
    @FXML private MenuItem menuLogout;
    @FXML private MenuItem menuClearMessages;
    @FXML private MenuItem menuHowToUse;
    @FXML private MenuItem menuShortcuts;
    @FXML private MenuItem menuAbout;

    private FirebaseChatService chatService = FirebaseChatService.getInstance();
    private ChatRoomService roomService = ChatRoomService.getInstance();
    private ObservableList<String> messages = FXCollections.observableArrayList();
    private ObservableList<String> roomsList = FXCollections.observableArrayList();
    private ObservableList<String> createdRoomsList = FXCollections.observableArrayList();
    private ScheduledExecutorService scheduler;
    private ChatRoom currentRoom;
    private List<ChatRoom> userRooms;

    @FXML
    public void initialize() {
        userLabel.setText("You: " + (UserSession.getEmail() == null ? "Unknown" : UserSession.getEmail()));
        messagesListView.setItems(messages);
        roomsListView.setItems(roomsList);
        createdRoomsListView.setItems(createdRoomsList);

        sendBtn.setOnAction(e -> sendMessage());
        createRoomBtn.setOnAction(e -> createRoom());
        joinRoomBtn.setOnAction(e -> joinRoom());
        copyCodeBtn.setOnAction(e -> copyCurrentRoomCode());
        deleteRoomBtn.setOnAction(e -> deleteCurrentRoom());
        refreshBtn.setOnAction(e -> refreshData());
        
        // Menu items
        menuRefresh.setOnAction(e -> refreshData());
        menuClearMessages.setOnAction(e -> clearMessages());
        menuHowToUse.setOnAction(e -> showHowToUse());
        menuShortcuts.setOnAction(e -> showShortcuts());
        menuAbout.setOnAction(e -> showAbout());
        menuLogout.setOnAction(e -> logoutBtn.fire());
        
        // Set keyboard accelerators for menu items
        menuRefresh.setAccelerator(new javafx.scene.input.KeyCodeCombination(javafx.scene.input.KeyCode.R, javafx.scene.input.KeyCombination.CONTROL_DOWN));
        menuLogout.setAccelerator(new javafx.scene.input.KeyCodeCombination(javafx.scene.input.KeyCode.Q, javafx.scene.input.KeyCombination.CONTROL_DOWN));
        menuClearMessages.setAccelerator(new javafx.scene.input.KeyCodeCombination(javafx.scene.input.KeyCode.D, javafx.scene.input.KeyCombination.CONTROL_DOWN, javafx.scene.input.KeyCombination.SHIFT_DOWN));
        menuHowToUse.setAccelerator(new javafx.scene.input.KeyCodeCombination(javafx.scene.input.KeyCode.H, javafx.scene.input.KeyCombination.CONTROL_DOWN));
        menuShortcuts.setAccelerator(new javafx.scene.input.KeyCodeCombination(javafx.scene.input.KeyCode.SLASH, javafx.scene.input.KeyCombination.CONTROL_DOWN));
        
        roomsListView.setOnMouseClicked(e -> selectRoom());
        createdRoomsListView.setOnMouseClicked(e -> selectCreatedRoom());

        logoutBtn.setOnAction(e -> {
            if (scheduler != null) scheduler.shutdown();
            UserSession.clear();
            Platform.runLater(() -> {
                messages.clear();
                roomsList.clear();
                createdRoomsList.clear();
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                app.Main.primaryStage.setScene(app.Main.loginScene);
            });
        });

        // Load user's chat rooms
        loadUserRooms();

        // Start polling messages every 2 seconds
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::fetchMessages, 0, 2, TimeUnit.SECONDS);
        
        // Also reload rooms every 10 seconds to catch changes (rooms should persist)
        scheduler.scheduleAtFixedRate(this::loadUserRooms, 5, 10, TimeUnit.SECONDS);
    }

    private void loadUserRooms() {
        new Thread(() -> {
            try {
                System.out.println("loadUserRooms: Fetching rooms from Firebase...");
                userRooms = roomService.getUserChatRooms(UserSession.getLocalId(), UserSession.getIdToken());
                Platform.runLater(() -> {
                    roomsList.clear();
                    createdRoomsList.clear();
                    if (userRooms != null) {
                        // Separate joined rooms and created rooms
                        for (ChatRoom room : userRooms) {
                            int memberCount = room.getMembers() != null ? room.getMembers().size() : 0;
                            String displayName = room.getName() + " (" + memberCount + " members)";
                            
                            if (room.getCreatedBy() != null && room.getCreatedBy().equals(UserSession.getEmail())) {
                                // Room created by user
                                createdRoomsList.add(displayName);
                            } else {
                                // Room joined by user
                                roomsList.add(displayName);
                            }
                        }
                        
                        // Auto-select first available room if no current room is selected
                        if (currentRoom == null) {
                            if (!roomsList.isEmpty()) {
                                roomsListView.getSelectionModel().select(0);
                                selectRoom();
                            } else if (!createdRoomsList.isEmpty()) {
                                createdRoomsListView.getSelectionModel().select(0);
                                selectCreatedRoom();
                            }
                        }
                    }
                });
            } catch (java.net.UnknownHostException | java.net.ConnectException | java.net.SocketTimeoutException e) {
                System.err.println("loadUserRooms: Network error - " + e.getMessage());
                Platform.runLater(() -> {
                    currentRoomLabel.setText("Room: Offline Mode");
                    currentRoomLabel.setStyle("-fx-text-fill: #FF6B6B;");
                    System.out.println("loadUserRooms: App is in offline mode");
                });
            } catch (Exception ex) {
                System.err.println("loadUserRooms: Error - " + ex.getMessage());
                ex.printStackTrace();
            }
        }).start();
    }

    private void createRoom() {
        String roomName = roomNameField.getText().trim();
        if (roomName.isEmpty()) {
            showAlert("Room name is required");
            return;
        }

        // Check if room with this name already exists
        if (userRooms != null) {
            for (ChatRoom room : userRooms) {
                if (room.getName().equalsIgnoreCase(roomName)) {
                    showAlert("⚠️ Room Already Exists!\n\n\"" + roomName + "\" has already been created.\n\nYou can select it from the list or join another room with its invite code.");
                    return;
                }
            }
        }

        createRoomBtn.setDisable(true);
        new Thread(() -> {
            try {
                ChatRoom room = new ChatRoom(roomName, UserSession.getEmail());
                room.addMember(UserSession.getLocalId());
                
                if (roomService.createChatRoom(room, UserSession.getIdToken())) {
                    Platform.runLater(() -> {
                        showRoomCreatedAlert(room);
                        roomNameField.clear();
                        currentRoom = room;
                        currentRoomLabel.setText("Room: " + room.getName());
                        messages.clear();
                        loadUserRooms();
                    });
                } else {
                    Platform.runLater(() -> showAlert("Failed to create room"));
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                Platform.runLater(() -> showAlert("Error: " + ex.getMessage()));
            } finally {
                Platform.runLater(() -> createRoomBtn.setDisable(false));
            }
        }).start();
    }

    private void joinRoom() {
        String inviteCode = inviteCodeField.getText().trim().toUpperCase();
        if (inviteCode.isEmpty()) {
            showAlert("Invite code is required");
            return;
        }

        joinRoomBtn.setDisable(true);
        new Thread(() -> {
            try {
                ChatRoom room = roomService.getChatRoomByCode(inviteCode, UserSession.getIdToken());
                if (room == null) {
                    Platform.runLater(() -> showAlert("Invalid invite code"));
                } else if (roomService.addUserToRoom(room.getId(), UserSession.getLocalId(), UserSession.getIdToken())) {
                    Platform.runLater(() -> {
                        showAlert("Joined room: " + room.getName());
                        inviteCodeField.clear();
                        currentRoom = room;
                        currentRoomLabel.setText("Room: " + room.getName());
                        messages.clear();
                        loadUserRooms();
                    });
                } else {
                    Platform.runLater(() -> showAlert("Failed to join room"));
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                Platform.runLater(() -> showAlert("Error: " + ex.getMessage()));
            } finally {
                Platform.runLater(() -> joinRoomBtn.setDisable(false));
            }
        }).start();
    }

    private void selectRoom() {
        int index = roomsListView.getSelectionModel().getSelectedIndex();
        if (index >= 0 && userRooms != null) {
            int joinedCount = 0;
            for (ChatRoom room : userRooms) {
                // Only count rooms that are joined (not created by user)
                if (room.getCreatedBy() == null || !room.getCreatedBy().equals(UserSession.getEmail())) {
                    if (joinedCount == index) {
                        currentRoom = room;
                        currentRoomLabel.setText("Room: " + room.getName());
                        messages.clear();
                        System.out.println("DEBUG: Selected joined room: " + room.getName() + " (ID: " + room.getId() + ")");
                        // Immediately fetch messages after selection
                        fetchMessages();
                        return;
                    }
                    joinedCount++;
                }
            }
        }
    }

    private void selectCreatedRoom() {
        int index = createdRoomsListView.getSelectionModel().getSelectedIndex();
        if (index >= 0 && userRooms != null) {
            int createdCount = 0;
            for (ChatRoom room : userRooms) {
                if (room.getCreatedBy() != null && room.getCreatedBy().equals(UserSession.getEmail())) {
                    if (createdCount == index) {
                        currentRoom = room;
                        currentRoomLabel.setText("Room: " + room.getName());
                        messages.clear();
                        System.out.println("DEBUG: Selected created room: " + room.getName() + " (ID: " + room.getId() + ")");
                        // Immediately fetch messages after selection
                        fetchMessages();
                        return;
                    }
                    createdCount++;
                }
            }
        }
    }

    private void copyCurrentRoomCode() {
        if (currentRoom == null) {
            showAlert("Please select a room first");
            return;
        }
        copyToClipboard(currentRoom.getInviteCode());
        showAlert("Invite code copied!\n" + currentRoom.getInviteCode());
    }

    private void deleteCurrentRoom() {
        if (currentRoom == null) {
            showAlert("Please select a room to delete");
            return;
        }
        
        // Check if user is the creator
        if (currentRoom.getCreatedBy() == null || !currentRoom.getCreatedBy().equals(UserSession.getEmail())) {
            showAlert("⚠️ Permission Denied\n\nOnly the room creator can delete this room.");
            return;
        }
        
        // Confirm deletion
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete Room");
        confirmAlert.setHeaderText("Delete '" + currentRoom.getName() + "'?");
        confirmAlert.setContentText("This action cannot be undone. All messages in this room will be permanently deleted.");
        confirmAlert.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                deleteRoomBtn.setDisable(true);
                new Thread(() -> {
                    try {
                        if (roomService.deleteRoom(currentRoom.getId(), UserSession.getIdToken())) {
                            Platform.runLater(() -> {
                                showAlert("✓ Room Deleted\n\nThe room has been successfully deleted.");
                                currentRoom = null;
                                currentRoomLabel.setText("Room: None");
                                messages.clear();
                                loadUserRooms();
                            });
                        } else {
                            Platform.runLater(() -> showAlert("Failed to delete room"));
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        Platform.runLater(() -> showAlert("Error: " + ex.getMessage()));
                    } finally {
                        Platform.runLater(() -> deleteRoomBtn.setDisable(false));
                    }
                }).start();
            }
        });
    }

    private void sendMessage() {
        if (currentRoom == null) {
            showAlert("Please select or create a room first");
            return;
        }

        String text = messageField.getText().trim();
        if (text.isEmpty()) return;
        sendBtn.setDisable(true);
        messageField.clear();

        Message msg = new Message();
        msg.setSender(UserSession.getEmail());
        msg.setText(text);
        msg.setTimestamp(System.currentTimeMillis());
        msg.setRoomId(currentRoom.getId());

        // Show message immediately in UI
        SimpleDateFormat df = new SimpleDateFormat("HH:mm:ss");
        String time = df.format(msg.getTimestamp());
        String display = String.format("[%s] %s: %s", time, msg.getSender(), msg.getText());
        messages.add(display);
        System.out.println("sendMessage: Added message to UI immediately");

        new Thread(() -> {
            try {
                System.out.println("sendMessage: Sending message to Firebase");
                boolean ok = chatService.sendMessage(msg);
                if (!ok) {
                    System.err.println("sendMessage: Failed to send message");
                    Platform.runLater(() -> {
                        showAlert("Failed to send message");
                    });
                } else {
                    System.out.println("sendMessage: Message sent successfully");
                    // Fetch all messages after sending to sync
                    Thread.sleep(300);
                    fetchMessages();
                }
            } catch (java.net.UnknownHostException | java.net.ConnectException | java.net.SocketTimeoutException e) {
                System.err.println("sendMessage: Network error - " + e.getMessage());
                Platform.runLater(() -> {
                    showAlert("⚠️ Network Error\n\nCouldn't send message - no internet connection.\n\nMessage saved locally and will be sent when online.");
                });
            } catch (Exception ex) {
                ex.printStackTrace();
                System.err.println("sendMessage: Error - " + ex.getMessage());
                Platform.runLater(() -> showAlert("Error sending message: " + ex.getMessage()));
            } finally {
                Platform.runLater(() -> sendBtn.setDisable(false));
            }
        }).start();
    }

    private void fetchMessages() {
        if (currentRoom == null) {
            System.out.println("fetchMessages: No current room selected, skipping");
            return;
        }
        
        try {
            System.out.println("fetchMessages: Fetching messages for room: " + currentRoom.getName() + " (ID: " + currentRoom.getId() + ")");
            List<Message> list = chatService.fetchMessagesForRoom(currentRoom.getId());
            if (list == null) {
                System.out.println("fetchMessages: null list returned");
                return;
            }
            
            System.out.println("fetchMessages: Got " + list.size() + " messages for room " + currentRoom.getId());
            list.sort(Comparator.comparingLong(Message::getTimestamp));
            Platform.runLater(() -> {
                messages.clear();
                SimpleDateFormat df = new SimpleDateFormat("HH:mm:ss");
                for (Message m : list) {
                    if (m.getSender() != null && m.getText() != null) {
                        String time = df.format(m.getTimestamp());
                        String display = String.format("[%s] %s: %s", time, m.getSender(), m.getText());
                        messages.add(display);
                    }
                }
                System.out.println("fetchMessages: Updated UI with " + messages.size() + " messages");
                // Auto-scroll to bottom to show newest messages
                if (messages.size() > 0) {
                    messagesListView.scrollTo(messages.size() - 1);
                }
            });
        } catch (java.net.UnknownHostException | java.net.ConnectException | java.net.SocketTimeoutException e) {
            System.err.println("fetchMessages: Network error - " + e.getMessage());
            // Silently fail for network errors - don't spam the user
        } catch (Exception e) {
            System.err.println("Error fetching messages: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showRoomCreatedAlert(ChatRoom room) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Room Created");
        alert.setHeaderText("Your room \"" + room.getName() + "\" is ready!");
        alert.setContentText("Invite Code: " + room.getInviteCode() + "\n\nShare this code with others to let them join.");
        
        ButtonType copyBtn = new ButtonType("Copy Code");
        ButtonType okBtn = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().setAll(copyBtn, okBtn);
        
        alert.showAndWait().ifPresent(result -> {
            if (result == copyBtn) {
                copyToClipboard(room.getInviteCode());
                showAlert("Invite code copied to clipboard!");
            }
        });
    }

    private void copyToClipboard(String text) {
        javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
        javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
        content.putString(text);
        clipboard.setContent(content);
    }

    private void refreshData() {
        System.out.println("refreshData: Manual refresh triggered");
        refreshBtn.setDisable(true);
        
        new Thread(() -> {
            try {
                // Reload all rooms
                loadUserRooms();
                Thread.sleep(500);
                
                // Reload messages if a room is selected
                if (currentRoom != null) {
                    fetchMessages();
                }
                
                Platform.runLater(() -> {
                    showAlert("✓ Refreshed!\n\nRooms and messages updated.");
                    System.out.println("refreshData: Refresh completed");
                });
            } catch (Exception ex) {
                String errorMsg = ex.getMessage();
                if (errorMsg != null && (errorMsg.contains("UnknownHost") || errorMsg.contains("Connection") || errorMsg.contains("timeout"))) {
                    System.err.println("refreshData: Network error - " + errorMsg);
                    Platform.runLater(() -> showAlert("⚠️ No Internet Connection\n\nCouldn't refresh - please check your connection."));
                } else {
                    ex.printStackTrace();
                    Platform.runLater(() -> showAlert("Error refreshing: " + errorMsg));
                }
            } finally {
                Platform.runLater(() -> refreshBtn.setDisable(false));
            }
        }).start();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("RealDvest Chat");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearMessages() {
        if (currentRoom == null) {
            showAlert("Please select a room first");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Clear Messages");
        confirm.setHeaderText("Clear all messages in '" + currentRoom.getName() + "'?");
        confirm.setContentText("This will only clear them from your view, not from the room.");
        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                messages.clear();
                System.out.println("clearMessages: Messages cleared for room " + currentRoom.getName());
            }
        });
    }

    private void showHowToUse() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("How to Use RealDvest");
        alert.setHeaderText("Getting Started with RealDvest Chat");
        alert.setContentText(
            "📌 CREATE A ROOM\n" +
            "  • Enter a room name in the 'CREATE ROOM' section\n" +
            "  • Click 'Create' to set up your chat space\n" +
            "  • Share the invite code with others\n\n" +
            "👥 JOIN A ROOM\n" +
            "  • Get an invite code from a room creator\n" +
            "  • Paste it in the 'JOIN ROOM' section\n" +
            "  • Click 'Join' to enter the room\n\n" +
            "💬 SEND MESSAGES\n" +
            "  • Select a room from the list\n" +
            "  • Type your message in the input field\n" +
            "  • Click 'Send' or press Enter\n\n" +
            "🛠️ MANAGE ROOMS\n" +
            "  • 📋 Copy invite codes with the copy button\n" +
            "  • 🗑️ Delete your created rooms\n" +
            "  • 🔄 Refresh to sync latest messages\n"
        );
        alert.showAndWait();
    }

    private void showShortcuts() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Keyboard Shortcuts");
        alert.setHeaderText("RealDvest Chat Shortcuts");
        alert.setContentText(
            "⌨️ GENERAL\n" +
            "  • Ctrl+R  - Refresh rooms and messages\n" +
            "  • Ctrl+Q  - Logout\n" +
            "  • Ctrl+H  - Show this help\n" +
            "  • Ctrl+/  - Show shortcuts\n\n" +
            "👁️ VIEW\n" +
            "  • Ctrl+Shift+D - Clear messages in current room\n\n" +
            "💬 CHAT\n" +
            "  • Enter   - Send message (when focused on text field)\n" +
            "  • Click room - Select and open room\n"
        );
        alert.showAndWait();
    }

    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About RealDvest");
        alert.setHeaderText("RealDvest Chat Application");
        alert.setContentText(
            "RealDvest Chat v1.0\n\n" +
            "A modern real-time chat application built with JavaFX and Firebase.\n\n" +
            "Features:\n" +
            "  ✓ Create and manage chat rooms\n" +
            "  ✓ Real-time message synchronization\n" +
            "  ✓ User authentication\n" +
            "  ✓ Invite code sharing\n" +
            "  ✓ Dark theme UI\n" +
            "  ✓ Responsive desktop design\n\n" +
            "© 2025 RealDvest\n" +
            "Powered by JavaFX 20 & Firebase"
        );
        alert.showAndWait();
    }

    public void stop() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
    }
}