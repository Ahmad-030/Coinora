package io.kodular.latatuni6.Shopping;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class GameOverActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_game_over);

        int finalScore = getIntent().getIntExtra("score", 0);
        int bestScore = PrefsHelper.getBestScore(this);

        TextView tvFinalScore = findViewById(R.id.tvFinalScore);
        TextView tvBestScore = findViewById(R.id.tvBestScore);
        TextView tvNewRecord = findViewById(R.id.tvNewRecord);

        tvFinalScore.setText(String.valueOf(finalScore));
        tvBestScore.setText(String.valueOf(bestScore));

        // Show new record if this score equals the best (just saved)
        if (finalScore > 0 && finalScore == bestScore) {
            tvNewRecord.setVisibility(View.VISIBLE);
        }

        findViewById(R.id.btnRetry).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(GameOverActivity.this, GameActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }
        });

        findViewById(R.id.btnMenu).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(GameOverActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }
        });
    }
}