package io.kodular.latatuni6.Shopping;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PrefsHelper {

    private static final String PREFS_NAME = "CoinoraPrefs";
    private static final String KEY_SCORES = "scores";
    private static final int MAX_SCORES = 20;

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void saveScore(Context context, int score) {
        List<Integer> scores = getScores(context);
        scores.add(score);
        Collections.sort(scores, Collections.reverseOrder());
        if (scores.size() > MAX_SCORES) {
            scores = scores.subList(0, MAX_SCORES);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < scores.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(scores.get(i));
        }
        getPrefs(context).edit().putString(KEY_SCORES, sb.toString()).apply();
    }

    public static List<Integer> getScores(Context context) {
        List<Integer> list = new ArrayList<>();
        String raw = getPrefs(context).getString(KEY_SCORES, "");
        if (raw == null || raw.isEmpty()) return list;
        String[] parts = raw.split(",");
        for (String part : parts) {
            try {
                list.add(Integer.parseInt(part.trim()));
            } catch (NumberFormatException ignored) {}
        }
        return list;
    }

    public static int getBestScore(Context context) {
        List<Integer> scores = getScores(context);
        if (scores.isEmpty()) return 0;
        return scores.get(0);
    }

    public static void clearScores(Context context) {
        getPrefs(context).edit().remove(KEY_SCORES).apply();
    }
}