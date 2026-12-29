package com.sahihli.keyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** شاشة التفعيل والتجربة: خطوتان فقط، ورابط خادم التدقيق الذكي اختياري. */
public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        SharedPreferences prefs = getSharedPreferences("sahihli", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 40, 40, 40);

        TextView title = new TextView(this);
        title.setText("صحّح لي 🌸\nاكتب على راحتك، وخلّ التصحيح علينا");
        title.setTextSize(22);
        root.addView(title);

        TextView steps = new TextView(this);
        steps.setText("\n١) فعّل اللوحة من الإعدادات.\n٢) اخترها بلوحة المفاتيح في واتساب وكل التواصل.\n"
            + "التصحيح الفوري يعمل على جهازك مجانًا بلا حساب، ولهجتك العمانية محفوظة.\n");
        steps.setTextSize(16);
        root.addView(steps);

        Button enable = new Button(this);
        enable.setText("١) تفعيل لوحة صحّح لي");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        root.addView(enable);

        Button choose = new Button(this);
        choose.setText("٢) اختيار اللوحة الآن");
        choose.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        root.addView(choose);

        TextView tryLabel = new TextView(this);
        tryLabel.setText("\nجرّب التصحيح هنا:");
        root.addView(tryLabel);
        EditText input = new EditText(this);
        input.setHint("انشاء الله باكر اروح السوق لاكن اريدك تذكرني");
        root.addView(input);
        TextView out = new TextView(this);
        out.setTextSize(16);
        Button fix = new Button(this);
        fix.setText("صحّح");
        fix.setOnClickListener(v -> {
            CorrectionEngine.Result r = CorrectionEngine.correct(input.getText().toString());
            out.setText(r.changed() ? "✓ " + r.text
                : "ما لقيت خطأ معروفًا في الفحص الفوري — التدقيق الذكي يتأكد من الجملة كلها.");
        });
        root.addView(fix);
        root.addView(out);

        TextView epLabel = new TextView(this);
        epLabel.setText("\nرابط خادم التدقيق الذكي (اختياري، اتركه فارغًا للفحص المحلي فقط):");
        root.addView(epLabel);
        EditText endpoint = new EditText(this);
        endpoint.setHint("https://your-server.example/correct");
        endpoint.setText(prefs.getString("endpoint", ""));
        root.addView(endpoint);
        Button save = new Button(this);
        save.setText("حفظ الرابط");
        save.setOnClickListener(v -> {
            prefs.edit().putString("endpoint", endpoint.getText().toString().trim()).apply();
            out.setText("تم الحفظ ✓");
        });
        root.addView(save);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }
}
