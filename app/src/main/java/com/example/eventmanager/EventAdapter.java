
package com.example.eventmanager;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import java.util.ArrayList;

public class EventAdapter extends ArrayAdapter<Event> {

    public interface OnEventActionListener {

        void onEdit(Event event);

        void onDelete(Event event);
    }

    private final OnEventActionListener listener;

    public EventAdapter(Context context,
                        ArrayList<Event> events,
                        OnEventActionListener listener) {

        super(context, 0, events);
        this.listener = listener;
    }

    @Override
    public View getView(int position,
                        View convertView,
                        ViewGroup parent) {

        if (convertView == null) {

            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_event, parent, false);
        }

        Event event = getItem(position);

        TextView txtName =
                convertView.findViewById(R.id.txtName);

        TextView txtDate =
                convertView.findViewById(R.id.txtDate);

        TextView txtLocation =
                convertView.findViewById(R.id.txtLocation);

        TextView txtOrganiser =
                convertView.findViewById(R.id.txtOrganiser);

        TextView txtType =
                convertView.findViewById(R.id.txtType);

        TextView txtStatus =
                convertView.findViewById(R.id.txtStatus);

        Button btnEdit =
                convertView.findViewById(R.id.btnEdit);

        Button btnDelete =
                convertView.findViewById(R.id.btnDelete);

        if (event != null) {

            txtName.setText(event.getName());

            txtDate.setText("Date: " + event.getDate());

            txtLocation.setText(
                    "Location: " + event.getLocation());

            txtOrganiser.setText(
                    "Organiser: " + event.getOrganiser());

            txtType.setText("Type: " + event.getType());

            txtStatus.setText("Status: " + event.getStatus());

            // Display different colours for event status
            switch (event.getStatus()) {

                case "Upcoming":
                    txtStatus.setTextColor(
                            Color.parseColor("#2563EB"));
                    break;

                case "Completed":
                    txtStatus.setTextColor(
                            Color.parseColor("#15803D"));
                    break;

                case "Cancelled":
                    txtStatus.setTextColor(
                            Color.parseColor("#C62828"));
                    break;

                default:
                    txtStatus.setTextColor(
                            txtName.getCurrentTextColor());
            }

            // Handle edit button
            btnEdit.setOnClickListener(
                    v -> listener.onEdit(event));

            // Handle delete button
            btnDelete.setOnClickListener(
                    v -> listener.onDelete(event));
        }

        return convertView;
    }
}
