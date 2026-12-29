#!/usr/bin/env python3
"""خادم تدقيق «صحّح لي» الذكي — مكتبة بايثون القياسية فقط، بلا تبعيات.

المفتاح يبقى على خادمك (متغير بيئة GEMINI_API_KEY) ولا يوضع في اللوحة أبدًا.
التشغيل:  GEMINI_API_KEY=... python3 proxy.py   (المنفذ 8787 أو PORT)
الطلب:    POST /correct  {"text": "..."}  ←  {"corrected": "...", "changed": true, "fixes": [...]}
النص لا يُحفظ ولا يُسجَّل. حد معدل بسيط لكل عنوان حتى لا يُستنزف المفتاح.
"""
import json, os, time, urllib.request
from collections import defaultdict, deque
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

API_KEY = os.environ.get("GEMINI_API_KEY", "")
MODEL = os.environ.get("GEMINI_MODEL", "gemini-3.5-flash-lite")
BASE = os.environ.get("GEMINI_BASE", "https://generativelanguage.googleapis.com")
PROMPT = """أنت مصحح إملائي عربي قوي جدًا لرسائل واتساب. صحّح الأخطاء الإملائية فقط: الهمزات، التاء المربوطة والهاء، الألف المقصورة والياء، التنوين، الفصل والوصل، الترقيم.
قواعد صارمة: احفظ اللهجة العمانية (باكر، ويش، زين، الحين، أبغى، ماشي، عشان، خلّي، سوّي) لا تحوّلها لفصحى. احفظ الأسماء والأرقام والمعنى، لا تضف ولا تحذف. الجملة الصحيحة أعدها كما هي changed=false. لا تقل إن جملة فيها خطأ صحيحة؛ راجع كل كلمة.
أعد JSON فقط: {corrected, changed, fixes:[{from,to}]}
النص: """

hits = defaultdict(deque)

def rate_ok(ip: str) -> bool:
    now, q = time.time(), hits[ip]
    while q and q[0] < now - 60: q.popleft()
    if len(q) >= 30: return False
    q.append(now); return True

def correct(text: str) -> dict:
    body = json.dumps({"contents": [{"parts": [{"text": PROMPT + text}]}],
                       "generationConfig": {"responseMimeType": "application/json"}}).encode()
    req = urllib.request.Request(
        f"{BASE}/v1beta/models/{MODEL}:generateContent",
        data=body, headers={"Content-Type": "application/json", "x-goog-api-key": API_KEY})
    with urllib.request.urlopen(req, timeout=20) as r:
        data = json.load(r)
    out = data["candidates"][0]["content"]["parts"][0]["text"]
    return json.loads(out)

class Handler(BaseHTTPRequestHandler):
    def log_message(self, *a): pass  # لا نسجل النصوص ولا العناوين
    def do_POST(self):
        if self.path != "/correct": return self._send(404, {"error": "not found"})
        if not rate_ok(self.client_address[0]): return self._send(429, {"error": "slow down"})
        try:
            n = int(self.headers.get("Content-Length", 0))
            text = json.loads(self.rfile.read(n)).get("text", "").strip()
            if not text or len(text) > 2000: return self._send(400, {"error": "bad text"})
            if not API_KEY: return self._send(503, {"error": "no key configured"})
            result = correct(text)
            self._send(200, {"corrected": result.get("corrected", text),
                             "changed": bool(result.get("changed")),
                             "fixes": result.get("fixes", [])})
        except Exception:
            self._send(502, {"error": "upstream"})  # اللوحة ترجع للفحص المحلي
    def _send(self, code, obj):
        body = json.dumps(obj, ensure_ascii=False).encode()
        self.send_response(code)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers(); self.wfile.write(body)

if __name__ == "__main__":
    port = int(os.environ.get("PORT", "8787"))
    print(f"صحّح لي: خادم التدقيق على المنفذ {port}")
    ThreadingHTTPServer(("0.0.0.0", port), Handler).serve_forever()
