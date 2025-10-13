package com.example.cashflow;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Record {
    private double amount;
    private String category1;
    private String category2; // This is what will be used for the PieChart categories
    private String notes;
    private String dateTime;

    private static final SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ENGLISH);
    private static final SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMMM hh:mm a", Locale.ENGLISH);

    // Constructor without notes and datetime
    public Record(String amount, String category1, String category2) {
        this.amount = Double.parseDouble(amount);
        this.category1 = category1;
        this.category2 = category2;  // Used for PieChart category
        this.notes = "";
        this.dateTime = "";
    }

    // Constructor with all fields
    public Record(String amount, String category1, String category2, String notes, String dateTime) {
        this.amount = Double.parseDouble(amount);
        this.category1 = category1;
        this.category2 = category2;  // Used for PieChart category
        this.notes = notes;
        setDateTime(dateTime);  // Set dateTime with formatted date
    }

    // Getters
    public double getAmount() {
        return amount;
    }

    public String getCategory1() {
        return category1;
    }

    public String getCategory2() {
        return category2;  // This is the field used for PieChart categories
    }

    public String getNotes() {
        return notes;
    }

    public String getDateTime() {
        return dateTime;
    }

    // Set dateTime with formatted date
    public void setDateTime(String dateTime) {
        try {
            Date date = inputFormat.parse(dateTime);
            this.dateTime = outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
            this.dateTime = dateTime;  // Fallback to original value if parsing fails
        }
    }
}
