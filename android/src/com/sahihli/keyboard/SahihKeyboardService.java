package com.sahihli.keyboard;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * لوحة مفاتيح «صحّح لي» — تعمل داخل واتساب وكل التواصل.
 * - تصحيح فوري: عند المسافة تُصحَّح الكلمة الأخيرة على الجهاز.
 * - شريط علوي يعرض معاينة الجملة المصححة أو يقول صراحة إنه لم يجد خطأ معروفًا.
 * - زر «تدقيق ✓»: يراجع الجملة كلها؛ محليًا دائمًا، وذكيًا عبر خادمك إن ضبطت رابطه.
 * - اللهجة العمانية محفوظة، والنص لا يُحفظ ولا يُرسل إلا لخادم التدقيق الذي تختاره.
 */
public class SahihKeyboardService extends InputMethodService {

    private static final String[][] ROWS = {
        {"ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج","د"},
        {"ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"},
        {"ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ"},
        {"،",".","؟","!","أ","إ","آ","ّ","ـ"}
    };
    private TextView preview;
    private final Handler ui = new Handler(Looper.getMainLooper());

    @Override public View onCreateInputView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#143B38"));
        root.setPadding(8, 8, 8, 8);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        preview = new TextView(this);
        preview.setTextColor(Color.WHITE);
        preview.setTextSize(15);
        preview.setGravity(Gravity.CENTER_VERTICAL);
        preview.setText("اكتب، وأصحح لك على طول 🌸");
        bar.addView(preview, new LinearLayout.LayoutParams(0, dp(48), 1f));
        Button audit = keyButton("تدقيق ✓", "#E8C84B", "#143B38");
        audit.setOnClickListener(v -> auditSentence());
        bar.addView(audit, new LinearLayout.LayoutParams(dp(96), dp(48)));
        root.addView(bar);

        for (String[] row : ROWS) {
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            for (String k : row) {
                Button b = keyButton(k, "#1E4D49", "#FFFFFF");
                b.setOnClickListener(v -> { commit(k); refreshPreview(); });
                r.addView(b, new LinearLayout.LayoutParams(0, dp(52), 1f));
            }
            if (row == ROWS[2]) {
                Button del = keyButton("⌫", "#0E2C2A", "#FFFFFF");
                del.setOnClickListener(v -> { backspace(); refreshPreview(); });
                r.addView(del, new LinearLayout.LayoutParams(0, dp(52), 1.4f));
            }
            root.addView(r);
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        Button globe = keyButton("🌐", "#0E2C2A", "#FFFFFF");
        globe.setOnClickListener(v -> switchToNextInputMethod(false));
        bottom.addView(globe, new LinearLayout.LayoutParams(0, dp(52), 1f));
        Button space = keyButton("مسافة", "#1E4D49", "#FFFFFF");
        space.setOnClickListener(v -> { correctLastWordThenSpace(); refreshPreview(); });
        bottom.addView(space, new LinearLayout.LayoutParams(0, dp(52), 4f));
        Button enter = keyButton("⏎", "#E8C84B", "#143B38");
        enter.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.performEditorAction(EditorInfo.IME_ACTION_SEND);
        });
        bottom.addView(enter, new LinearLayout.LayoutParams(0, dp(52), 1.2f));
        root.addView(bottom);
        return root;
    }

    private Button keyButton(String label, String bg, String fg) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(17);
        b.setAllCaps(false);
        b.setTextColor(Color.parseColor(fg));
        b.setBackgroundColor(Color.parseColor(bg));
        b.setPadding(2, 2, 2, 2);
        return b;
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private void commit(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(s, 1);
    }

    private void backspace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.deleteSurroundingText(1, 0);
    }

    /** تصحيح فوري للكلمة الأخيرة عند ضغط المسافة. */
    private void correctLastWordThenSpace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence before = ic.getTextBeforeCursor(200, 0);
        if (before != null) {
            String s = before.toString();
            int start = s.length();
            while (start > 0 && !Character.isWhitespace(s.charAt(start - 1))
                    && "،.!؟?؛:".indexOf(s.charAt(start - 1)) < 0) start--;
            String word = s.substring(start);
            String fix = word.isEmpty() ? null : CorrectionEngine.fixWord(word);
            if (fix != null && !fix.equals(word)) {
                ic.deleteSurroundingText(word.length(), 0);
                ic.commitText(fix, 1);
            }
        }
        ic.commitText(" ", 1);
    }

    private String currentSentence() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return "";
        CharSequence before = ic.getTextBeforeCursor(2000, 0);
        return before == null ? "" : before.toString();
    }

    private void refreshPreview() {
        String s = currentSentence().trim();
        if (s.isEmpty()) { preview.setText("اكتب، وأصحح لك على طول 🌸"); return; }
        CorrectionEngine.Result r = CorrectionEngine.correct(s);
        preview.setText(r.changed()
            ? "✓ " + r.text
            : "ما لقيت خطأ معروفًا — «تدقيق» يتأكد من الجملة كلها");
    }

    /** تدقيق الجملة كلها: ذكي عبر خادمك إن وُجد، وإلا محلي. */
    private void auditSentence() {
        String s = currentSentence().trim();
        if (s.isEmpty()) return;
        SharedPreferences prefs = getSharedPreferences("sahihli", MODE_PRIVATE);
        String endpoint = prefs.getString("endpoint", "").trim();
        if (endpoint.isEmpty()) { applyAudit(s, CorrectionEngine.correct(s).text, "محلي"); return; }
        preview.setText("يدقق الجملة كلها…");
        Executors.newSingleThreadExecutor().execute(() -> {
            String corrected = null;
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(endpoint).openConnection();
                c.setRequestMethod("POST");
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                c.setConnectTimeout(8000); c.setReadTimeout(20000);
                c.setDoOutput(true);
                try (OutputStream os = c.getOutputStream()) {
                    os.write(new JSONObject().put("text", s).toString().getBytes(StandardCharsets.UTF_8));
                }
                StringBuilder body = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
                    String line; while ((line = br.readLine()) != null) body.append(line);
                }
                corrected = new JSONObject(body.toString()).optString("corrected", null);
            } catch (Exception ignored) { /* نرجع للمحلي، لا نترك المستخدم */ }
            final String result = (corrected != null && !corrected.isEmpty())
                ? corrected : CorrectionEngine.correct(s).text;
            final String mode = (corrected != null && !corrected.isEmpty()) ? "ذكي" : "محلي";
            ui.post(() -> applyAudit(s, result, mode));
        });
    }

    private void applyAudit(String original, String corrected, String mode) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        if (!corrected.equals(original)) {
            ic.deleteSurroundingText(original.length(), 0);
            ic.commitText(corrected, 1);
            preview.setText("✓ دققتها (" + mode + ") وصححتها لك");
        } else {
            preview.setText("راجعتها كلمة كلمة (" + mode + ")، ما لقيت فيها خطأ ✓");
        }
    }
}
