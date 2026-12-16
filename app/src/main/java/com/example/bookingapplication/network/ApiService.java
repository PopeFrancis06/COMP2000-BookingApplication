package com.example.bookingapplication.network;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.bookingapplication.models.User;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ApiService {
    private static final String BASE_URL = "http://10.240.72.28/comp2000/coursework";

    private final RequestQueue requestQueue;

    public interface ApiCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    public ApiService(Context context) {
        requestQueue = Volley.newRequestQueue(context.getApplicationContext());
    }

    // 1. Create Student Database (POST /create_student/{student_id})
    public void createStudentDatabase(String studentId, ApiCallback<String> callback) {
        String url = BASE_URL + "/create_student/" + studentId;

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        callback.onSuccess(json.optString("message", "Database created successfully"));
                    } catch (JSONException e) {
                        callback.onSuccess(response);
                    }
                },
                error -> callback.onError(getErrorMessage(error))
        );

        requestQueue.add(request);
    }

    // 2. Create User Entry (POST /create_user/{student_id})
    public void createUser(String studentId, User user, ApiCallback<String> callback) {
        String url = BASE_URL + "/create_user/" + studentId;

        try {
            JSONObject body = user.toJsonObject();

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body,
                    response -> callback.onSuccess(response.optString("message", "User created successfully")),
                    error -> callback.onError(getErrorMessage(error))
            );

            requestQueue.add(request);
        } catch (JSONException e) {
            callback.onError("Failed to serialize user data: " + e.getMessage());
        }
    }

    // 3. Read All Users (GET /read_all_users/{student_id})
    public void readAllUsers(String studentId, ApiCallback<List<User>> callback) {
        String url = BASE_URL + "/read_all_users/" + studentId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        List<User> userList = new ArrayList<>();
                        JSONArray usersArray = response.getJSONArray("users");
                        for (int i = 0; i < usersArray.length(); i++) {
                            JSONObject userObj = usersArray.getJSONObject(i);
                            userList.add(User.fromJsonObject(userObj));
                        }
                        callback.onSuccess(userList);
                    } catch (JSONException e) {
                        callback.onError("Failed to parse user list: " + e.getMessage());
                    }
                },
                error -> callback.onError(getErrorMessage(error))
        );

        requestQueue.add(request);
    }

    // 4. Read Specific User (GET /read_user/{student_id}/{user_id})
    public void readUser(String studentId, String userId, ApiCallback<User> callback) {
        String url = BASE_URL + "/read_user/" + studentId + "/" + userId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject userObj = response.getJSONObject("user");
                        callback.onSuccess(User.fromJsonObject(userObj));
                    } catch (JSONException e) {
                        callback.onError("Failed to parse user: " + e.getMessage());
                    }
                },
                error -> callback.onError(getErrorMessage(error))
        );

        requestQueue.add(request);
    }

    // 5. Update User (PUT /update_user/{student_id}/{user_id})
    public void updateUser(String studentId, String userId, User user, ApiCallback<String> callback) {
        String url = BASE_URL + "/update_user/" + studentId + "/" + userId;

        try {
            JSONObject body = user.toJsonObject();

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, body,
                    response -> callback.onSuccess(response.optString("message", "User updated successfully")),
                    error -> callback.onError(getErrorMessage(error))
            );

            requestQueue.add(request);
        } catch (JSONException e) {
            callback.onError("Failed to serialize user data: " + e.getMessage());
        }
    }

    // 6. Delete User (DELETE /delete_user/{student_id}/{user_id})
    public void deleteUser(String studentId, String userId, ApiCallback<String> callback) {
        String url = BASE_URL + "/delete_user/" + studentId + "/" + userId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, url, null,
                response -> callback.onSuccess(response.optString("message", "User deleted successfully")),
                error -> callback.onError(getErrorMessage(error))
        );

        requestQueue.add(request);
    }

    private String getErrorMessage(VolleyError error) {
        if (error.networkResponse != null && error.networkResponse.data != null) {
            try {
                String body = new String(error.networkResponse.data);
                JSONObject json = new JSONObject(body);
                if (json.has("detail")) {
                    return json.getString("detail");
                }
            } catch (Exception ignored) {}
        }
        if (error.getMessage() != null) {
            return error.getMessage();
        }
        return "Network request failed (Code: " + (error.networkResponse != null ? error.networkResponse.statusCode : "Unknown") + ")";
    }
}
