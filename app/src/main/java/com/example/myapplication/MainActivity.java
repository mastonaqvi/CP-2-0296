package com.example.myapplication;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    ViewFlipper viewFlipper;
    DatabaseHelper db;

    // Sign Up
    EditText etSignUpEmail, etSignUpPassword;
    Button btnSignUp;
    TextView tvGoToSignIn;

    // Sign In
    EditText etSignInEmail, etSignInPassword;
    Button btnSignIn;
    TextView tvGoToSignUp, tvForgotPassword, tvDeleteAccount;

    // Reset Password
    EditText etResetEmail;
    Button btnResetPassword;
    TextView tvBackToSignIn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        viewFlipper = findViewById(R.id.viewFlipper);

        setupSignUp();
        setupSignIn();
        setupForgotPassword();
    }

    void setupSignUp() {
        etSignUpEmail = findViewById(R.id.etSignUpEmail);
        etSignUpPassword = findViewById(R.id.etSignUpPassword);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvGoToSignIn = findViewById(R.id.tvGoToSignIn);

        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etSignUpEmail.getText().toString().trim();
                String password = etSignUpPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (password.length() < 6) {
                    Toast.makeText(MainActivity.this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (db.checkEmail(email)) {
                    Toast.makeText(MainActivity.this, "Email already exists", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean insert = db.insertUser(email, password);
                if (insert) {
                    Toast.makeText(MainActivity.this, "Sign Up Successful!", Toast.LENGTH_SHORT).show();
                    etSignUpEmail.setText("");
                    etSignUpPassword.setText("");
                    viewFlipper.setDisplayedChild(1); // Go to Sign In
                } else {
                    Toast.makeText(MainActivity.this, "Sign Up Failed", Toast.LENGTH_SHORT).show();
                }
            }
        });

        tvGoToSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewFlipper.setDisplayedChild(1);
            }
        });
    }

    void setupSignIn() {
        etSignInEmail = findViewById(R.id.etSignInEmail);
        etSignInPassword = findViewById(R.id.etSignInPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        tvGoToSignUp = findViewById(R.id.tvGoToSignUp);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvDeleteAccount = findViewById(R.id.tvDeleteAccount);

        btnSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etSignInEmail.getText().toString().trim();
                String password = etSignInPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean check = db.checkLogin(email, password);
                if (check) {
                    Toast.makeText(MainActivity.this, "Sign In Successful!", Toast.LENGTH_SHORT).show();
                    etSignInEmail.setText("");
                    etSignInPassword.setText("");
                } else {
                    Toast.makeText(MainActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        tvGoToSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewFlipper.setDisplayedChild(0);
            }
        });

        tvForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewFlipper.setDisplayedChild(2);
            }
        });

        tvDeleteAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etSignInEmail.getText().toString().trim();

                if (email.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
                    return;
                }

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete Account")
                        .setMessage("Are you sure you want to delete your account?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            boolean delete = db.deleteUser(email);
                            if (delete) {
                                Toast.makeText(MainActivity.this, "Account deleted successfully", Toast.LENGTH_SHORT).show();
                                etSignInEmail.setText("");
                                etSignInPassword.setText("");
                            } else {
                                Toast.makeText(MainActivity.this, "Email not found", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });
    }

    void setupForgotPassword() {
        etResetEmail = findViewById(R.id.etResetEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        tvBackToSignIn = findViewById(R.id.tvBackToSignIn);

        btnResetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etResetEmail.getText().toString().trim();

                if (email.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (db.checkEmail(email)) {
                    Toast.makeText(MainActivity.this, "Password reset link sent to " + email, Toast.LENGTH_LONG).show();
                    etResetEmail.setText("");
                    viewFlipper.setDisplayedChild(1);
                } else {
                    Toast.makeText(MainActivity.this, "Email not found", Toast.LENGTH_SHORT).show();
                }
            }
        });

        tvBackToSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewFlipper.setDisplayedChild(1);
            }
        });
    }

    // Database Helper Class
    class DatabaseHelper extends SQLiteOpenHelper {

        private static final String DB_NAME = "UserDB";
        private static final int DB_VERSION = 1;
        private static final String TABLE = "users";
        private static final String COL_ID = "id";
        private static final String COL_EMAIL = "email";
        private static final String COL_PASSWORD = "password";

        public DatabaseHelper(Context context) {
            super(context, DB_NAME, null, DB_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            String createTable = "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_EMAIL + " TEXT UNIQUE, " +
                    COL_PASSWORD + " TEXT)";
            db.execSQL(createTable);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE);
            onCreate(db);
        }

        public boolean insertUser(String email, String password) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_EMAIL, email);
            values.put(COL_PASSWORD, password);
            long result = db.insert(TABLE, null, values);
            return result != -1;
        }

        public boolean checkEmail(String email) {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE + " WHERE " + COL_EMAIL + "=?", new String[]{email});
            boolean exists = cursor.getCount() > 0;
            cursor.close();
            return exists;
        }

        public boolean checkLogin(String email, String password) {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE + " WHERE " + COL_EMAIL + "=? AND " + COL_PASSWORD + "=?",
                    new String[]{email, password});
            boolean valid = cursor.getCount() > 0;
            cursor.close();
            return valid;
        }

        public boolean deleteUser(String email) {
            SQLiteDatabase db = this.getWritableDatabase();
            int result = db.delete(TABLE, COL_EMAIL + "=?", new String[]{email});
            return result > 0;
        }
    }
}