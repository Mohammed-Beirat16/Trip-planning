package com.example.ass1;



public class Trip  {
    private int id;
    private String title;
    private String date;
    private String category;
    private boolean important;
    private boolean done;
    private String notes;

    public Trip(int id, String title, String date, String category, boolean important, boolean done ,String notes) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.category = category;
        this.important = important;
        this.done = done;
        this.notes=notes;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getCategory() { return category; }
    public boolean isImportant() { return important; }
    public boolean isDone() { return done; }

    public void setTitle(String title) { this.title = title; }
    public void setDate(String date) { this.date = date; }
    public void setCategory(String category) { this.category = category; }
    public void setImportant(boolean important) { this.important = important; }
    public void setDone(boolean done) { this.done = done; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
