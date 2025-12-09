package firebase;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.*;

import java.io.IOException;
import java.util.Objects;

/**
 * Firebase Auth via REST (email/password)
 */
public class FirebaseAuthService {

    // Firebase configuration
    private static final String API_KEY = "AIzaSyAPZTTxdyI9T_8C7Qh7Rqp20ESpT5HV5Z8";

    private static final String SIGNUP_URL = "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=" + API_KEY;
    private static final String SIGNIN_URL = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + API_KEY;

    private static FirebaseAuthService instance;
    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();

    public static class AuthResult {
        public boolean success;
        public String idToken;
        public String localId;
        public String errorMessage;
    }

    private FirebaseAuthService() {}

    public static synchronized FirebaseAuthService getInstance() {
        if (instance == null) instance = new FirebaseAuthService();
        return instance;
    }

    public AuthResult registerWithEmailAndPassword(String email, String password) throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);
        body.addProperty("returnSecureToken", true);

        RequestBody rb = RequestBody.create(body.toString().getBytes(), okhttp3.MediaType.parse("application/json; charset=utf-8"));
        Request req = new Request.Builder().url(SIGNUP_URL).post(rb).build();

        try (Response resp = client.newCall(req).execute()) {
            String s = Objects.requireNonNull(resp.body()).string();
            System.out.println("Register Response Code: " + resp.code());
            System.out.println("Register Response Body: " + s);
            AuthResult ar = new AuthResult();
            if (resp.isSuccessful()) {
                JsonObject jo = gson.fromJson(s, JsonObject.class);
                ar.success = true;
                ar.idToken = jo.get("idToken").getAsString();
                ar.localId = jo.get("localId").getAsString();
            } else {
                ar.success = false;
                try {
                    JsonObject jo = gson.fromJson(s, JsonObject.class);
                    if (jo.has("error")) {
                        JsonObject error = jo.getAsJsonObject("error");
                        if (error.has("message")) {
                            ar.errorMessage = error.get("message").getAsString();
                        } else {
                            ar.errorMessage = error.toString();
                        }
                    } else {
                        ar.errorMessage = s;
                    }
                } catch (Exception e) {
                    ar.errorMessage = s;
                }
            }
            return ar;
        }
    }

    public AuthResult signInWithEmailAndPassword(String email, String password) throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);
        body.addProperty("returnSecureToken", true);

        RequestBody rb = RequestBody.create(body.toString().getBytes(), okhttp3.MediaType.parse("application/json; charset=utf-8"));
        Request req = new Request.Builder().url(SIGNIN_URL).post(rb).build();

        try (Response resp = client.newCall(req).execute()) {
            String s = Objects.requireNonNull(resp.body()).string();
            System.out.println("SignIn Response Code: " + resp.code());
            System.out.println("SignIn Response Body: " + s);
            AuthResult ar = new AuthResult();
            if (resp.isSuccessful()) {
                JsonObject jo = gson.fromJson(s, JsonObject.class);
                ar.success = true;
                ar.idToken = jo.get("idToken").getAsString();
                ar.localId = jo.get("localId").getAsString();
            } else {
                ar.success = false;
                try {
                    JsonObject jo = gson.fromJson(s, JsonObject.class);
                    if (jo.has("error")) {
                        JsonObject error = jo.getAsJsonObject("error");
                        if (error.has("message")) {
                            ar.errorMessage = error.get("message").getAsString();
                        } else {
                            ar.errorMessage = error.toString();
                        }
                    } else {
                        ar.errorMessage = s;
                    }
                } catch (Exception e) {
                    ar.errorMessage = s;
                }
            }
            return ar;
        }
    }
}