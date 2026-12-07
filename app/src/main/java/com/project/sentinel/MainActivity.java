package com.project.sentinel;

import android.content.Intent;
import android.os.Bundle;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    // ADD THESE LINES
    private FirebaseAuth mAuth;
    private EditText emailField, passwordField;
    private Button loginBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // 1. Initialize Firebase
        mAuth = FirebaseAuth.getInstance();

        // 2. Link the Java variables to XML IDs
        emailField = findViewById(R.id.emailInput);
        passwordField = findViewById(R.id.passInput);
        loginBtn = findViewById(R.id.loginBtn);

        // 3. What happens when click 'AUTHENTICATE'
        loginBtn.setOnClickListener(v -> {
            String email = emailField.getText().toString().trim();
            String password = passwordField.getText().toString().trim();

            // 1. Basic Null/Empty Check using strings.xml
            if (email.isEmpty() || password.isEmpty()) {
                emailField.setError(getString(R.string.err_empty_fields));
                return;
            }

            // 2. Technical Email Validation (Regex)
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailField.setError(getString(R.string.err_invalid_email));
                return;
            }

            // 3. Firebase Auth Call
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            // 1. Show Success Message
                            Toast.makeText(MainActivity.this, R.string.auth_success, Toast.LENGTH_SHORT).show();

                            // 2. The Transition Logic
                            Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                            startActivity(intent);

                            // 3. Kill MainActivity so the user can't "Go Back" to login
                            finish();
                        } else {
                            String error = task.getException() != null ? task.getException().getMessage() : "Unknown Error";
                            Toast.makeText(MainActivity.this, "Auth Failed: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
        }); // Closes the OnClickListener
    } // Closes the onCreate method
} // Closes the MainActivity class