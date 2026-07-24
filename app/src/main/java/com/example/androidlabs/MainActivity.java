package com.example.androidlabs;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText editText;
    private Switch switchUrgent;
    private Button buttonAdd;
    private ListView listView;

    private ArrayList<TodoItem> todoList;
    private TodoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editText = findViewById(R.id.editText);
        switchUrgent = findViewById(R.id.switchUrgent);
        buttonAdd = findViewById(R.id.buttonAdd);
        listView = findViewById(R.id.listView);

        todoList = new ArrayList<>();
        adapter = new TodoAdapter();

        listView.setAdapter(adapter);
        listView.setOnItemLongClickListener((parent, view, position, id) -> {

            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);

            builder.setTitle(getString(R.string.delete_title));

            builder.setMessage(getString(R.string.selected_row) + " " + position);

            builder.setPositiveButton(getString(R.string.yes), (dialog, which) -> {

                todoList.remove(position);
                adapter.notifyDataSetChanged();

            });

            builder.setNegativeButton(getString(R.string.no), null);

            builder.show();

            return true;
        });

        buttonAdd.setOnClickListener(view -> {

            String todoText = editText.getText().toString().trim();
            boolean isUrgent = switchUrgent.isChecked();

            if (!todoText.isEmpty()) {
                TodoItem newItem = new TodoItem(todoText, isUrgent);
                todoList.add(newItem);

                editText.setText("");
                switchUrgent.setChecked(false);

                adapter.notifyDataSetChanged();
            }
        });
    }

    private class TodoAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return todoList.size();
        }

        @Override
        public Object getItem(int position) {
            return todoList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {

            View rowView;

            if (convertView == null) {
                rowView = LayoutInflater.from(MainActivity.this)
                        .inflate(R.layout.todo_row, parent, false);
            } else {
                rowView = convertView;
            }

            TextView todoText = rowView.findViewById(R.id.todoText);

            TodoItem currentItem = todoList.get(position);

            todoText.setText(currentItem.getText());

            if (currentItem.isUrgent()) {
                rowView.setBackgroundColor(Color.RED);
                todoText.setTextColor(Color.WHITE);
            } else {
                rowView.setBackgroundColor(Color.TRANSPARENT);
                todoText.setTextColor(Color.BLACK);
            }

            return rowView;
        }
    }
}