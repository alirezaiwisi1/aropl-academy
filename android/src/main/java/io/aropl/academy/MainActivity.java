package io.aropl.academy;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.widget.EditText;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.main);
        EditText input = findViewById(R.id.request);
        StringBuilder guide = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                getAssets().open("CHAT.md"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) guide.append(line).append('\n');
        } catch (IOException error) {
            input.setError(getString(R.string.unavailable));
            findViewById(R.id.share).setEnabled(false);
            findViewById(R.id.copy).setEnabled(false);
            return;
        }
        String instructions = guide.toString().trim();
        android.view.View.OnClickListener send = view -> {
            String prompt = Lesson.prompt(instructions, input.getText().toString());
            if (prompt == null) {
                input.requestFocus();
                input.setError(getString(R.string.invalid));
            } else if (view.getId() == R.id.copy) {
                ClipData clip = ClipData.newPlainText(getString(R.string.app_name), prompt);
                if (Build.VERSION.SDK_INT >= 24) {
                    PersistableBundle flags = new PersistableBundle();
                    flags.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
                    clip.getDescription().setExtras(flags);
                }
                getSystemService(ClipboardManager.class).setPrimaryClip(clip);
                if (Build.VERSION.SDK_INT < 33) Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
            } else {
                Intent share = new Intent(Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, prompt);
                try {
                    startActivity(Intent.createChooser(share, getString(R.string.share)));
                } catch (ActivityNotFoundException error) {
                    Toast.makeText(this, R.string.no_target, Toast.LENGTH_LONG).show();
                }
            }
        };
        findViewById(R.id.share).setOnClickListener(send);
        findViewById(R.id.copy).setOnClickListener(send);
    }
}
