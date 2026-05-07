package com.example.sit708_71p;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;

public class ItemAdapter extends ArrayAdapter<Item> {

    public ItemAdapter(Context context, ArrayList<Item> items) {
        super(context, 0, items);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        Item item = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_row, parent, false);
        }

        TextView tvTitle = convertView.findViewById(R.id.tvItemTitle);
        TextView tvRelativeTime = convertView.findViewById(R.id.tvRelativeTime);
        TextView tvLocation = convertView.findViewById(R.id.tvLocation);

        tvTitle.setText(item.getType() + " " + item.getName());
        tvLocation.setText("At " + item.getLocation());

        // Simple way to show relative time like "2 days ago"
        CharSequence relativeTime = DateUtils.getRelativeTimeSpanString(item.getTimestamp(), System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
        tvRelativeTime.setText(relativeTime);

        return convertView;
    }
}
