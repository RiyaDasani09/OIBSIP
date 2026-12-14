
package com.riya.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {

    TextView tvFinalScore, tvPercentage, tvResultMessage;

    Button btnRestart, btnHome, btnReviewAnswers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        tvFinalScore = findViewById(R.id.tvFinalScore);
        tvPercentage = findViewById(R.id.tvPercentage);
        tvResultMessage = findViewById(R.id.tvResultMessage);

        btnRestart = findViewById(R.id.btnRestart);
        btnHome = findViewById(R.id.btnHome);
        btnReviewAnswers = findViewById(R.id.btnReviewAnswers);

        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 0);

        String subject = getIntent().getStringExtra("subject");
        String difficulty = getIntent().getStringExtra("difficulty");

        int percentage = total > 0
                ? Math.round((score * 100f) / total)
                : 0;

        int incorrectAnswers = total - score;

        tvFinalScore.setText(score + " / " + total);
        tvPercentage.setText(percentage + "%");

        String performanceMessage;

        if (percentage >= 90) {

            performanceMessage =
                    "Outstanding! You are a Quiz Champion! 🏆";

        } else if (percentage >= 80) {

            performanceMessage =
                    "Excellent! Keep up the great work! 🌟";

        } else if (percentage >= 60) {

            performanceMessage =
                    "Good job! You are doing well! 👏";

        } else if (percentage >= 40) {

            performanceMessage =
                    "Not bad! Keep learning and improving!";

        } else {

            performanceMessage =
                    "Keep practising! You can do better! 💪";
        }

        String resultDetails = performanceMessage
                + "\n\nSubject: " + (subject != null ? subject : "N/A")
                + "\nDifficulty: " + (difficulty != null ? difficulty : "N/A")
                + "\nCorrect Answers: " + score
                + "\nIncorrect Answers: " + incorrectAnswers;

        tvResultMessage.setText(resultDetails);

        // Review Answers button
        btnReviewAnswers.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ResultActivity.this,
                    ReviewActivity.class
            );

            intent.putExtra(
                    "reviewData",
                    getIntent().getStringExtra("reviewData")
            );

            startActivity(intent);
        });

        // Play Again button
        btnRestart.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ResultActivity.this,
                    QuizSettingsActivity.class
            );

            intent.putExtra("subject", subject);

            startActivity(intent);
            finish();
        });

        // Home button
        btnHome.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ResultActivity.this,
                    MainActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_NEW_TASK
            );

            startActivity(intent);
            finish();
        });
    }
}
