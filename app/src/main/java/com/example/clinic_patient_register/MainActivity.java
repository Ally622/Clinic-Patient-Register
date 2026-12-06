package com.example.clinic_patient_register;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText etPatientId, etFullName, etAge, etPhone;
    private RadioGroup rgGender;
    private RadioButton rbFemale, rbMale;
    private Spinner spWard;
    private CompoundButton swAdmitted;

    private FirebaseFirestore db;
    private PatientAdapter adapter;
    private final List<Patient> patientList = new ArrayList<>();
    private ListenerRegistration patientListener;

    private static final String COLLECTION = "patients";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect screen elements
        etPatientId = findViewById(R.id.etPatientId);
        etFullName = findViewById(R.id.etFullName);
        etAge = findViewById(R.id.etAge);
        etPhone = findViewById(R.id.etPhone);

        rgGender = findViewById(R.id.rgGender);
        rbFemale = findViewById(R.id.rbFemale);
        rbMale = findViewById(R.id.rbMale);

        spWard = findViewById(R.id.spWard);
        swAdmitted = findViewById(R.id.swAdmitted);

        RecyclerView rvPatients = findViewById(R.id.rvPatients);

        // Connect to Firebase
        db = FirebaseFirestore.getInstance();

        // Populate ward spinner
        String[] wards = {
                "Select Ward",
                "Outpatient",
                "Maternity",
                "Paediatrics",
                "Surgical"
        };

        ArrayAdapter<String> wardAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                wards
        );

        wardAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spWard.setAdapter(wardAdapter);

        // Configure RecyclerView
        rvPatients.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PatientAdapter(patientList);
        rvPatients.setAdapter(adapter);

        // Item click listener to populate form
        adapter.setOnItemClickListener(this::displayPatient);

        // Button click listeners
        findViewById(R.id.btnAdd).setOnClickListener(v -> addPatient());

        findViewById(R.id.btnSearch).setOnClickListener(v -> searchPatient());

        findViewById(R.id.btnUpdate).setOnClickListener(v -> updatePatient());

        findViewById(R.id.btnDelete).setOnClickListener(v -> deletePatient());

        // Listen for real-time Firestore changes
        listenForPatients();
    }

    // Helper to get normalized patient ID
    private String getNormalizedPatientId() {
        return etPatientId.getText().toString().trim().toUpperCase();
    }

    // Validate patient information
    private boolean validateForm() {

        String id = getNormalizedPatientId();
        etPatientId.setText(id);
        String name = etFullName.getText().toString().trim();
        String ageText = etAge.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (!id.matches("P\\d{4}")) {
            etPatientId.setError("Enter an ID such as P0001");
            etPatientId.requestFocus();
            return false;
        }

        if (name.length() < 3) {
            etFullName.setError("Name must have at least 3 characters");
            etFullName.requestFocus();
            return false;
        }

        if (rgGender.getCheckedRadioButtonId() == -1) {
            showMessage("Please select gender");
            return false;
        }

        if (TextUtils.isEmpty(ageText)) {
            etAge.setError("Enter patient age");
            etAge.requestFocus();
            return false;
        }

        int age;

        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            etAge.setError("Enter a valid age");
            etAge.requestFocus();
            return false;
        }

        if (age < 0 || age > 120) {
            etAge.setError("Age must be between 0 and 120");
            etAge.requestFocus();
            return false;
        }

        if (!phone.matches("(07|01)\\d{8}")) {
            etPhone.setError("Enter a valid 10-digit phone number");
            etPhone.requestFocus();
            return false;
        }

        if (spWard.getSelectedItemPosition() == 0) {
            showMessage("Please select a ward");
            return false;
        }

        return true;
    }

    // Create Patient object from the form
    private Patient getPatientFromForm() {

        String id = getNormalizedPatientId();
        String name = etFullName.getText().toString().trim();

        String gender = rgGender.getCheckedRadioButtonId() == R.id.rbFemale
                ? "Female" : "Male";

        int age = Integer.parseInt(etAge.getText().toString().trim());

        String phone = etPhone.getText().toString().trim();
        String ward = spWard.getSelectedItem().toString();
        boolean admitted = swAdmitted.isChecked();

        return new Patient(id, name, gender, age, phone, ward, admitted);
    }

    // Add a new patient
    private void addPatient() {

        if (!validateForm()) {
            return;
        }

        Patient patient = getPatientFromForm();

        db.collection(COLLECTION)
                .document(patient.getPatientId())
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {
                        etPatientId.setError("This patient ID already exists");
                        showMessage("Patient ID already registered");
                    } else {

                        db.collection(COLLECTION)
                                .document(patient.getPatientId())
                                .set(patient)
                                .addOnSuccessListener(unused -> {
                                    showMessage("Patient registered successfully");
                                    clearForm();
                                })
                                .addOnFailureListener(e ->
                                        showMessage("Registration failed: " + e.getMessage()));
                    }
                })
                .addOnFailureListener(e ->
                        showMessage("Could not check patient ID: " + e.getMessage()));
    }

    // Search for a patient
    private void searchPatient() {

        String id = getNormalizedPatientId();
        etPatientId.setText(id);

        if (!id.matches("P\\d{4}")) {
            etPatientId.setError("Enter a valid patient ID");
            etPatientId.requestFocus();
            return;
        }

        db.collection(COLLECTION)
                .document(id)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        Patient patient = document.toObject(Patient.class);

                        if (patient != null) {
                            displayPatient(patient);
                            showMessage("Patient found");
                        }

                    } else {
                        showMessage("Patient not found");
                    }
                })
                .addOnFailureListener(e ->
                        showMessage("Search failed: " + e.getMessage()));
    }

    // Display patient details in the form
    private void displayPatient(Patient patient) {

        etPatientId.setText(patient.getPatientId());
        etFullName.setText(patient.getFullName());
        etAge.setText(String.valueOf(patient.getAge()));
        etPhone.setText(patient.getPhone());

        if ("Female".equals(patient.getGender())) {
            rbFemale.setChecked(true);
        } else {
            rbMale.setChecked(true);
        }

        if (patient.getWard() != null) {
            for (int i = 0; i < spWard.getCount(); i++) {
                if (patient.getWard().equals(spWard.getItemAtPosition(i).toString())) {
                    spWard.setSelection(i);
                    break;
                }
            }
        }

        swAdmitted.setChecked(patient.isAdmitted());
    }

    // Update phone, ward and admission status
    private void updatePatient() {

        String id = getNormalizedPatientId();
        etPatientId.setText(id);
        String phone = etPhone.getText().toString().trim();

        if (!id.matches("P\\d{4}")) {
            etPatientId.setError("Enter a valid patient ID");
            return;
        }

        if (!phone.matches("(07|01)\\d{8}")) {
            etPhone.setError("Enter a valid 10-digit phone number");
            return;
        }

        if (spWard.getSelectedItemPosition() == 0) {
            showMessage("Please select a ward");
            return;
        }

        db.collection(COLLECTION)
                .document(id)
                .get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
                        etPatientId.setError("Patient ID not found");
                        showMessage("Patient ID " + id + " not found");
                        return;
                    }

                    Map<String, Object> updates = new HashMap<>();
                    updates.put("phone", phone);
                    updates.put("ward", spWard.getSelectedItem().toString());
                    updates.put("admitted", swAdmitted.isChecked());

                    db.collection(COLLECTION)
                            .document(id)
                            .update(updates)
                            .addOnSuccessListener(unused ->
                                    showMessage("Patient updated successfully"))
                            .addOnFailureListener(e ->
                                    showMessage("Update failed: " + e.getMessage()));
                })
                .addOnFailureListener(e ->
                        showMessage("Could not check patient ID: " + e.getMessage()));
    }

    // Delete patient after confirmation
    private void deletePatient() {

        String id = getNormalizedPatientId();
        etPatientId.setText(id);

        if (!id.matches("P\\d{4}")) {
            etPatientId.setError("Enter a valid patient ID");
            return;
        }

        db.collection(COLLECTION)
                .document(id)
                .get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
                        etPatientId.setError("Patient ID not found");
                        showMessage("Patient ID " + id + " not found");
                        return;
                    }

                    new AlertDialog.Builder(this)
                            .setTitle("Delete Patient")
                            .setMessage("Are you sure you want to delete patient " + id + "?")
                            .setPositiveButton("Delete", (dialog, which) ->
                                    db.collection(COLLECTION)
                                            .document(id)
                                            .delete()
                                            .addOnSuccessListener(unused -> {
                                                showMessage("Patient deleted successfully");
                                                clearForm();
                                            })
                                            .addOnFailureListener(e ->
                                                    showMessage("Delete failed: " + e.getMessage())))
                            .setNegativeButton("Cancel", null)
                            .show();
                })
                .addOnFailureListener(e ->
                        showMessage("Could not check patient ID: " + e.getMessage()));
    }

    // Display all patients and listen for real-time updates
    private void listenForPatients() {

        patientListener = db.collection(COLLECTION)
                .addSnapshotListener((snapshots, error) -> {

                    if (error != null) {
                        showMessage("Could not load patients: " + error.getMessage());
                        return;
                    }

                    if (snapshots != null) {

                        List<Patient> updatedList = new ArrayList<>();

                        for (DocumentSnapshot document : snapshots.getDocuments()) {

                            Patient patient = document.toObject(Patient.class);

                            if (patient != null) {
                                updatedList.add(patient);
                            }
                        }

                        adapter.updatePatients(updatedList);
                    }
                });
    }

    // Clear all form fields
    private void clearForm() {

        etPatientId.setText("");
        etFullName.setText("");
        etAge.setText("");
        etPhone.setText("");

        rgGender.clearCheck();
        spWard.setSelection(0);
        swAdmitted.setChecked(false);
    }

    // Display messages
    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (patientListener != null) {
            patientListener.remove();
        }
    }
}
