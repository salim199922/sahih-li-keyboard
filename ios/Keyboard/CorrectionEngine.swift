import Foundation

/// صحّح لي — محرك التصحيح الفوري على الجهاز (نفس محرك أندرويد المختبر).
/// يحفظ اللهجة العمانية، ولا يقول أبدًا «كلامك صحيح» عن خطأ لا يعرفه.
enum CorrectionEngine {
    struct Result { let text: String; let changes: [(String, String)]
        var changed: Bool { !changes.isEmpty } }

    static let phrases: [(String, String)] = [ ("انشاء الله","إن شاء الله"), ("ان شاء الله","إن شاء الله"), ("ماشاء الله","ما شاء الله"), ("الحمدلله","الحمد لله"), ("جزاك الله خيرن","جزاك الله خيرًا"), ("السلام عليكم ورحمه الله","السلام عليكم ورحمة الله"), ("اهلا وسهلا","أهلًا وسهلًا"), ("مرحبا بك","مرحبًا بك") ]
    static let words: [String: String] = [
                "لاكن": "لكن",
        "لاكنّ": "لكن",
        "شكرن": "شكرًا",
        "جزيلا": "جزيلًا",
        "اهلا": "أهلًا",
        "مرحبا": "مرحبًا",
        "ايضا": "أيضًا",
        "جدا": "جدًا",
        "ابدا": "أبدًا",
        "دائما": "دائمًا",
        "الاغراض": "الأغراض",
        "اغراض": "أغراض",
        "الاحد": "الأحد",
        "اروح": "أروح",
        "اشتري": "أشتري",
        "اريد": "أريد",
        "اريدك": "أريدك",
        "ابي": "أبي",
        "ابغى": "أبغى",
        "ابغا": "أبغى",
        "اكتب": "أكتب",
        "اقول": "أقول",
        "اشوف": "أشوف",
        "الى": "إلى",
        "الي": "إلى",
        "اذا": "إذا",
        "اما": "أما",
        "او": "أو",
        "انت": "أنت",
        "انتي": "أنتِ",
        "احنا": "إحنا",
        "اول": "أول",
        "اخر": "آخر",
        "امس": "أمس",
        "بكره": "بكرة",
        "مدرسه": "مدرسة",
        "سياره": "سيارة",
        "رساله": "رسالة",
        "حاجه": "حاجة",
        "كتابه": "كتابة",
        "قراءه": "قراءة",
        "صلاه": "صلاة",
        "زكاه": "زكاة",
        "حياه": "حياة",
        "مشكله": "مشكلة",
        "مسئله": "مسألة",
        "مساله": "مسألة",
        "شيئ": "شيء",
        "شئ": "شيء",
        "مسئول": "مسؤول",
        "رايس": "رئيس",
        "قرأن": "قرآن",
        "القران": "القرآن",
        "اسلام": "إسلام",
        "الاسلام": "الإسلام",
        "ايمان": "إيمان",
        "الايمان": "الإيمان",
        "اخوان": "إخوان",
        "الاخوان": "الإخوان",
        "امام": "إمام",
        "الامام": "الإمام",
        "اذان": "أذان",
        "الاذان": "الأذان",
        "اقامه": "إقامة",
        "الاقامه": "الإقامة",
        "تذكرني": "تذكّرني",
        "يذكرني": "يذكّرني",
        "رحمه": "رحمة",
        "الرحمه": "الرحمة",
        "نعمه": "نعمة",
        "بركه": "بركة",
        "صحه": "صحة",
        "الصحه": "الصحة",
        "عافيه": "عافية",
        "سلامه": "سلامة",
        "انسان": "إنسان",
        "الانسان": "الإنسان",
        "هاذا": "هذا",
        "هذي": "هذه",
        "هاذي": "هذه",
        "ذالك": "ذلك",
        "كذالك": "كذلك",
        "اللذي": "الذي",
        "اللتي": "التي",
        "اللذين": "الذين",
        "اليه": "إليه",
        "انا": "أنا",
        "انك": "إنك",
        "انه": "إنه",
        "انها": "إنها",
        "وش": "ويش",
        "هالحين": "الحين",
        "مساءا": "مساءً",
        "صباحا": "صباحًا",
        "ليلاً": "ليلًا",
        "نهارا": "نهارًا",
        "كثيرا": "كثيرًا",
        "قليلا": "قليلًا",
        "سريعا": "سريعًا",
        "بطيئا": "بطيئًا",
        "مباشره": "مباشرة",
        "علشان": "عشان",
        "لاني": "لأني",
        "لانه": "لأنه",
        "لانها": "لأنها",
        "اخوي": "أخوي",
        "اخوك": "أخوك",
        "اختي": "أختي",
        "ابوي": "أبوي",
        "امي": "أمي",
        "اهلي": "أهلي",
        "اصدقائي": "أصدقائي",
        "الواتساب": "واتساب",
        "الانستقرام": "إنستغرام",
        "انستقرام": "إنستغرام",
        "اليوتيوب": "يوتيوب",
        "اخطاء": "أخطاء",
        "الاخطاء": "الأخطاء",
        "املائيه": "إملائية",
        "الاملائيه": "الإملائية",
        "صحح": "صحّح",
        "يصحح": "يصحّح",
        "رسايل": "رسائل",
        "الرسايل": "الرسائل",
        "اجتماعيه": "اجتماعية",
        "الاجتماعيه": "الاجتماعية",
        "عمانيه": "عمانية",
        "لهجه": "لهجة",
        "اللهجه": "اللهجة",
        "فصيحه": "فصيحة",
        "اجازه": "إجازة",
        "الاجازه": "الإجازة",
        "رحله": "رحلة",
        "الرحله": "الرحلة",
        "طياره": "طيارة",
        "قيمه": "قيمة",
        "اكل": "أكل",
        "اشرب": "أشرب",
        "انام": "أنام",
        "اصحى": "أصحى",
        "اصلي": "أصلي",
        "اقرا": "أقرأ",
        "اسمع": "أسمع",
        "اتكلم": "أتكلم",
        "امشي": "أمشي",
        "اجي": "أجي",
        "ارسل": "أرسل",
        "استلم": "أستلم",
        "ارد": "أرد",
        "تذكرت": "تذكّرت",
        "يبغا": "يبغى",
        "خلي": "خلّي",
        "خل": "خلّ",
        "سوي": "سوّي",
        "اسوي": "أسوّي",
        "تسوي": "تسوّي",
        "ودي": "ودّي",
        "اول مره": "أول مرة",
        "الساعه": "الساعة",
        "ساعه": "ساعة",
        "الصوره": "الصورة",
        "صوره": "صورة",
        "الارض": "الأرض",
        "ارض": "أرض",
        "متاخر": "متأخر",
        "اخوه": "أخوه",
        "ابو": "أبو",
        "خمسه": "خمسة",
        "ارسلت": "أرسلت",
        "اوصل": "أوصل",
        "السلامه": "السلامة",
        "اقدر": "أقدر",
        "اجل": "أجّل",
        "رايك": "رأيك",
        "اقدر": "أقدر", "اجل": "أجّل", "رايك": "رأيك",
    ]
    private static let prefixes = ["وال", "فال", "بال", "لال", "ال", "و", "ف", "ب", "ل"]
    private static let suffixes = ["ها", "ني", "نا", "هم", "ك", "ه"]

    static func fixWord(_ w: String) -> String? {
        if let d = words[w] { return d }
        for p in prefixes where w.hasPrefix(p) && w.count > p.count + 1 {
            let rest = String(w.dropFirst(p.count))
            if let f = words[rest] { return p + f }
            if let v = words["ال" + rest] {
                return p + (v.hasPrefix("ال") ? String(v.dropFirst(2)) : v)
            }
        }
        for s in suffixes where w.hasSuffix(s) && w.count > s.count + 2 {
            let stem = String(w.dropLast(s.count))
            if let f = words[stem] { return f + s }
        }
        return nil
    }

    static func correct(_ input: String) -> Result {
        var keep: [String] = []
        var raw = input.trimmingCharacters(in: .whitespacesAndNewlines)
        raw = raw.replacingOccurrences(of: "\\s+", with: " ", options: .regularExpression)
        let protect = try! NSRegularExpression(
            pattern: "(https?://\\S+|www\\.\\S+|[\\w.+-]+@[\\w-]+\\.[\\w.]+|\\+?\\d[\\d\\s-]{6,}\\d|\\d{1,2}:\\d{2})")
        var protected = raw
        for m in protect.matches(in: raw, range: NSRange(raw.startIndex..., in: raw)).reversed() {
            if let r = Range(m.range, in: protected) {
                keep.insert(String(protected[r]), at: 0)
                protected.replaceSubrange(r, with: "\u{E000}\(keep.count - 1)\u{E001}")
            }
        }
        var text = " " + protected + " "
        var changes: [(String, String)] = []
        for (from, to) in phrases {
            let re = try! NSRegularExpression(
                pattern: "(^|\\s)" + NSRegularExpression.escapedPattern(for: from) + "(?=\\s|$|[،.!؟?])")
            if re.firstMatch(in: text, range: NSRange(text.startIndex..., in: text)) != nil {
                changes.append((from, to))
                text = re.stringByReplacingMatches(
                    in: text, range: NSRange(text.startIndex..., in: text), withTemplate: "$1" + to)
            }
        }
        let wordRe = try! NSRegularExpression(pattern: "[^\\s،.!؟?؛:()«»\"']+")
        var out = ""
        var last = text.startIndex
        for m in wordRe.matches(in: text, range: NSRange(text.startIndex..., in: text)) {
            guard let r = Range(m.range, in: text) else { continue }
            out += text[last..<r.lowerBound]
            let w = String(text[r])
            if let fix = fixWord(w), fix != w { changes.append((w, fix)); out += fix } else { out += w }
            last = r.upperBound
        }
        out += text[last...]
        text = out
            .replacingOccurrences(of: "\\s+([،.!؟?؛:])", with: "$1", options: .regularExpression)
            .replacingOccurrences(of: "([،؛!?؟])(?=\\S)", with: "$1 ", options: .regularExpression)
            .trimmingCharacters(in: .whitespaces)
        if !text.isEmpty, text.range(of: "[.!؟?…]$", options: .regularExpression) == nil {
            let q = text.range(of: "(^|\\s)(كيف|ويش|وش|كم|متى|وين|ليش|هل|ايش|إيش)(\\s|$)",
                               options: .regularExpression) != nil
            text += q ? "؟" : "."
        }
        for (i, v) in keep.enumerated() {
            text = text.replacingOccurrences(of: "\u{E000}\(i)\u{E001}", with: v)
        }
        var seen = Set<String>(); var uniq: [(String, String)] = []
        for c in changes where seen.insert(c.0 + "←" + c.1).inserted { uniq.append(c) }
        return Result(text: text, changes: uniq)
    }
}
