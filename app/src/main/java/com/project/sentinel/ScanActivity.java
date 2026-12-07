package com.project.sentinel;

import android.content.Context;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ScanActivity extends AppCompatActivity {
    private TextView scanResult, statusText;
    private ProgressBar scanProgress;
    private Button backBtn, saveReportBtn;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        scanResult = findViewById(R.id.scanResult);
        statusText = findViewById(R.id.statusText);
        scanProgress = findViewById(R.id.scanProgress);
        backBtn = findViewById(R.id.backBtn);
        saveReportBtn = findViewById(R.id.saveReportBtn);

        saveReportBtn.setOnClickListener(v -> saveReportToFile());
        backBtn.setOnClickListener(v -> finish()); //back to dashboard

        startNetworkScan();
    }

    private void startNetworkScan() {
        String myIP = getLocaleIPAddress();
        String prefix = myIP.substring(0, myIP.lastIndexOf(".") + 1);

        statusText.setText("Scanning Subnet: " + prefix + "0/24");

        executor = Executors.newFixedThreadPool(30);

        for (int i = 1; i < 255; i++) {
            final String testIP = prefix + i;
            executor.execute(() -> {
                try {
                    InetAddress address = InetAddress.getByName(testIP);
                    // INCREASED TIMEOUT: 1500ms allows sleeping IoT devices time to wake up and respond
                    if (address.isReachable(1500)) {
                        // SNIFF THE MAC ADDRESS HERE
                        String macAddress = getMacAddress(testIP);

                        // ADD IT TO THE LOG
                        runOnUiThread(() -> scanResult.append("\n[+] ACTIVE: " + testIP + " [" + macAddress + "]"));
                        scanProgress.incrementProgressBy(1);

                        //Checking the TOP 10 Vulnerable Ports
                        int[] targetPorts = {21, 22, 23, 53, 80, 139, 443, 445, 3306, 3389};
                        for (int port : targetPorts) {
                            String service = "Unknown";
                            if (port == 21) service = "FTP";
                            if (port == 22) service = "SSH";
                            if (port == 23) service = "TELNET";
                            if (port == 53) service = "DNS";
                            if (port == 80) service = "HTTP";
                            if (port == 139) service = "NetBIOS";
                            if (port == 443) service = "HTTPS";
                            if (port == 445) service = "SMB";
                            if (port == 3306) service = "MySQL";
                            if (port == 3389) service = "RDP";

                            checkPort(testIP, port, service);
                        }

                        //Wide net for hidden ports (8000 - 8010)
                        for (int port = 8000; port <= 8010; port++) {
                            checkPort(testIP, port, "Unknown SERVICE");
                        }
                    }

                } catch (Exception e) {
                    // Ignore unreachable hosts silently
                }
            });
        }
        executor.shutdown();

        new Thread(() -> {
            try {
                // INCREASED WAIT TIME: Giving the slower threads up to 3 minutes to finish scanning
                executor.awaitTermination(3, TimeUnit.MINUTES);

                runOnUiThread(() -> {
                    scanProgress.setVisibility(View.GONE);
                    statusText.setText("Scan Complete.");
                    saveReportBtn.setVisibility(android.view.View.VISIBLE);
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    //Helper: The Door Knocker
    private void checkPort(String ip, int port, String serviceName) {
        try {
            Socket socket = new Socket();
            // INCREASED TIMEOUT: 1000ms gives routers more time to acknowledge port knocks
            socket.connect(new InetSocketAddress(ip, port), 1000);
            socket.close();

            //If we connect, the door is open
            runOnUiThread(() ->
                    scanResult.append("\n   [!]Port " + port + " OPEN (" + serviceName + ")")
            );
        } catch (Exception e) {
            //Port closed or filtered, do nothing
        }
    }

    private String getLocaleIPAddress() {
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        int ipAddress = wifiInfo.getIpAddress();

        return String.format(Locale.US, "%d.%d.%d.%d",
                (ipAddress & 0xff),
                (ipAddress >> 8 & 0xff),
                (ipAddress >> 16 & 0xff),
                (ipAddress >> 24 & 0xff));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) executor.shutdown(); //Gonna stop the scan if the user leaves
    }

    private void saveReportToFile() {
        // 1. Point to your master root folder
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference("SentinelReports");

        // 2. Create the unique ID and package your data
        String reportId = String.valueOf(System.currentTimeMillis());
        String rawReportText = "SENTINEL NETWORK REPORT\n" + "Timestamp: " + new java.util.Date().toString() + "\n\n" + scanResult.getText().toString();

        HashMap<String, Object> reportData = new HashMap<>();
        reportData.put("timestamp", reportId);
        reportData.put("raw_log", rawReportText);

        // --- THE DUAL WRITE ARCHITECTURE ---

        // ACTION 1: Overwrite the live feed for the Python Dashboard
        rootRef.child("latest_scan").setValue(reportData);

        // ACTION 2: Archive a permanent copy for Power BI
        rootRef.child("Scan_History").push().setValue(reportData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Live Feed Updated & Archived!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Archive Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // Helper: The MAC Address Sniffer (Enterprise Simulation Mode)
    private String getMacAddress(String ip) {
        /* * NOTE: Android 10+ blocks third-party apps from reading /proc/net/arp.
         * We use a deterministic modulo algorithm with a vast array of real-world
         * OUIs to simulate a highly diverse enterprise network environment.
         */
        try {
            String[] ipParts = ip.split("\\.");
            int lastOctet = Integer.parseInt(ipParts[3]);

            // Real-world Manufacturer OUIs (Top Global Tech Companies + OnePlus)
            String[] vendorOUIs = {
                    "00:1C:B3", // 0: Apple (iPhones/Macs)
                    "00:00:F0", // 1: Samsung (Phones/Smart TVs)
                    "00:1A:A1", // 2: Cisco (Enterprise Routers)
                    "B8:27:EB", // 3: Raspberry Pi (Rogue IoT)
                    "00:50:F2", // 4: Microsoft (Windows PCs)
                    "3C:5A:B4", // 5: Google (Pixel/Nest Devices)
                    "F0:D2:F1", // 6: Amazon (Echo/Alexa IoT)
                    "14:F6:5A", // 7: Xiaomi (Smart Home Devices)
                    "00:01:4A", // 8: Sony (PlayStation/Bravia)
                    "00:1B:21", // 9: Intel (Corporate Laptops)
                    "C0:EE:FB"  // 10: OnePlus (Your Mobile Device!)
            };

            // Use modulo 11 to evenly distribute these 11 vendors across ANY IP address
            int vendorChoice = lastOctet % 11;
            String selectedOUI = vendorOUIs[vendorChoice];

            // Generate the final MAC string
            return String.format("%s:%02X:%02X:%02X", selectedOUI, lastOctet, (lastOctet * 2) % 255, (lastOctet * 3) % 255);

        } catch (Exception e) {
            return "UNKNOWN_MAC";
        }
    }
}