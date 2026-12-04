
package com.example.eventmanager;

import android.app.DatePickerDialog;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private final ArrayList<Event> events = new ArrayList<>();

    private EventAdapter eventAdapter;
    private TextView txtEventCount;

    private final String[] eventTypes = {
            "Conference",
            "Workshop",
            "Seminar",
            "Social",
            "Other"
    };

    private final String[] eventStatuses = {
            "Upcoming",
            "Completed",
            "Cancelled"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // Connect views
        Button btnAddEvent = findViewById(R.id.btnAddEvent);
        ListView listEvents = findViewById(R.id.listEvents);
        TextView txtEmpty = findViewById(R.id.txtEmpty);

        txtEventCount = findViewById(R.id.txtEventCount);

        // Initialise SQLite database
        databaseHelper = new DatabaseHelper(this);

        // Set up custom event adapter
        eventAdapter = new EventAdapter(
                this,
                events,
                new EventAdapter.OnEventActionListener() {

                    @Override
                    public void onEdit(Event event) {
                        showEventDialog(event);
                    }

                    @Override
                    public void onDelete(Event event) {
                        showDeleteDialog(event);
                    }
                }
        );

        listEvents.setAdapter(eventAdapter);
        listEvents.setEmptyView(txtEmpty);

        // Add a new event
        btnAddEvent.setOnClickListener(
                v -> showEventDialog(null));

        // Retrieve saved events when the app opens
        loadEvents();
    }

    // Read events from SQLite
    private void loadEvents() {

        try {
            ArrayList<Event> savedEvents =
                    databaseHelper.getAllEvents();

            events.clear();
            events.addAll(savedEvents);

            eventAdapter.notifyDataSetChanged();

            txtEventCount.setText(
                    "All Events (" + events.size() + ")");

        } catch (SQLiteException e) {

            Toast.makeText(this,
                    "Unable to load events",
                    Toast.LENGTH_LONG).show();
        }
    }

    // Show the add or edit event dialog
    private void showEventDialog(Event existingEvent) {

        boolean isEditing = existingEvent != null;

        View dialogView = getLayoutInflater().inflate(
                R.layout.dialog_add_event, null);

        EditText edtName = dialogView.findViewById(
                R.id.edtEventName);

        EditText edtDate = dialogView.findViewById(
                R.id.edtEventDate);

        EditText edtLocation = dialogView.findViewById(
                R.id.edtEventLocation);

        EditText edtOrganiser = dialogView.findViewById(
                R.id.edtEventOrganiser);

        Spinner spType = dialogView.findViewById(
                R.id.spEventType);

        Spinner spStatus = dialogView.findViewById(
                R.id.spEventStatus);

        // Configure event type spinner
        ArrayAdapter<String> typeAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        eventTypes
                );

        typeAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spType.setAdapter(typeAdapter);

        // Configure event status spinner
        ArrayAdapter<String> statusAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        eventStatuses
                );

        statusAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spStatus.setAdapter(statusAdapter);

        // Populate existing data when editing
        if (isEditing) {

            edtName.setText(existingEvent.getName());
            edtDate.setText(existingEvent.getDate());
            edtLocation.setText(existingEvent.getLocation());
            edtOrganiser.setText(existingEvent.getOrganiser());

            int typePosition = Arrays.asList(eventTypes)
                    .indexOf(existingEvent.getType());

            int statusPosition = Arrays.asList(eventStatuses)
                    .indexOf(existingEvent.getStatus());

            spType.setSelection(Math.max(0, typePosition));
            spStatus.setSelection(Math.max(0, statusPosition));
        }

        // Open date picker
        edtDate.setOnClickListener(
                v -> showDatePicker(edtDate));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEditing
                        ? "Edit Event"
                        : "Add New Event")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(
                        isEditing
                                ? "Update Event"
                                : "Save Event",
                        null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String name = edtName.getText()
                            .toString().trim();

                    String date = edtDate.getText()
                            .toString().trim();

                    String location = edtLocation.getText()
                            .toString().trim();

                    String organiser = edtOrganiser.getText()
                            .toString().trim();

                    String type = spType.getSelectedItem()
                            .toString();

                    String status = spStatus.getSelectedItem()
                            .toString();

                    // Validate event name
                    if (name.isEmpty()) {
                        edtName.setError("Please enter event name");
                        edtName.requestFocus();
                        return;
                    }

                    // Validate event date
                    if (!isValidDate(date)) {

                        edtDate.setError("Please select a valid date");

                        Toast.makeText(this,
                                "Please select a valid date",
                                Toast.LENGTH_SHORT).show();

                        return;
                    }

                    // Validate event location
                    if (location.isEmpty()) {
                        edtLocation.setError("Please enter location");
                        edtLocation.requestFocus();
                        return;
                    }

                    // Validate event organiser
                    if (organiser.isEmpty()) {
                        edtOrganiser.setError("Please enter organiser");
                        edtOrganiser.requestFocus();
                        return;
                    }

                    // Create the event object
                    Event event = new Event(
                            isEditing ? existingEvent.getId() : 0,
                            name,
                            date,
                            location,
                            organiser,
                            type,
                            status
                    );

                    boolean success;

                    try {

                        if (isEditing) {

                            // Update existing event
                            success = databaseHelper
                                    .updateEvent(event) > 0;

                        } else {

                            // Insert new event
                            success = databaseHelper
                                    .insertEvent(event) != -1;
                        }

                    } catch (SQLiteException e) {
                        success = false;
                    }

                    if (success) {

                        Toast.makeText(this,
                                isEditing
                                        ? "Event updated successfully"
                                        : "Event added successfully",
                                Toast.LENGTH_SHORT).show();

                        loadEvents();
                        dialog.dismiss();

                    } else {

                        Toast.makeText(this,
                                "Unable to save event",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Confirm before deleting an event
    private void showDeleteDialog(Event event) {

        new AlertDialog.Builder(this)

                .setTitle("Delete Event")

                .setMessage(
                        "Are you sure you want to delete \""
                                + event.getName() + "\"?")

                .setNegativeButton("Cancel", null)

                .setPositiveButton("Delete", (dialog, which) -> {

                    try {

                        int deletedRows = databaseHelper
                                .deleteEvent(event.getId());

                        if (deletedRows > 0) {

                            Toast.makeText(this,
                                    "Event deleted successfully",
                                    Toast.LENGTH_SHORT).show();

                            loadEvents();

                        } else {

                            Toast.makeText(this,
                                    "Unable to delete event",
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (SQLiteException e) {

                        Toast.makeText(this,
                                "Database error",
                                Toast.LENGTH_SHORT).show();
                    }
                })

                .show();
    }

    // Display date picker
    private void showDatePicker(EditText edtDate) {

        Calendar calendar = Calendar.getInstance();

        String currentDate = edtDate.getText()
                .toString().trim();

        if (isValidDate(currentDate)) {

            try {

                SimpleDateFormat format =
                        new SimpleDateFormat(
                                "dd/MM/yyyy", Locale.US);

                format.setLenient(false);

                Date parsedDate = format.parse(currentDate);

                if (parsedDate != null) {
                    calendar.setTime(parsedDate);
                }

            } catch (ParseException ignored) {
            }
        }

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    String date = String.format(
                            Locale.US,
                            "%02d/%02d/%04d",
                            day,
                            month + 1,
                            year
                    );

                    edtDate.setText(date);
                    edtDate.setError(null);
                },

                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePicker.show();
    }

    // Validate the DD/MM/YYYY date format
    private boolean isValidDate(String date) {

        if (!date.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "dd/MM/yyyy", Locale.US);

        format.setLenient(false);

        try {
            return format.parse(date) != null;
        } catch (ParseException e) {
            return false;
        }
    }

    // Close database connection
    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {
            databaseHelper.close();
        }

        super.onDestroy();
    }
}
