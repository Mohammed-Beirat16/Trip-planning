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
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Calendar;

public class EditTaskActivity extends AppCompatActivity {

    private EditText edtTitle, edtNotes;
    private Button btnDate, btnSave;
    private RadioGroup radioGroupCategory;
    private CheckBox cbImportant;
    private Switch swDone;

    private ArrayList<Trip> trips;
    private Trip currentTrip;
    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_task);

        edtTitle = findViewById(R.id.edtTitle);
        edtNotes = findViewById(R.id.edtNotes);
        btnDate = findViewById(R.id.btnDate);
        btnSave = findViewById(R.id.btnSave);
        radioGroupCategory = findViewById(R.id.radioGroupCategory);
        cbImportant = findViewById(R.id.chkImportant);
        swDone = findViewById(R.id.switchDone);

        trips = loadTrips();

        int tripId = getIntent().getIntExtra("tripId", -1);

        for (Trip t : trips) {
            if (t.getId() == tripId) {
                currentTrip = t;
                break;
            }
        }

        if (currentTrip != null) {
            edtTitle.setText(currentTrip.getTitle());
            edtNotes.setText(currentTrip.getNotes());
            selectedDate = currentTrip.getDate();
            btnDate.setText(selectedDate);
            cbImportant.setChecked(currentTrip.isImportant());
            swDone.setChecked(currentTrip.isDone());

            if ("Work".equals(currentTrip.getCategory())) radioGroupCategory.check(R.id.rbWork);
            else if ("Entertainment".equals(currentTrip.getCategory())) radioGroupCategory.check(R.id.rbEntertainment);
        }

        btnDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveTrip());
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        if (!selectedDate.isEmpty()) {
            String[] parts = selectedDate.split("-");
            if (parts.length == 3) {
                year = Integer.parseInt(parts[0]);
                month = Integer.parseInt(parts[1]) - 1;
                day = Integer.parseInt(parts[2]);
            }
        }

        DatePickerDialog dpd = new DatePickerDialog(this,
                (DatePicker view, int y, int m, int d) -> {
                    selectedDate = y + "-" + (m + 1) + "-" + d;
                    btnDate.setText(selectedDate);
                },
                year, month, day);
        dpd.show();
    }

    private void saveTrip() {
        if (currentTrip == null) return;

        String title = edtTitle.getText().toString().trim();
        if (title.isEmpty() || selectedDate.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        currentTrip.setTitle(title);
        currentTrip.setNotes(edtNotes.getText().toString().trim());
        currentTrip.setDate(selectedDate);
        currentTrip.setImportant(cbImportant.isChecked());
        currentTrip.setDone(swDone.isChecked());

        String category = "Work";
        int checkedId = radioGroupCategory.getCheckedRadioButtonId();
        if (checkedId == R.id.rbWork) category = "Work";
        else if (checkedId == R.id.rbEntertainment) category = "Entertainment";

        currentTrip.setCategory(category);

        for (int i = 0; i < trips.size(); i++) {
            if (trips.get(i).getId() == currentTrip.getId()) {
                trips.set(i, currentTrip);
                break;
            }
        }

        saveTrips(trips);

        Toast.makeText(this, "Trip updated", Toast.LENGTH_SHORT).show();
        finish();
    }

    private ArrayList<Trip> loadTrips() {
        ArrayList<Trip> list = new ArrayList<>();
        String json = getSharedPreferences("TRIP_PREFS", Context.MODE_PRIVATE).getString("TRIPS", "");
        if (!json.equals("")) {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Trip>>() {}.getType();
            list = gson.fromJson(json, type);
        }
        return list;
    }

    private void saveTrips(ArrayList<Trip> trips) {
        Gson gson = new Gson();
        String json = gson.toJson(trips);
        getSharedPreferences("TRIP_PREFS", Context.MODE_PRIVATE).edit().putString("TRIPS", json).apply();
    }
}
