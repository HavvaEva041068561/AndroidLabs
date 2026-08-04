package com.example.androidlabs;

import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        TextView textView = findViewById(R.id.txtMain);
        textView.setText("Welcome to Lab 8\n\nUse the Toolbar and Navigation Drawer.");
    }
}