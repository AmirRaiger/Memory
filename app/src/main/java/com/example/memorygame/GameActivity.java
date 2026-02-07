package com.example.memorygame;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvMoves, tvTimer, tvLevel;
    private Button btnRestart, btnScores;
    private List<MemoryCard> cardsList;
    private MemoryAdapter adapter;
    private AppDatabase db;

    private int firstCardIndex = -1;
    private boolean isProcessing = false;
    private int moves = 0;
    private int pairsFound = 0;
    private int currentLevel = 1;

    private CountDownTimer countDownTimer;
    private long timeLeftInMillis;
    private boolean isGameActive = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        recyclerView = findViewById(R.id.recyclerView);
        tvMoves = findViewById(R.id.tvMoves);
        tvTimer = findViewById(R.id.tvTimer);
        tvLevel = findViewById(R.id.tvLevel);
        btnRestart = findViewById(R.id.btnRestart);
        btnScores = findViewById(R.id.btnScores);

        db = AppDatabase.getDatabase(this);

        btnRestart.setOnClickListener(v -> {
            currentLevel = 1;
            setupGame();
            Toast.makeText(this, "بازی از ابتدا شروع شد", Toast.LENGTH_SHORT).show();
        });

        btnScores.setOnClickListener(v -> {
            startActivity(new Intent(GameActivity.this, ScoreActivity.class));
        });

        setupGame();
    }

    @SuppressLint("SetTextI18n")
    private void setupGame() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        cardsList = new ArrayList<>();
        moves = 0;
        pairsFound = 0;
        isGameActive = true;
        firstCardIndex = -1;
        isProcessing = false;


        timeLeftInMillis = Math.max(15000, 50000 - (currentLevel * 2000));

        tvMoves.setText("Moves: " + moves);
        if (tvLevel != null) tvLevel.setText("Level: " + currentLevel);
        tvTimer.setText("زمان: " + (timeLeftInMillis / 1000));
        tvTimer.setTextColor(android.graphics.Color.parseColor("#E91E63"));

        List<Integer> gameImages = getImagesForLevel(currentLevel);
        Collections.shuffle(gameImages);

        for (int img : gameImages) {
            cardsList.add(new MemoryCard(img));
        }

        adapter = new MemoryAdapter(cardsList, this::onCardClicked);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 4));
        recyclerView.setAdapter(adapter);

        startTimer();
    }
    private List<Integer> getImagesForLevel(int level) {
        List<Integer> images = new ArrayList<>();
        int[] allPhotos = {
                R.drawable.img1, R.drawable.img2,
                R.drawable.img3, R.drawable.img4,
                R.drawable.img5, R.drawable.img6,
                R.drawable.img7, R.drawable.img8,
                R.drawable.img9 , R.drawable.img10,
                R.drawable.img11
        };
        int pairsCount = Math.min(allPhotos.length, 3 + level);
        for (int i = 0; i < pairsCount; i++) {
            images.add(allPhotos[i]);
            images.add(allPhotos[i]);
        }
        return images;
    }
    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                tvTimer.setText("زمان: " + (millisUntilFinished / 1000));
                if (millisUntilFinished < 10000) { // وقتی زیر ۱۰ ثانیه رسید قرمز بشه
                    tvTimer.setTextColor(android.graphics.Color.RED);
                }
            }
            @Override
            public void onFinish() {
                isGameActive = false;
                tvTimer.setText("تمام!");
                Toast.makeText(GameActivity.this, "زمان تموم شد!", Toast.LENGTH_LONG).show();
            }
        }.start();
    }
    @SuppressLint("SetTextI18n")
    private void onCardClicked(int position) {
        if (!isGameActive || isProcessing) return;

        MemoryCard clickedCard = cardsList.get(position);
        if (clickedCard.isMatched() || clickedCard.isFlipped()) return;

        clickedCard.setFlipped(true);
        adapter.notifyItemChanged(position);

        if (firstCardIndex == -1) {
            firstCardIndex = position;
        } else {
            moves++;
            tvMoves.setText("Moves: " + moves);
            checkForMatch(firstCardIndex, position);
        }
    }
    private void checkForMatch(int pos1, int pos2) {
        isProcessing = true;
        MemoryCard card1 = cardsList.get(pos1);
        MemoryCard card2 = cardsList.get(pos2);

        if (card1.getImageResourceId() == card2.getImageResourceId()) {
            card1.setMatched(true);
            card2.setMatched(true);
            pairsFound++;
            isProcessing = false;
            firstCardIndex = -1;

            if (pairsFound == cardsList.size() / 2) {
                if (countDownTimer != null) countDownTimer.cancel();
                gameWon();
            }
        } else {
            new Handler().postDelayed(() -> {
                card1.setFlipped(false);
                card2.setFlipped(false);
                adapter.notifyItemChanged(pos1);
                adapter.notifyItemChanged(pos2);
                isProcessing = false;
                firstCardIndex = -1;
            }, 700);
        }
    }
    private void gameWon() {
        isGameActive = false;
        if (currentLevel < 6) {
            Toast.makeText(this, "مرحله " + currentLevel + " عالی بود! آماده مرحله بعد باش...", Toast.LENGTH_SHORT).show();
            currentLevel++;
            new Handler().postDelayed(this::setupGame, 1500);
        } else {
            Toast.makeText(this, "تبریک! تمام مراحل رو با موفقیت رفتی!", Toast.LENGTH_LONG).show();
            int score = Math.max(0, 3000 - (moves * 5));
            new Thread(() -> {
                db.highScoreDao().insert(new HighScore("Amir", score));
            }).start();
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}