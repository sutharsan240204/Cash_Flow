package com.example.cashflow;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    FloatingActionButton fab;
    BottomNavigationView bottomNavigationView;
    Toolbar toolbar;
    RadioGroup Theme;
    Button cancel;
    String[] currency;
    private RecordsFragment recordsFragment;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        currency = getResources().getStringArray(R.array.currency_list);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        fab = findViewById(R.id.fab);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("");
        }
        if (savedInstanceState == null) {
            recordsFragment = new RecordsFragment();
            replaceFragment(recordsFragment);
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.records) {
                replaceFragment(new RecordsFragment());
            } else if (itemId == R.id.analysis) {
                replaceFragment(new AnalysisFragment());
            } else if (itemId == R.id.account) {
                replaceFragment(new AccountsFragment());
            }
            return true;
        });

        fab.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, AddRecordActivity.class);
            startActivityForResult(intent, 1);
        });



    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            String amount = data.getStringExtra("amount");
            String category1 = data.getStringExtra("fromCategory");
            String category2 = data.getStringExtra("toCategory");
            String notes = data.getStringExtra("notes");
            String datTime = data.getStringExtra("dateTime");

            Record newRecord = new Record(amount, category1, category2, notes, datTime);
            recordsFragment.addRecord(newRecord);
        }
    }

    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.tool_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.theme) {
            showThemeDialog();
            return true;
        } else if (id == R.id.currency) {
            showCurrencyDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void showCurrencyDialog() {
        AlertDialog.Builder AD = new AlertDialog.Builder(this);
        AD.setTitle("Currency sign");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.select_dialog_singlechoice, currency);
        AD.setCancelable(false);
        AD.setAdapter(adapter, (dialog, i) -> {
            Toast.makeText(this, currency[i], Toast.LENGTH_SHORT).show();
        });
        AD.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        AD.show();
    }

    public void showThemeDialog() {
        LayoutInflater li = LayoutInflater.from(this);
        View dialogView = li.inflate(R.layout.dialog_theme_selection, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        AlertDialog alertDialog = builder.create();

        Theme = dialogView.findViewById(R.id.themeRadioGroup);
        cancel = dialogView.findViewById(R.id.cancelButton);

        Theme.setOnCheckedChangeListener((radioGroup, id) -> {
            if (id == R.id.radio_system_default) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            } else if (id == R.id.radio_light) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else if (id == R.id.radio_dark) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            }
            alertDialog.dismiss();
        });

        cancel.setOnClickListener(view -> alertDialog.dismiss());

        alertDialog.setCancelable(false);
        alertDialog.show();
    }




}