package com.example;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.fooddelievery.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Register extends AppCompatActivity {
    TextInputEditText editTextEmail, editTextPassword;
    Button buttonReg;
    FirebaseAuth mAuth;
    ProgressBar progressBar;
    TextView textView;
    Intent intent;
    ImageView imageView;
    EditText editTextFullName, editTextAddress, editTextMobileNumber;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);
        editTextEmail= findViewById(R.id.email);
        editTextPassword= findViewById(R.id.password);
        buttonReg= findViewById(R.id.btn_register);
        mAuth= FirebaseAuth.getInstance();
        progressBar= findViewById(R.id.progressBar);
        textView=findViewById(R.id.registerNow);
        editTextFullName= findViewById(R.id.textViewFullName);
        editTextAddress= findViewById(R.id.textViewAddress);
        editTextMobileNumber= findViewById(R.id.textViewMobileNumber);
        textView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent= new Intent(getApplicationContext(), Login.class);
                startActivity(intent);
                finish();
            }
        });


        buttonReg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = String.valueOf(editTextEmail.getText()).trim();
                String password = String.valueOf(editTextPassword.getText());
                String textfullname = editTextFullName.getText().toString().trim();
                String textaddress = editTextAddress.getText().toString().trim();
                String textmobile = editTextMobileNumber.getText().toString().trim();

                if (TextUtils.isEmpty(textfullname)) {
                    Toast.makeText(Register.this, "Please enter your name", Toast.LENGTH_LONG).show();
                    editTextFullName.setError("Full name is missing");
                    editTextFullName.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(textaddress)) {
                    Toast.makeText(Register.this, "Please enter your address", Toast.LENGTH_LONG).show();
                    editTextAddress.setError("Address is missing");
                    editTextAddress.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(textmobile)) {
                    Toast.makeText(Register.this, "Please enter your Mobile number", Toast.LENGTH_LONG).show();
                    editTextMobileNumber.setError("Mobile number is missing");
                    editTextMobileNumber.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(email)) {
                    editTextEmail.setError("Email address is required");
                    editTextEmail.requestFocus();
                    return;
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    editTextEmail.setError("Enter a valid email address");
                    editTextEmail.requestFocus();
                    return;
                }
                String digitsOnly = textmobile.replaceAll("[^0-9]", "");
                if (digitsOnly.length() != 10) {
                    editTextMobileNumber.setError("Enter a 10 digit mobile number");
                    editTextMobileNumber.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(password) || password.length() < 6) {
                    editTextPassword.setError("Password must be at least 6 characters");
                    editTextPassword.requestFocus();
                    return;
                }

                progressBar.setVisibility(View.VISIBLE);
                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (!task.isSuccessful()) {
                                    progressBar.setVisibility(View.GONE);
                                    Toast.makeText(Register.this, describeAuthError(task.getException()),
                                            Toast.LENGTH_LONG).show();
                                    return;
                                }
                                FirebaseUser user = mAuth.getCurrentUser();
                                if (user == null) {
                                    progressBar.setVisibility(View.GONE);
                                    Toast.makeText(Register.this, "Registration failed. Please try again.", Toast.LENGTH_LONG).show();
                                    return;
                                }

                                // The account is ready. Keep the details on the phone too,
                                // so the profile still shows them if the database is not reachable.
                                ReadWriteUserDetails writeUserDetails =
                                        new ReadWriteUserDetails(textfullname, textaddress, textmobile);
                                ProfileStore.save(Register.this, user.getUid(), writeUserDetails);

                                saveProfileToDatabase(user, writeUserDetails);
                                user.sendEmailVerification();
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(Register.this,
                                        "Registration successful. Please verify your email.",
                                        Toast.LENGTH_LONG).show();
                                Intent nextIntent = new Intent(Register.this, profilepicker.class);
                                startActivity(nextIntent);
                                finish();
                                                }
                });
            }
        });
    }

    /**
     * Writes the profile to the Firebase database. A failed write must not stop the
     * registration, because the account and the local copy already exist.
     */
    private void saveProfileToDatabase(FirebaseUser user, ReadWriteUserDetails details) {
        try {
            DatabaseReference referenceProfile =
                    FirebaseDatabase.getInstance().getReference("Registered Users");
            referenceProfile.child(user.getUid()).setValue(details)
                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> profileTask) {
                            if (!profileTask.isSuccessful()) {
                                Log.w("Register", "Profile not saved to database", profileTask.getException());
                            }
                        }
                    });
        } catch (Exception e) {
            Log.w("Register", "Profile not saved to database", e);
        }
    }

    private String describeAuthError(Exception exception) {
        if (exception instanceof FirebaseAuthException) {
            String code = ((FirebaseAuthException) exception).getErrorCode();
            if ("ERROR_EMAIL_ALREADY_IN_USE".equals(code)) {
                return "This email already has an account. Please log in, or use another email.";
            }
            if ("ERROR_INVALID_EMAIL".equals(code)) {
                return "The email address is not valid. Please check it.";
            }
            if ("ERROR_WEAK_PASSWORD".equals(code)) {
                return "The password is too weak. Use at least 6 characters.";
            }
            if ("ERROR_NETWORK_REQUEST_FAILED".equals(code)) {
                return "No internet connection. Please check it and try again.";
            }
            if ("ERROR_TOO_MANY_REQUESTS".equals(code)) {
                return "Too many attempts. Please wait a minute and try again.";
            }
            if ("ERROR_OPERATION_NOT_ALLOWED".equals(code)) {
                return "Email sign up is turned off in Firebase. Please check the console.";
            }
            return "Registration failed (" + code + "). Please try again.";
        }
        String message = exception != null ? exception.getMessage() : null;
        return message != null && !message.isEmpty()
                ? message
                : "Registration failed. Please try again.";
    }
}