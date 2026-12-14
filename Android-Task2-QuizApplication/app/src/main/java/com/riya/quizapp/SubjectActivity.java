
package com.riya.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class SubjectActivity extends AppCompatActivity {

    Button btnMaths, btnEnglish, btnComputer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject);

        btnMaths = findViewById(R.id.btnMaths);
        btnEnglish = findViewById(R.id.btnEnglish);
        btnComputer = findViewById(R.id.btnComputer);

        btnMaths.setOnClickListener(v ->
                openSettings("Mathematics"));

        btnEnglish.setOnClickListener(v ->
                openSettings("English Grammar"));

        btnComputer.setOnClickListener(v ->
                openSettings("Computer Knowledge"));
    }

    private void openSettings(String subject) {

        Intent intent = new Intent(
                SubjectActivity.this,
                QuizSettingsActivity.class
        );

        intent.putExtra("subject", subject);

        startActivity(intent);
    }
}
