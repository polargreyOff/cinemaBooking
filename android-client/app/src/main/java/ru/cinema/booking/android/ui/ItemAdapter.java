package ru.cinema.booking.android.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import ru.cinema.booking.android.R;

public class ItemAdapter<T> extends RecyclerView.Adapter<ItemAdapter.Holder> {
    private final List<T> items = new ArrayList<>();
    private final Function<T, String> label;
    private final Consumer<T> selected;

    public ItemAdapter(Function<T, String> label, Consumer<T> selected) {
        this.label = label;
        this.selected = selected;
    }

    public void show(List<T> values) {
        items.clear();
        if (values != null) items.addAll(values);
        notifyDataSetChanged();
    }

    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_item, parent, false);
        return new Holder(view);
    }

    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        T item = items.get(position);
        holder.label.setText(label.apply(item));
        holder.itemView.setOnClickListener(view -> selected.accept(item));
    }

    @Override public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView label;
        Holder(View view) { super(view); label = view.findViewById(R.id.label); }
    }
}
