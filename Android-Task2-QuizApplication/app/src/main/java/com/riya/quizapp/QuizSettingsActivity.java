
package com.riya.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class QuizSettingsActivity extends AppCompatActivity {

    private TextView tvSelectedSubject;
    private Spinner spinnerQuestionCount, spinnerDifficulty;
    private Button btnStartConfiguredQuiz;

    private String selectedSubject;

    private final String[] questionCounts = {
            "15 Questions",
            "20 Questions",
            "30 Questions",
            "All Questions"
    };

    private final String[] difficultyLevels = {
            "Easy",
            "Medium",
            "Hard"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_settings);

        tvSelectedSubject = findViewById(R.id.tvSelectedSubject);
        spinnerQuestionCount = findViewById(R.id.spinnerQuestionCount);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        btnStartConfiguredQuiz = findViewById(R.id.btnStartConfiguredQuiz);

        selectedSubject = getIntent().getStringExtra("subject");

        if (selectedSubject == null || selectedSubject.isEmpty()) {
            Toast.makeText(this, R.string.select_subject_error,
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvSelectedSubject.setText(
                getString(R.string.selected_subject, selectedSubject)
        );

        ArrayAdapter<String> countAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                questionCounts
        );

        countAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerQuestionCount.setAdapter(countAdapter);

        ArrayAdapter<String> difficultyAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                difficultyLevels
        );

        difficultyAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerDifficulty.setAdapter(difficultyAdapter);

        btnStartConfiguredQuiz.setOnClickListener(v -> {

            int position = spinnerQuestionCount.getSelectedItemPosition();

            int questionCount;

            if (position == 3) {
                questionCount = -1;
            } else {
                int[] counts = {15, 20, 30};
                questionCount = counts[position];
            }

            String difficulty =
                    spinnerDifficulty.getSelectedItem().toString();

            Intent intent = new Intent(
                    QuizSettingsActivity.this,
                    QuizActivity.class
            );

            intent.putExtra("subject", selectedSubject);
            intent.putExtra("questionCount", questionCount);
            intent.putExtra("difficulty", difficulty);

            startActivity(intent);
        });
    }
}
