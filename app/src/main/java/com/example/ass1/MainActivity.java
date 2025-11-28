package com.example.ass1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerTrips;
    private TripAdapter adapter;
    private ArrayList<Trip> trips;
    private Button btAdd;
    private EditText edtSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerTrips = findViewById(R.id.recyclerView);
        btAdd = findViewById(R.id.btnAdd);
        edtSearch = findViewById(R.id.edtSearch);

        trips = loadTrips();

        adapter = new TripAdapter(this, trips);
        recyclerTrips.setLayoutManager(new LinearLayoutManager(this));
        recyclerTrips.setAdapter(adapter);

        btAdd.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddTaskActivity.class));
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            @Override
            public void onTextChanged(CharSequence s,int start,int before,int count){
                filterList(s.toString());
            }
            @Override public void afterTextChanged(Editable s){}
        });
    }

    private void filterList(String text) {
        ArrayList<Trip> filtered = new ArrayList<>();
        for (Trip t : trips) {
            if (t.getTitle().toLowerCase().contains(text.toLowerCase()))
                filtered.add(t);
        }
        adapter.updateList(filtered);
    }

    private ArrayList<Trip> loadTrips() {
        SharedPreferences prefs = getSharedPreferences("TRIP_PREFS", Context.MODE_PRIVATE);
        String json = prefs.getString("TRIPS", "");
        if (!json.equals("")) {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Trip>>(){}.getType();
            return gson.fromJson(json, type);
        }
        return new ArrayList<>();
    }

    @Override
    protected void onResume() {
        super.onResume();

        ArrayList<Trip> updatedTrips = loadTrips();

        trips.clear();
        trips.addAll(updatedTrips);

        adapter.notifyDataSetChanged();
    }
}