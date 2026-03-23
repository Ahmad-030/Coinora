package io.kodular.latatuni6.Shopping;

import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity implements GameView.GameListener {

    private GameView gameView;
    private TextView tvScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_game);

        gameView = findViewById(R.id.gameView);
        tvScore = findViewById(R.id.tvScore);

        gameView.setGameListener(this);
        gameView.post(new Runnable() {
            @Override
            public void run() {
                gameView.startGame();
            }
        });
    }

    @Override
    public void onScoreChanged(int score) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                tvScore.setText(String.valueOf(score));
            }
        });
    }

    @Override
    public void onGameOver(final int score) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                // Save score to prefs history
                PrefsHelper.saveScore(GameActivity.this, score);

                Intent intent = new Intent(GameActivity.this, GameOverActivity.class);
                intent.putExtra("score", score);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameView.stopGame();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        gameView.stopGame();
    }

    @Override
    public void onBackPressed() {
        gameView.stopGame();
        super.onBackPressed();
    }
}