
package com.riya.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class QuizActivity extends AppCompatActivity {

    private TextView tvQuestionNumber, tvQuestion, tvTimer;
    private RadioGroup rgOptions;
    private RadioButton rbOption1, rbOption2, rbOption3, rbOption4;
    private Button btnNext;
    private ProgressBar quizProgress;

    private CountDownTimer countDownTimer;

    private String selectedSubject;
    private String selectedDifficulty;

    private int requestedQuestionCount;
    private int currentQuestion = 0;
    private int score = 0;

    private boolean quizFinished = false;

    private long totalTimeMillis;

    private final ArrayList<Question> questionList = new ArrayList<>();

    // Question data model
    static class Question {

        String question;
        String[] options;
        int answer;
        String explanation;
        String difficulty;

        // -1 means not attempted
        int selectedAnswer = -1;

        Question(String question, String[] options,
                 int answer, String explanation, String difficulty) {

            this.question = question;
            this.options = options;
            this.answer = answer;
            this.explanation = explanation;
            this.difficulty = difficulty;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvTimer = findViewById(R.id.tvTimer);

        rgOptions = findViewById(R.id.rgOptions);

        rbOption1 = findViewById(R.id.rbOption1);
        rbOption2 = findViewById(R.id.rbOption2);
        rbOption3 = findViewById(R.id.rbOption3);
        rbOption4 = findViewById(R.id.rbOption4);

        btnNext = findViewById(R.id.btnNext);
        quizProgress = findViewById(R.id.quizProgress);

        selectedSubject = getIntent().getStringExtra("subject");
        selectedDifficulty = getIntent().getStringExtra("difficulty");

        requestedQuestionCount =
                getIntent().getIntExtra("questionCount", 15);

        if (selectedSubject == null || selectedSubject.isEmpty()
                || selectedDifficulty == null) {

            Toast.makeText(this,
                    "Please select quiz settings.",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        if (loadQuestionsFromJson()) {

            Collections.shuffle(questionList);

            // Apply selected question count
            if (requestedQuestionCount > 0
                    && questionList.size() > requestedQuestionCount) {

                ArrayList<Question> limitedQuestions =
                        new ArrayList<>(
                                questionList.subList(0, requestedQuestionCount)
                        );

                questionList.clear();
                questionList.addAll(limitedQuestions);
            }

            if (questionList.isEmpty()) {

                Toast.makeText(this,
                        "No questions available.",
                        Toast.LENGTH_LONG).show();

                finish();
                return;
            }

            quizProgress.setMax(questionList.size());
            quizProgress.setProgress(0);

            totalTimeMillis =
                    calculateTotalTimeMillis(questionList.size());

            startQuizTimer();
            loadQuestion();

        } else {

            Toast.makeText(this,
                    "No questions found for " + selectedSubject
                            + " - " + selectedDifficulty,
                    Toast.LENGTH_LONG).show();

            finish();
            return;
        }

        btnNext.setOnClickListener(v -> checkAnswer());
    }

    // Load questions from JSON
    private boolean loadQuestionsFromJson() {

        try {

            InputStream inputStream =
                    getAssets().open("questions.json");

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream)
            );

            StringBuilder jsonText = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                jsonText.append(line);
            }

            reader.close();

            JSONObject root =
                    new JSONObject(jsonText.toString());

            JSONArray subjects =
                    root.getJSONArray("subjects");

            for (int i = 0; i < subjects.length(); i++) {

                JSONObject subjectObject =
                        subjects.getJSONObject(i);

                String subjectName =
                        subjectObject.getString("name");

                if (subjectName.equalsIgnoreCase(selectedSubject)) {

                    JSONArray questions =
                            subjectObject.getJSONArray("questions");

                    for (int j = 0; j < questions.length(); j++) {

                        JSONObject questionObject =
                                questions.getJSONObject(j);

                        String difficulty =
                                questionObject.optString("difficulty", "");

                        // Filter by selected difficulty
                        if (!difficulty.equalsIgnoreCase(selectedDifficulty)) {
                            continue;
                        }

                        String questionText =
                                questionObject.getString("question");

                        JSONArray optionsArray =
                                questionObject.getJSONArray("options");

                        if (optionsArray.length() != 4) {
                            continue;
                        }

                        String[] options = new String[4];

                        for (int k = 0; k < 4; k++) {
                            options[k] = optionsArray.getString(k);
                        }

                        int answer =
                                questionObject.getInt("answer");

                        String explanation =
                                questionObject.optString("explanation", "");

                        if (answer < 0 || answer >= 4) {
                            continue;
                        }

                        questionList.add(new Question(
                                questionText,
                                options,
                                answer,
                                explanation,
                                difficulty
                        ));
                    }

                    break;
                }
            }

            return !questionList.isEmpty();

        } catch (Exception e) {

            e.printStackTrace();

            Toast.makeText(this,
                    "Error loading questions: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();

            return false;
        }
    }

    // Calculate total quiz time
    private long calculateTotalTimeMillis(int count) {

        if (count == 15) {
            return 5L * 60 * 1000;
        }

        if (count == 20) {
            return 7L * 60 * 1000;
        }

        if (count == 30) {
            return 10L * 60 * 1000;
        }

        long totalSeconds = count * 20L;
        long totalMinutes = (totalSeconds + 59) / 60;

        return totalMinutes * 60 * 1000;
    }

    // Start overall quiz timer
    private void startQuizTimer() {

        countDownTimer = new CountDownTimer(totalTimeMillis, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {

                long minutes = millisUntilFinished / 60000;
                long seconds = (millisUntilFinished % 60000) / 1000;

                tvTimer.setText(String.format(
                        Locale.getDefault(),
                        "%02d:%02d",
                        minutes,
                        seconds
                ));
            }

            @Override
            public void onFinish() {

                tvTimer.setText("00:00");

                if (!quizFinished) {

                    Toast.makeText(QuizActivity.this,
                            "Time's up!",
                            Toast.LENGTH_SHORT).show();

                    finishQuiz();
                }
            }

        }.start();
    }

    // Display question
    private void loadQuestion() {

        Question question = questionList.get(currentQuestion);

        tvQuestionNumber.setText(
                "Question " + (currentQuestion + 1)
                        + " of " + questionList.size()
        );

        tvQuestion.setText(question.question);

        rbOption1.setText(question.options[0]);
        rbOption2.setText(question.options[1]);
        rbOption3.setText(question.options[2]);
        rbOption4.setText(question.options[3]);

        rgOptions.clearCheck();

        quizProgress.setProgress(currentQuestion);

        if (currentQuestion == questionList.size() - 1) {
            btnNext.setText("Finish Quiz");
        } else {
            btnNext.setText("Next Question →");
        }
    }

    // Check and save selected answer
    private void checkAnswer() {

        int selectedId = rgOptions.getCheckedRadioButtonId();

        if (selectedId == -1) {

            Toast.makeText(this,
                    "Please select an answer!",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        RadioButton selectedAnswerButton =
                findViewById(selectedId);

        int selectedIndex =
                rgOptions.indexOfChild(selectedAnswerButton);

        Question question =
                questionList.get(currentQuestion);

        // Save selected answer for review
        question.selectedAnswer = selectedIndex;

        if (selectedIndex == question.answer) {
            score++;
        }

        moveToNextQuestion();
    }

    // Move to next question
    private void moveToNextQuestion() {

        currentQuestion++;

        quizProgress.setProgress(currentQuestion);

        if (currentQuestion < questionList.size()) {

            loadQuestion();

        } else {

            finishQuiz();
        }
    }

    // Prepare review data
    private String createReviewData() {

        JSONArray reviewArray = new JSONArray();

        try {

            for (Question question : questionList) {

                JSONObject object = new JSONObject();

                object.put("question", question.question);

                object.put(
                        "options",
                        new JSONArray(question.options)
                );

                object.put("correctAnswer", question.answer);

                object.put(
                        "selectedAnswer",
                        question.selectedAnswer
                );

                object.put("explanation", question.explanation);

                reviewArray.put(object);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return reviewArray.toString();
    }

    // Finish quiz
    private void finishQuiz() {

        if (quizFinished) {
            return;
        }

        quizFinished = true;

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        quizProgress.setProgress(questionList.size());

        Intent intent = new Intent(
                QuizActivity.this,
                ResultActivity.class
        );

        intent.putExtra("score", score);
        intent.putExtra("total", questionList.size());
        intent.putExtra("subject", selectedSubject);
        intent.putExtra("difficulty", selectedDifficulty);

        intent.putExtra(
                "reviewData",
                createReviewData()
        );

        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        super.onDestroy();
    }
}
