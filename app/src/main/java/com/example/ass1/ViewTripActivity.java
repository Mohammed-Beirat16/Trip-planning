package com.example.ass1;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ViewTripActivity extends AppCompatActivity {

    private EditText edtTitle, edtNotes;
    private TextView txtDate;
    private RadioGroup radioGroupCategory;
    private CheckBox cbImportant;
    private Switch swDone;

    private ArrayList<Trip> trips;
    private Trip currentTrip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_trip);

        edtTitle = findViewById(R.id.edtTitle);
        edtNotes = findViewById(R.id.edtNotes);
        txtDate = findViewById(R.id.txtDate);
        radioGroupCategory = findViewById(R.id.radioGroupCategory);
        cbImportant = findViewById(R.id.chkImportant);
        swDone = findViewById(R.id.switchDone);

        int tripId = getIntent().getIntExtra("tripId", -1);

        trips = loadTrips();

        for (Trip t : trips) {
            if (t.getId() == tripId) {
                currentTrip = t;
                break;
            }
        }

        if (currentTrip != null) {
            edtTitle.setText(currentTrip.getTitle());
            edtNotes.setText(currentTrip.getNotes());
            txtDate.setText(currentTrip.getDate());
            cbImportant.setChecked(currentTrip.isImportant());
            swDone.setChecked(currentTrip.isDone());

            if ("Work".equals(currentTrip.getCategory())) radioGroupCategory.check(R.id.rbWork);
            else if ("Entertainment".equals(currentTrip.getCategory())) radioGroupCategory.check(R.id.rbEntertainment);
        }

        // Disable editing
        edtTitle.setEnabled(false);
        edtNotes.setEnabled(false);
        cbImportant.setEnabled(false);
        swDone.setEnabled(false);
        for (int i = 0; i < radioGroupCategory.getChildCount(); i++) {
            radioGroupCategory.getChildAt(i).setEnabled(false);
        }
    }

    private ArrayList<Trip> loadTrips() {
        String json = getSharedPreferences("TRIP_PREFS", MODE_PRIVATE).getString("TRIPS", "");
        ArrayList<Trip> list = new ArrayList<>();
        if (!json.isEmpty()) {
            list = new com.google.gson.Gson().fromJson(json, new com.google.gson.reflect.TypeToken<ArrayList<Trip>>(){}.getType());
        }
        return list;
    }
}
