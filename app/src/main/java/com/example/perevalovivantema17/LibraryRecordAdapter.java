package com.example.perevalovivantema17;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.List;

public class LibraryRecordAdapter extends ArrayAdapter<LibraryRecord> {

    private final LayoutInflater inflater;
    private final Context context;

    public LibraryRecordAdapter(@NonNull Context context, @NonNull List<LibraryRecord> records) {
        super(context, R.layout.item_library_record, records);
        this.context = context;
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_library_record, parent, false);
            holder = new ViewHolder();
            holder.tvTitle = convertView.findViewById(R.id.tvItemBookTitle);
            holder.tvAuthor = convertView.findViewById(R.id.tvItemBookAuthor);
            holder.tvStatusBadge = convertView.findViewById(R.id.tvItemStatusBadge);
            holder.tvReader = convertView.findViewById(R.id.tvItemReader);
            holder.tvTicket = convertView.findViewById(R.id.tvItemTicket);
            holder.tvGenreBadge = convertView.findViewById(R.id.tvItemGenreBadge);
            holder.tvDateAndType = convertView.findViewById(R.id.tvItemDateAndType);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        LibraryRecord record = getItem(position);
        if (record != null) {
            holder.tvTitle.setText("«" + record.getBookTitle() + "»");
            holder.tvAuthor.setText(record.getBookAuthor());
            holder.tvReader.setText("Читатель: " + record.getReaderName());
            holder.tvTicket.setText("Билет №" + record.getTicketNumber());
            holder.tvGenreBadge.setText(record.getGenre());

            String shortType = (record.getIssueType() != null && record.getIssueType().contains("Читальный"))
                    ? "Чит. зал" : "Абонемент";
            holder.tvDateAndType.setText(record.getIssueDate() + " • " + shortType + " (" + record.getLoanDays() + " дн.)");

            if (record.isReturned()) {
                holder.tvStatusBadge.setText("Возвращена");
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_returned);
                holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_returned_text));
            } else {
                holder.tvStatusBadge.setText("На руках: " + record.getLoanDays() + " дн.");
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_active);
                holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_active_text));
            }
        }

        return convertView;
    }

    private static class ViewHolder {
        TextView tvTitle;
        TextView tvAuthor;
        TextView tvStatusBadge;
        TextView tvReader;
        TextView tvTicket;
        TextView tvGenreBadge;
        TextView tvDateAndType;
    }
}
