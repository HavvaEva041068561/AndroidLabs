package com.example.androidlabs;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

    private TextView textViewLabel;
    private EditText editTextInput;
    private Button buttonPressMe;
    private CheckBox checkBoxOption;

    private boolean undoInProgress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main_linear);
        editTextInput = findViewById(R.id.editTextInput);
        buttonPressMe = findViewById(R.id.buttonPressMe);
        checkBoxOption = findViewById(R.id.checkBoxOption);

        buttonPressMe.setOnClickListener(view -> {
            String currentText = editTextInput.getText().toString();

            textViewLabel.setText(currentText);

            Toast.makeText(
                    MainActivity.this,
                    getResources().getString(R.string.toast_message),
                    Toast.LENGTH_SHORT
            ).show();
        });

        checkBoxOption.setOnCheckedChangeListener((compoundButton, isChecked) -> {
            if (undoInProgress) {
                undoInProgress = false;
                return;
            }

            String stateText;

            if (isChecked) {
                stateText = getResources().getString(R.string.on);
            } else {
                stateText = getResources().getString(R.string.off);
            }

            String message =
                    getResources().getString(R.string.checkbox_message)
                            + " "
                            + stateText;

            Snackbar.make(
                            checkBoxOption,
                            message,
                            Snackbar.LENGTH_LONG
                    )
                    .setAction(
                            getResources().getString(R.string.undo),
                            view -> {
                                undoInProgress = true;
                                compoundButton.setChecked(!isChecked);
                            }
                    )
                    .show();
        });
    }
}