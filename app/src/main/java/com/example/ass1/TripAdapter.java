package com.example.ass1;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;

import java.util.ArrayList;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    private Context context;
    private ArrayList<Trip> trips;

    public TripAdapter(Context context, ArrayList<Trip> trips) {
        this.context = context;
        this.trips = trips;
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip trip = trips.get(position);
        holder.txtTitle.setText(trip.getTitle());
        holder.txtDate.setText(trip.getDate());
        holder.txtCategory.setText(trip.getCategory());

        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditTaskActivity.class);
            intent.putExtra("tripId", trip.getId());
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(context)
                    .setTitle("Confirm Delete")
                    .setMessage("Are you sure you want to delete this trip?")
                    .setPositiveButton("OK", (dialog, which) -> {

                        trips.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, trips.size());
                        saveTrips();
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> {

                        dialog.dismiss();
                    })
                    .create()
                    .show();
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ViewTripActivity.class);
            intent.putExtra("tripId", trip.getId());
            context.startActivity(intent);
        });
    }

    public void updateList(ArrayList<Trip> newList) {
        trips = newList;
        notifyDataSetChanged();
    }

    private void saveTrips() {
        Gson gson = new Gson();
        String json = gson.toJson(trips);
        context.getSharedPreferences("TRIP_PREFS", Context.MODE_PRIVATE)
                .edit()
                .putString("TRIPS", json)
                .apply();
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    public static class TripViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtDate, txtCategory;
        Button btnEdit, btnDelete;

        public TripViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtCategory = itemView.findViewById(R.id.txtCategory);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
