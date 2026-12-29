import SwiftUI

struct ContentView: View {
    @State private var sample = "انشاء الله باكر اروح السوق لاكن اريدك تذكرني"
    @State private var endpoint =
        UserDefaults(suiteName: "group.com.sahihli.keyboard")?.string(forKey: "endpoint") ?? ""
    var body: some View {
        NavigationStack {
            Form {
                Section("فعّل اللوحة") {
                    Text("الإعدادات ← عام ← لوحة المفاتيح ← لوحات المفاتيح ← إضافة لوحة جديدة ← صحّح لي، ثم فعّل «السماح بالوصول الكامل» إن أردت التدقيق الذكي.")
                    Text("بعدها في واتساب اضغط مطولًا على 🌐 واختر «صحّح لي».")
                }
                Section("جرّب التصحيح") {
                    TextField("اكتب جملة", text: $sample, axis: .vertical)
                    let r = CorrectionEngine.correct(sample)
                    Text(r.changed ? "✓ " + r.text
                         : "ما لقيت خطأ معروفًا في الفحص الفوري — التدقيق الذكي يتأكد من الجملة كلها.")
                }
                Section("خادم التدقيق الذكي (اختياري)") {
                    TextField("https://your-server.example/correct", text: $endpoint)
                        .autocorrectionDisabled()
                    Button("حفظ") {
                        UserDefaults(suiteName: "group.com.sahihli.keyboard")?
                            .set(endpoint.trimmingCharacters(in: .whitespaces), forKey: "endpoint")
                    }
                    Text("اتركه فارغًا ويعمل التصحيح على جهازك فقط، مجانًا وبلا حساب.")
                        .font(.footnote).foregroundStyle(.secondary)
                }
            }
            .navigationTitle("صحّح لي 🌸")
        }
    }
}
