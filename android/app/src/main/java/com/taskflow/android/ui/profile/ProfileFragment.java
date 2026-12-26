package com.taskflow.android.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.taskflow.android.R;
import com.taskflow.android.data.local.SessionManager;
import com.taskflow.android.data.repository.AuthRepository;
import com.taskflow.android.ui.auth.LoginActivity;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvEmail;
    private MaterialButton btnLogout, btnDeleteAccount;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        initViews(view);
        loadProfile();
        setupButtons();
    }

    private void initViews(View view) {
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnDeleteAccount = view.findViewById(R.id.btnDeleteAccount);
    }

    private void loadProfile() {
        tvName.setText(sessionManager.getUserName());
        tvEmail.setText(sessionManager.getUserEmail());
    }

    private void setupButtons() {
        btnLogout.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Logout", (dialog, which) -> performLogout())
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnDeleteAccount.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Delete Account")
                    .setMessage("This action cannot be undone. All your data will be permanently deleted.")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        // TODO: Call API to delete account
                        performLogout();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void performLogout() {
        AuthRepository authRepository = new AuthRepository(requireActivity().getApplication());
        authRepository.logout();

        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
