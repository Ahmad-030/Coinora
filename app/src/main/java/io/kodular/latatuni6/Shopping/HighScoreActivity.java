package io.kodular.latatuni6.Shopping;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class HighScoreActivity extends AppCompatActivity {

    private LinearLayout scoreContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_high_score);

        scoreContainer = findViewById(R.id.scoreContainer);
        loadScores();

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        findViewById(R.id.btnClearHistory).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(HighScoreActivity.this)
                        .setTitle("Clear Scores")
                        .setMessage("Are you sure you want to delete all scores?")
                        .setPositiveButton("Clear", (dialog, which) -> {
                            PrefsHelper.clearScores(HighScoreActivity.this);
                            loadScores();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
    }

    private void loadScores() {
        scoreContainer.removeAllViews();
        List<Integer> scores = PrefsHelper.getScores(this);

        if (scores.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(getString(R.string.no_scores));
            empty.setTextColor(0xAAFFFFFF);
            empty.setTextSize(16f);
            empty.setPadding(16, 32, 16, 32);
            scoreContainer.addView(empty);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < scores.size(); i++) {
            View row = inflater.inflate(R.layout.item_score_row, scoreContainer, false);
            TextView tvRank = row.findViewById(R.id.tvRank);
            TextView tvScoreValue = row.findViewById(R.id.tvScoreValue);

            String rank;
            if (i == 0) rank = "🥇";
            else if (i == 1) rank = "🥈";
            else if (i == 2) rank = "🥉";
            else rank = "#" + (i + 1);

            tvRank.setText(rank);
            tvScoreValue.setText(String.valueOf(scores.get(i)));

            // Highlight top score
            if (i == 0) {
                row.setBackgroundColor(0x33FFD700);
                tvScoreValue.setTextColor(0xFFFFD700);
            }

            scoreContainer.addView(row);
        }
    }
}