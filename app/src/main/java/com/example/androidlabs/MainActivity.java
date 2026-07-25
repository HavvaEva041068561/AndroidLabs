package com.example.androidlabs;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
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

    private static final String TAG = "TodoDatabase";

    private EditText editText;
    private Switch switchUrgent;
    private Button buttonAdd;
    private ListView listView;

    private ArrayList<TodoItem> todoList;
    private TodoAdapter adapter;

    private TodoDatabaseHelper dbHelper;
    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editText = findViewById(R.id.editText);
        switchUrgent = findViewById(R.id.switchUrgent);
        buttonAdd = findViewById(R.id.buttonAdd);
        listView = findViewById(R.id.listView);

        todoList = new ArrayList<>();

        dbHelper = new TodoDatabaseHelper(this);
        db = dbHelper.getWritableDatabase();

        loadTodosFromDatabase();

        adapter = new TodoAdapter();
        listView.setAdapter(adapter);

        buttonAdd.setOnClickListener(view -> addTodo());

        listView.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    AlertDialog.Builder builder =
                            new AlertDialog.Builder(MainActivity.this);

                    builder.setTitle(
                            getString(R.string.delete_title)
                    );

                    builder.setMessage(
                            getString(R.string.selected_row)
                                    + " "
                                    + position
                    );

                    builder.setPositiveButton(
                            getString(R.string.yes),
                            (dialog, which) ->
                                    deleteTodo(position)
                    );

                    builder.setNegativeButton(
                            getString(R.string.no),
                            null
                    );

                    builder.show();

                    return true;
                }
        );
    }

    private void addTodo() {

        String todoText =
                editText.getText().toString().trim();

        boolean isUrgent =
                switchUrgent.isChecked();

        if (todoText.isEmpty()) {
            return;
        }

        ContentValues values =
                new ContentValues();

        values.put(
                TodoDatabaseHelper.COLUMN_TEXT,
                todoText
        );

        values.put(
                TodoDatabaseHelper.COLUMN_URGENT,
                isUrgent ? 1 : 0
        );

        long newId = db.insert(
                TodoDatabaseHelper.TABLE_NAME,
                null,
                values
        );

        if (newId != -1) {

            TodoItem newItem =
                    new TodoItem(
                            newId,
                            todoText,
                            isUrgent
                    );

            todoList.add(newItem);

            editText.setText("");
            switchUrgent.setChecked(false);

            adapter.notifyDataSetChanged();
        }
    }

    private void deleteTodo(int position) {

        TodoItem selectedItem =
                todoList.get(position);

        int rowsDeleted = db.delete(
                TodoDatabaseHelper.TABLE_NAME,
                TodoDatabaseHelper.COLUMN_ID + " = ?",
                new String[]{
                        String.valueOf(
                                selectedItem.getId()
                        )
                }
        );

        if (rowsDeleted > 0) {
            todoList.remove(position);
            adapter.notifyDataSetChanged();
        }
    }

    private void loadTodosFromDatabase() {

        todoList.clear();

        Cursor cursor = db.query(
                TodoDatabaseHelper.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                TodoDatabaseHelper.COLUMN_ID + " ASC"
        );

        printCursor(cursor);

        int idIndex =
                cursor.getColumnIndexOrThrow(
                        TodoDatabaseHelper.COLUMN_ID
                );

        int textIndex =
                cursor.getColumnIndexOrThrow(
                        TodoDatabaseHelper.COLUMN_TEXT
                );

        int urgentIndex =
                cursor.getColumnIndexOrThrow(
                        TodoDatabaseHelper.COLUMN_URGENT
                );

        while (cursor.moveToNext()) {

            long id =
                    cursor.getLong(idIndex);

            String text =
                    cursor.getString(textIndex);

            boolean urgent =
                    cursor.getInt(urgentIndex) == 1;

            TodoItem item =
                    new TodoItem(
                            id,
                            text,
                            urgent
                    );

            todoList.add(item);
        }

        cursor.close();
    }

    private void printCursor(Cursor c) {

        Log.d(
                TAG,
                "Database version: "
                        + db.getVersion()
        );

        Log.d(
                TAG,
                "Number of columns: "
                        + c.getColumnCount()
        );

        String[] columnNames =
                c.getColumnNames();

        for (String columnName : columnNames) {
            Log.d(
                    TAG,
                    "Column name: "
                            + columnName
            );
        }

        Log.d(
                TAG,
                "Number of results: "
                        + c.getCount()
        );

        if (c.moveToFirst()) {

            do {

                StringBuilder row =
                        new StringBuilder();

                for (
                        int columnIndex = 0;
                        columnIndex < c.getColumnCount();
                        columnIndex++
                ) {

                    row.append(
                            columnNames[columnIndex]
                    );

                    row.append("=");

                    row.append(
                            c.getString(columnIndex)
                    );

                    if (
                            columnIndex
                                    < c.getColumnCount() - 1
                    ) {
                        row.append(", ");
                    }
                }

                Log.d(
                        TAG,
                        "Row: " + row
                );

            } while (c.moveToNext());
        }

        c.moveToPosition(-1);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (db != null && db.isOpen()) {
            db.close();
        }

        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    private class TodoAdapter
            extends BaseAdapter {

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
            return todoList
                    .get(position)
                    .getId();
        }

        @Override
        public View getView(
                int position,
                View convertView,
                ViewGroup parent
        ) {

            View rowView;

            if (convertView == null) {

                rowView =
                        LayoutInflater
                                .from(MainActivity.this)
                                .inflate(
                                        R.layout.todo_row,
                                        parent,
                                        false
                                );

            } else {
                rowView = convertView;
            }

            TextView todoText =
                    rowView.findViewById(
                            R.id.todoText
                    );

            TodoItem currentItem =
                    todoList.get(position);

            todoText.setText(
                    currentItem.getText()
            );

            if (currentItem.isUrgent()) {

                rowView.setBackgroundColor(
                        Color.RED
                );

                todoText.setTextColor(
                        Color.WHITE
                );

            } else {

                rowView.setBackgroundColor(
                        Color.TRANSPARENT
                );

                todoText.setTextColor(
                        Color.BLACK
                );
            }

            return rowView;
        }
    }
}