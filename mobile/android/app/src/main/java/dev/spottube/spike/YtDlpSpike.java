package dev.spottube.spike;

import android.content.Context;
import android.util.Log;

import com.yausername.ffmpeg.FFmpeg;
import com.yausername.youtubedl_android.YoutubeDL;
import com.yausername.youtubedl_android.YoutubeDLRequest;
import com.yausername.youtubedl_android.mapper.VideoFormat;
import com.yausername.youtubedl_android.mapper.VideoInfo;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;

/**
 * Step 3 spike: the same RESULT checks as the nodejs-mobile spike (info, audio range, video range),
 * but with yt-dlp (embedded Python) from youtubedl-android, plus a check that the bundled ffmpeg runs.
 * Logs one line "RESULT {json}" under the tag YtDlpSpike (readable with: adb logcat -s YtDlpSpike).
 */
public final class YtDlpSpike {
    private static final String TAG = "YtDlpSpike";
    // The first "Public domain" entry in mobile/www/nodejs/yt-allowlist.json, the same video as step 1.
    static final String VIDEO_ID = "P6-o_EEmgxU";
    private static final String UA = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36";

    private YtDlpSpike() {}

    /** Runs all checks on the calling thread. Never throws: any failure is reported in RESULT. */
    public static void run(Context context) {
        JSONObject report = new JSONObject();
        JSONObject checks = new JSONObject();
        try {
            report.put("video", VIDEO_ID);
            long t0 = System.currentTimeMillis();
            YoutubeDL.getInstance().init(context);
            FFmpeg.getInstance().init(context);
            report.put("initMs", System.currentTimeMillis() - t0);
            report.put("ytdlpVersion", YoutubeDL.getInstance().version(context));
            report.put("youtubedlAndroid", "0.18.1");

            // (d) How to update yt-dlp: the stable channel fetches a newer yt-dlp into app storage.
            try {
                long u0 = System.currentTimeMillis();
                YoutubeDL.UpdateStatus status = YoutubeDL.getInstance().updateYoutubeDL(context, YoutubeDL.UpdateChannel._STABLE);
                report.put("ytdlpUpdate", String.valueOf(status));
                report.put("ytdlpUpdateMs", System.currentTimeMillis() - u0);
                report.put("ytdlpVersionAfterUpdate", YoutubeDL.getInstance().version(context));
            } catch (Throwable t) {
                report.put("ytdlpUpdate", "error: " + t);
            }

            // 1. info call (yt-dlp -J equivalent)
            long t1 = System.currentTimeMillis();
            VideoInfo info = YoutubeDL.getInstance().getInfo("https://www.youtube.com/watch?v=" + VIDEO_ID);
            int audioCount = 0;
            int videoCount = 0;
            for (VideoFormat f : info.getFormats()) {
                if (isAudioOnly(f)) audioCount++;
                if (isVideoOnly(f)) videoCount++;
            }
            boolean infoOk = info.getDuration() > 30 && audioCount > 0 && videoCount > 0;
            checks.put("info", new JSONObject()
                    .put("ok", infoOk)
                    .put("title", info.getTitle())
                    .put("durationS", info.getDuration())
                    .put("formats", info.getFormats().size())
                    .put("audioOnlyFormats", audioCount)
                    .put("videoOnlyFormats", videoCount)
                    .put("ms", System.currentTimeMillis() - t1));

            // 2. stream-URL checks: the direct googlevideo URL from yt-dlp, fetched with a Range request
            VideoFormat audio = bestAudio(info);
            VideoFormat video = bestVideo(info);
            checks.put("stream_audio", rangeCheck("audio", audio, info));
            checks.put("stream_video", rangeCheck("video", video, info));

            // 3. ffmpeg: the bundled executable lives in nativeLibraryDir (needs useLegacyPackaging)
            checks.put("ffmpeg", ffmpegCheck(context));

            boolean pass = infoOk
                    && checks.getJSONObject("stream_audio").getBoolean("ok")
                    && checks.getJSONObject("stream_video").getBoolean("ok");
            report.put("pass", pass);
        } catch (Throwable t) {
            try {
                report.put("pass", false);
                report.put("error", String.valueOf(t));
            } catch (Exception ignored) {
                // JSON keys above are constant; nothing to do
            }
            Log.e(TAG, "spike failed", t);
        }
        try {
            report.put("checks", checks);
            Log.i(TAG, "RESULT " + report);
        } catch (Exception ignored) {
            // report is always JSON-safe
        }
    }

    private static boolean isAudioOnly(VideoFormat f) {
        return f.getAcodec() != null && !"none".equals(f.getAcodec()) && (f.getVcodec() == null || "none".equals(f.getVcodec()));
    }

    private static boolean isVideoOnly(VideoFormat f) {
        return f.getVcodec() != null && !"none".equals(f.getVcodec()) && (f.getAcodec() == null || "none".equals(f.getAcodec()));
    }

    /** Highest-bitrate audio-only format with a direct URL. */
    private static VideoFormat bestAudio(VideoInfo info) {
        VideoFormat best = null;
        for (VideoFormat f : info.getFormats()) {
            if (!isAudioOnly(f) || f.getUrl() == null || f.getUrl().isEmpty()) continue;
            if (best == null || f.getAbr() > best.getAbr()) best = f;
        }
        return best;
    }

    /** Video-only mp4 up to 720p, the same preference as the Node backend's chooseVideoFormat. */
    private static VideoFormat bestVideo(VideoInfo info) {
        VideoFormat best = null;
        for (VideoFormat f : info.getFormats()) {
            if (!isVideoOnly(f) || f.getUrl() == null || f.getUrl().isEmpty()) continue;
            if (f.getHeight() > 720) continue;
            if (best == null || f.getHeight() > best.getHeight()) best = f;
        }
        return best;
    }

    private static JSONObject rangeCheck(String kind, VideoFormat format, VideoInfo info) throws Exception {
        JSONObject out = new JSONObject();
        if (format == null) {
            return out.put("ok", false).put("error", "no " + kind + " format with a direct URL");
        }
        long t = System.currentTimeMillis();
        HttpURLConnection conn = (HttpURLConnection) new URL(format.getUrl()).openConnection();
        conn.setRequestProperty("Range", "bytes=0-65535");
        conn.setRequestProperty("User-Agent", UA);
        if (format.getHttpHeaders() != null) {
            for (Map.Entry<String, String> h : format.getHttpHeaders().entrySet()) {
                conn.setRequestProperty(h.getKey(), h.getValue());
            }
        }
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(20000);
        int status = conn.getResponseCode();
        int bytes = 0;
        try (InputStream in = status >= 400 ? conn.getErrorStream() : conn.getInputStream()) {
            if (in != null) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) bytes += n;
            }
        }
        conn.disconnect();
        out.put("formatId", format.getFormatId())
           .put("status", status)
           .put("contentRange", conn.getHeaderField("Content-Range") == null ? JSONObject.NULL : conn.getHeaderField("Content-Range"))
           .put("bytes", bytes)
           .put("ok", status == 206 && bytes == expectedBytes(conn.getHeaderField("Content-Range")))
           .put("ms", System.currentTimeMillis() - t);
        return out;
    }

    /** Bytes a 0-65535 range should return: 65536, or the whole file when it is smaller ("bytes 0-N/total"). */
    private static int expectedBytes(String contentRange) {
        if (contentRange == null) return -1;
        int slash = contentRange.lastIndexOf('/');
        try {
            long total = Long.parseLong(contentRange.substring(slash + 1).trim());
            return (int) Math.min(65536L, total);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static JSONObject ffmpegCheck(Context context) throws Exception {
        JSONObject out = new JSONObject();
        File bin = new File(context.getApplicationInfo().nativeLibraryDir, "libffmpeg.so");
        out.put("path", bin.getAbsolutePath()).put("exists", bin.exists());
        if (!bin.exists()) {
            return out.put("ok", false).put("error", "libffmpeg.so not in nativeLibraryDir");
        }
        // An exec'd binary does not search nativeLibraryDir for its own libc++_shared.so; the linker needs this path.
        ProcessBuilder pb = new ProcessBuilder(bin.getAbsolutePath(), "-version").redirectErrorStream(true);
        // The libav*.so files come from libffmpeg.zip.so, which ffmpeg init extracts to no_backup/youtubedl-android/packages/ffmpeg.
        File ffmpegLibs = new File(context.getNoBackupFilesDir(), "youtubedl-android/packages/ffmpeg/usr/lib");
        out.put("libDir", ffmpegLibs.getAbsolutePath()).put("libDirExists", ffmpegLibs.isDirectory());
        pb.environment().put("LD_LIBRARY_PATH", context.getApplicationInfo().nativeLibraryDir + ":" + ffmpegLibs.getAbsolutePath());
        Process p = pb.start();
        ByteArrayOutputStream text = new ByteArrayOutputStream();
        try (InputStream in = p.getInputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) text.write(buf, 0, n);
        }
        int code = p.waitFor();
        String first = text.toString("UTF-8").split("\n")[0];
        return out.put("ok", code == 0).put("exitCode", code).put("firstLine", first);
    }
}
