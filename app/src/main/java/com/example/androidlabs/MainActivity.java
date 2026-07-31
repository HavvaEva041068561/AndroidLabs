package com.example.androidlabs;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "StarWarsAPI";

    private ListView characterListView;
    private ArrayList<JSONObject> characters;
    private CharacterAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        characterListView =
                findViewById(R.id.characterListView);

        characters = new ArrayList<>();
        adapter = new CharacterAdapter();

        characterListView.setAdapter(adapter);

        characterListView.setOnItemClickListener(
                (parent, view, position, id) ->
                        showCharacterDetails(position)
        );

        new CharacterQuery().execute(
                "https://swapi.py4e.com/api/people/"
        );
    }

    private void showCharacterDetails(int position) {

        if (position < 0 || position >= characters.size()) {
            return;
        }

        JSONObject selectedCharacter =
                characters.get(position);

        Bundle bundle = new Bundle();

        bundle.putString(
                "name",
                selectedCharacter.optString("name", "Unknown")
        );

        bundle.putString(
                "height",
                selectedCharacter.optString("height", "Unknown")
        );

        bundle.putString(
                "mass",
                selectedCharacter.optString("mass", "Unknown")
        );

        bundle.putString(
                "hair_color",
                selectedCharacter.optString(
                        "hair_color",
                        "Unknown"
                )
        );

        bundle.putString(
                "skin_color",
                selectedCharacter.optString(
                        "skin_color",
                        "Unknown"
                )
        );

        bundle.putString(
                "eye_color",
                selectedCharacter.optString(
                        "eye_color",
                        "Unknown"
                )
        );

        View detailsFrame =
                findViewById(R.id.detailsFrame);

        /*
         * On a phone, detailsFrame does not exist.
         * The details are displayed in EmptyActivity.
         */
        if (detailsFrame == null) {

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            EmptyActivity.class
                    );

            intent.putExtras(bundle);
            startActivity(intent);

        } else {

            /*
             * On a tablet, detailsFrame exists.
             * The fragment is displayed beside the ListView.
             */
            DetailsFragment fragment =
                    new DetailsFragment();

            fragment.setArguments(bundle);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(
                            R.id.detailsFrame,
                            fragment
                    )
                    .commit();
        }
    }

    private class CharacterQuery
            extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... urls) {

            HttpURLConnection connection = null;
            BufferedReader reader = null;

            try {

                URL url = new URL(urls[0]);

                connection =
                        (HttpURLConnection)
                                url.openConnection();

                connection.setRequestMethod("GET");

                connection.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                connection.setRequestProperty(
                        "User-Agent",
                        "AndroidLabs"
                );

                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                connection.connect();

                int responseCode =
                        connection.getResponseCode();

                Log.d(
                        TAG,
                        "HTTP response code: "
                                + responseCode
                );

                if (responseCode
                        != HttpURLConnection.HTTP_OK) {

                    Log.e(
                            TAG,
                            "API request failed. Response code: "
                                    + responseCode
                    );

                    return null;
                }

                reader =
                        new BufferedReader(
                                new InputStreamReader(
                                        connection
                                                .getInputStream()
                                )
                        );

                StringBuilder response =
                        new StringBuilder();

                String line;

                while ((line = reader.readLine())
                        != null) {

                    response.append(line);
                }

                Log.d(
                        TAG,
                        "API response received successfully."
                );

                return response.toString();

            } catch (Exception e) {

                Log.e(
                        TAG,
                        "Error downloading Star Wars characters.",
                        e
                );

                return null;

            } finally {

                try {

                    if (reader != null) {
                        reader.close();
                    }

                } catch (Exception e) {

                    Log.e(
                            TAG,
                            "Error closing the reader.",
                            e
                    );
                }

                if (connection != null) {
                    connection.disconnect();
                }
            }
        }

        @Override
        protected void onPostExecute(
                String responseText
        ) {

            if (responseText == null
                    || responseText.isEmpty()) {

                Log.e(
                        TAG,
                        "The API response is empty."
                );

                return;
            }

            try {

                JSONObject responseObject =
                        new JSONObject(responseText);

                JSONArray results =
                        responseObject.getJSONArray(
                                "results"
                        );

                characters.clear();

                for (
                        int index = 0;
                        index < results.length();
                        index++
                ) {

                    JSONObject character =
                            results.getJSONObject(index);

                    characters.add(character);
                }

                Log.d(
                        TAG,
                        "Characters loaded: "
                                + characters.size()
                );

                adapter.notifyDataSetChanged();

            } catch (Exception e) {

                Log.e(
                        TAG,
                        "Error parsing the API response.",
                        e
                );
            }
        }
    }

    private class CharacterAdapter
            extends BaseAdapter {

        @Override
        public int getCount() {
            return characters.size();
        }

        @Override
        public Object getItem(int position) {
            return characters.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(
                int position,
                View convertView,
                ViewGroup parent
        ) {

            View rowView = convertView;

            if (rowView == null) {

                rowView =
                        LayoutInflater
                                .from(MainActivity.this)
                                .inflate(
                                        android.R.layout
                                                .simple_list_item_1,
                                        parent,
                                        false
                                );
            }

            TextView characterName =
                    rowView.findViewById(
                            android.R.id.text1
                    );

            JSONObject character =
                    characters.get(position);

            characterName.setText(
                    character.optString(
                            "name",
                            "Unknown Character"
                    )
            );

            characterName.setTextSize(20);
            characterName.setPadding(
                    16,
                    16,
                    16,
                    16
            );

            return rowView;
        }
    }
}