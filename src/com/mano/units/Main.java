package com.mano.units;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#150F04"), CARD = Color.parseColor("#2A200C"), ACC = Color.parseColor("#FCD34D"),
            TXT = Color.parseColor("#FFF8E1"), SUB = Color.parseColor("#BFAE80"), DEEP = Color.parseColor("#4A3A0C");
    static final String[] CATS = {"📐 المساحة", "⚖️ الوزن", "📏 الطول", "🧪 السعة"};
    // name, factor to base unit (m2, kg, m, L)
    static final Object[][][] U = {
        {{"فدان", 4200.833}, {"قيراط", 175.0347}, {"سهم", 7.2931}, {"متر مربع", 1.0}, {"كيلومتر مربع", 1e6}, {"هكتار", 10000.0}, {"قدم مربع", 0.092903}},
        {{"كيلوجرام", 1.0}, {"جرام", 0.001}, {"طن", 1000.0}, {"رطل مصري", 0.44928}, {"أقة", 1.2493}, {"قنطار مصري", 44.928}, {"أوقية (ذهب/تروي)", 0.0311035}, {"رطل إنجليزي (lb)", 0.45359237}},
        {{"متر", 1.0}, {"سنتيمتر", 0.01}, {"كيلومتر", 1000.0}, {"بوصة", 0.0254}, {"قدم", 0.3048}, {"ياردة", 0.9144}, {"ميل", 1609.344}},
        {{"لتر", 1.0}, {"مللي", 0.001}, {"متر مكعب", 1000.0}, {"جالون أمريكي", 3.785411784}, {"كوب (٢٤٠ مل)", 0.24}, {"ملعقة كبيرة (١٥ مل)", 0.015}}};
    int cat = 0; Spinner from, to; EditText in; TextView out; LinearLayout tabs, body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🔄 وحداتنا", 30, ACC, true));
        c.addView(tv("محوّل وحدات بالفدان والقيراط والسهم والرطل والأقة", 14, SUB, false));
        tabs = new LinearLayout(this); HorizontalScrollView hs = new HorizontalScrollView(this); hs.addView(tabs); c.addView(hs, lp(12));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(10));
        setContentView(sv); render();
    }

    void render() {
        tabs.removeAllViews();
        for (int i = 0; i < CATS.length; i++) { final int k = i; TextView t = tv(CATS[i], 14, cat == i ? Color.BLACK : TXT, true); t.setPadding(dp(14), dp(10), dp(14), dp(10)); t.setBackground(bg(cat == i ? ACC : CARD, 14)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(6)); t.setOnClickListener(v -> { cat = k; render(); }); tabs.addView(t, p); }
        body.removeAllViews();
        String[] names = new String[U[cat].length]; for (int i = 0; i < names.length; i++) names[i] = (String) U[cat][i][0];
        in = new EditText(this); in.setHint("القيمة"); in.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); in.setSingleLine(true); in.setText("1"); body.addView(in);
        body.addView(tv("من", 13, SUB, false), lp(8)); from = new Spinner(this); from.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names)); body.addView(from);
        body.addView(tv("إلى", 13, SUB, false), lp(6)); to = new Spinner(this); to.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names)); to.setSelection(Math.min(3, names.length - 1)); body.addView(to);
        LinearLayout s = new LinearLayout(this); s.setPadding(dp(16), dp(20), dp(16), dp(20)); s.setBackground(bg(DEEP, 20)); out = tv("", 24, TXT, true); s.addView(out); body.addView(s, lp(14));
        TextWatcher w = new TextWatcher() { public void beforeTextChanged(CharSequence a, int b, int c, int d) {} public void onTextChanged(CharSequence a, int b, int c, int d) {} public void afterTextChanged(Editable e) { calc(); } };
        in.addTextChangedListener(w);
        AdapterView.OnItemSelectedListener l = new AdapterView.OnItemSelectedListener() { public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { calc(); } public void onNothingSelected(AdapterView<?> p) {} };
        from.setOnItemSelectedListener(l); to.setOnItemSelectedListener(l);
        TextView note = tv(cat == 0 ? "فدان = ٤٢٠٠٫٨٣ م²، قيراط = فدان ÷ ٢٤، سهم = قيراط ÷ ٢٤." : cat == 1 ? "الرطل المصري ٤٤٩٫٢٨ جم، الأقة ١٢٤٩ جم تقريباً، القنطار ١٠٠ رطل. أوقية الذهب = ٣١٫١٠٣ جم." : "قيم قياسية دولية.", 12, SUB, false);
        body.addView(note, lp(14)); body.addView(tv("القيم التقليدية تقريبية وقد تختلف قليلاً حسب المنطقة والعُرف، فاستخدمها للتقدير وراجع الجهات الرسمية في العقود.", 12, SUB, false), lp(6));
        calc();
    }

    void calc() {
        if (from == null || to == null || out == null) return;
        try { double v = Double.parseDouble(in.getText().toString().trim()); double a = (Double) U[cat][from.getSelectedItemPosition()][1], b = (Double) U[cat][to.getSelectedItemPosition()][1];
            double r = v * a / b; String s = Math.abs(r) >= 1e6 || (Math.abs(r) < 0.0001 && r != 0) ? String.format(Locale.US, "%.4e", r) : String.format(Locale.US, "%,.4f", r).replaceAll("0+$", "").replaceAll("\\.$", "");
            out.setText(s + "  " + U[cat][to.getSelectedItemPosition()][0]); } catch (Exception e) { out.setText("اكتب رقم"); }
    }
}
