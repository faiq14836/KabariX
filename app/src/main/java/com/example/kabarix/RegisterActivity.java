package com.example.kabarix;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etName, etPhone, etEmail, etPassword, etAddress, etVehicle;
    Spinner spinnerRole;
    Button btnRegister;
    TextView tvGoLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        KabariXDataStore.syncFromDb(this);

        etName = findViewById(R.id.etRegName);
        etPhone = findViewById(R.id.etRegPhone);
        etEmail = findViewById(R.id.etRegEmail);
        etPassword = findViewById(R.id.etRegPassword);
        etAddress = findViewById(R.id.etRegAddress);
        etVehicle = findViewById(R.id.etRegVehicle);
        spinnerRole = findViewById(R.id.spinnerRegRole);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoLogin = findViewById(R.id.tvGoLogin);

        String[] roles = {"Customer", "Rider"};
        spinnerRole.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles));

        spinnerRole.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                boolean isRider = "Rider".equals(roles[position]);
                etVehicle.setVisibility(isRider ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            String addr = etAddress.getText().toString().trim();
            String vehicle = etVehicle.getText().toString().trim();
            String role = spinnerRole.getSelectedItem().toString();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(pass)) {
                Toast.makeText(this, "Name, phone, and password are required", Toast.LENGTH_SHORT).show();
                return;
            }

            KabariXDataStore.UserModel created = KabariXDataStore.db(this).registerCustomer(
                    name,
                    phone,
                    pass,
                    TextUtils.isEmpty(addr) ? "Gulistan-e-Johar, Karachi" : addr
            );

            if (created == null) {
                Toast.makeText(this, "Phone already registered", Toast.LENGTH_SHORT).show();
                return;
            }

            created.email = email;
            created.role = role;
            created.vehicleNo = vehicle;
            created.isApproved = !"Rider".equals(role);
            KabariXDataStore.db(this).updateUser(created);
            KabariXDataStore.db(this).setLoggedInUserId(created.userId);
            KabariXDataStore.syncFromDb(this);

            Toast.makeText(this, "Account created & saved in SQLite!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, CustomerDashboardActivity.class));
            finish();
        });

        tvGoLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, CustomerDashboardActivity.class));
            finish();
        });
    }
}