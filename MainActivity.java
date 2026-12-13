package com.razashah.razaai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.AudioManager;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Date;
import java.text.SimpleDateFormat;

public class MainActivity extends Activity {
    private LinearLayout messages;
    private EditText input;
    private TextToSpeech tts;
    private SpeechRecognizer speech;
    private AudioManager audio;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        audio = (AudioManager) getSystemService(AUDIO_SERVICE);
        buildScreen();
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) tts.setLanguage(Locale.getDefault());
        });
        addMessage("Raza AI", "Hello! I'm Raza AI. You can type or tap the microphone and ask me to open apps, change volume, adjust brightness, or tell the time.");
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 18);
        root.setBackgroundColor(0xFF101827);

        TextView title = new TextView(this);
        title.setText("RAZA AI  •  PHONE ASSISTANT");
        title.setTextSize(21);
        title.setTextColor(0xFFFFFFFF);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 8, 0, 18);
        root.addView(title);

        ScrollView scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(messages);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Type a command...");
        input.setTextColor(0xFFFFFFFF);
        input.setHintTextColor(0xFFB8C2D1);
        input.setBackgroundColor(0xFF263449);
        root.addView(input, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        Button send = new Button(this); send.setText("Send");
        Button mic = new Button(this); mic.setText("🎙 Speak");
        buttons.addView(send, new LinearLayout.LayoutParams(0, -2, 1));
        buttons.addView(mic, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(buttons);
        send.setOnClickListener(v -> {
            String command = input.getText().toString().trim();
            if (!command.isEmpty()) {
                input.setText("");
                ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(), 0);
                handleCommand(command);
            }
        });
        mic.setOnClickListener(v -> startListening());
        setContentView(root);
    }

    private void addMessage(String who, String message) {
        TextView tv = new TextView(this);
        tv.setText(who + ": " + message);
        tv.setTextSize(16);
        tv.setTextColor(0xFFFFFFFF);
        tv.setPadding(14, 12, 14, 12);
        tv.setBackgroundColor(who.equals("You") ? 0xFF244B70 : 0xFF263449);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 6, 0, 6);
        messages.addView(tv, lp);
    }

    private void reply(String text) {
        addMessage("Raza AI", text);
        if (tts != null) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "raza_reply");
    }

    private void handleCommand(String raw) {
        addMessage("You", raw);
        String c = raw.toLowerCase(Locale.ROOT).trim();

        if (c.contains("volume") && (c.contains("up") || c.contains("increase") || c.contains("louder"))) {
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI);
            reply("Media volume increased."); return;
        }
        if (c.contains("volume") && (c.contains("down") || c.contains("decrease") || c.contains("lower"))) {
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI);
            reply("Media volume decreased."); return;
        }
        if (c.contains("mute")) {
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI);
            reply("Media volume muted."); return;
        }
        if (c.contains("brightness")) {
            if (!Settings.System.canWrite(this)) {
                reply("Please allow Raza AI to modify system settings. Opening the permission page.");
                Intent i = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                i.setData(android.net.Uri.parse("package:" + getPackageName()));
                startActivity(i);
                return;
            }
            int value = c.contains("low") || c.contains("decrease") ? 40 :
                        c.contains("high") || c.contains("increase") ? 220 : 130;
            try {
                Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, value);
                reply("Brightness adjusted."); 
            } catch (Exception e) { reply("I couldn't change brightness on this device."); }
            return;
        }
        if (c.contains("time")) {
            String now = new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date());
            reply("The time is " + now + "."); return;
        }
        if (c.contains("wifi") || c.contains("internet")) {
            reply("Android controls Wi-Fi from its system panel. Opening Internet settings.");
            try { startActivity(new Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)); }
            catch (Exception e) { startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS)); }
            return;
        }
        if (c.contains("bluetooth")) {
            reply("Opening Bluetooth settings so you can choose a device.");
            startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)); return;
        }
        if (c.contains("camera")) {
            launchIntent(new Intent("android.media.action.IMAGE_CAPTURE"), "Opening camera.");
            return;
        }
        if (c.startsWith("open ")) {
            String appName = c.substring(5).trim();
            if (openApp(appName)) reply("Opening " + appName + ".");
            else reply("I couldn't find that app. Check its name or try another app.");
            return;
        }
        if (c.equals("help") || c.contains("what can you do")) {
            reply("Try: open YouTube, open WhatsApp, volume up, volume down, mute, brightness high, brightness low, Wi-Fi settings, Bluetooth settings, camera, or what time is it.");
            return;
        }
        reply("I can control a few phone functions in this starter version. Try saying 'help' to see the commands I understand.");
    }

    private boolean openApp(String name) {
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo info : pm.queryIntentActivities(query, 0)) {
            String label = info.loadLabel(pm).toString();
            if (label.toLowerCase(Locale.ROOT).contains(name) || name.contains(label.toLowerCase(Locale.ROOT))) {
                Intent launch = pm.getLaunchIntentForPackage(info.activityInfo.packageName);
                if (launch != null) { startActivity(launch); return true; }
            }
        }
        return false;
    }

    private void launchIntent(Intent intent, String success) {
        try { startActivity(intent); reply(success); }
        catch (Exception e) { reply("That function isn't available on this phone."); }
    }

    private void startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            reply("Speech recognition isn't available. You can type commands instead."); return;
        }
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 10);
            return;
        }
        if (speech != null) speech.destroy();
        speech = SpeechRecognizer.createSpeechRecognizer(this);
        speech.setRecognitionListener(new android.speech.RecognitionListener() {
            public void onReadyForSpeech(android.os.Bundle p) { Toast.makeText(MainActivity.this, "Listening...", Toast.LENGTH_SHORT).show(); }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {}
            public void onError(int e) { Toast.makeText(MainActivity.this, "Didn't catch that. Try again.", Toast.LENGTH_SHORT).show(); }
            public void onResults(android.os.Bundle b) {
                ArrayList<String> matches = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) handleCommand(matches.get(0));
            }
            public void onPartialResults(android.os.Bundle b) {}
            public void onEvent(int t, android.os.Bundle p) {}
        });
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a command for Raza AI");
        speech.startListening(intent);
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 10 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) startListening();
        else if (requestCode == 10) reply("Microphone permission is needed for voice commands.");
    }

    @Override protected void onDestroy() {
        if (speech != null) speech.destroy();
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
