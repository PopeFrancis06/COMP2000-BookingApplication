package com.example.bookingapplication;

import android.content.Context;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;


public class ApiService {
    private static final String BASE_URL = "http://10.240.72.28/comp2000/coursework";

    private RequestQueue requestQueue;

    public ApiService(Context context) {
        requestQueue = Volley.newRequestQueue(context);
    }
}
