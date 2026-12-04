package com.group14.dugtongbuhay;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.Spinner;
import android.widget.TextView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.group14.dugtongbuhay.ui.Ui;

import exception.DataStorageException;
import model.BloodType;
import model.Donor;
import model.Location;
import service.PlaceCatalog;

/** Donor registration, following the same steps as ConsoleMenu.registerDonor. */
public class RegisterActivity extends Activity {

    private AppCore core;
    private BloodType bloodType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        Ui.applySystemBars(this, findViewById(R.id.root), findViewById(R.id.header),
                findViewById(R.id.register_scroll), false);
        core = AppCore.get();
        if (core == null) {
            finish();
            return;
        }
        findViewById(R.id.register_back).setOnClickListener(v -> finish());

        Ui.bloodTypeChips((GridLayout) findViewById(R.id.register_types), null, type -> bloodType = type);

        List<String> places = new ArrayList<>();
        for (Location place : PlaceCatalog.getAll()) {
            places.add(place.getName());
        }
        ((Spinner) findViewById(R.id.register_place)).setAdapter(Ui.spinnerAdapter(this, places));

        findViewById(R.id.register_submit).setOnClickListener(v -> register());
    }

    private void showError(String message) {
        TextView error = findViewById(R.id.register_error);
        error.setText(message);
        error.setVisibility(View.VISIBLE);
    }

    private void register() {
        findViewById(R.id.register_error).setVisibility(View.GONE);
        Donor donor;
        char[] password;
        try {
            String name = Ui.required(findViewById(R.id.register_name), "Name");
            String phone = Ui.phone(findViewById(R.id.register_phone));
            if (bloodType == null) {
                throw new IllegalArgumentException("Choose your blood type.");
            }
            Spinner placeSpinner = findViewById(R.id.register_place);
            Location place = PlaceCatalog.getAll().get(placeSpinner.getSelectedItemPosition());
            donor = new Donor(core.registry.nextDonorId(), name, phone, bloodType, place);
            password = Ui.takeNewPassword(findViewById(R.id.register_password), findViewById(R.id.register_confirm));
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return;
        }

        try {
            core.registry.addDonor(donor);
            // Persist the profile first so a saved credential always has a profile to load.
            core.save();
        } catch (Exception e) {
            Arrays.fill(password, '\0');
            showError(Ui.messageOf(e));
            return;
        }

        View submit = findViewById(R.id.register_submit);
        submit.setEnabled(false);
        AlertDialog wait = Ui.progress(this, "Creating your account…");
        core.background(this, () -> {
            try {
                core.accounts.enroll(donor.getId(), password);
                return donor.getId();
            } catch (IOException e) {
                throw new DataStorageException("Profile " + donor.getId()
                        + " was saved, but its password could not be saved. Ask the local operator to set it up.");
            } finally {
                Arrays.fill(password, '\0');
            }
        }, id -> {
            wait.dismiss();
            core.registry.getAuditLog().record(id, "Registered");
            core.saveQuietly();
            new AlertDialog.Builder(this)
                    .setTitle("Welcome, donor " + id + "!")
                    .setMessage("Your Donor ID is " + id + ". You will use it to sign in.\n\n"
                            + "You will NOT receive alerts until you turn on \"Receive emergency alerts\" "
                            + "on your donor page.")
                    .setCancelable(false)
                    .setPositiveButton("Go to my donor page", (d, w) -> {
                        startActivity(new Intent(this, DonorActivity.class)
                                .putExtra(RoleActivity.EXTRA_USER_ID, id));
                        finish();
                    })
                    .show();
        }, e -> {
            wait.dismiss();
            submit.setEnabled(true);
            Ui.error(this, Ui.messageOf(e));
        });
    }
}
