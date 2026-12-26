package com.taskflow.android.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.taskflow.android.R;
import com.taskflow.android.data.repository.AuthRepository;
import com.taskflow.android.utils.ValidationUtils;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private MaterialButton btnSendReset;
    private CircularProgressIndicator progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);
        btnSendReset = findViewById(R.id.btnSendReset);
        progressBar = findViewById(R.id.progressBar);

        // Back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void setupClickListeners() {
        btnSendReset.setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

            if (!ValidationUtils.isValidEmail(email)) {
                tilEmail.setError("Please enter a valid email");
                return;
            }
            tilEmail.setError(null);

            AuthRepository authRepository = new AuthRepository(getApplication());
            authRepository.forgotPassword(email).observe(this, result -> {
                switch (result.getStatus()) {
                    case LOADING:
                        progressBar.setVisibility(View.VISIBLE);
                        btnSendReset.setEnabled(false);
                        break;
                    case SUCCESS:
                        progressBar.setVisibility(View.GONE);
                        btnSendReset.setEnabled(true);
                        Toast.makeText(this,
                                "Password reset instructions sent to your email",
                                Toast.LENGTH_LONG).show();
                        finish();
                        break;
                    case ERROR:
                        progressBar.setVisibility(View.GONE);
                        btnSendReset.setEnabled(true);
                        Toast.makeText(this, result.getMessage(), Toast.LENGTH_LONG).show();
                        break;
                }
            });
        });
    }
}
