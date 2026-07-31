package com.example.androidlabs;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
public class MainActivity extends AppCompatActivity {

    private ImageView catImageView;
    private ProgressBar progressBar;

    private Bitmap currentBitmap;
    private boolean newImageReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        catImageView = findViewById(R.id.catImageView);
        progressBar = findViewById(R.id.progressBar);

        progressBar.setMax(100);

        new CatImages().execute();
    }

    private class CatImages extends AsyncTask<String, Integer, String> {

        @Override
        protected String doInBackground(String... strings) {

            while (!isCancelled()) {

                HttpURLConnection jsonConnection = null;
                HttpURLConnection imageConnection = null;

                try {
                    // Get information about a random cat image.
                    URL jsonUrl = new URL(
                            "https://cataas.com/cat?json=true"
                    );

                    jsonConnection =
                            (HttpURLConnection) jsonUrl.openConnection();

                    jsonConnection.setRequestMethod("GET");
                    jsonConnection.setConnectTimeout(10000);
                    jsonConnection.setReadTimeout(10000);

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(
                                    jsonConnection.getInputStream()
                            )
                    );

                    StringBuilder jsonBuilder = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        jsonBuilder.append(line);
                    }

                    reader.close();

                    JSONObject jsonObject =
                            new JSONObject(jsonBuilder.toString());

                    String imageId =
                            jsonObject.getString("id");

                    String imagePath =
                            jsonObject.getString("url");

                    File localImage = new File(
                            getFilesDir(),
                            imageId + ".jpg"
                    );

                    // Load the local copy when the file already exists.
                    if (localImage.exists()) {

                        currentBitmap =
                                BitmapFactory.decodeFile(
                                        localImage.getAbsolutePath()
                                );

                    } else {

                        // Build the complete image URL.
                        if (!imagePath.startsWith("http")) {
                            imagePath =
                                    "https://cataas.com" + imagePath;
                        }

                        URL imageUrl = new URL(imagePath);

                        imageConnection =
                                (HttpURLConnection)
                                        imageUrl.openConnection();

                        imageConnection.setConnectTimeout(10000);
                        imageConnection.setReadTimeout(15000);
                        imageConnection.connect();

                        InputStream imageStream =
                                imageConnection.getInputStream();

                        currentBitmap =
                                BitmapFactory.decodeStream(imageStream);

                        imageStream.close();

                        // Save the downloaded image locally.
                        if (currentBitmap != null) {

                            FileOutputStream outputStream =
                                    new FileOutputStream(localImage);

                            currentBitmap.compress(
                                    Bitmap.CompressFormat.JPEG,
                                    90,
                                    outputStream
                            );

                            outputStream.flush();
                            outputStream.close();
                        }
                    }

                    if (currentBitmap != null) {
                        newImageReady = true;
                    }

                    // Display each image while updating the timer.
                    for (int i = 0; i <= 100; i++) {

                        if (isCancelled()) {
                            return null;
                        }

                        publishProgress(i);

                        Thread.sleep(50);
                    }

                } catch (Exception e) {
                    e.printStackTrace();

                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException interruptedException) {
                        return null;
                    }

                } finally {

                    if (jsonConnection != null) {
                        jsonConnection.disconnect();
                    }

                    if (imageConnection != null) {
                        imageConnection.disconnect();
                    }
                }
            }

            return null;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {

            progressBar.setProgress(values[0]);

            if (newImageReady) {

                catImageView.setImageBitmap(currentBitmap);

                newImageReady = false;
            }

        }
    }

}