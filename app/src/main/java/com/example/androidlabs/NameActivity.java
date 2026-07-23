package com.example.androidlabs;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class NameActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_name);

        TextView textViewWelcome = findViewById(R.id.textViewWelcome);
        Button buttonThankYou = findViewById(R.id.buttonThankYou);
        Button buttonChangeName = findViewById(R.id.buttonChangeName);

        Intent intent = getIntent();
        String userName = intent.getStringExtra("userName");

        if (userName == null) {
            userName = "";
        }

        textViewWelcome.setText(
                getString(R.string.welcome_user, userName)
        );

        buttonChangeName.setOnClickListener(view -> {
            setResult(0);
            finish();
        });

        buttonThankYou.setOnClickListener(view -> {
            setResult(1);
            finish();
        });
    }
}