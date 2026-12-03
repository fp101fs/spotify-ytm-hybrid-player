package dev.spottube.spike;

import android.os.Bundle;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Step 3 spike: yt-dlp + ffmpeg checks run once per launch, off the UI thread (see logcat tag YtDlpSpike).
        new Thread(() -> YtDlpSpike.run(getApplicationContext()), "ytdlp-spike").start();
    }
}
