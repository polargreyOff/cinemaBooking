package ru.cinema.booking.android.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import ru.cinema.booking.android.R;

public abstract class ListScreen extends BaseActivity {
    protected RecyclerView list;
    protected SwipeRefreshLayout swipe;
    protected TextView status;
    protected EditText search;
    protected EditText date;
    protected Spinner sort;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_list);
        list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        swipe = findViewById(R.id.swipe);
        swipe.setOnRefreshListener(this::reload);
        status = findViewById(R.id.status);
        search = findViewById(R.id.search);
        date = findViewById(R.id.date);
        sort = findViewById(R.id.sort);
        findViewById(R.id.apply).setOnClickListener(view -> reload());
    }

    protected void title(String value) { ((TextView) findViewById(R.id.title)).setText(value); }
    protected void hideFilters() {
        search.setVisibility(View.GONE);
        date.setVisibility(View.GONE);
        sort.setVisibility(View.GONE);
        findViewById(R.id.apply).setVisibility(View.GONE);
    }
    protected void hidePaging() { findViewById(R.id.paging).setVisibility(View.GONE); }
    protected void addVisible(boolean visible, View.OnClickListener action) {
        View button = findViewById(R.id.add);
        button.setVisibility(visible ? View.VISIBLE : View.GONE);
        button.setOnClickListener(action);
    }
    protected void finishLoading(Exception error) {
        swipe.setRefreshing(false);
        if (error != null) status.setText(error.getMessage());
    }

    protected abstract void reload();
}
