package com.project.sentinel;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class IntelActivity extends AppCompatActivity {

    private TextView cveFeedText;
    private ProgressBar threatProgressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intel);

        cveFeedText = findViewById(R.id.intelResult);
        Button backToDashBtn = findViewById(R.id.returnBtn);
        threatProgressBar = findViewById(R.id.scanProgressBar);

        // Kills the intel screen and returns to the Dashboard
        backToDashBtn.setOnClickListener(v -> finish());

        // Start the live API fetch
        fetchLiveThreatData();
    }

    private void fetchLiveThreatData() {
        // Run on a background thread so the app doesn't crash/freeze
        new Thread(() -> {
            try {
                runOnUiThread(() -> cveFeedText.setText("Establishing secure connection to US Gov CISA Threat Database...\n"));
                Thread.sleep(1000); // Cinematic pause

                // Official CISA KEV JSON Feed
                URL url = new URL("https://www.cisa.gov/sites/default/files/feeds/known_exploited_vulnerabilities.json");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    // Parse the JSON data
                    JSONObject cisaData = new JSONObject(response.toString());
                    JSONArray cveArray = cisaData.getJSONArray("vulnerabilities");

                    // Convert the raw CISA JSON Array into a standard Java List so we can sort it
                    List<JSONObject> threatList = new ArrayList<>();
                    for (int i = 0; i < cveArray.length(); i++) {
                        threatList.add(cveArray.getJSONObject(i));
                    }

                    // FORCE SORT: Sort the list by the "dateAdded" field (Newest dates at the top)
                    Collections.sort(threatList, (a, b) -> {
                        String dateA = a.optString("dateAdded", "1970-01-01");
                        String dateB = b.optString("dateAdded", "1970-01-01");
                        return dateB.compareTo(dateA); // Reverse comparison puts newest dates first
                    });

                    // Now that it's perfectly sorted by date, grab the top 5!
                    int threatsToDisplay = Math.min(5, threatList.size());

                    for (int i = 0; i < threatsToDisplay; i++) {
                        JSONObject threat = threatList.get(i);

                        String cveId = threat.optString("cveID", "UNKNOWN CVE");
                        String summary = threat.optString("vulnerabilityName", "No description provided.");
                        String vendor = threat.optString("vendorProject", "Unknown");

                        // Clean up the text so it fits the mobile screen nicely
                        if (summary.length() > 60) {
                            summary = summary.substring(0, 60) + "...";
                        }

                        // Because these are "Known Exploited Vulnerabilities", they are ALL Critical!
                        String finalOutput = String.format("[*] %s : [%s] %s. SEVERITY: CRITICAL (Actively Exploited)", cveId, vendor, summary);

                        Thread.sleep(800); // Cinematic typing effect

                        // Safely update UI
                        runOnUiThread(() -> cveFeedText.append("\n\n" + finalOutput));
                    }

                    Thread.sleep(1000);
                    runOnUiThread(() -> {
                        cveFeedText.append("\n\n[+] Live CISA KEV sync complete. System up to date.");
                        threatProgressBar.setVisibility(View.GONE); // VAPORIZE THE BAR ON SUCCESS
                    });

                } else {
                    runOnUiThread(() -> {
                        cveFeedText.append("\n\n[-] ERROR: Uplink failed. Response Code: " + responseCode);
                        threatProgressBar.setVisibility(View.GONE); // VAPORIZE THE BAR ON HTTP ERROR
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    cveFeedText.append("\n\n[-] OFFLINE MODE: Unable to reach threat database.\n" + e.getMessage());
                    threatProgressBar.setVisibility(View.GONE); // VAPORIZE THE BAR ON CRASH/OFFLINE
                });
            }
        }).start();
    }
}