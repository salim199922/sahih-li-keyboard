package com.sahihli.keyboard;

import java.util.*;
import java.util.regex.*;

/**
 * صحّح لي — محرك التصحيح الفوري على الجهاز.
 * يصحح الأخطاء الإملائية الشائعة ويحفظ اللهجة العمانية
 * (باكر، ويش، زين، الحين، أبغى، عشان...). لا يرسل النص لأي مكان.
 * قاعدة صارمة: لا يقول أبدًا «كلامك صحيح» عن خطأ لا يعرفه؛
 * إن لم يجد خطأ معروفًا قال ذلك صراحة وترك الحكم للتدقيق الذكي.
 */
public final class CorrectionEngine {

    public static final class Result {
        public final String text;
        public final List<String[]> changes; // [from, to]
        Result(String t, List<String[]> c) { text = t; changes = c; }
        public boolean changed() { return !changes.isEmpty(); }
    }

    private static final String[][] PHRASES = { {"انشاء الله","إن شاء الله"}, {"ان شاء الله","إن شاء الله"}, {"ماشاء الله","ما شاء الله"}, {"الحمدلله","الحمد لله"}, {"جزاك الله خيرن","جزاك الله خيرًا"}, {"السلام عليكم ورحمه الله","السلام عليكم ورحمة الله"}, {"اهلا وسهلا","أهلًا وسهلًا"}, {"مرحبا بك","مرحبًا بك"} };
    private static final Map<String, String> W = new HashMap<>();
    static {
                W.put("لاكن","لكن");
        W.put("لاكنّ","لكن");
        W.put("شكرن","شكرًا");
        W.put("جزيلا","جزيلًا");
        W.put("اهلا","أهلًا");
        W.put("مرحبا","مرحبًا");
        W.put("ايضا","أيضًا");
        W.put("جدا","جدًا");
        W.put("ابدا","أبدًا");
        W.put("دائما","دائمًا");
        W.put("الاغراض","الأغراض");
        W.put("اغراض","أغراض");
        W.put("الاحد","الأحد");
        W.put("اروح","أروح");
        W.put("اشتري","أشتري");
        W.put("اريد","أريد");
        W.put("اريدك","أريدك");
        W.put("ابي","أبي");
        W.put("ابغى","أبغى");
        W.put("ابغا","أبغى");
        W.put("اكتب","أكتب");
        W.put("اقول","أقول");
        W.put("اشوف","أشوف");
        W.put("الى","إلى");
        W.put("الي","إلى");
        W.put("اذا","إذا");
        W.put("اما","أما");
        W.put("او","أو");
        W.put("انت","أنت");
        W.put("انتي","أنتِ");
        W.put("احنا","إحنا");
        W.put("اول","أول");
        W.put("اخر","آخر");
        W.put("امس","أمس");
        W.put("بكره","بكرة");
        W.put("مدرسه","مدرسة");
        W.put("سياره","سيارة");
        W.put("رساله","رسالة");
        W.put("حاجه","حاجة");
        W.put("كتابه","كتابة");
        W.put("قراءه","قراءة");
        W.put("صلاه","صلاة");
        W.put("زكاه","زكاة");
        W.put("حياه","حياة");
        W.put("مشكله","مشكلة");
        W.put("مسئله","مسألة");
        W.put("مساله","مسألة");
        W.put("شيئ","شيء");
        W.put("شئ","شيء");
        W.put("مسئول","مسؤول");
        W.put("رايس","رئيس");
        W.put("قرأن","قرآن");
        W.put("القران","القرآن");
        W.put("اسلام","إسلام");
        W.put("الاسلام","الإسلام");
        W.put("ايمان","إيمان");
        W.put("الايمان","الإيمان");
        W.put("اخوان","إخوان");
        W.put("الاخوان","الإخوان");
        W.put("امام","إمام");
        W.put("الامام","الإمام");
        W.put("اذان","أذان");
        W.put("الاذان","الأذان");
        W.put("اقامه","إقامة");
        W.put("الاقامه","الإقامة");
        W.put("تذكرني","تذكّرني");
        W.put("يذكرني","يذكّرني");
        W.put("رحمه","رحمة");
        W.put("الرحمه","الرحمة");
        W.put("نعمه","نعمة");
        W.put("بركه","بركة");
        W.put("صحه","صحة");
        W.put("الصحه","الصحة");
        W.put("عافيه","عافية");
        W.put("سلامه","سلامة");
        W.put("انسان","إنسان");
        W.put("الانسان","الإنسان");
        W.put("هاذا","هذا");
        W.put("هذي","هذه");
        W.put("هاذي","هذه");
        W.put("ذالك","ذلك");
        W.put("كذالك","كذلك");
        W.put("اللذي","الذي");
        W.put("اللتي","التي");
        W.put("اللذين","الذين");
        W.put("اليه","إليه");
        W.put("انا","أنا");
        W.put("انك","إنك");
        W.put("انه","إنه");
        W.put("انها","إنها");
        W.put("وش","ويش");
        W.put("هالحين","الحين");
        W.put("مساءا","مساءً");
        W.put("صباحا","صباحًا");
        W.put("ليلاً","ليلًا");
        W.put("نهارا","نهارًا");
        W.put("كثيرا","كثيرًا");
        W.put("قليلا","قليلًا");
        W.put("سريعا","سريعًا");
        W.put("بطيئا","بطيئًا");
        W.put("مباشره","مباشرة");
        W.put("علشان","عشان");
        W.put("لاني","لأني");
        W.put("لانه","لأنه");
        W.put("لانها","لأنها");
        W.put("اخوي","أخوي");
        W.put("اخوك","أخوك");
        W.put("اختي","أختي");
        W.put("ابوي","أبوي");
        W.put("امي","أمي");
        W.put("اهلي","أهلي");
        W.put("اصدقائي","أصدقائي");
        W.put("الواتساب","واتساب");
        W.put("الانستقرام","إنستغرام");
        W.put("انستقرام","إنستغرام");
        W.put("اليوتيوب","يوتيوب");
        W.put("اخطاء","أخطاء");
        W.put("الاخطاء","الأخطاء");
        W.put("املائيه","إملائية");
        W.put("الاملائيه","الإملائية");
        W.put("صحح","صحّح");
        W.put("يصحح","يصحّح");
        W.put("رسايل","رسائل");
        W.put("الرسايل","الرسائل");
        W.put("اجتماعيه","اجتماعية");
        W.put("الاجتماعيه","الاجتماعية");
        W.put("عمانيه","عمانية");
        W.put("لهجه","لهجة");
        W.put("اللهجه","اللهجة");
        W.put("فصيحه","فصيحة");
        W.put("اجازه","إجازة");
        W.put("الاجازه","الإجازة");
        W.put("رحله","رحلة");
        W.put("الرحله","الرحلة");
        W.put("طياره","طيارة");
        W.put("قيمه","قيمة");
        W.put("اكل","أكل");
        W.put("اشرب","أشرب");
        W.put("انام","أنام");
        W.put("اصحى","أصحى");
        W.put("اصلي","أصلي");
        W.put("اقرا","أقرأ");
        W.put("اسمع","أسمع");
        W.put("اتكلم","أتكلم");
        W.put("امشي","أمشي");
        W.put("اجي","أجي");
        W.put("ارسل","أرسل");
        W.put("استلم","أستلم");
        W.put("ارد","أرد");
        W.put("تذكرت","تذكّرت");
        W.put("يبغا","يبغى");
        W.put("خلي","خلّي");
        W.put("خل","خلّ");
        W.put("سوي","سوّي");
        W.put("اسوي","أسوّي");
        W.put("تسوي","تسوّي");
        W.put("ودي","ودّي");
        W.put("اول مره","أول مرة");
        W.put("الساعه","الساعة");
        W.put("ساعه","ساعة");
        W.put("الصوره","الصورة");
        W.put("صوره","صورة");
        W.put("الارض","الأرض");
        W.put("ارض","أرض");
        W.put("متاخر","متأخر");
        W.put("اخوه","أخوه");
        W.put("ابو","أبو");
        W.put("خمسه","خمسة");
        W.put("ارسلت","أرسلت");
        W.put("اوصل","أوصل");
        W.put("السلامه","السلامة");
        W.put("اقدر","أقدر"); W.put("اجل","أجّل"); W.put("رايك","رأيك");
    }

    private static final Pattern PROTECTED =
        Pattern.compile("(https?://\\S+|www\\.\\S+|[\\w.+-]+@[\\w-]+\\.[\\w.]+|\\+?\\d[\\d\\s-]{6,}\\d|\\d{1,2}:\\d{2})");
    private static final Pattern WORD = Pattern.compile("[^\\s،.!؟?؛:()«»\"']+");
    private static final String[] PREFIXES = {"وال", "فال", "بال", "لال", "ال", "و", "ف", "ب", "ل"};
    private static final String[] SUFFIXES = {"ها", "ني", "نا", "هم", "ك", "ه"};

    private CorrectionEngine() {}

    /** تصحيح كلمة واحدة؛ يعيد null إن لم يعرف لها تصحيحًا. */
    public static String fixWord(String w) {
        String direct = W.get(w);
        if (direct != null) return direct;
        for (String p : PREFIXES) {
            if (w.startsWith(p) && w.length() > p.length() + 1) {
                String rest = w.substring(p.length());
                String fixed = W.get(rest);
                if (fixed == null && W.containsKey("ال" + rest)) {
                    String v = W.get("ال" + rest);
                    fixed = v.startsWith("ال") ? v.substring(2) : v;
                }
                if (fixed != null) return p + fixed;
            }
        }
        for (String s : SUFFIXES) {
            if (w.endsWith(s) && w.length() > s.length() + 2) {
                String stem = w.substring(0, w.length() - s.length());
                if (W.containsKey(stem)) return W.get(stem) + s;
            }
        }
        return null;
    }

    /** تصحيح جملة كاملة على الجهاز. */
    public static Result correct(String input) {
        List<String> keep = new ArrayList<>();
        String raw = input == null ? "" : input.trim().replaceAll("\\s+", " ");
        Matcher pm = PROTECTED.matcher(raw);
        StringBuffer sb = new StringBuffer();
        while (pm.find()) {
            keep.add(pm.group());
            pm.appendReplacement(sb, "\uE000" + (keep.size() - 1) + "\uE001");
        }
        pm.appendTail(sb);
        String text = " " + sb + " ";
        List<String[]> changes = new ArrayList<>();

        for (String[] ph : PHRASES) {
            Pattern re = Pattern.compile("(^|\\s)" + Pattern.quote(ph[0]) + "(?=\\s|$|[،.!؟?])");
            Matcher m = re.matcher(text);
            StringBuffer b = new StringBuffer();
            while (m.find()) {
                changes.add(new String[]{ph[0], ph[1]});
                m.appendReplacement(b, Matcher.quoteReplacement(m.group(1) + ph[1]));
            }
            m.appendTail(b);
            text = b.toString();
        }

        Matcher wm = WORD.matcher(text);
        StringBuffer b2 = new StringBuffer();
        while (wm.find()) {
            String w = wm.group();
            String fix = fixWord(w);
            if (fix != null && !fix.equals(w)) {
                changes.add(new String[]{w, fix});
                wm.appendReplacement(b2, Matcher.quoteReplacement(fix));
            }
        }
        wm.appendTail(b2);
        text = b2.toString();

        text = text.replaceAll("\\s+([،.!؟?؛:])", "$1")
                   .replaceAll("([،؛!?؟])(?=\\S)", "$1 ")
                   .trim();
        if (!text.isEmpty() && !text.matches(".*[.!؟?…]$")) {
            text += text.matches(".*(^|\\s)(كيف|ويش|وش|كم|متى|وين|ليش|هل|ايش|إيش)(\\s|$).*") ? "؟" : ".";
        }
        for (int i = 0; i < keep.size(); i++) {
            text = text.replace("\uE000" + i + "\uE001", keep.get(i));
        }
        // إزالة تكرار التغييرات
        List<String[]> uniq = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String[] c : changes) if (seen.add(c[0] + "←" + c[1])) uniq.add(c);
        return new Result(text, uniq);
    }
}
