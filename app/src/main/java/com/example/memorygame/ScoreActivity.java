package com.example.memorygame;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class ScoreActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score);

        ListView listView = findViewById();


        AppDatabase db = AppDatabase.getDatabase(this);


        List<HighScore> scores = db.highScoreDao().getTopScores();


        List<String> scoreStrings = new ArrayList<>();

        if (scores != null && !scores.isEmpty()) {
            for (HighScore score : scores) {
                scoreStrings.add("بازیکن: " + score.playerName + " | امتیاز: " + score.score);
            }
        } else {
            scoreStrings.add("هنوز امتیازی ثبت نشده است!");
        }


        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                scoreStrings
        );

        assert listView != null;
        listView.setAdapter(adapter);
    }

    private ListView findViewById() {
        return null;
    }
}