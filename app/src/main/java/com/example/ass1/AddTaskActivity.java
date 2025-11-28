package com.example.ass1;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Calendar;

public class AddTaskActivity extends AppCompatActivity {

    private EditText edtTitle;
    private Button btnPickDate, btnSave;
    private TextView txtDate;
    private RadioGroup radioGroupCategory;
    private CheckBox cbImportant;
    private Switch swDone;

    private String selectedDate = "";
    private ArrayList<Trip> trips;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        edtTitle = findViewById(R.id.edtTitle);
        //edtNotes = findViewById(R.id.edtNotes);
        btnPickDate = findViewById(R.id.btnPickDate);
        txtDate = findViewById(R.id.txtDate);
        radioGroupCategory = findViewById(R.id.radioGroupCategory);
        cbImportant = findViewById(R.id.cbImportant);
        swDone = findViewById(R.id.switchDone);
        btnSave = findViewById(R.id.btnSave);

        trips = loadTrips();

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveTask());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (DatePicker view, int y, int m, int d) -> {
                    selectedDate = y + "-" + (m + 1) + "-" + d;
                    txtDate.setText(selectedDate);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void saveTask() {
        String title = edtTitle.getText().toString().trim();
        if (title.isEmpty() || selectedDate.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String category = "Work";
        int checkedId = radioGroupCategory.getCheckedRadioButtonId();
        if (checkedId == R.id.rbWork) category = "Work";
        else if (checkedId == R.id.rbEntertainment) category = "Entertainment";

        boolean important = cbImportant.isChecked();
        boolean done = swDone.isChecked();
        int id = getNextTripId();

        Trip trip = new Trip(id, title, selectedDate, category, important, done, null);
        trips.add(trip);
        saveTrips(trips);

        Toast.makeText(this, "Trip Added", Toast.LENGTH_SHORT).show();
        finish();
    }

    private int getNextTripId() {
        int maxId = 0;
        for (Trip t : trips) {
            if (t.getId() > maxId) maxId = t.getId();
        }
        return maxId + 1;
    }

    private ArrayList<Trip> loadTrips() {
        ArrayList<Trip> list = new ArrayList<>();
        String json = getSharedPreferences("TRIP_PREFS", Context.MODE_PRIVATE)
                .getString("TRIPS", "");
        if (!json.equals("")) {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Trip>>(){}.getType();
            list = gson.fromJson(json, type);
        }
        return list;
    }

    private void saveTrips(ArrayList<Trip> trips) {
        Gson gson = new Gson();
        String json = gson.toJson(trips);
        getSharedPreferences("TRIP_PREFS", Context.MODE_PRIVATE)
                .edit()
                .putString("TRIPS", json)
                .apply();
    }
    @Override
    protected void onPause() {
        super.onPause();
        saveTrips(trips);
    }

    @Override
    protected void onStop() {
        super.onStop();
        saveTrips(trips);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        saveTrips(trips);
    }
}
