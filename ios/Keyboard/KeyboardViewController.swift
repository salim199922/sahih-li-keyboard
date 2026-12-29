import UIKit

/// لوحة مفاتيح «صحّح لي» للآيفون — تعمل داخل واتساب وكل التواصل.
/// تصحيح فوري عند المسافة + زر «تدقيق ✓» للجملة كلها + معاينة علوية.
/// التدقيق الذكي عبر خادمك يحتاج «السماح بالوصول الكامل»؛ بدونه يعمل المحلي كاملًا.
final class KeyboardViewController: UIInputViewController {
    private let rows: [[String]] = [
        ["ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج","د"],
        ["ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"],
        ["ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ"],
        ["،",".","؟","!","أ","إ","آ","ّ","ـ"],
    ]
    private let preview = UILabel()
    private let green = UIColor(red: 0.08, green: 0.23, blue: 0.22, alpha: 1)
    private let keyBg = UIColor(red: 0.12, green: 0.30, blue: 0.29, alpha: 1)
    private let gold = UIColor(red: 0.91, green: 0.78, blue: 0.29, alpha: 1)

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = green
        let stack = UIStackView()
        stack.axis = .vertical; stack.spacing = 6
        stack.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(stack)
        NSLayoutConstraint.activate([
            stack.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 6),
            stack.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -6),
            stack.topAnchor.constraint(equalTo: view.topAnchor, constant: 6),
            stack.bottomAnchor.constraint(equalTo: view.bottomAnchor, constant: -6),
        ])

        let bar = UIStackView(); bar.spacing = 6
        preview.text = "اكتب، وأصحح لك على طول 🌸"
        preview.textColor = .white; preview.font = .systemFont(ofSize: 15)
        preview.textAlignment = .right
        preview.setContentHuggingPriority(.defaultLow, for: .horizontal)
        let audit = makeKey("تدقيق ✓", bg: gold, fg: green)
        audit.addTarget(self, action: #selector(auditSentence), for: .touchUpInside)
        bar.addArrangedSubview(preview); bar.addArrangedSubview(audit)
        stack.addArrangedSubview(bar)

        for (i, row) in rows.enumerated() {
            let r = UIStackView(); r.spacing = 4; r.distribution = .fillEqually
            for k in row {
                let b = makeKey(k, bg: keyBg, fg: .white)
                b.addTarget(self, action: #selector(keyTapped(_:)), for: .touchUpInside)
                r.addArrangedSubview(b)
            }
            if i == 2 {
                let del = makeKey("⌫", bg: green, fg: .white)
                del.addTarget(self, action: #selector(backspace), for: .touchUpInside)
                r.addArrangedSubview(del)
            }
            stack.addArrangedSubview(r)
        }

        let bottom = UIStackView(); bottom.spacing = 4
        let globe = makeKey("🌐", bg: green, fg: .white)
        globe.addTarget(self, action: #selector(handleInputModeList(from:with:)), for: .allTouchEvents)
        let space = makeKey("مسافة", bg: keyBg, fg: .white)
        space.addTarget(self, action: #selector(spaceTapped), for: .touchUpInside)
        space.setContentHuggingPriority(.defaultLow, for: .horizontal)
        let enter = makeKey("⏎", bg: gold, fg: green)
        enter.addTarget(self, action: #selector(enterTapped), for: .touchUpInside)
        bottom.addArrangedSubview(globe); bottom.addArrangedSubview(space); bottom.addArrangedSubview(enter)
        stack.addArrangedSubview(bottom)
    }

    private func makeKey(_ title: String, bg: UIColor, fg: UIColor) -> UIButton {
        let b = UIButton(type: .system)
        b.setTitle(title, for: .normal)
        b.setTitleColor(fg, for: .normal)
        b.titleLabel?.font = .systemFont(ofSize: 17)
        b.backgroundColor = bg
        b.layer.cornerRadius = 6
        b.heightAnchor.constraint(equalToConstant: 48).isActive = true
        return b
    }

    @objc private func keyTapped(_ sender: UIButton) {
        textDocumentProxy.insertText(sender.currentTitle ?? "")
        refreshPreview()
    }
    @objc private func backspace() { textDocumentProxy.deleteBackward(); refreshPreview() }
    @objc private func enterTapped() { textDocumentProxy.insertText("\n") }

    /// تصحيح فوري للكلمة الأخيرة عند المسافة.
    @objc private func spaceTapped() {
        if let before = textDocumentProxy.documentContextBeforeInput {
            let word = before.split(whereSeparator: { $0.isWhitespace || "،.!؟?؛:".contains($0) }).last.map(String.init) ?? ""
            if !word.isEmpty, let fix = CorrectionEngine.fixWord(word), fix != word {
                for _ in word { textDocumentProxy.deleteBackward() }
                textDocumentProxy.insertText(fix)
            }
        }
        textDocumentProxy.insertText(" ")
        refreshPreview()
    }

    private func refreshPreview() {
        let s = (textDocumentProxy.documentContextBeforeInput ?? "")
            .trimmingCharacters(in: .whitespacesAndNewlines)
        guard !s.isEmpty else { preview.text = "اكتب، وأصحح لك على طول 🌸"; return }
        let r = CorrectionEngine.correct(s)
        preview.text = r.changed ? "✓ " + r.text
            : "ما لقيت خطأ معروفًا — «تدقيق» يتأكد من الجملة كلها"
    }

    /// تدقيق الجملة كلها: ذكي عبر خادمك إن ضبطته في التطبيق وسمحت بالوصول الكامل، وإلا محلي.
    @objc private func auditSentence() {
        let original = (textDocumentProxy.documentContextBeforeInput ?? "")
            .trimmingCharacters(in: .whitespacesAndNewlines)
        guard !original.isEmpty else { return }
        let endpoint = UserDefaults(suiteName: "group.com.sahihli.keyboard")?
            .string(forKey: "endpoint")?.trimmingCharacters(in: .whitespaces) ?? ""
        guard hasFullAccess, let url = URL(string: endpoint), !endpoint.isEmpty else {
            applyAudit(original: original, corrected: CorrectionEngine.correct(original).text, mode: "محلي")
            return
        }
        preview.text = "يدقق الجملة كلها…"
        var req = URLRequest(url: url)
        req.httpMethod = "POST"
        req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        req.httpBody = try? JSONSerialization.data(withJSONObject: ["text": original])
        URLSession.shared.dataTask(with: req) { [weak self] data, _, _ in
            var corrected: String?
            if let data,
               let obj = try? JSONSerialization.jsonObject(with: data) as? [String: Any] {
                corrected = obj["corrected"] as? String
            }
            DispatchQueue.main.async {
                guard let self else { return }
                if let corrected, !corrected.isEmpty {
                    self.applyAudit(original: original, corrected: corrected, mode: "ذكي")
                } else {
                    self.applyAudit(original: original,
                                    corrected: CorrectionEngine.correct(original).text, mode: "محلي")
                }
            }
        }.resume()
    }

    private func applyAudit(original: String, corrected: String, mode: String) {
        if corrected != original {
            for _ in original { textDocumentProxy.deleteBackward() }
            textDocumentProxy.insertText(corrected)
            preview.text = "✓ دققتها (\(mode)) وصححتها لك"
        } else {
            preview.text = "راجعتها كلمة كلمة (\(mode))، ما لقيت فيها خطأ ✓"
        }
    }
}
