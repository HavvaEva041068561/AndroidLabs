package com.example.androidlabs;

import android.os.Bundle;
import android.widget.TextView;

public class DadJokeActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_dad_joke);

        TextView textView = findViewById(R.id.txtJoke);

        textView.setText(
                "Why don't programmers like nature?\n\n" +
                        "Because it has too many bugs!"
        );
    }
}