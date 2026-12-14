# بوت تيليجرام ونقطة التقرير الأسبوعي — مدرسة الشطرنج

## الإعداد والتشغيل
1. أنشئ بوتًا عبر `@BotFather` واحصل على `TELEGRAM_BOT_TOKEN`.
2. أضف `TELEGRAM_BOT_TOKEN` و`TELEGRAM_WEBHOOK_SECRET` في لوحة الأسرار أو ملف `.env`.
3. ثبّت الحزم وشغّل الخادم:
   ```bash
   cd server/telegram
   npm install
   npm start
   ```

## الأوامر المدعومة
- `/start`: رسالة ترحيب متعددة اللغات (عربي / إنجليزي / فرنسي).
- `/analyze <FEN>` أو إرسال `FEN` مباشرة: تحليل الموقف عبر Lichess Cloud Eval (مع بديل محلي عبر `chess.js`) وإرجاع التقييم + أفضل نقلة + الشرح.
- `/weekly`: عرض معرف الدردشة `chatId` لاستخدامه في شاشة التقرير الأسبوعي بالتطبيق.
- `POST /api/telegram/weekly-report`: إرسال الملخص الأسبوعي مباشرة إلى حساب المستخدم في تيليجرام.
