package com.titanai.offline;

import android.app.IntentService;
import android.content.Intent;
import android.os.Bundle;

/** Receives RUN_COMMAND results from Termux and stores a short local execution report. */
public class TermuxResultService extends IntentService {
    public static final String ACTION_RESULT = "com.titanai.offline.TERMUX_RESULT";
    public TermuxResultService() { super("TITAN-Termux-Results"); }

    @Override protected void onHandleIntent(Intent intent) {
        if (intent == null) return;
        Bundle result = intent.getBundleExtra("result");
        if (result == null) return;
        String stdout = result.getString("stdout", "");
        String stderr = result.getString("stderr", "");
        String error = result.getString("errmsg", "");
        int exit = result.getInt("exitCode", -1);
        int err = result.getInt("err", -1);
        String combined = (stdout == null ? "" : stdout);
        if (stderr != null && !stderr.isEmpty()) combined += "\n[stderr]\n" + stderr;
        if (error != null && !error.isEmpty()) combined += "\n[Termux API]\n" + error;
        if (combined.length() > 60000) combined = combined.substring(combined.length()-60000);
        getSharedPreferences("titan", MODE_PRIVATE).edit()
            .putString("termux_last_output", combined)
            .putInt("termux_last_exit", exit)
            .putInt("termux_last_error", err)
            .putLong("termux_last_time", System.currentTimeMillis())
            .apply();
        Intent update = new Intent(ACTION_RESULT).setPackage(getPackageName());
        update.putExtra("output", combined).putExtra("exit", exit).putExtra("error", err);
        sendBroadcast(update);
    }
}
