package com.example.androidlabs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class DetailsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        View view = inflater.inflate(
                R.layout.fragment_details,
                container,
                false
        );

        TextView nameValue = view.findViewById(R.id.nameValue);
        TextView heightValue = view.findViewById(R.id.heightValue);
        TextView massValue = view.findViewById(R.id.massValue);
        TextView hairValue = view.findViewById(R.id.hairValue);
        TextView skinValue = view.findViewById(R.id.skinValue);
        TextView eyeValue = view.findViewById(R.id.eyeValue);

        Bundle arguments = getArguments();

        if (arguments != null) {

            nameValue.setText(arguments.getString("name", ""));
            heightValue.setText(arguments.getString("height", ""));
            massValue.setText(arguments.getString("mass", ""));
            hairValue.setText(arguments.getString("hair_color", ""));
            skinValue.setText(arguments.getString("skin_color", ""));
            eyeValue.setText(arguments.getString("eye_color", ""));
        }

        return view;
    }
}