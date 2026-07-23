package com.example.androidlabs;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final int NAME_REQUEST_CODE = 100;
    private static final String PREFS_NAME = "UserPreferences";
    private static final String KEY_USER_NAME = "userName";

    private EditText editTextName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextName = findViewById(R.id.editTextName);
        Button buttonNext = findViewById(R.id.buttonNext);

        SharedPreferences preferences =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        String savedName = preferences.getString(KEY_USER_NAME, "");

        if (!savedName.isEmpty()) {
            editTextName.setText(savedName);
        }

        buttonNext.setOnClickListener(view -> {
            String userName = editTextName.getText().toString().trim();

            Intent intent = new Intent(MainActivity.this, NameActivity.class);
            intent.putExtra("userName", userName);

            startActivityForResult(intent, NAME_REQUEST_CODE);
        });
    }

    @Override
    protected void onPause() {
        super.onPause();

        String userName = editTextName.getText().toString().trim();

        SharedPreferences preferences =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_USER_NAME, userName);
        editor.apply();
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            @Nullable Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == NAME_REQUEST_CODE) {
            if (resultCode == 0) {
                editTextName.requestFocus();
            } else if (resultCode == 1) {
                finish();
            }
        }
    }
}