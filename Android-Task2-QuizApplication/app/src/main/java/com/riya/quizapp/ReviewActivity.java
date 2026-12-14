package com.riya.quizapp;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class ReviewActivity extends AppCompatActivity {

    private LinearLayout reviewContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);

        reviewContainer = findViewById(R.id.reviewContainer);

        String reviewData =
                getIntent().getStringExtra("reviewData");

        if (reviewData == null || reviewData.isEmpty()) {

            addText("No review data available.", 18, "#6F4E37");
            return;
        }

        try {

            JSONArray questions = new JSONArray(reviewData);

            for (int i = 0; i < questions.length(); i++) {

                JSONObject question = questions.getJSONObject(i);

                String questionText =
                        question.getString("question");

                JSONArray options =
                        question.getJSONArray("options");

                int correctAnswer =
                        question.getInt("correctAnswer");

                int selectedAnswer =
                        question.getInt("selectedAnswer");

                String explanation =
                        question.optString("explanation", "");

                addQuestion(
                        i + 1,
                        questionText,
                        options,
                        correctAnswer,
                        selectedAnswer,
                        explanation
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            addText(
                    "Unable to load answers.",
                    18,
                    "#B00020"
            );
        }
    }

    private void addQuestion(
            int number,
            String question,
            JSONArray options,
            int correct,
            int selected,
            String explanation
    ) throws Exception {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 20, 20, 20);
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 20);

        card.setLayoutParams(cardParams);

        // Question heading
        TextView questionTitle = new TextView(this);

        questionTitle.setText(
                "Question " + number + "\n" + question
        );

        questionTitle.setTextSize(18);
        questionTitle.setTypeface(null, Typeface.BOLD);
        questionTitle.setTextColor(Color.parseColor("#6F4E37"));

        card.addView(questionTitle);

        // Display all options
        for (int i = 0; i < options.length(); i++) {

            TextView option = new TextView(this);

            String optionText =
                    (char) ('A' + i) + ". " + options.getString(i);

            option.setText(optionText);
            option.setTextSize(15);
            option.setPadding(10, 12, 10, 12);

            if (i == correct) {

                option.setText(
                        "✓ " + optionText + " (Correct Answer)"
                );

                option.setTextColor(
                        Color.parseColor("#218838")
                );

                option.setTypeface(null, Typeface.BOLD);

            } else if (i == selected) {

                option.setText(
                        "✗ " + optionText + " (Your Answer)"
                );

                option.setTextColor(
                        Color.parseColor("#B00020")
                );

                option.setTypeface(null, Typeface.BOLD);

            } else {

                option.setTextColor(Color.DKGRAY);
            }

            card.addView(option);
        }

        // Answer status
        TextView status = new TextView(this);

        status.setTextSize(15);
        status.setPadding(0, 12, 0, 8);
        status.setTypeface(null, Typeface.BOLD);

        if (selected == -1) {

            status.setText("Not Attempted");
            status.setTextColor(
                    Color.parseColor("#B36B00")
            );

        } else if (selected == correct) {

            status.setText("Correct Answer!");
            status.setTextColor(
                    Color.parseColor("#218838")
            );

        } else {

            status.setText("Incorrect Answer");
            status.setTextColor(
                    Color.parseColor("#B00020")
            );
        }

        card.addView(status);

        // Explanation
        if (!explanation.isEmpty()) {

            TextView explanationText = new TextView(this);

            explanationText.setText(
                    "Explanation: " + explanation
            );

            explanationText.setTextSize(14);

            explanationText.setTextColor(
                    Color.parseColor("#6F4E37")
            );

            explanationText.setPadding(0, 8, 0, 5);

            card.addView(explanationText);
        }

        reviewContainer.addView(card);
    }

    private void addText(
            String message,
            int size,
            String color
    ) {

        TextView text = new TextView(this);

        text.setText(message);
        text.setTextSize(size);

        text.setTextColor(
                Color.parseColor(color)
        );

        text.setGravity(Gravity.CENTER);
        text.setPadding(20, 30, 20, 30);

        reviewContainer.addView(text);
    }
}
