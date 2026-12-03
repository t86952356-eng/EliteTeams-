# EliteTeams — ملف حالة المشروع (خاص بالـ AI)

> هذا الملف مخصص للـ AI المساعد لفهم حالة المشروع والاستمرار من حيث انتهينا في أي محادثة جديدة. هو ليس دليل مستخدمين ولا دليل مطورين عادي. الشرح كله بالعربية.

---

## ① معلومات عامة للمود

- **اسم المود**: EliteTeams
- **إصدار اللعبة**: Minecraft 1.21.1 (مع وضع خطة مستقبلية لدعم أكثر من إصدار لاحقاً)
- **نظام التحميل**: NeoForge (إصدار 21.1.x)
- **المطور**: EliteTaha
- **لغة محتوى المود**: الإنجليزية بالكامل (الرسائل، القوائم، الأزرار) — ما عدا أن الواجهة تدعم كتابة/عرض النصوص العربية داخل الدردشة والحقول.
- **الفكرة**: نظام فرق منافس لمود FTB Teams الشهير — إنشاء الفرق عبر واجهة حديثة غير بكسلية أو الأوامر، فرق عامة (دخول مباشر) وخاصة (طلبات انضمام أو دعوات)، ودردشة خاصة داخل الفريق كأنها مجموعة دردشة مع قسم أعضاء وإحصائيات.
- **الأوامر الحالية** (الاسم يبدأ بـ EliteTeams بحرفين كبيرين — حساس لحالة الأحرف):
  - `/EliteTeams` — يفتح الواجهة المناسبة تلقائياً (لا فريق → القائمة الرئيسية، له فريق → شاشة الفريق والدردشة)
  - `/EliteTeams menu` — نفس السابق
  - `/EliteTeams create <name> [color 0-19] [public|private]` — إنشاء فريق بالأوامر (الوسائط الاختيارية: رقم اللون ثم النوع؛ الافتراضي color=3 وprivate)
  - `/EliteTeams invite <player>` — دعوة لاعب (المالك فقط) — الاقتراحات تعرض أسماء المتصلين فقط بدون @a و@s و@p و@e
  - `/EliteTeams join` — الانضمام لآخر دعوة مستلمة (يُستخدم عبر زر النقر في الشات)
  - `/EliteTeams leave` — الخروج المباشر من الفريق (المالك: تنقل الملكية لأكثر عضو ساعات لعب، وإن لم يوجد أعضاء يُحذف الفريق نهائياً حتى من الملفات)
  - `/EliteTeams info` — معلومات الفريق في الشات
  - **أوامر داخل دردشة الفريق**: كتابة `Top` أو `/Top` (غير حساس لحالة الأحرف) في مربع كتابة رسائل الفريق → يرسل النظام رسالة نظام تعرض لوحة ترتيب عمودية، وكتابة `States` أو `/States` → لوحة حالات الفريق (الاسم بنيذر ستار ولون الفريق/النوع Private برتقالي أو Public أخضر بعين الإندر/عدد الأعضاء برأس لاعب/PVP بسيف دايموند أخضر أو أحمر) — كلها تُعالج في TeamActions.chat قبل معالجة النص كنص عادي (المكتوم والممنوع من الرسائل لا يمكنهما استخدامها). **لوحة اقتراح الأوامر**: كتابة `/` وحدها في مربع الكتابة (بدون إرسال) تعرض كل أوامر الدردشة داخل لوحة شفافة فوق المربع، كل أمر بجانبه شرح رمادي، والضغط على أمر يكتبه كاملاً في المربع (حالياً /Top و/States)
  - **نظام الرتب**: 11 رتبة (Member رمادي، Co-Owner سمائي مثل الأونر لكنه لا يحذف الفريق ولا يمنح رتبته أو أعلى، Admin برتقالي محمر: طرد/ميوت/قبول طلبات فقط، Elite أصفر: ميوت فقط، Owner ذهبي يظهر للمالك فقط ولا يُمنح أبداً، و6 رتب شكلية بصلاحيات Member: Mekanism سمائي، Energy Expert برتقالي، Engineering Expert بنفسجي، Master Builder ازرق+اخضر حرفاً حرفاً، The Explorer أحمر غامق، Combat Master أحمر) — تُختار من قائمة تعديل صلاحيات العضو وتُحفظ في teams.json (roles لكل عضو: rank + قناع bitmask لـ 6 مفاتيح) وتُعرض ملوّنة بجانب الاسم في قسم الأعضاء والرسائل وتلوّن إطار صورة العضو، والقائمة نفسها فيها 6 مفاتيح فردية (منع الرسائل/زر الطرد/زر الميوت/إعدادات الفريق/قبول الطلبات/قائمة الدعوات) تُعاد لافتراضات الرتبة عند اختيارها وتُحفظ فوراً كقناع

---

## ② القواعد الثابتة (يلتزم بها الـ AI في كل مهمة)

هذه القواعد ثابتة من صاحب المشروع ويجب الالتزام بها في كل مهمة قادمة:

1. **ملف الاستمرارية**: بعد انتهاء كل مهمة يتم إنشاء/تحديث هذا الملف (PROJECT_STATUS.md) في الفرع الرئيسي `main`، ويحتوي الأقسام ① إلى ⑧ المذكورة هنا.
2. **تحديث الملف بعد كل مهمة**، وإذا رفض المستخدم ميزة أُضيفت في مهمة سابقة ونبّه عليها في مهمة قادمة، تُحذف من هذا الملف وتُستبدل بالفكرة الجديدة. إذا لم ينبّه المستخدم على ميزة فهذا يعني أنها أعجبته.
3. **بعد كل مهمة يتم رفع Release** يحتوي: ① ملف الجار المبني (jar)، ② ملف السورس بصيغة zip، ③ تشانجلوج باللغة الإنجليزية بسيط ومرتب (مميزات جديدة + مشاكل محلولة) بدون أي مصطلحات برمجية لا يفهمها اللاعب العادي.
4. **البناء سحابياً على GitHub فقط** (عبر GitHub Actions) وليس محلياً في بيئة الـ AI.
5. **قواعد جديدة**: إذا أضاف المستخدم قاعدة ثابتة جديدة يجب إضافتها فوراً في هذه القائمة.
6. **الكود**: لا تُكتب أي نصوص داخل السكربتات أو الكود تشير إلى الـ AI أو أن الكود مبرمج بالـ AI. مسموح فقط بتعليقات ملاحظات مهمة جداً للمبرمج وبشكل قليل، وكل الملاحظات التفصيلية تُكتب هنا في هذا الملف.
7. **الرد على المستخدم بالعربية دائماً**، وشرح هذا الملف بالعربية.
8. **كل أمر جديد يُضاف له رسالة تظهر فقط لمستخدم الأمر** (الرسالة مناسبة للأمر المستخدم)، إلا إذا طلب المستخدم صراحة عدم إضافة رسالة أو نظام إضافي.
9. **الإصدار المستهدف 1.21.1 على NeoForge**، مع وضع دعم عدة إصدارات في الحسبان عند الكتابة (عزل الأجزاء المتعلقة بإصدارات اللعبة داخل ملفات قليلة لتسهيل ذلك مستقبلاً).
10. **اسم الأمر يبدأ بـ EliteTeams** (حرف E وT كبيران). Brigadier حساس لحالة الأحرف، لذا الكتابة /eliteteams لن تعمل.
11. **اقتراحات أمر invite تعرض أسماء اللاعبين المتصلين فقط** (بدون محددات @a/@s/@p/@e).
12. **ثيم الواجهة الحديث (ModernUI) هو النظام المعتمد** لكل قوائم المود الحالية والمستقبلية. لا بكسل إطلاقاً: خلفيات بتقوس ناعم + خط Inter للاتيني وNoto Sans Arabic للعربي. **أي شاشة GUI جديدة للمود يجب أن تُبنى بهذا النظام حصراً** — الدليل الكامل في القسم ④-ثانياً.
13. **الأحجام الديناميكية إلزامية**: كل شاشة تعرّف حجم تصميمي (design size) ويقوم EliteScreen تلقائياً بتحجيمه حسب نافذة اللعبة (شاشات كبيرة = تكبير بسيط حتى 1.35x، نوافذ صغيرة/مقياس GUI عالي = تصغير حتى 0.4x بحيث لا تُقص القائمة أبداً). النصوص عبر ModernTheme.fs() والأبعاد عبر ui() — لا تكتب أحجاماً ثابتة بدون تحجيم.
14. **تحسينات من إبداع الـ AI مسموحة**: يمكن للـ AI إضافة تحسينات بسيطة من عنده حتى لو لم يطلبها صاحب المشروع صراحة، بشرط أن تكون متعلقة بالمهمة المستلمة وبسيطة (تحسين تصميم، مميزات إكمالية صغيرة، إصلاحات ملاحظات جانبية...). عند إكمال كل مهمة يجب أن يكتب الـ AI في رده قائمة واضحة بالأشياء التي أضافها من عنده + اقتراحاته المستقبلية، ليعرف صاحب المشروع ما لم يطلبه ويقرر.

---

## ③ شرح بناء السورس إلى jar سحابياً على GitHub

يتم كل البناء على GitHub Actions (لا يوجد أي بناء محلي رسمي):

**ملف `.github/workflows/build.yml` (بناء مستمر)**:
1. يعمل تلقائياً عند كل push على الفرع `main` (أو تشغيله يدوياً).
2. يستخدم `actions/checkout` لتنزيل السورس.
3. يثبت JDK 21 (Temurin) عبر `actions/setup-java`.
4. يهيئ Gradle مع التخزين المؤقت عبر `gradle/actions/setup-gradle`.
5. ينفذ `./gradlew build --no-daemon --stacktrace` ويبني ملف `EliteTeams-1.21.1-<version>.jar` في `build/libs/`.
6. يرفع الـ jar كـ artifact باسم `EliteTeams-build`.

**ملف `.github/workflows/release.yml` (الإصدارات)**:
1. يعمل تلقائياً عند رفع tag يبدأ بـ `v` (مثال: `v1.3.0`).
2. ينفذ نفس خطوات البناء، يحذف jars الإضافية، ينشئ zip للسورس عبر `git archive`، وينشئ GitHub Release عبر `softprops/action-gh-release` يرفق الجار + السورس + نص التشانجلوج من ملف `release_notes.md`.

**ملف `.github/workflows/autorelease.yml` (الإصدار التلقائي — v1.6.7+)**:
1. يعمل عند دفع تغيير على `release_notes.md` إلى main (يحدث مرة واحدة مع كل إصدار).
2. يبني، يقرأ `mod_version` من gradle.properties، ينشئ zip للسورس، وينشئ Release بالوسم `v<version>` (الجار + السورس + التشانجلوج) — نفس مخرجات release.yml.

**ملف `.github/workflows/apply-patch.yml` (نقل تحديثات السورس + الأصول — v1.6.7+)**:
1. يعمل عند دفع ملف patch جديد تحت `patches/` إلى main (أو يدوياً) — آلية نقل التحديثات حين تعجز بيئة الـ AI عن دفع git المباشر وتدفع نصوصاً فقط.
2. يطبّق الباتش (diff موحد مولّد ضد main الحالي)، يحذف ملف الباتش نفسه، يولّد أصوات ogg (سكربت بذرة ثابتة = نفس الصوت)، ويعمل commit واحداً لكل ذلك ثم يبني المود كتحقق — لأن commit البوت لا يشغّل بقية الworkflows (GitHub يمنع recursion دفع البوت)، فالبناء هنا هو فحص التحديث.

**لعمل إصدار جديد**: حدّث `mod_version` في `gradle.properties` + حدّث `release_notes.md` ثم ادفعهما على main — **دفع release_notes.md الجديد على main يطلق الإصدار تلقائياً (autorelease.yml يبني ويوسم v<version> وينشئ Release بالجار والسورس والتشانجلوج) — v1.6.7+**. الطريقة القديمة `git tag vX.Y.Z && git push origin vX.Y.Z` تظل تعمل أيضاً (release.yml).

---

## ④ معلومات برمجية حول المشروع

### أولاً: البنية العامة

- **التقنيات**: Java 21، NeoForge 21.1.267، ModDevGradle 2.0.148، Gradle 9.2.1 (wrapper)، Parchment mappings 2024.11.17، Gson (مضمن في اللعبة)، خط Inter (OFL) + خط Noto Sans Arabic (OFL) — الرخصتان مرفقتان في `assets/eliteteams/font/` + **صوت القوائم `assets/eliteteams/sounds/ui_menu.ogg` + sounds.json (v1.6.6)**.
- **بنية الحزم** (`src/main/java/com/elitaha/eliteteams/`):
  - `EliteTeams.java` — المدخل الرئيسي (@Mod): تسجيل payloads + **تسجيل صوت الواجهة (DeferredRegister<SoundEvent> — UI_MENU_SOUND لصوت القوائم، v1.6.6)**، أحداث السيرفر (بدء/إيقاف/دخول/خروج لاعبين/قفز/تيك الحفظ الدوري — والدخول يضيف رسالة نظام "is now online" للفريق ويبث تحديثاً لكل الأعضاء)، ومخازن المرجع (teamManager/teamMessages/playerStats) عبر getters.
  - `command/EliteTeamsCommand.java` — شجرة أوامر Brigadier.
  - `team/Team.java` — كيان الفريق: اللون (colorIndex 0-19)، النوع (open: عام/خاص)، المالك (قابل للتغيير لنقل الملكية)، الاسم (قابل للتغيير)، الأعضاء، طلبات الانضمام + **messageCounts (عداد رسائل كل لاعب داخل هذا الفريق — يُحفظ مع الفريق ويبقى بعد خروجه عمداً)** + **muted (UUIDات الأعضاء الميّتين — يُنظّف تلقائياً عند خروج/طرد العضو)** + JSON (بدون رسائل — انتقلت لملفها) + **roles لكل عضو: رتبة + قناع + مفتاح icon (بلا مفتاح في الملفات القديمة = true)**.
  - `team/TeamInvite.java` — سجل دعوة (نظام الدعوات في الشات).
  - `team/TeamManager.java` — المدير: الفهرسة والحفظ/التحميل (pretty JSON) + ترحيل تلقائي للرسائل القديمة من teams.json إلى ملف الرسائل + transferOwnership + renameTeam.
  - `team/TeamMessages.java` — مخزن رسائل الدردشة المنفصل (teams_messages.json): لكل فريق قائمة رسائل بمعرف رقمي id متزايد + sender + name + owner (الرتبة وقت الإرسال) + time + text + **علم system (إعلان) + levelIndex (رقم مستوى الإنجز، -1 = بلا) + مرجع الرد (replyTo/replyName/replyPreview)**، **حد 50 رسالة لكل فريق** (عند التجاوز تُحذف الأقدم) + find() تبحث عن رسالة بالمعرف (حل هدف الرد) و replyPreview() تبني معاينة الرد (كلمة أو كلمتان + "...").
  - `team/TeamColors.java` — جدول الـ 20 لوناً (ARGB) مشترك بين الخادم والعميل.
  - `team/TeamActions.java` — كل منطق الخادم: handleAction، snapshots (بترتيب: المالك أولاً ثم الأعضاء)، الدردشة عبر المخزن المنفصل (**+ اعتراض أمر Top//top قبل معالجة النص: showTopRanking يبث لوحة ترتيب عمودية كرسالة نظام للكل — العنوان Top Message Ranking: ثم N. الاسم (X msgs) سطراً لكل عضو** + زيادة عداد رسائل المرسل في فريقه مع الحفظ)، الطلبات، الإنشاء، الانضمام، الخروج (نقل ملكية/حذف)، إعدادات المالك (updateTeam)، + نظام الدعوات للأوامر + **kick/muteMember (المالك فقط ولا يُطبقان على المالك نفسه) + addSystemMessage (تُخزن في السجل وتظهر مع الـ snapshot التالي أو تُبث مباشرة broadcastLive) + حل هدف الرد من المخزن في السيرفر بالم معرف فقط + إعلان إنجاز المستوى عند بلوغ العتبة (رسالة نظام في المحادثة + إشعار شخصي بالشات)**. كل حدود الأعضاء من EliteTeamsConfig.
  - `team/PlayerStatsManager.java` — إحصائيات اللاعبين الكلية (player_stats.json): **جلسات دخول ثابتة static Map** مستقلة عن دورة حياة المدير (تعمل حتى لو سبق دخول اللاعب حدث بدء السيرفر) + إحصاء الوقت المخزن + الجلسة الحية + القفزات + **الحفظ كل 30 ثانية وعند كل فتح قائمة وخروج** مع طي الجلسات في الملف دائماً (الملف يحمل دائماً الإجماليات التراكمية) + findMostActive لنقل الملكية. القفزات تنشئ مدخلاً عند غيابه (لا قفزة تُهدر أبداً).
  - `team/MessageLevels.java` — مستويات تفاعل الدردشة (7 مستويات إنجليزية بألوانها وأيتماتها): Beginner(10/رمادي/Brick)، Engaged(25/أخضر/Iron Ingot)، Chat Master(50/بنفسجي/Gold Ingot)، Elite(75/سمائي/Diamond)، Champion(100/برتقالي/Emerald)، Expert(150/ذهبي/Netherite Ingot)، King of Chat(200/أحمر/Nether Star) — milestoneAt (هل العدد عتبة بالضبط؟ لاكتشاف الإنجز اللحظي) و levelFor (المستوى الحكي لأي عدد).
  - `team/EliteTeamsConfig.java` — إعدادات السيرفر الشاملة من config/EliteTeams/service_config.json: حالياً maxTeamMembers (افتراضي 4، حد صلب 100) + **allowTeamCreation (افتراضي true — عند تعطيله لا يمكن لأي لاعب إنشاء فريق لا من الواجهة ولا من الأوامر، والبطاقة في القائمة الرئيسية رمادية)**. يُنشأ الملف تلقائياً عند أول تشغيل، والمفتاح الجديد يُضاف تلقائياً للملفات القديمة.
  - `network/TeamActionPayload.java` — C2S مظروف أفعال عام: (action, s1, s2, i1, b1, b2, b3) — chat يحمل النص في s1 ومعرف الرد في s2، وkick/mute (b1 = قيمة الميوت) + set_rank_icon (b1 = إظهار أيتم الرتبة، v1.6.6) + دوال ترميز يدوية (readSmallUtf/writeSmallUtf/readVarInt/writeVarInt/readUuid/writeUuid/readVarLong/writeVarLong).
  - `network/TeamDataPayload.java` — S2C snapshot كامل + maxMembers + allowTeamCreation + MemberEntry به playtimeMillis/jumps/messages/**muted**/**showIcon** (إظهار أيتم الرتبة) + **ChatEntry به messageId/system/levelIndex/replyToId/replyName/replyPreview**.
  - `network/TeamChatPayload.java` — S2C رسالة دردشة/إعلان نظام جديد يُبث لكل الأعضاء المتصلين (messageId + sender + owner + text + system + levelIndex + مرجع الرد كاملاً).
  - `client/ClientPayloadHandlers.java` — معالجات payloads على العميل (رسالة جديدة تنبّه شاشة الدردشة المفتوحة للمتابعة للأسفل).
  - `client/EliteTeamsClient.java` — زر "Teams" في الإنفنتوري. (كلاس ClientOptions وclient_options.json حُذفا في v1.6.0 — خط ماينكرافت الدائم بلا خيارات.)
  - `client/gui/EliteScreen.java` — القاعدة: **الحجم الديناميكي** (design size → uiScale حسب النافذة، ModernTheme.setScale) عبر **applyScale(scale)** (يُستخدم أيضاً من القوائم العائمة لتبني مقياس الشاشة الأم) + لوحة مقوسة داكنة (أو وضع عائم بلا لوحة panelless مثل القائمة الرئيسية) + **blur الفانيلا للخلفية العامة لكل قائمة** (نداء renderBlurredBackground قبل التعتيم — نفس بلور قائمة الإيقاف الفانيلا ويحترم خيار Accessibility؛ وفي القوائم المكدسة يُطبّق بعد رسم الأم فتصبح الأم ناعمة خلفها مثل قوائم الفانيلا الطبقية) + dim + سطر حالة + drawTitle/drawFooter + ui() helper + **حد اللوحة بسماكة ui(1.5) مربوطة بالتحجيم الديناميكي** + **renderWidgetsLayer** (لرسم الويجتس فقط داخل أنميشن مخصص) — انظر ConfirmLeaveScreen.
  - `client/gui/TeamScreen.java` — القائمة الرئيسية **العائمة بدون خلفية** (440×260 تصميمي): بطاقتا CreateTeam وJoinTeam صغيرتين (148×66) بفراغ 14 بأنميشنات hover + سطر إحصائيات اللاعب الحية. **وضع العرض فوق الانفنتوري**: منشئ TeamScreen(parent) يرسم الشاشة الأم خلفه (الانفنتوري مرئي تحت التعتيم، والقائمة كلها عند z=200 فوق أيتمات الانفنتوري) — يفتح تلقائياً عند الضغط على زر Teams من الانفنتوري (ClientPayloadHandlers يفحص الشاشة الحالية) وEsc يعيد للانفنتوري. بطاقة CreateTeam رمادية غير قابلة للنقر عند تعطيل allowTeamCreation.
  - `client/gui/CreateTeamScreen.java` — 640×440: حقل الاسم (أولاً) + خيار ColorName (قائمة منسدلة) + Public + Disable PVP (مفعل افتراضياً) + Lock Requests (معطل افتراضياً) + زر الإنشاء.
  - `client/gui/TeamChatScreen.java` — شاشة الفريق الرئيسية العريضة (860×440): اسم الفريق وحده أعلى اليسار (بلا نص النوع أو العداد الصغير المكرر) + قسم أعضاء يسار بخلفية أفتح (SIDEBAR_BG) (بطاقة لكل عضو: **صورة بروفايل مؤطرة 36px = صورة الإطار الزخرفية (26×26) والوجه فوقها مصغّراً لنافذتها الداخلية (18×18) — FaceRenderer.drawFramedFace** + نقطة اتصال + الاسم أبيض والرتبة بين قوسين ملاصقة له منزاح قليلاً للأسفل + الساعات والقفزات وعدد الرسائل تحته + تمرير سلس) + **شريط تنقل سفلي: شريط زواياه حادة لاصق بحد اللوحة اليسرى وخط الفاصل بين القسمين، بخلفية تذييل ظاهرة (NAVBAR_BG) وحد STROKE، يحوي أزرار Profile بوجه اللاعب / Settings / Invite** (Settings وInvite معتّمان للعضو العادي) + دردشة يمين (CHAT_AREA_BG) برسائل فقاعات تيليجرام: **رسائل المرسل نفسه يمين ووجهه بأقصى اليمين، وكل ما يصله (أعضاء/نظام) يسار ووجه صاحبه بأقصى اليسار** + ذيل مقوس كلاسيكي (إسفين نحيف غير متماثل بحافة سفلية مقعّرة ورأس مدوّر، اتحاد smin مع الجسم، خلفية رسائلك ممزوجة بلون فريقك 22%) + **تمرير سلس لكل الدردشة** (العجلة والرد والرسائل الجديدة تنزلق بانزلاق مريح، مع snap أول إطار عند الفتح) + مربع كتابة **بزوايا حادة وحده + خلفية سوداء فاتحة (MESSAGE_INPUT_BG) وإطار برتقالي فقط أثناء الكتابة (مركّز وفيه نص) ورصاصي وقت الراحة/بعد الإرسال (chatStyle في ModernEditBox) + أيتم ورقة قبل التلميح بحجم الخط** + **لوحة اقتراح أوامر: كتابة "/" في المربع تعرض كل أوامر الدردشة في لوحة شفافة فوق المربع، كل أمر بشرح رمادي، والنقر يكتب الأمر كاملاً (CHAT_COMMANDS/CommandHit)** + **نص رسائل النظام ملوّن: كلمات online أخضر/kicked أحمر/left رمادي/joined سمائي (drawSystemTextLine + SYSTEM_KEYWORD_COLORS) ولوحة Top بعنوانها الملوّن (Top وMessage سمائي وRanking ذهبي) وأسماء المراكز: الأول أحمر والثاني برتقالي محمر والثالث بنفسجي والرابع+ رمادي (rankColor)، وتتجاوز حد 13 سطراً للفقاعة (isTopRanking → 128)** + شريط رد فوقه **ديناميكي بعرض الجملة بحد مربع الكتابة** (أيتم ريشة بحجم الخط + Replying to "الاسم" + أول 5 كلمات من الرسالة بين قوسين مع ... لو أطول) + زر Requests للمالك مع شارة + زر Leave يفتح تأكيداً عائماً + **درج الأعضاء بأيقونات أيتمات حقيقية: كتاب لبروفايل، heavy core للصلاحيات، barrier للطرد، ender pearl للميوت** + **الثيم (v1.6.7): كل الشاشة تتبع ChatThemes.current() — الألوان الثابتة القديمة (SIDEBAR_BG/CHAT_AREA_BG/NAVBAR_BG/MESSAGE_INPUT_BG والحدود والنصوص والفقاعات) صارت تُقرأ من الثيم المختار مع أنصاف أقطاره وتفاصيله (خط الأكستنت تحت الهيدر يُرسم كقطعة بادئة للفاصل نفسه حافة لحافة بلا تراكب، وهالة اختيارية حول فقاعاتك)، ولوحة الشاشة نفسها عبر override panelBackground/panelStrokeColor/panelCornerRadius في EliteScreen، والويجتس تتلوّن في layout() عبر colors()/chatStyle()/style() — أزرار Leave/Requests/التنقل الثلاثة معطلة نقر الفانيلا (suppressVanillaClick) لأنها تفتح قوائم بنغمتها.**
  - `client/gui/JoinTeamScreen.java` — **دليل الفرق الكامل (إعادة بناء v1.6.8، 680×460)**: هيدر يساري (عنوان + سطر إحصاءات حيّ: عدد الفرق والأماكن المفتوحة) + زر أيقوني دائري Back بالزاوية اليمنى + **حقل بحث** (ModernEditBox بلون تركيز سماوي، النص والتركيز يبقيان عبر تحديثات البيانات) + **رقائق تصفية All/Public/Private بعدّاداتها** يمين شريط الأدوات + قائمة بطاقات فريق كبيرة (TeamCard): كل فريق مرتب بالقابلية للانضمام أولاً ثم الأكثر امتلاءً ثم أبجدياً، والنقر على بطاقة مفتوحة = انضمام فوري وخاصة = طلب انضمام، Esc = Back (يعود للقائمة الرئيسية)، دخول متدرّج للبطاقات + شريط الامتلاء يمتلئ بأنميشن، وحالتا فراغ (لا فرق مع زر Create Team / لا نتائج مع زر Clear Filters) + نغمة القوائم عند الفتح.
  - `client/gui/JoinRequestsScreen.java` — 560×420 (للمالك): قبول/رفض.
  - `client/gui/TeamSettingsScreen.java` — 640×440 (للمالك فقط): تغيير الاسم + ColorName + النوع العام/الخاص + Disable PVP + Lock Requests + حفظ (ACTION_UPDATE).
  - `client/gui/ConfirmLeaveScreen.java` — تحذير صغير عائم (340×180) فوق شاشة الدردشة يتّبع مقياس الدردشة نفسه (applyScale لمقياس الشاشة الأم): تعتيم متدرج + **بلور الفانيلا الطبقي على الدردشة خلفه** + **لوحة عارية بلا outline ولا ضل** + **طبقة الحوار كلها عند z=200 فوق أيتمات الدرج** + أنميشن سلس (تكبير 0.94→1 + تلاشي) عند الظهور والاختفاء — التبديل وإرسال الخروج بعد اكتمال الأنميشن (عبر tick). Esc يخفيه بأنميشن. النص حسب الحالة (نقل ملكية باسم الأكثر نشاطاً / حذف الفريق / تأكيد بسيط).
  - `client/gui/ProfileScreen.java` — 480×620: البروفايل الشخصي (وجه + اسم + إحصائياتك الكلية الحية) + **ثلاثة منتقيات شخصية تحت الإحصائيات (v1.6.7): شبكة معاينة 10 أصوات (5×2) بأسماء مرقمة وأيقونة مكبر صوت تتقلب لإيكولايزر متحرك بلون الأكستنت أثناء التشغيل + صف 4 خلايا ثيمات الدردشة بمعاينات مصغّرة حية (لوحة الثيم المصغرة بحدوده وألوانه + شريط لاعبين + فقاعتان + خط الأكستنت، المختار بإطار ذهبي) + منتقي إطارات الأفاتار القديم (5×2) في الأسفل**. `MemberProfileScreen.java` (400×300) — بروفايل العضو من الدرج: وجه + اسم + رتبة + إحصائياته + مستواه الحالي، **لوحة عارية بلا outline ولا ضل + بلور طبقي على الدردشة خلفه + طبقة عند z=200 + زر Close منزاح للأسفل بأيتم الباب الخشبي**. `MemberPermissionsScreen.java` (380×360) بنفس النظام: سطر الرتبة + **مفتاح Show rank item (يحرس إظهار أيتم رتبة العضو في كل مكان، مع معاينة حية تتعتّم عند التعطيل — v1.6.6)** + درج الرتب + 6 سويتشات صلاحيات.
  - `client/gui/InviteScreen.java` — شاشة الدعوات (560×380): المتصلون القابلون للدعوة بالنقر.
  - `client/gui/FaceRenderer.java` — رسم وجه السكن عبر شيدر round_tex: الوجه + طبقة القبعة من الحافة للحافة يملآن الإطار المقوس بالكامل (بلا فراغات وبلا خروج زوايا — الشيدر يقص كل بكسل خارج الشكل) مع تكبير ناعم (LINEAR أثناء الرسم ثم إعادة NEAREST فوراً) + إطار بلون الرتبة + نقطة الاتصال + البديل بحرف الاسم. **مهم: مدى V يُمرر بالترتيب الطبيعي (أعلى الوجه 8/64 ← أسفله 16/64) — شيدر round_tex بعد إعادة كتابة v1.6.1 يربط أعلى الإطار بـ UVMin، وعكس الترتيب يقلب الوجه رأسياً (عكس ما كان قبل v1.6.1).** + **drawFramedFace: صورة بروفايل العضو في قائمة اللاعبين — الوجه (نفس الآلية) داخل تصميم الإطار المختار (FrameStyles) بلون رتبة العضو: طبقة أساس تحت الوجه ثم طبقة الإطار فوقه.** + `FrameStyles.java` (10 تصاميم إطارات إجرائية بطبقتين) + `ClientFrameStore.java` (التصميم المختار محلياً في config/EliteTeams/client_frame.json) + `RankStyle.java` (رسم أسماء الرتب بألوانها + التبديل حرفاً حرفاً للرتبة ثنائية اللون + **أيتمات الرتب: icon/drawIcon/iconWidth لأيتم مسطح بحجم الخط بعد اسم الرتبة داخل القوسين في كل مكان يظهر فيه — Owner نذر ستار/Co-Owner نذر رايت/Admin Wind Charge/Elite دايموند/Mekanism أيرون/خبير الطاقة رديستون/خبير هندسي خريطة/محترف البناء أوك بلانكس/سيد القتال ميس — v1.6.6، ودخل الأقواس في v1.6.7**) + `TeamRank.java`/`MemberRole.java` (في team: 11 رتبة بصلاحياتها وألوانها + قناع الصلاحيات الست + **علم showIcon للأيتم**). + `UiSounds.java` (كل أصوات الواجهة: playMenu/playWarning لصوت القوائم الحقيقي — **تشغّله أيضاً قائمة الانضمام عند فتحها (v1.6.8)** + **PREVIEW_NAMES/playPreview لعشر مؤثرات المعاينة في البروفايل الشخصي — v1.6.7: الأولى هي الصوت الحالي والبقية تسعة مرشحين مؤقتين لحين اختيار الأفضل** — عبر SimpleSoundInstance.forUI، مركزية ليسهل حذف التجريبي). + **`ChatTheme.java`/`ChatThemes.java`/`ClientThemeStore.java` (v1.6.7): نظام ثيمات شاشة الدردشة — أربعة تصاميم كاملة (Modern الحالي + Aurora زجاجي نيلي بتقوس واسع وهالة حول فقاعاتك + Carbon ترمينالي أسود حاد بلمسات خضراء نيون + Royal بني داكن وذهبي بنصوص كريمية) يغطي اللوحة والقسمين والبطاقات والفقاعات والأزرار ومربع الكتابة والدرج والنوافذ المنبثقة والشريط التمرير + تفاصيل (خط أكستنت تحت الهيدر وهالة حول فقاعاتك)، والاختيار تفضيل محلي يُحفظ في config/EliteTeams/client_theme.json.**
  - `client/gui/ClientTeamState.java` — كاش client-side (أعضاء بساعات وقفزات و**رسائل** + maxMembers + allowTeamCreation + حد 50 رسالة + زيادة لحظية لعداد رسائل المرسل عند وصول بث).
  - `client/modern/ModernFont.java` — نظام الخط المزدوج: Inter للاتيني + Noto Sans Arabic للعربي مع تشكيل (shaping) عبر layoutGlyphVector وRTL — انظر القسم ④-ثانياً. وضع الخط الفانيلا (setVanillaFont): يرسم النص اللاتيني بخط ماينكرافت الكلاسيكي عبر pose scale بـ size/9.5 على نفس الـ baseline بنفس الحجم البصري — العربية تتجاهله وتظل بالنظام المشكّل.
  - `client/modern/ModernGraphics.java` (fillRoundRect / strokeRoundRect / fillLine / fillCircle / drawTexRoundRect / **fillBubbleTail** بذيل مقوس نحيف برأس مدوّر واتحاد smin سلس / **fillShadow** ضل ناعم من 5 طبقات مقوسة متلاشية), `ModernTheme.java` (الألوان + scale + fs()), `Icons.java` (+GEAR ترس، **+SEARCH عدسة مكبرة — v1.6.8**), `ItemIcons.java` (رسم عفاريج العناصر 16×16 بأي حجم + **drawItem**: رسم أيتم حقيقي بأسلوب الجرد عبر GuiGraphics.renderItem — ضروري للأيتمات ذات موديل ثلاثي مثل heavy core الذي لا يملك نسيج أيتم مسطحاً + فلتر LINEAR اختياري للرسم الأصغر من 16px).
  - `client/modern/ModernGraphics.java`, `ModernTheme.java` (اللوان + scale + fs()), `Icons.java` (+GEAR ترس).
  - `client/widget/ModernButton.java` (أحجام fs + سماكة أيقونة + **suppressVanillaClick: الزر الذي يملك صوته الخاص يتخطى صوت نقر الفانيلا — override لـ playDownSound(SoundManager) — v1.6.7**) — `ModernEditBox.java` (قص scissor + تمرير المؤشر + **cornerRadius/hintItem/chatStyle setters** — مربع رسائل الدردشة زواياه حادة وخلفيته MESSAGE_INPUT_BG وإطاره برتقالي فقط أثناء الكتابة (مركّز + نص) ورصاصي وقت الراحة، وورقته قبل التلميح، **ومؤشر الكتابة بلون الثيم النشط في الحقول المصفوفة** + **focusColor setter — v1.6.8: لون الإطار والمؤشر وقت التركيز، حقل البحث في قائمة الانضمام سماوي بدل البرتقالي**) — `ModernToggleButton.java` (مفتاح Pill أصغر 31×17 + **النقر والتأشير على السويتش فقط** عبر override isMouseOver) — `ColorNameOption.java` (خيار ColorName **بدون مستطيل كامل**: أيقونة + نص + **رقاقة صغيرة حول اسم اللون المختار فقط** بلون اللون + قائمة منسدلة 5×4 كل قياساتها بـ scale + حاجز نقر في الشاشة الأم أثناء فتحها) — `TeamCardButton.java` (أنميشن hover + قص لمعان دقيق + **حالة active=false رمادية بلا أنميشن وبلا إطار**) — `NavButton.java` (زر تنقل: وجه اللاعب أو أيقونة + عنوان + **style() لتمرير ألوان الثيم النشط للشريط + suppressVanillaClick — v1.6.7**) — `TeamCard.java` (بطاقة فريق قائمة الانضمام — v1.6.8: كبسولة لون جانبية + مونوغرام دائري بأول حرف من اسم الفريق بلونه + الاسم بلون الفريق مع بتر «...» يحفظ مساحة الحبّة + شريط امتلاء n/max متحرك + حبّة حالة Public/Private/Full/Locked + تلميح Join/Request ينزلق عند التأشير والبطاقة ترتفع 2px بضل ناعم وحد بلون الفريق — الممتلئ/المقفول معتم بلا أنميشن) — `FilterChip.java` (رقاقة تصفية All/Public/Private — v1.6.8: المختارة بلون الأكستنت السماوي بتعبئة وحد سماوي والباقي رمادي هادئ).
- **التخزين** (مجلد `world/eliteteams/` + مجلد `config/EliteTeams/`):
  - `teams.json` — الفرق فقط (منظمة pretty JSON): id/name/owner/createdAt/colorIndex/open/disablePvp/requestsLocked/members/requests/**messageCounts** (عداد رسائل كل لاعب يبقى حتى بعد خروجه من الفريق)/**muted**/**roles** (لكل عضو: rank + mask قناع الصلاحيات الست + **icon أيتم الرتبة**).
  - `teams_messages.json` — رسائل كل فريق: {"teams": {teamId: {lastId, messages: [{id, sender, name, rank, owner, time, text}]}}} بحد 50.
  - `player_stats.json` — إحصائيات اللاعبين: {players: [{uuid, name, playtimeMillis, jumps, deaths}]} (الموت عداد مدى الحياة لا يُترست أبداً).
  - `config/EliteTeams/service_config.json` — إعدادات السيرفر: {maxTeamMembers: 4, allowTeamCreation: true}.
  - `config/EliteTeams/client_frame.json` — تفضيل العميل: تصميم إطار الأفاتار المختار (خيار تجريبي).
  - `config/EliteTeams/client_theme.json` — تفضيل العميل: ثيم شاشة الدردشة المختار (Modern/Aurora/Carbon/Royal — v1.6.7).
- **آلية البيانات (Snapshot)**: أي فعل يرسل TeamActionPayload → الخادم يرد بـ TeamDataPayload كامل (openScreen 0=تحديث 1=رئيسية 2=إنشاء 3=دردشة 4=قائمة انضمام) + بث الرسائل عبر TeamChatPayload.
- **قرارات تصميم حالية**:
  - الخروج كمالك مع وجود أعضاء: **نقل ملكية** للعضو الأكثر ساعات لعب (PlayerStatsManager.findMostActive). بدون أعضاء: **حذف الفريق بالكامل** حتى من الملفات (بما فيها رسائله).
  - الخروج من GUI يمر بنافذة تحذير (ConfirmLeaveScreen)؛ أمر /leave مباشر.
  - الرتب: 11 رتبة (TeamRank) مع صلاحيات فردية لكل عضو (MemberRole بقناع 6 مفاتيح) — الطلب يُفحص دائماً في الخادم؛ الكو-أونر مثل المالك إلا حذف الفريق ومنح رتبة الكو-أونر أو أعلى، والطرد/الميوت يحتاجان رتبة أعلى من الهدف؛ المالك يظهر أولاً في قائمة الأعضاء ثم بترتيب قوة الرتبة.
  - حدود الأعضاء من service_config.json (افتراضي 4) مفروضة في: الانضمام العام، الطلبات، قبول الطلبات، الدعوات، أمر join.
  - رسائل الدردشة حتى 256 حرفاً، تُعرض كاملة بلف أسطر في بطاقة ديناميكية الحجم (حد أمان 14 سطراً).
  - اللغة العربية: تُرسم في كل نصوص الواجهة (رسائل، أسماء...) بشكل صحيح متصل وRTL. ملاحظة: الأسطر المختلطة عربي/إنجليزي بأساس إنجليزي تُرسم LTR مع تشكيل صحيح للمقاطع العربية.

### ثانياً: دليل نظام GUI الحديث (ModernUI) — كيفية استخدامه في أي شاشة جديدة

> **هذا القسم هو المرجع الكامل لاستخدام نظام الواجهة الحديث. أي AI في محادثة مستقبلية يجب أن يقرأ هذا القسم أولاً قبل كتابة أي GUI للمود، ويجب أن يستخدم هذا النظام حصراً ولا يرجع أبداً لأزرار/رسم فانيلا البكسلي.**

**الفكرة المُستخلصة من ModernUI** (https://github.com/BloCamLimb/ModernUI-MC، ترخيص LGPL-3.0 — شيدراتنا منقولة منه مع تكييف الإشارة في التعليقات):
1. **رسم الأشكال عبر SDF داخل شيدرات GLSL**: كل fragment يحسب مسافته من حدود الشكل ثم تُنعَّم الحافة تحليلياً عبر مشتقات الشاشة `dFdx/dFdy` (دالة aastep). النتيجة: تقوس ناعم 100% عند أي GUI Scale وأي دقة — بلا أي بكسلة.
2. **خط TTF حقيقي** يُرندر عبر Java2D بحجم جهاز دقيق (حجم GUI × GUI Scale) ويُرسم 1:1 مع بكسلات الجهاز عبر atlas بترشيح GL_LINEAR — نص ناعم كلياً، ولا يغير خط اللعبة الأصلي.

**ملفات الشيدرات** (assets/eliteteams/shaders/core/): modern_round_fill (ملء بتقوس)، modern_round_stroke (حدود)، modern_line_fill (كبسولة للأيقونات)، modern_round_tex (نسيج مقصوص بتقوس — للوجوه). كلها vertex format POSITION_TEX_COLOR حيث UV0 = الإحداثيات المحلية (لمعادلة SDF) وPosition = المحوّل بالمصفوفة.

**واجهة الرسم** (`ModernGraphics`): fillRoundRect / strokeRoundRect / fillLine / fillCircle / drawTexRoundRect — كلها GuiGraphics + إحداثيات GUI. الشيدرات تُحمَّل lazily عبر ensureShaders().

**مهم لرسم أشكال مائلة (مثل اللمعان القطري)**: داخل graphics.pose() يمكنك pushPose → translate → rotate (Quaternionf) ثم استدعاء fillRoundRect — الشكل يُرسم مائلاً لأن SDF يُحسب في الفضاء المحلي قبل المصفوفة، مع enableScissor لقص الشاشة خارج حدود البطاقة (انظر TeamCardButton.drawShine).

**نظام الخط المزدوج** (`ModernFont` — singleton عبر `ModernFont.get()`، أحجام **float**):
```java
ModernFont font = ModernFont.get();
float w = font.width("text", size);                  // قياس (يشمل مقاطع العربية المشكلة)
float endX = font.draw(g, "text", x, baselineY, size, argb);  // رسم عند baseline
font.drawTop / drawCentered / ascent / descent / lineHeight / splitLines(text, maxWidth, size)
ModernFont.isArabicCodePoint(cp)  // هل الحرف عربي؟
ModernFont.startsRtl(text)        // هل السطر يبدأ عربياً (أساس RTL)؟
```
- **كيف تعمل العربية**: RunSplitter يقسم النص إلى مقاطع عربية/لاتينية متجاورة. كل مقطع عربي يُشكَّل كاملاً عبر `java.awt.Font.layoutGlyphVector(FRC, chars, 0, len, Font.LAYOUT_RIGHT_TO_LEFT)` (نفس آلية ModernUI بالضبط — تشكيل الحروف بأشكالها الابتدائية/الوسطى/النهائية/المنعزلة + إعادة ترتيب بصري RTL) ثم يُخبز كصورة واحدة في الأطلس مع cache LRU بحد 700 مدخل (shapedCache). السطر الذي يبدأ بحرف عربي قوي يُرسم **من اليمين لليسار** (المقاطع تُوزّع من اليمين)، والسطر اللاتيني الأساس يرسم العربية inline بموضعها المنطقي. سماكة/صعود الأسطر من خط Inter للاتيني.
- الملفان: `assets/eliteteams/font/inter-medium.otf` + `assets/eliteteams/font/arabic-regular.ttf` (Noto Sans Arabic) + رخصتا OFL. لتحديث/تغيير خط عربي آخر: ضع الملف واستبدل المسار في loadFont("font/arabic-regular.ttf").
- إذا فشل تحميل أي خط: fallback تلقائي لخط اللعبة بلا كراش.

**الحجوم الديناميكية (إلزامي)**:
- `EliteScreen(title, designWidth, designHeight)` — تمرر الحجم **التصميمي** فقط.
- في init() يُحسب uiScale = clamp(min(w*0.96/designW, h*0.94/designH), 0.40, 1.35) ويُضبط ModernTheme.setScale(uiScale).
- داخل الشاشة: `ui(offset)` لتحويل أي بعد تصميمي، `ModernTheme.fs(FONT_X)` لأي حجم خط، وضرب أحجام الأيقونات/sigma بـ uiScale.
- الويجتس (ModernButton إلخ) تستخدم fs() داخلياً فلا تحتاج تعديلاً عند تغيير الشاشة.

**الأيقونات** (`Icons.draw(g, Type, cx, cy, size, color, thickness)`): PLUS, ARROW_RIGHT, ARROW_LEFT, ARROW_DOWN, ARROW_UP, ENTER, SEND, CHECK, CROSS, PERSON, PERSON_PLUS, LOCK, GLOBE, EXIT, CHAT, CROWN, GEAR (ترس), PENCIL, PALETTE, SHIELD, CLOCK. لإضافة أيقونة: enum + حالة switch ترسم كبسولات — لا صور.

**الثيم** (`ModernTheme`): PANEL_BG/CARD_BG(+HOVER)/INPUT_BG/BUTTON_BG(+HOVER/PRESSED)/ACCENT(ذهبي)/ACCENT_BLUE/ACCENT_ORANGE(0xFFF97316)/ACCENT_SKY(0xFF38BDF8)/GREEN/RED/TEXT/TEXT_DIM/TEXT_HINT/RANK_OWNER(ذهبي)/RANK_MEMBER(رمادي)/ONLINE/OFFLINE/FACE_FRAME/STROKE/SCROLL_TRACK/SCROLL_THUMB + **NAVBAR_BG(0xCC2A3140 خلفية شريط التنقل)/MESSAGE_INPUT_BG(0xE62A2D35 مربع كتابة الدردشة)/TOP_RANK_1 أحمر(0xFFFF4141)/TOP_RANK_2 برتقالي محمر(0xFFFF6A3C)/TOP_RANK_3 بنفسجي(0xFFA872FF)** + أنصاف الأقطار التقوسية الكلاسيكية (RADIUS_PANEL=14 / CARD=10 / BUTTON=9 / FIELD=8 / SMALL=6 — تقوس ناعم في كل القوائم والأزرار والحقول والبطاقات) + أحجام الخطوط التصميمية (FONT_SMALL=9/TEXT=10/SUB=12/TITLE=15/BIG=18) + scale()/fs().

**الويجتس الجاهزة** (`client/widget/`):
- `ModernButton` — زر دائري hover سلس: `.accent()/.blue()/.colors(bg,hover,pressed).icon(Type).fontSize(n).iconThickness(f).cornerRadius(f).textColor(c)` (أحجام الخط تُحجّم داخلياً بـ fs).
- `ModernToggleButton` — مفتاح Pill مع label.
- `ModernEditBox` — حقل إدخال بعرض نص مقصوص (scissor) + تمرير يتبع المؤشر + نسخ/لصق: `.hint().maxLength(n).focusColor(c).onChange(runnable).setValue(s).value()` — يدعم كتابة العربية.
- `ColorSwatch` — خانة لون.
- `TeamCardButton` — بطاقة أفقية كبيرة (أيقونة بدائرة + عنوان + وصف) بأنميشنات hover كاملة (تكبير سلس + إطار accent + fill 20% + لمعان قطري متكرر) — استخدمها لأي بطاقة إجراء مستقبلية.
- `TeamCard` — بطاقة فريق قائمة الانضمام (كبسولة لون + مونوغرام دائري + شريط امتلاء + حبّة حالة + تلميح Join/Request عند التأشير مع رفع 2px وضل وحد بلون الفريق؛ الممتلئ/المقفول معتم) + `.draw(g,mx,my,pt,entryAlpha,barProgress)/.hovered()/.press()/.position()` — v1.6.8.
- `FilterChip` — رقاقة تصفية (All/Public/Private) بحالة اختيار سماوية: `preferredWidth(label,fontSize)` لحساب العرض قبل الإنشاء — v1.6.8.

**رسم الوجه**: `FaceRenderer.drawFace(g, uuid, name, x, y, size, fallbackColor)` مربع مؤطر بتقوس + `FaceRenderer.drawPresenceDot(g, right, bottom, online)` نقطة خضراء/رمادية. **لا ترسم الوجوه يدوياً بشيدر round_tex بنصف قطر = نصف الحجم أبداً** (قسمة UV على صفر → NaN → وجه مشوه، هذه كانت مشكلة "المجهر" — الحل نصف قطر أقل من النصف دائماً).

**كيف تبني شاشة جديدة (الوصفة القياسية)**:
1. كلاس يرث `EliteScreen` مع الحجم التصميمي: `super(Component.literal("Title"), DESIGN_W, DESIGN_H)`.
2. `layout()`: أنشئ الويجتس عبر addRenderableWidget (كل المواضع عبر panelX/panelY + ui(offset)).
3. `renderContent(g, mx, my, dt)`: النصوص/الرسومات الثابتة عبر ModernFont/ModernGraphics/Icons.
4. أفعال الشبكة عبر `PacketDistributor.sendToServer(TeamActionPayload...)` والرد بـ snapshot (أضف OPEN_X جديد في TeamDataPayload + ClientPayloadHandlers لو شاشة جديدة تفتح من السيرفر — الشاشات المحلية مثل Profile/Settings/ConfirmLeave تفتح محلياً بـ minecraft.setScreen بدون payload).
5. بيانات حية من `ClientTeamState` كل إطار + onDataUpdated() عند وصول snapshot.
6. القوائم الطويلة: رسم يدوي داخل enableScissor/disableScissor مع scrollOffset + mouseScrolled (انظر JoinTeamScreen وTeamChatScreen).
7. **ممنوع**: Button/EditBox/رسم فانيلا في شاشات المود أو graphics.drawCenteredString(this.font,...) — دائماً ModernFont.

**نقاط تقنية مهمة**:
- 1.21.1: DynamicTexture في `net.minecraft.client.renderer.texture`.
- Netty ByteBuf الخام لا يملك readUtf/readVarInt — دوال يدوية في TeamActionPayload.
- enableScissor يقص مستطيلاً فقط — الدائري/المائل عبر الشيدر/pose.
- وجوه السكن: من PlayerInfo.getSkin().texture() — منطقة الوجه (8,8)-(16,16) + القبعة (40,8)-(48,16) بترشيح NEAREST.
- أحداث NeoForge المؤكدة في 1.21.1: `PlayerEvent.PlayerLoggedInEvent/PlayerLoggedOutEvent`, `LivingEvent.LivingJumpEvent` (رُصد بالفحص على neoforge universal jar)، `net.neoforged.neoforge.event.tick.ServerTickEvent$Post` (حفظ دوري خفيف كل 6000 تيك)، `ServerStartedEvent/ServerStoppingEvent`.
- `FMLPaths.CONFIGDIR.get()` = مجلد config (config/EliteTeams/service_config.json).

---

## ⑤ المشاكل وحلولها

1. **مسار خاطئ لكلاس Tooltip**: الصحيح `net.minecraft.client.gui.components.Tooltip`.
2. **`player.server` غير موجود**: الصحيح `player.getServer().getPlayerList()`.
3. **فشل فك ترجمة Minecraft محلياً بسبب قلة الذاكرة**: كل البناء سحابياً على GitHub Actions (16GB هناك).
4. **خطأ مسار MenuProvider**: الصحيح `net.minecraft.world.MenuProvider`.
5. **خطأ Generics في ItemLore**: بناء القائمة بحلقة for مع `List<Component>` صراحة.
6. **درس مهم**: التحقق النهائي للملفات برمجياً وليس نصياً.
7. **القائمة القديمة (AbstractContainerMenu) لم تكن تفتح**: استبدلت بشاشة Screen خالصة عبر payload — لا حاجة لـ MenuType.
8. **حساسية الأحرف في Brigadier**: literal("EliteTeams") يعمل فقط عند الكتابة بالضبط.
9. **@a/@s/@p/@e في اقتراحات invite**: StringArgumentType.word() + suggest بأسماء المتصلين.
10. **إرسال payload من السيرفر**: عبر PacketDistributor.sendToPlayer.
11. **استيراد منسي عند إعادة كتابة ملف كامل**: قارن الاستيرادات القديمة بالجديدة.
12. **(v1.2.0) `net.minecraft.client.texture.DynamicTexture` غير موجود في 1.21.1**: المسار الصحيح `net.minecraft.client.renderer.texture.DynamicTexture` (تغير بعد 1.21.2).
13. **(v1.2.0) تعارض اسم Font**: java.awt.Font وnet.minecraft.client.gui.Font — استيراد AWT Font والكامل في موضعه النادر.
14. **(v1.2.0) UUID غير مستورد في ملف واحد يسبب أخطاء متسلسلة**: خطأ cannot find symbol في ملفات كثيرة غالباً سببه ملف تبعية واحد.
15. **(v1.2.0) ByteBuf الخام لا يملك readVarInt/readUtf**: دوال ترميز يدوية في TeamActionPayload.
16. **(v1.2.0) NativeImage.setPixelABGR غير موجودة**: الصحيح setPixelRGBA بنفس ترتيب ARGB.
17. **(v1.2.0) lambda تشير لمتغير قبل اكتمال تهيئته**: افصل التعريف عن onChange.
18. **(v1.2.0) استدعاء private من كلاس آخر**: رسالة مضللة "cannot be applied" — السبب private access.
19. **(v1.2.0) تسريب BufferBuilder عند دمج نص حديث مع fallback فانيلا**: افتح/أغلق الـ buffer lazily حول fallback.
20. **(v1.3.0) وجه السكن "تحت مجهر"**: السبب رسم النسيج بنصف قطر = نصف الحجم يجعل InnerRect منحلاً (نقطة واحدة) → قسمة UV صفر/صفر = NaN → أخذ عينات غير معرفة. الحل: مربع بنصف قطر تقوس أصغر من النصف (FaceRenderer) + إطار.
21. **(v1.3.0) خروج النص الطويل من مربع الكتابة**: الحل enableScissor داخل الحقل + تمرير أفقي يحافظ على رؤية المؤشر (ModernEditBox).
22. **(v1.3.0) NPE محتمل لو فشل تحميل الخط العربي**: كل مسارات التشكيل العربي محمية بـ `arabicFont == null` → fallback لخط اللعبة بدل الكراش.
23. **(v1.3.0) ترتيب RunSplitter**: يجب قراءة علم arabic() قبل next() لأن next() يجهز علم المقطع التالي — خطأ ترتيب كلاسيكي عند بناء المقاطع يدوياً (splitSegments تحفظ العلم قبل الاستدعاء).
24. **(v1.3.0) anon LinkedHashMap LRU**: استخدم override removeEldestEntry(Map.Entry<K,V>) مباشرة — لا حاجة لأنواع وسيطة.
25. **(v1.4.0) طبقة SDF تضيف 1.5 بكسل حول الشكل**: قصّ scissor بحساب ceil/floor داخلياً وإلا تخرج أطراف الشكل المائل (اللمعان) خارج الإطار حتى داخل scissor مستطيل.
26. **(v1.4.0) اتجاه V لنسيج السكن معكوس داخل شيدر round_tex**: يمرر FaceRenderer مدى V معكوساً (16/64 أعلى ← 8/64 أسفل) وإلا يظهر الوجه مقلوباً رأسياً — نفس آلية blit الفانيلا لا تنطبق على شيدرنا المشتق.
27. **(v1.4.0) فشل javac الصامت جزئياً**: عند وجود أخطاء AT وهمية يكتب javac بعض الكلاسات فقط — تحقق دائماً من عدد الكلاسات الناتج (71 كلاس لـ 39 ملفاً) وليس فقط رسالة النجاح.
28. **(v1.4.0) جرة vanilla المعاد تسميتها ليست جرة البناء**: النيوفورج يضيف patches تفتح أعضاء محميين (getGuiLeft/getGuiTop/getXSize/getYSize على AbstractContainerScreen)؛ للتحقق المحلي نرقّع نسخة محلية بالـ ASM (scripts/PatchMc.java) والنسخة المرقعة للتجميع فقط ولا تُشحن أبداً.
29. **(v1.4.0) عرض القيمة المجمدة يُقرأ كانزيار قيمة**: عداد الساعات المتجمد بين الـ snapshots كان يبدو "يترست" — العدادات الحية تعالج هذا بلا شبكة إضافية (elapsed = client now - snapshot time للمتصلين فقط).
30. **(v1.5.0) وجوه السكن برسم مخصص**: الشيدرات المشتقة (round_tex) تحتاج قلب اتجاه V وعلاج UV دقيق — الأسلم دائماً رسم الوجه بـ `graphics.blit` الفانيلا (نفس قائمة اللاعبين) — معتدل دائماً وبلا أي حسابات UV يدوية. شيدر round_tex لم يعد يستخدم للوجوه.
31. **(v1.5.0) القوائم المنسدلة**: (أ) كل قياسات القائمة المنسدلة يجب أن تُضرب بـ ModernTheme.scale() وإلا تتفاوت حدود النقر عن الرسم عند المقاييس غير 1. (ب) شاشة الأصل يجب أن تحجز mouseClicked/keyPressed أثناء فتح القائمة — لأن ترتيب توجيه النقر في فانيلا يعطي الأفضلية للويجتس الأقدم (المضافة أولاً) لا الأحدث، فالنقر يمر عبر القائمة إلى الصفوف خلفها.
32. **(v1.5.0) فقدان الإحصائيات عند الخروج من العالم**: لا تعتمد أبداً على أحداث الخروج/الإيقاف وحدها لحفظ البيانات التراكمية — (أ) اجعل الجلسات static Map مستقلة عن دورة حياة المدير (تسجل حتى لو سبق الدخول حدث بدء السيرفر)، (ب) اطوِ الجلسات داخل القيم المخزنة عند كل حفظ، (ج) احفظ بشكل متكرر (كل 30 ثانية) وعند كل فتح قائمة.
33. **(v1.5.0) جار الـ natives في سكربت الفحص المحلي**: find في مخزن gradle قد يلتقط lwjgl-*-natives-linux.jar بدل الجار الأصلي (ترتيب inode يتغير) — استبعد *natives* صراحة في compile_check.sh.
34. **(v1.5.0) تبديل الشاشة أثناء أنميشن**: لا تستدعِ setScreen داخل render — أجّله إلى tick() مع علم finished يمنع التكرار.
35. **(v1.5.1) ModernFont.draw() يرجع إحداثي النهاية المطلق** (وليس العرض النسبي): أي `x + returnedValue` أو `cursorX += draw(...)` يزحزح النص مرة إضافية بمقدار بداية السطر — كانت سبب رتبة/نصوص بعيدة جداً عن موضعها في الفقاعات والبطاقات والهيدر. الصحيح: `end = font.draw(...)` ثم الرسم عند `end + gap`.
36. **(v1.5.1) الأشكال شبه الشفافة المتراكبة تضاعف شفافيتها**: CARD_BG شبه شفاف (0x66) — أي شكلين بنفس اللون متراكبين يظهران كوصلة أغمق (كانت مشكلة ذيل الفقاعة القديم). ارسم الذيل/الملحق بلا أي تداخل مع الجسم الرئيسي (حافة لحافة).
37. **(v1.5.1) getGuiLeft/getGuiTop/getXSize/getYSize لا وجود لها في جرة الفانيلا المعاد تسميتها** (NeoForge يحقنها بpatches): لفحص javac المحلي يولّدها PatchMc بـ ASM داخل نسخة محلية (دوال ()I تقرأ left/top/imageWidth/imageHeight). الجار المُرقّع للتجميع المحلي فقط ولا يُشحن أبداً. كذلك: decompile لـ NeoForm يفشل محلياً (ذاكرة) — استخدم جرة rename من كاش neoformruntime مباشرة كـ classpath.
38. **(v1.6.0) ذيل الفقاعة كرأس سهم**: المثلث المتماثل الحاد (قاعدة متمركزة عمودياً + رأس بمنتصف الارتفاع نحو الوجه) يقرأ بصرياً كسهم/رأس حربة لا كذيل مراسل — المستخدم رفضه مرتين. الحل النهائي: إسفين غير متماثل (القاعدة منزاحة للأعلى: منتصف 6.5- فوق المركز حتى 2.5+ تحته) + الرأس منسدل تحت المركز (5.5+) + الحد السفلي مقعّر بطرح دائرة (bite) في نفس شيدر الاتحاد SDF: max(sdTriangle, -sdCircle) — لا يحتاج يونيفورمز جديدة، والنتيجة ذيل كلاسيكي مقوس بلا أي وصلة أو مضاعفة شفافية.
39. **(v1.6.0) تحقق رياضي قبل التشغيل**: أي معادلة SDF/هندسة رسم جديدة تُحاكى بايثون (نفس معادلات الشيدر حرفياً) وتُقاس نقاط غطائها رقمياً (امتداد الإسفين عند كل x، عمق التقعير مقابل الخط المستقيم) قبل تجميع الجافا — أسرع من إقلاع اللعبة ويكشف أخطاء الاتجاهات والعمق فوراً.
40. **(v1.6.1) قراءة VarInt/VarLong اليدوية تفحص الحد قبل بت الإنهاء**: قراءة `position >= 32` بعد القراءة مباشرة ترفض أي VarInt بحجم 5 بايت (قيم ≥ 2^28 مثل -1) بـ"VarInt too big" رغم صحة الترميز — فانيلا تفحص بت الإنهاء أولاً ثم الحد (35 للـ Int و70 للـ Long). أي قيمة سالبة عبر writeVarInt (مثل levelIndex=-1 لرسائل الأعضاء) كانت تقطع اتصال كل عميل يستقبلها.
41. **(v1.6.1) شيدر round_tex للوجوه — ثلاث قواعد**: (أ) مدى V يُمرر معكوساً (16/64 أعلى ← 8/64 أسفل) وإلا انقلب الوجه (بند 26). (ب) حساب t في الشيدر كان يقيس من InnerRect (مستطيل النواة داخل التقوس) بدل المربع الكامل فيترك هوامش حول الوجه — الصحيح: shapeMin/shapeMax = InnerRect ∓ Radius فيُقاس t من المربع الكامل ويملأ الوجه الإطار كاملاً بحواف مقصوصة بالتقوس. (ج) فلتر LINEAR لتكبير ناعم ثم إعادة NEAREST فوراً لنسيج السكن بعد الرسم حتى لا تتأثر قائمة اللاعبين وموديل اللاعب نفسه بالتنعيم.
42. **(v1.6.2) sqrt لقيمة سالبة في GLSL = ضباب شبحي على بعض الـ GPUs**: صيغة sdTriangle المنقولة (بتجميع vec2 min ثم sqrt(d.x+d.y)) تنتج مجال سالباً تحت الجذر في كل المنطقة بين الفقاعة والوجه (حوالي 6% من مساحة الكواد!) — بعض المشغلات ترجع 0 لا NaN فيصبح sd=0 فيظهر تعتيم نصف شفاف (سمجه "السهم/السواد" بين الخلفية والوجه). الحل: SDF مضلع محدب سليم رياضياً (داخل = أقصر مسافة عمودية لحد، خارج = مسافة لأقرب ضلع مقطعي، وجذر سالب مستحيل) + smin لاتحاد سلس.
43. **(v1.6.2) أي SDF جديد يُمحاكى بايثون قبل الشحن**: حاكِ كل معادلات الشيدر حرفياً وامسح الشبكة بحثاً عن NaN ومجالات سالبة تحت الجذر ومناطق تغطية شبحية خارج الشكل — خطأ "الضباب الشبحي" أعلاه كان سيُكشف فوراً بمسح الأربع زوايا.
44. **(v1.6.2) عكس اتجاه V ليس ثابتاً عبر إصدارات الشيدر**: شيدر round_tex يقيس t من المربع الكامل (منذ v1.6.1) فيربط أعلى الإطار بـ UVMin — فالمدى الطبيعي (8/64 أعلى) هو الصحيح الآن، وعكس الترتيب (الذي كان صحيحاً قبل v1.6.1) يقلب الوجه. عند أي تعديل على اتجاهات الشيدر أعد فحص وجه السكن فوراً.
45. **(v1.6.2) بلور الفانيلا = Screen.renderBlurredBackground(partialTick)** (موجود في 1.21.1 وقابل للاستدعاء من أي شاشة وريثة، ويحترم خيار Accessibility) — لا تصنع بلوراً مخصصاً أبداً؛ وفي الشاشات المكدسة (حوار فوق دردشة) نادِه بعد رسم الأم فتتلطف الأم خلف الحوار مثل قوائم الفانيلا الطبقية تماماً. الأيتمات ذات موديل كتلة ثلاثي (heavy core) لا تملك نسيج أيتم — ارسمها بـ GuiGraphics.renderItem داخل pose scale.
46. **(v1.6.3) أيتمات الدرج تخترق القوائم المكدسة فوقها**: GuiGraphics.renderItem يرسم عند z = 100 + blitOffset ويكتب في عمق الـ GUI (كتابة العمق مفعلة في 1.21.1) — أي تعتيم/لوحة تُرسم لاحقاً عند z=0 تفشل اختبار العمق فوق بكسلات الأيتم فيبقى الأيتم ساطعاً فوق القائمة (بلوره الفانيلا خلفه لكنه غير معتّم). الحل: كل طبقة الحوار المكدس (التعتيم + اللوحة + المحتوى + الويجتس) تُرسم داخل pose مرفوع z=200 (pushPose + translate(0,0,200) قبل التعتيم) — كل الرسومات (fill/blit/SDF/نصوص/أيتمات الطبقة نفسها) تمر بمصفوفة الـ pose فيرتفع z معها، والقائمة الأم تبقى عند z=0 وأيتماتها عند z=100 تحت الحوار. انطبق على تحذير الخروج وبروفايل العضو والصلاحيات والقائمة الرئيسية فوق الانفنتوري.
47. **(v1.6.4) شيدر الحدود القديم كان يملأ الشكل كاملاً عند نصف قطر صغير**: صيغة v = |length(max(0,dis)) - Radius| - StrokeRadius تجعل كل بكسل داخلي بقيمة v = Radius - half سالبة عندما Radius أصغر من نصف سماكة الحد (نصف قطر 0 أو سالب) → alpha = 1 في كل الداخل: الإطار "يملأ" المستطيل بلون الحد. لهذا بدا مربع كتابة الدردشة برتقالياً عند الضغط (STROKE_FOCUS برتقالي شبه شفاف غطى كامل المربع) وشريط التنقل بلون مغسول مثل outline. كذلك شيدر الملء عند نصف قطر 0 يعطي v=0 لكل الداخل → alpha غير معرّف (سلوك يعتمد على الـ driver). **الحل الجذري**: أُعيدت كتابة modern_round_fill وmodern_round_stroke بمعادلة SDF الدقيقة للمستطيل المقوس (q = abs(p)-spineHalf ثم sd = min(max(q.x,q.y),0)+length(max(q,0))-Radius، والحد = |sd|-StrokeRadius حلقة حول الحد الدقيق) — تعمل لأي نصف قطر بما فيه 0، وstrokeRoundRect أصبح يمرر spine الحد الخارجي (x+r,y+r,x+w-r,y+h-r) بدل spine الحد الداخلي، مع ربط نصف القطر بـ 0 (السالب مثل cornerRadius-0.5 كان يمر سالباً). محاكاة بايثون (scripts/shader_sim.py) أثبتت: القديم يملأ المركز عند r=0 والجديد لا يرسم إلا الحلقة.
47. *(تُضاف أي مشاكل جديدة هنا في المهام القادمة)*
48. **(v1.6.5) `TextColor.fromArgb` غير موجودة في 1.21.1**: نظام ألوان الشات قبل 1.21.2 هو RGB فقط — استخدم `TextColor.fromRgb(rgb & 0xFFFFFF)` (الفا غير مدعوم في مكونات الشات أصلاً).
49. **(v1.6.5) `PoseStack.rotate(Quaternionf)` غير موجودة في 1.21.1**: الاسم الصحيح في هذا الإصدار `mulPose(Quaternionf)` — أسماء مثل rotate/rotateXYZ ظهرت في 1.21.5+.
50. **(v1.6.5) فحص javac المحلي بدون جردل ممكن من كاش neoformruntime**: جارة rename_*_output.jar (الماينكرافت المُعاد تسميته) + neoforge-universal + loader (fml/Mod/FMLPaths) + bus (IEventBus) + mergetool-api (Dist!) + joml/netty/gson/slf4j/brigadier/authlib/logging/lwjgl-opengl، مع PatchMc (ASM) يضيف حقنات getGuiLeft/getGuiTop/getXSize/getYSize — انظر scripts/compile_check.sh وscripts/PatchMc.java.
51. **(v1.6.6) مواقع كلاسات صوت العميل تتغير بين 1.21.1 و1.21.2+**: `SimpleSoundInstance` في 1.21.1 هي `net.minecraft.client.resources.sounds.SimpleSoundInstance` (انتقلت إلى net.minecraft.client.sounds في 1.21.2+) — والـ SoundManager نفسه بقي net.minecraft.client.sounds. اكتب الاستيراد الصحيح للإصدار المستهدف. ~~مجلد scripts غير متتبع في git~~ — **صار متتبعاً منذ v1.6.7 (حُذف من .gitignore) فلم يعد يُفقد مع البيئات الجديدة**؛ jdk كامل يتوفر تلقائياً في ~/.gradle/jdks بعد أول تشغيل جردل، ومسارات كاش maven تحتاج glob بنجمتين (الإصدار ثم الهاش): `files-2.1/<group>/<artifact>/*/*/<jar>`.
52. **(v1.6.7) صوت نقر الفانيلا للأزرار المخصصة يُسكَت عبر override `playDownSound(SoundManager)` وليس عبر onClick**: في 1.21.1 يشغّل النقرَ `AbstractWidget.mouseClicked` نفسه (وليس Button.onPress كما قبل 1.20.2) — فالطريقة الصحيحة لإسكات زر مخصص (ModernButton/NavButton لا يرثان Button) هي منع playDownSound، والأزرار التي تشغّل نغمة خاصة تستدعي suppressVanillaClick والبقية تبقى كأنها الفانيلا. خلايا الرسم اليدوي (درج الأعضاء، خلايا المنتقيات) لا تصدر النقر أصلاً.
53. **(v1.6.7) جرّب الدفع المباشر أولاً دائماً قبل أي آلية بديلة**: بعض بيئات الـ AI تملك git كاملاً ويقدم المالك مفتاح GitHub فيدفع مباشرة (كل شيء ينتقل طبيعياً بما فيه الأصول الثنائية ogg). إن تعذر الدفع المباشر فقط: البدائل النصية (باتشات apply-patch + توليد الأصوات على الـ runner + autorelease عبر تغيير release_notes.md) — لكن حذار: النقل النصي المتقطع يترك حالة نصف منجزة على main (chunks بلا تطبيق) فيجب حينها force-push بالسورس الكامل لتنظيفها. وcommit البوت لا يشغّل workflows أخرى (منع recursion في GitHub) فالتحقق بالبناء داخل نفس الـ workflow.
54. **(v1.6.7) سقف أخطاء javac الافتراضي (100) يخفي أخطاء التصنيف العميقة**: حقل cardRadius كان مفقوداً من ChatTheme بينما TeamChatScreen يستخدمه في 5 مواضع — البناء السحابي فشل بخمسة cannot find symbol بينما الفحص المحلي القديم صفر أخطاء: مجمع التشخيصات انقطع عند 100 خطأ (كلها أخطاء استيرادات غائبة) قبل الوصول لأخطاء التصنيف في الشاشات الكبيرة. الحل: `-Xmaxerrs 10000` في فاحص SyntaxCheck + تصنيف المشاكل الحقيقية (عضو مفقود على فئة نقية لنا = خطأ قاتل) مقابل ضجيج الأعضاء الموروثة من أسلاف غائبة (فئات "متلوثة" وراثياً — تبقى للمراجعة بعلامة !). ودائماً: حقل يُستخدم عبر theme.X في الكود يجب التحقق من وجوده في تعريف ChatTheme/ChatThemes معاً — التوثيق في رأس ChatTheme كان يذكر cardRadius والكود لا يعرفه.

---

## ⑥ التحديثات

### v1.6.8 — المهمة السابعة عشرة (إعادة بناء قائمة JoinTeam بالكامل: دليل فرق بالبحث والتصفية)
- **الشاشة أعيد بناؤها من الصفر** (640×420 → 680×460): من قائمة صفوف بسيطة إلى دليل فرق كامل — هيدر يساري بعنوان + سطر إحصاءات حيّ (عدد الفرق + الأماكن المفتوحة عبر كل الفرق غير المقفلة) + زر Back أيقوني دائري بالزاوية.
- **حقل بحث فوري**: ModernEditBox جديد (hint "Search teams...") يفلتر الأسماء substring غير حساس للحالة — النص والتركيز ينجوان عبر تحديثات البيانات (onDataUpdated يحفظ isFocused ويعيده)، ولون التركيز سماوي (focusColor setter جديد في ModernEditBox — الإطار والمؤشر وقت التركيز، افتراضياً البرتقالي القديم).
- **رقائق تصفية All/Public/Private** (FilterChip جديد): بعدّادات حية من TEAMS، المختارة بتعبئة وحد سماوي، تغيير الفلتر يصفّر التمرير.
- **TeamCard جديد بدل TeamListEntry** (حُذف): بطاقة 64px بارتفاع — كبسولة لون الفريق يسار البطاقة + مونوغرام دائري بأول حرف الاسم (حلقة + حرف بلون الفريق فوق تعبئة 20%) + الاسم بلون الفريق مبتراً بـ «...» مع حفظ مساحة الحبّة والتلميح دائماً (لا اهتزاز عند الظهور) + **شريط امتلاء n/max** بلون الفريق يمتلئ بأنميشن دخول + العدد بجانبه (أحمر للممتلئ) + حبّة حالة (Public أخضر/Globe، Private رمادي/Lock، Full أحمر/Cross، Locked باهت/Lock).
- **تلميح Join/Request ينزلق** عند تأشير البطاقة المتاحة (سهم + نص سماوي للعام، سماوي ممزوج للخاص) والبطاقة **ترتفع 2px** بضل ناعم (fillShadow) وحد بلون فريقها وتعبئة تميل للونها — الممتلئة/المقفولة معتمة 50% بلا أنميشن.
- **ترتيب القائمة**: القابلة للانضمام أولاً ثم الأكثر أعضاء ثم أبجدياً (الممتلئة والمقفولة لآخر القائمة).
- **دخول متدرّج**: البطاقات تصعد وتظهر بتتابع 40ms/بطاقة (حد 360ms) + شريط الامتلاء يمتلئ بعد 180ms بأنميشن 380ms — مرة واحدة عند فتح الشاشة (entryTime يثبت فلا يعاد الإنفاق عند rebuild).
- **حالتا فراغ**: لا فرق → شارة ENTER + "No teams yet" + زر Create Team (برتقالي accent، يفتح شاشة الإنشاء، يختفي عند تعطيل allowTeamCreation ويظهر نص "Team creation is disabled") — لا نتائج بحث/فلتر → شارة SEARCH + "No teams match your filters" + زر Clear Filters.
- **Esc = Back** (يعود للقائمة الرئيسية مثل الزر، بدل إغلاق القائمة كلها) + **نغمة القوائم (UiSounds.playMenu) عند فتح الشاشة** مثل بقية القوائم + تذييل "Public teams join instantly - private teams need approval".
- **Icons.Type.SEARCH** (عدسة + مقبض) + شريط تمرير أعرض (5px).

### v1.6.7 — المهمة السادسة عشرة (أيتم الرتبة داخل القوسين + إسكات نقر الفانيلا + معاينة 10 أصوات + نظام ثيمات الدردشة)
- **أيتم الرتبة داخل الأقواس**: drawLabel/labelWidth في RankStyle يرسمان الأيتم بين اسم الرتبة والقوس الغالب — بطاقة العضو والفقاعة والبروفايلات وقائمة الصلاحيات كلها صارت `الاسم (الرتبة [الأيتم])` بدل الأيتم خارج القوسين، بفاصل صغير قبل القوس الغالب يتناسب مع حجم الخط (labelWidth يحسبه بدقة).
- **إسكات نقر الفانيلا على الأزرار ذات الصوت**: ModernButton/NavButton صار لهما `suppressVanillaClick()` — override لـ `playDownSound(SoundManager)` في 1.21.1 (الصوت يشغّله AbstractWidget.mouseClicked لا Button.onPress) — والأزرار التي تفتح قوائم بصوتها الخاص (Leave/Requests/Profile/Settings/Invite) تستدعيه فلا يتكدس النقر الفانيلا فوق النغمة؛ بقية الأزرار (إرسال، Back، Create...) يبقى نقر الفانيلا فيها كما هو. درج الأعضاء وبطاقاته المرسومة يدوياً لا تصدر نقر فانيلا أصلاً.
- **عشرة مؤثرات معاينة في البروفايل الشخصي (مؤقت — للحذف بعد اختيار الأفضل)**: قسم "UI Sound Preview (experimental)" بشبكة 5×2: الخلية 1 هي نغمة ui_menu الحالية، و2-10 تسعة أصوات مولّدة برمجياً (Soft Pop فقاعة ناعمة، Wood Tap طرقتان خشبيتان، Bubble طقطقتان صاعدتان، Bell جرس برنين طويل، Descend نغمة هابطة مرآة الحالية، Arpeggio ثلاث نوتات صاعدة، Tick نقرة دقيقة، Glass Ping رنة زجاج، Swipe مرور هوائي) — النقر يشغل الصوت (بلا نقر فانيلا — خلايا مرسومة يدوياً) مع مؤشر إيكولايزر متحرك صغير أثناء التشغيل (900ms). التوليد: scripts/make_ui_sounds.py (numpy بذرة ثابتة + ffmpeg vorbis، ذروة 0.31 كعائلة ui_menu). التسجيل: UI_PREVIEW_SOUNDS (تسعة SoundEvents في EliteTeams) + مدخلات sounds.json (ui_s01..ui_s09) + ملفات ogg العشرة مضمّنة مباشرة في المستودع (تنتقل مع الدفع المباشر لـ git كأي ملف)، وإعادة توليدها على الـ Actions موجودة فقط في سيرفس apply-patch كاحتياط لبيئات النصوص.
- **نظام ثيمات شاشة الدردشة (في البروفايل الشخصي، تجريبي — والرابع هو الثيم الحالي)**: قسم "Chat Theme (experimental)" بأربعة خلايا معاينة مصغّرة (لوحة مصغرة بلون الثيم + شريط اللاعبين + فقاعتان + خط الأكستنت) مرتبة: الثلاثة الجديدة ثم الحالي. النقر يحفظ config/EliteTeams/client_theme.json (ClientThemeStore) ويُطبق فور العودة للدردشة (الشاشة تُعاد بناؤها وتقرأ ChatThemes.current()). **الثيمات**: Modern (كل القيم الحالية حرفياً)، Aurora (نيلي زجاجي: بانل 0xF215182E تقوس 20، أكستنت أزرق-بنفسجي 0xFF8FA3FF، هالة stroke حول فقاعاتك، خط أكستنت 46px تحت الهيدر)، Carbon (شبه أسود حاد تقوس 3: أكستنت نيون أخضر 0xFF4ADE80، خط أكستنت بعرض الهيدر كاملاً، سكرول بأخضر شفاف)، Royal (بني إسبريسو 0xF2241E16 وذهب 0xFFE9C46A، نصوص كريمية 0xFFF5F1E6، هالة ذهبية حول فقاعاتك). التطبيق يشمل: لوحة الشاشة (overridable panelBackground/panelStrokeColor/panelCornerRadius في EliteScreen)، خلفيتي القسمين وشريط التنقل، بطاقات الأعضاء، الفقاعات (لون ونصف قطر وهالة الوارد)، مربع الكتابة (خلفية/إطار كتابة-سكون/تقوس + مؤشر الكتابة بلون الثيم)، أزرار Leave/Requests/Send/التنقل، الدرج، لوحة اقتراح الأوامر، شريط الرد، أسطر التمرير — ألوان محتوى الرسائل (كلمات النظام/لوحة Top/قيم States) تبقى دلالية كما هي.
- **آليات النشر**: (1) **الدفع المباشر هو الأصل** — بيئة الـ AI تدفع بـ git مصادَقاً بمفتاح يقدمه المالك (جرّبه أولاً دائماً؛ إن نجح فلا حاجة لأي آلية بديلة). (2) `autorelease.yml` احتياط مريح: دفع تغيير release_notes.md على main يبني ويقرأ mod_version من gradle.properties وينشئ Release بالوسم v<version> (جار + سورس zip + تشانجلوج) — نفس مخرجات release.yml القديم الذي بقي يعمل بدفع الوسوم. (3) `apply-patch.yml` احتياط لبيئات النصوص فقط: دفع ملف patch تحت patches/ يجعل الـ workflow يطبّقه ويعيد توليد أصوات ogg ويلتزم بcommit واحد ثم يبني كتحقق.
- **scripts/ صارت متتبعة في git** (حذف سطرها من .gitignore): حل نهائي لمشكلة فقدان مجلد السكربتات مع كل بيئة جديدة (البند 51) — الآن make_ui_sounds.py وSyntaxCheck.java وكل سكربت مستقبلي داخل المستودع.
- **فحص محلي جديد بدون classpath**: scripts/SyntaxCheck.java — javac (مترجم النظام عبر واجهة API بلا أمر CLI — ديبيان تشحن JRE فقط لكن وحدة jdk.compiler موجودة) يجمع كل السورس بلا ماينكرافت ويرفع سقف الأخطاء إلى 10000 (الافتراضي 100 كان يبتلع أخطاء التصنيف العميقة في الشاشات الكبيرة فخفى خطأ cardRadius حتى فشل بناء Actions) ثم يصنف: **مشاكل حقيقية** (صياغة/تكرار/أنواع وعدد وسائط بين كلاساتنا + عضو مفقود على مستقبل من فئاتنا النقية — مثل theme.cardRadius) تفشل الفحص بكود خروج 1، و**ضجيج المكتبات الغائبة** للمراجعة (السطر المميّز ! يعني مستقبلاً من ويدجت لنا يرث أساساً غائباً فيستحق نظرة). الفئات "المتلوثة" (سلسلة وراثتها تلمس نوعاً خارجياً غائباً) تُحسب تلقائياً من تحليل extends/implements المتعدي.
- **النشر**: محاولة الجلسة الأولى عبر دفع MCP النصي فشلت في منتصف الطريق (2 من 4 chunks عالقة على main بلا سورس وبلا Release — حُذفت لاحقاً)، ثم أعادت بيئة جديدة التنفيذ كاملاً بدفعة git واحدة مصادَقة بمفتاح المالك: force-push لـ main — لكن بناء Actions فشل بخمسة أخطاء لأن حقل cardRadius كان مفقوداً من كلاس الثيم (البند 54) فجاء إصلاح تالٍ بإضافة الحقل وقيمه للثيمات الأربعة (Modern 10 كما كان، Aurora 14، Carbon 3، Royal 9) مع تطوير فاحص SyntaxCheck، ثم دفع وسم v1.6.7 لإطلاق Release عبر release.yml (جار + سورس zip + تشانجلوج). فحص محلي قبل الدفع: SyntaxCheck المطوّر (صفر مشاكل حقيقية) + تحقق ffprobe لملفات ogg العشرة (vorbis مونو سليمة) + تأكيد تتبع git للملفات الثنائية.
- **دروس جديدة**: القسم ⑤ البنود 52-54.

### v1.6.6 — المهمة الخامسة عشرة (أيتمات الرتب + صوت الواجهة)
- **أيتمات الرتب**: كل رتبة صار لها أيتم ماينكرافت حقيقي يُرسم بعد اسم الرتبة مباشرة (خارج الأقواس وبلا أقواس حوله) بحجم خط الرتبة نفسه، في كل مكان يظهر فيه اسم الرتبة: بطاقات قسم اللاعبين، فقاعات الدردشة (عرض الفقاعة يحسب الأيتم أيضاً)، بروفايل العضو (الرتبة تحت الاسم + سطر Rank في بطاقة الإحصائيات)، البروفايل الشخصي، قائمة الصلاحيات (سطر الرتبة + درج الرتب). التعيين: Owner بنذر ستار، Co-Owner بنذر رايت إنكت، Admin بـ Wind Charge، Elite بدايموند، Mekanism بأيرون إنكت، خبير الطاقة برديستون داست، خبير هندسي بخريطة، محترف البناء ببلوك أوك بلانكس (نسيج الوجه المسطح للبلوك — أيتم مسطح دائماً بلا فروق عمق)، سيد القتال بميس. المستكشف وMember بلا أيتم. كل الأيتمات ترسم كعفارج مسطحة 16×16 عبر RankStyle.drawIcon (ItemIcons.draw بفلتر LINEAR) وليس renderItem — لأن renderItem يكتب عمق z=100 فتخترق أيتماتُ الفقاعات لوحة درج الأعضاء المرسومة فوقها بـ z=0 (الدرس 46).
- **مفتاح "Show rank item"** في قائمة تعديل صلاحيات العضو (تحت سطر الرتبة وفوق السويتشات الست): يفعل/يعطل أيتم الرتبة لهذا العضو تحديداً — يرسل ACTION_SET_RANK_ICON (b1 = القيمة) والسيرفر يطبق via MemberRole.withIcon مع نفس حراس setPerms (المالك و الكو-أونر وفوق رتبة الهدف)، حالة للمستخدم فقط ("X shows/hides the rank item.") وبث snapshot للجميع. مفعّل افتراضياً في كل الرتب (MemberRole.of/fromMask يضبط icon=true، و JSON القديم بلا مفتاح icon يقرأ true)، وتغيير الرتبة يعيده مفعلاً (المفتاح في العميل يُضبط صامتاً في selectRank مثل سويتشات الصلاحيات). معاينة حية للأيتم بجانب نص المفتاح تتعتّم عند التعطيل.
- **صوت الواجهة الجديد (تجريبي — قد يُحذف)**: نغمة chime لطيفة من نوتتين صاعدتين (E5→A5) مولّدة برمجياً (scripts/make_ui_sound.py → ffmpeg vorbis، 44.1kHz مونو 0.55s بذروة 0.34). الملف: assets/eliteteams/sounds/ui_menu.ogg + sounds.json، والتسجيل: DeferredRegister<SoundEvent> في EliteTeams (UI_MENU_SOUND "ui_menu"). التشغيل: **UiSounds.playMenu()** عند فتح قائمة الصلاحيات/البروفايل الشخصي/invite/Settings/requests/بروفايل العضو (كل نقاط الفتح في TeamChatScreen: أزرار التنقل + درج العضو)، و **UiSounds.playWarning()** بنفس النغمة بـ pitch 0.85 عند ظهور تحذير الخروج. **للحذف مستقبلاً**: احذف كلاس UiSounds + استدعاءاته السبعة في TeamChatScreen + كتلة التسجيل في EliteTeams + sounds.json + ملف الـ ogg — لا شيء آخر.
- **النشر**: commit واحد + وسم v1.6.6 على GitHub Actions. فحص محلي عبر scripts/compile_check.sh + scripts/PatchMc.java (أعيد بناؤهما بعد فقدان مجلد scripts من البيئة — نفس آلية البند 50 مع jdk gradle المتوفر تلقائياً في ~/.gradle/jdks وجرة rename من كاش neoformruntime).
- **دروس جديدة**: القسم ⑤ البند 51.

### v1.6.5 — المهمة الرابعة عشرة (نظام الرتب + أمر States + عداد الموت + بادئة ✦Elite + منتقي الإطارات)
- **نظام الرتب كاملاً**: TeamRank (11 رتبة بألوانها وقوتها وافتراضيات صلاحياتها) + MemberRole (رتبة + قناع 6 صلاحيات: منع الرسائل/طرد/ميوت/إعدادات/قبول/دعوة) محفوظة في teams.json داخل "roles" — القائمة تعاد لافتراضات الرتبة الجديدة عند تغييرها (قناع كامل من العميل عبر ACTION_SET_PERMS، والرتبة ACTION_SET_RANK). فتح قائمة الصلاحيات: المالك و Co-Owner فقط (الكو-أونر لا يمنح رتبته أو أعلى ولا يعدل من يساويه أو أعلى)، والطرد/الميوت يحتاجان صلاحية العضو نفسه + رتبة أعلى من الهدف (المالك فوق الجميع)، والقبول/الإعدادات/الدعوات تفتح مساراتها في الواجهة والأوامر للسماح لهم.
- **قائمة الصلاحيات الجديدة (MemberPermissionsScreen 380×360)**: سطر الرتبة يفتح درج رتب (كل رتبة بلونها + شرح رمادي، Owner للعرض فقط، Co-Owner معطلة لغير المالك، المختومة حالياً مميزة بخلفية) + 6 سويتشات Pill تحت الرتبة (أولها منع الرسائل) تعكس قناع العضو وتُرسل فوراً عند التبديل، وإنعاش لحظي عند تغيير الرتبة (setValue الصامت في ModernToggleButton) — رسالة حالة للمستخدم فقط (X is now Rank / Permissions saved).
- **عرض الرتب**: بطاقة العضو في قسم اللاعبين والفقاعات في الدردشة تعرضان الرتبة بين قوسين بلونها (RankStyle.drawLabel يبدّل حرفين لونين لـ Master Builder)، وإطار صورة العضو في القسم وبروفايل العضو يلوّنان بلون الرتبة، وترتيب الأعضاء في snapshot بترتيب قوة الرتبة (المالك أولاً ثم الكو-أونر...) مع ثبات ترتيب الدخول لكل المتساويين. رسائل الدردشة تخزن رتبة المرسل وقت الإرسال (rank في teams_messages.json والرسائل القديمة تُشتق من علم owner).
- **أمر /States أو States في دردشة الفريق**: لوحة نظام من 5 أسطر (العنوان Team سماوي + States ذهبي، ثم Name بنيذر ستار وقيمة بلون الفريق، Type بعين الإندر (Private برتقالي/Public أخضر)، Members برأس لاعب حقيقي (renderItem)، PVP بسيف دايموند (Enabled أخضر/Disabled أحمر)) — أيقونة بحجم الخط قبل كل سطر والنص يبدأ بعد حجز مكانها (iconPad في التخطيط) + الأمر في لوحة اقتراح /.
- **عداد الموت الدائم**: PlayerStatsManager Entry أصبح (name, playtimeMillis, jumps, deaths) مع حدث LivingDeathEvent للسيرفر فقط، ويُحفظ في player_stats.json ضمن دورة الحفظ الموجودة — لا يُترست أبداً (تتبع اللاعب بـ uuid مستقل عن الفرق) ويظهر في بروفايل العضو تحت القفزات (MemberEntry يحمل deaths عبر VarLong).
- **بادئة الإشعارات الجديدة ✦Elite**: بدل [EliteTeams] الذهبية — "✦Elite " سمائي + "<" أبيض + اسم الفريق بلونه (TextColor.fromRgb) + ">" أبيض + النص، وتُستخدم مع اللاعب بلا فريق كـ "✦Elite < نص" ببساطة. شملت كل مسارات الشات (info/invite/join/leave/created/kicked/muted/نقل الملكية/إنجاز المستوى) ورسالة الدعوة القابلة للنقر.
- **إطارات الأفاتار**: حُذفت صورة member_frame.png وعاد الإطار outline في بطاقات الأعضاء — FaceRenderer.drawFramedFace الجديد يرسم وجه السكن (نفس آلية drawFace بحواف مقصوصة) داخل تصميم من 10 (FrameStyles: Classic/Bold/Double Line/Corner Brackets/Royal/Soft Glow/Side Ticks/Framed Mat/Dashed/Diamond Pin — طبقتان: drawBase تحت الوجه للأطواق والأطباق وdrawFrame فوقه للحدود) بلون رتبة العضو. منتقي تجريبي في بروفايل شخصي (شبكة 5×2 بمعاينة حية بوجهك ولون رتبتك، المختار بإطار ذهبي) يُطبق فوراً على القسم ويُحفظ محلياً (config/EliteTeams/client_frame.json عبر ClientFrameStore) — خيار مؤقت لحين تثبيت تصميم واحد.
- **مربع الكتابة**: أيتم الورقة انزاح لليسار (6px من الحد بدل 10) وكبر قليلاً (1.15× الخط) والنص التلميحي تحرك معه بنفس الفراغ — والمكتوم يرى "You are muted..." بينما الممنوع بالصلاحيات يرى "You cannot send messages...".
- **النشر**: فحص محلي عبر scripts/compile_check.sh (javac من كاش neoformruntime مع PatchMc للحقنات — البند 50) ثم commit + وسم v1.6.5 على GitHub Actions.
- **دروس جديدة**: القسم ⑤ البنود 48-50.

### v1.6.4 — المهمة الثالثة عشرة (ملاحظات المستخدم على v1.6.3 — تصميم مربع الكتابة + إطارات بروفايل الأعضاء + تلوين النظام + لوحة Top)
- **إصلاح جذري: الحدود كانت تملأ الأشكال (سبب "الخلفية البرتقالية")**: شيدر modern_round_stroke القديم يملأ مستطيلاً كاملاً بلون الإطار عندما نصف القطر ≤ نصف سماكته (نصف قطر 0 أو سالب) — مربع الكتابة (cornerRadius-0.5 = سالب) كان يُملأ بالبرتقالي الشفاف عند التركيز (شكله المستخدم كأن الخلفية صارت برتقالية)، وشريط التنقل كان يُغسل بلون STROKE (وصفه المستخدم "اللون مثل outline"). أُعيدت كتابة شيدري modern_round_fill وmodern_round_stroke بمعادلة SDF الدقيقة للمستطيل المقوس (تعمل لأي نصف قطر بما فيه الزوايا الحادة، والداخل دائماً opaque صحيح) وstrokeRoundRect يمرر spine الحد الخارجي ويربط نصف القطر السالب بصفر (البند 47 — تحقق بمحاكاة بايثون).
- **مربع كتابة الرسائل بتصميمه الحقيقي**: خلفية سوداء فاتحة فيها بياض (MESSAGE_INPUT_BG) ثابتة، والإطار برتقالي (ACCENT) فقط أثناء الكتابة الفعلية (مركّز + نص موجود) ورصاصي (TEXT_HINT) وقت الراحة — يرجع رصاصياً فور إرسال الرسالة لأن المربع يفرغ (chatStyle جديد في ModernEditBox مطبق على مربع الدردشة وحده دون بقية الحقول).
- **صور بروفايل الأعضاء في قائمة اللاعبين بصورة الإطار المرفقة**: excessive_unobtained.png (26×26 بزوايا شفافة) صارت textures/gui/member_frame.png — تُرسم بحجم البطاقة ثم وجه السكن فوقها داخل نافذتها (inset 4/26 لكل جهة) بحيث تبقى حدود الصورة ظاهرة، والبديل حرف الاسم وقت غياب السكن (FaceRenderer.drawFramedFace) — الإطار المقوس القديم الملون بالرتبة حُذف من بطاقات الأعضاء.
- **شريط التنقل بخلفية تذييل ظاهرة**: NAVBAR_BG (أزرار-رمادي أغمق قليلاً من SIDEBAR_BG) بدل PANEL_BG الذي كان يذوب في اللوحة فلا يُرى إلا الخط.
- **تلوين رسائل النظام**: كلمة online أخضر/kicked أحمر/left رمادي/joined سمائي في رسائل النظام فقط (drawSystemTextLine ترسم كلمة كلمة) — رسائل الأعضاء العادية لا تُلوَّن أبداً.
- **لوحة Top عمودية ملوّنة**: العنوان "Top Message Ranking:" (Top وMessage سمائي وRanking ذهبي بحرف كبير)، كل عضو في سطر مستقل `N. الاسم (X msgs)`، اسم الأول أحمر والثاني برتقالي محمر والثالث بنفسجي والرابع+ رمادي، ولوحة الترتيب تتجاوز حد 13 سطراً للفقاعات (128) — تغيير سيرفر (showTopRanking بفواصل أسطر) + عميل (تحليل الأسطر وتلوينها).
- **لوحة اقتراح أوامر الدردشة**: كتابة "/" في مربع الكتابة (بدون إرسال) تعرض أوامر الدردشة في لوحة شفافة بحد رفيع فوق المربع (فوق شريط الرد أيضاً إن كان مفتوحاً)، كل أمر بشرح رمادي بجانبه، والضغط عليه يكتبه كاملاً في المربع بسرعة مع بقاء التركيز (CHAT_COMMANDS حالياً /Top مع شرحه).
- **النشر**: commit واحد فوق main بترقية mod_version إلى 1.6.4 + release_notes.md وPROJECT_STATUS.md، ثم push للوسم v1.6.4 → Release عبر Actions (جار + سورس.zip + تشانجلوج). فحص محلي عبر scripts/compile_check.sh + scripts/analyze_errors.py (javac بالـ JDK الذي وفرّه Gradle تلقائياً — فحص صياغة وترابط داخلي فقط لأن تفكيك ماينكرافت يفشل محلياً بالذاكرة).
- **دروس جديدة**: القسم ⑤ البند 47.
 — المهمة الثانية عشرة (ملاحظات المستخدم على v1.6.2 — قوائم بلا إطار + إصلاح اختراق الأيتمات + أمر Top + تنظيف الهيدر)
- **قوائم بلا إطار**: تحذير الخروج وبروفايل العضو وقائمة تعديل صلاحيات العضو حذفت outline والضل معاً — لوحة PANEL_BG مقوسة عارية تطفو فوق الدردشة المبلورة خلفها بلا أي إطار (حذفت نداءات ModernGraphics.fillShadow منها الثلاثة).
- **إصلاح جوهري: أيتمات الدرج تخترق القوائم فوقها**: أيتمات درج الأعضاء (كتاب/heavy core/barrier/ender pearl) كانت تبقى ظاهرة فوق قائمة بروفايل العضو وأخواتها لأن renderItem يرسم عند z=100 بكتابة عمق، والتعتيم واللوحة عند z=0 تفشل فوقه في اختبار العمق (البند 46). الحل: طبقة كل حوار مكدس تُرسم داخل pose بـ z=200 — شمل تحذير الخروج وبروفايل العضو والصلاحيات والقائمة الرئيسية فوق الانفنتوري (أيتمات الانفنتوري نفسها كانت تعبر التعتيم أيضاً).
- **مربع كتابة الرسائل**: هو الحقل الوحيد بزوايا حادة (cornerRadius=0 عبر setter جديد في ModernEditBox) + أيتم ورقة (ItemIcons.PAPER) قبل جمله "Type a message..." الشفافة بحجم الخط نفسه (hintItem جديد — يظهر فقط مع التلميح وليس أثناء الكتابة، ويختفي عند الميوت).
- **شريط الرد الديناميكي**: عرضه يتماشى مع طول الجملة (أيتم ريشة + Replying to + أول 5 كلمات + منطقة X) بحد أقصى عرض مربع الكتابة — الجملة القصيرة شريط قصير.
- **أزرار Close**: نزلت قليلاً نحو حافة اللوحة السفلية (-24/-22 → -16) وأيقونتها أيتم الباب الخشبي (ItemIcons.OAK_DOOR عبر itemIcon جديد في ModernButton يرسم عفريج عفاريت بحجم الخط مع فلتر LINEAR) — في بروفايل العضو وقائمة الصلاحيات (كل أزرار Close).
- **أمر Top في دردشة الفريق**: Top أو /Top بأي حالة أحرف → TeamActions.chat يعترضها قبل إرسال النص ويبث رسالة نظام للفريق كله بترتيب الأعضاء حسب عداد رسائلهم في الفريق (showTopRanking — ترتيب تنازلي، تُخزن في سجل المحادثة كأي رسالة نظام).
- **هيدر الدردشة نُظّف**: اسم الفريق وحده في الزاوية العليا — حُذفت أيقونة النوع ونص Public/Private والعداد المكرر "n/max members" بحروف صغيرة؛ بقي عنوان القسم MEMBERS n/max (والعداد الوحيد) وTEAM CHAT.
- **شريط تنقل قسم الأعضاء**: شريط محدد بزوايا حادة لاصق بحدود اللوحة اليسرى (حدّه الأيسر يكمل حد اللوحة تماماً: strokeRoundRect عند panelX+1 بسماكة 1.5 نفسها) ولاصق بخط الفاصل بين القسمين (حدّه الأيمن هو الخط الفاصل نفسه عند separatorX بسماكة 1.5 — الخط الرأسي نفسه صار 1.5 ليتطابق) والأزرار الثلاثة تملؤه بالتساوي.
- **الأزرار المعطلة بلا إطار أبيض**: NavButton المعطل وصفوف الدرج المعطلة وبطاقة CreateTeam المعطلة حذفت strokeRoundRect الأبيض (STROKE) — تعتيم فقط.
- **النشر**: commit واحد فوق main بترقية mod_version إلى 1.6.3 + release_notes.md وPROJECT_STATUS.md، ثم push للوسم v1.6.3 → Release عبر Actions (جار + سورس.zip + تشانجلوج). البناء المحلي عبر scripts/compile_check.sh (javac ضد جرة الفانيلا المعاد تسميتها المرقعة بـ PatchMc — الـ decompile المحلي يفشل بالذاكرة دائماً هنا).
- **دروس جديدة**: القسم ⑤ البند 46.
### v1.6.2 — المهمة الحادية عشرة (ملاحظات المستخدم على v1.6.1 — عكس جهات الرسائل + إعادة تصميم الذيل + تمرير سلس + بلور + ضلال)
- **عكس جهات الرسائل**: رسائل المرسل نفسه أصبحت يميناً (وجهه بأقصى اليمين) وكل ما يصله (أعضاء + رسائل النظام) يساراً — تبديل صرف بلا إضافات. سهم الرد بقي في الزاوية الختامية (أسفل يمين فقاعات الوارد) وفراغ النص الخاص به محسوب على الجهة الصحيحة.
- **إعادة تصميم الذيل جذرياً + إصلاح الضباب الشبحي (السبب الجذري لملاحظة "السهم أصبح أسوأ")**: صيغة sdTriangle القديمة كانت ترجع sqrt لقيمة سالبة في كل منطقة الفراغ بين الفقاعة والوجه — بعض الـ GPUs ترجع 0 فيظهر مستطيل تعتيم نصف شفاف بين الخلفية والوجه يُقرأ كسهم/سواد. أُعيد كتابة شيدر modern_bubble_fill بـ SDF مضلع محدب سليم رياضياً (بلا جذر سالب إطلاقاً — محاكاة بايثون أثبتت صفر NaN وصفر تغطية شبحية) + ذيل كلاسيكي نحيف: إسفين غير متماثل قاعدته أعلى المنتصف، حافة سفلية مقعّرة (قضمة دائرة)، رأس مدوّر بالكامل (دائرة رأس تمر بنقطة الرأس)، واتحاد smin سلس مع جسم الفقاعة — قطعة واحدة متصلة بلا وصلة ولا مضاعفة شفافية ولا أي حدّ حاد.
- **الوجه المقلوب أُصلح**: معادلة V في FaceRenderer تُمرر الآن بالترتيب الطبيعي (8/64 أعلى ← 16/64 أسفل) لأن شيدر round_tex المعاد كتابته في v1.6.1 يربط أعلى الإطار بـ UVMin (البند 44).
- **تمرير سلس لكل الدردشة**: العجلة تحرك هدفاً (chatTargetScroll) والمنظور ينزلق نحوه بانزلاق مريح كل إطار (Mth.lerp) — ينطبق أيضاً على الرسائل الجديدة (متابعة الأسفل تنزلق لا تقفز)، القفز لرسالة الرد (انزلاق + وميض التمييز)، قائمة الأعضاء، مع snap أول إطار عند فتح الشاشة (لا أنميشن افتتاح مزعج).
- **بلور الفانيلا خلف كل قائمة**: EliteScreen ينادي renderBlurredBackground (بلور قائمة الإيقاف الفانيلا نفسها، يحترم خيار Accessibility) قبل التعتيم — لكل القوائم، والقوائم المكدسة (تحذير الخروج، بروفايل العضو، الصلاحيات، القائمة الرئيسية فوق الانفنتوري) تضيف طبقة بلور على الشاشة الأم خلفها مثل قوائم الفانيلا الطبقية.
- **ضل ناعم بدل الـ outline في تحذير الخروج وبروفايل العضو (و الصلاحيات للاتساق)**: ModernGraphics.fillShadow — 5 طبقات مقوسة شبه شفافة تتوسع خارجياً وتتلاشى (الذروة 35% عند حافة اللوحة) بانزياح طفيف للأسفل — بلا أي حد صلب.
- **شريط تنقل داخل قسم محدد**: أزرار Profile / Settings / Invite أصبحت داخل حاوية صغيرة (PANEL_BG + حد STROKE) أسفل قسم الأعضاء — شكل شريط تنقل حقيقي، والأزرار منزاحة بحشوة 5 من كل جهة.
- **اسم العضو في البطاقة انزل قليلاً** (خط الأساس +2.5) ليحاذي منتصف الوجه بصرياً بدل الالتصاق بأعلاه.
- **شريط الرد أعيد تصميمه**: عرضه = عرض مربع الكتابة بالضبط + أيتم ريشة بحجم الخط نفسه (بفلتر LINEAR لأنه رسم أصغر من 16px) + `Replying to "الاسم"` ثم أول 5 كلمات من نص الرسالة بين قوسين (مع "..." فقط لو النص أطول من 5 كلمات) + قص scissor للنص الطويل + زر X كما كان.
- **أيقونات الدرج أصبحت أيتمات ماينكرافت حقيقية**: كتاب لبروفايل، heavy core لتعديل الصلاحيات، barrier للطرد، ender pearl للميوت — عبر ItemIcons.drawItem (GuiGraphics.renderItem داخل pose scale) لأن heavy core موديل كتلة ثلاثي بلا نسيج مسطح، والبقية أيتمات مرسومة بأسلوب الجرد الحقيقي.
- **النشر**: commit واحد فوق main بترقية mod_version إلى 1.6.2 + تحديث release_notes.md وPROJECT_STATUS.md، ثم push للوسم v1.6.2 → Release v1.6.2 عبر Actions (جار + سورس.zip + تشانجلوج) بعد أن أخضرّ build.yml.
- **دروس جديدة**: القسم ⑤ البنود 42-45.

### v1.6.1 — المهمة العاشرة (إصلاح كراش رسائل المجموعة + تكبير وجوه السكن لملء الإطار)
- **كراش إرسال رسالة في دردشة المجموعة (قطع اتصال المستقبِلين)**: السبب الجذري — readVarInt اليدوية في TeamActionPayload تفحص حد الحجم قبل بت الإنهاء فترفض أي VarInt بحجم 5 بايت (ترميز سليم بمعيار فانيلا). رسائل الأعضاء تُبث بـ levelIndex=-1 (علامة "بلا مستوى") → writeVarInt يكتبها 5 بايت → فك ترميم eliteteams:team_chat يرمي "VarInt too big" → انقطاع كل عضو متصل يستقبل الرسالة (المرسل نفسه وبقية الفريق) — ونفس العطب كان سيضرب فتح أي شاشة بعد ذلك لأن سجل الرسائل في snapshot الـ TeamDataPayload يحمل levelIndex نفسه. الإصلاح: readVarInt/readVarLong بترتيب فانيلا (بت الإنهاء أولاً، الحد 35/70) — القيم السالبة والـ VarLong بحجم 10 بايت تُقرأ سليمة الآن أيضاً.
- **وجه السكن يملأ الإطار كاملاً**: لا مزيد من الانزياح للداخل (inset) — الوجه وطبقة القبعة يُرسمان من الحافة للحافة عبر شيدر round_tex الذي يقص كل بكسل خارج الشكل المقوس: لا فراغات بين الوجه والإطار، ولا خروج لأي زاوية (مخفية تماماً بقص التقوس)، مع تكبير ناعم (فلتر LINEAR أثناء الرسم ثم إعادة NEAREST لنسيج السكن فوراً حتى لا تتأثر بقيّة اللعبة). عدّل حساب t في modern_round_tex.fsh ليقيس من المربع الكامل (InnerRect ∓ Radius) بدل مستطيل النواة. البديل عند غياب السكن (حرف الاسم الأول) يملأ الإطار بنفس التقوس. ينطبق على كل مواضع الوجوه: فقاعات الدردشة، قائمة الأعضاء، البروفايلات، شاشة الدعوات.
- **النشر**: commit واحد فوق main بترقية mod_version إلى 1.6.1 + تحديث release_notes.md، ثم push للوسم v1.6.1 → Release v1.6.1 عبر Actions (جار + سورس.zip + تشانجلوج) بعد أن أخضرّ build.yml للـ main أولاً.
- **دروس جديدة**: القسم ⑤ البنود 40-41.

### v1.6.0 — المهمة التاسعة (تحويل الدردشة لمراسل حقيقي + قوائم الأعضاء + الردود)
- **تخطيط مراسل كامل**: رسائل المرسِل يساراً (وجهه بأقصى اليسار) وكل ما يصله (أعضاء/نظام) يميناً — فقاعات المالك بلون الفريق الممزوج 22% ليتميز الجانبان دائماً.
- **ذيل الفقاعة الكلاسيكي المنحني (بعد رفض رأس السهم)**: إسفين غير متماثل يخرج من حافة الفقاعة أعلى منتصفها وينحني نازلاً لرأس قرب الوجه بحد سفلي مقعّر (طرح دائرة داخل شيدر الاتحاد نفسه) — قطعة واحدة متصلة بمادة الفقاعة نفسها، بلا وصلة ولا مضاعفة شفافية ولا شكل سهم.
- **رسائل النظام**: مثل عضو بلا بروفايل — فقاعة من اليمين تحت تسمية System بالبنفسجي: عند الطرد (المطرود + من طرده)، الخروج، انضمام عضو، اتصال عضو بالسيرفر (أول أونلاين)، وإنجاز مستوى الرسائل (مع سطر المستوى المفتوح بلونه وأيتمه داخل الفقاعة). تُخزن في سجل الفريق بترتيب حدوثها.
- **مستويات الرسائل (7)**: Beginner(10/رمادي/Brick)، Engaged(25/أخضر/Iron Ingot)، Chat Master(50/بنفسجي/Gold Ingot)، Elite(75/سمائي/Diamond)، Champion(100/برتقالي/Emerald)، Expert(150/ذهبي/Netherite Ingot)، King of Chat(200/أحمر/Nether Star) — إعلان نظام في المحادثة + إشعار شخصي + عرض المستوى الحالي ببروفايل العضو. أسماء المستويات مُحسّنة عن طلب المستخدم الأصلي (Basic/Interactive/First/King of Interaction) لأسماء إنجليزية أوضح بنفس العتبات والألوان والأيتمات.
- **نظام الردود**: سهم رد صغير بزاوية الفقاعات المستلمة (أسفل اليمين) يفتح شريط الرد فوق مربع الكتابة "Replying to ..." مع زر X وإلغاء بـ Esc؛ عند الإرسال تظهر معاينة قابلة للنقر فوق الفقاعة (أول كلمة/كلمتين + ...) — الضغط عليها يقفز للرسالة الأصلية مع وميض تمييز قصير. حل هدف الرد يتم في السيرفر بالم عرف فقط.
- **قائمة الأعضاء الموسعة**: زر Settings بأيتم Glow Ink Sac وزر Invite بأيتم Book and Quill (عفاريج فانيلا حقيقية)، إطار وجه كل عضو بلون رتبته (ذهبي للمالك/رمادي للأعضاء) + أيقونة ميوت للمكتومين.
- **درج العضو (Drawer)**: النقر على بطاقة عضو يفتح 4 بلاطات منزلقة بجانبها: Profile (للجميع: الوجه + الاسم + الرتبة + وقت اللعب الحي + القفزات + رسائل الفريق + المستوى الحالي)، Permissions (مالك فقط، قائمة فارغة عمداً لنظام الرتب القادم)، Kick (مالك فقط ولا على النفس)، Mute (مالك فقط ولا على النفس — يمنع الإرسال حتى فك الميوت، والإدخال يعرض "You are muted in this team").
- **الخط الكلاسيكي الوحيد**: حُذف خيار التبديل وClientOptions وclient_options.json نهائياً — خط ماينكرافت هو الافتراضي الوحيد لكل النصوص اللاتينية (بنفس الحجم البصري)، والعربية تبقى بالنظام الأملس المشكّل.
- **بنية جديدة**: MessageLevels.java + MemberProfileScreen + MemberPermissionsScreen + ItemIcons.java + شيدر modern_bubble_fill (اتحاد rounded-rect + إسفين مقعّر في نداء رسم واحد) — والشبكة: TeamActionPayload أفعال جديدة (chat بمعرف الرد، kick، mute)، TeamChatPayload وTeamDataPayload يحملان system/levelIndex/مرجع الرد/muted، TeamMessages يخزنها ويحدفها مع الفريق.
- **النشر**: رُفع سورس v1.6.0 الكامل للمستودع في commit واحد فوق main يحمل شجرة v1.6.0 النهائية كاملة (وحُذفت ملفات النقل القديمة v160.p*.b64 الأربعة نهائياً من المستودع)، ثم نُشر Release v1.6.0 عبر Actions كالمعتاد (جار + سورس.zip + تشانجلوج من release_notes.md).
- **دروس جديدة**: القسم ⑤ البنود 38-39.

### v1.5.1 — المهمة الثامنة (ملاحظات المستخدم على v1.5.0)
- **ذيل الفقاعة أُعيد تصميمه**: كعب قصير مقوس من نفس لون خلفية الفقاعة بالضبط (بمزيج المالك الذهبي) يخرج مستقيماً من حافتها نحو وجه المرسل في منتصف ارتفاع الفقاعة — نفس الحجم السابق، بلا كبسولة مائلة وبلا وصلة (يرسم بلا أي تداخل مع الفقاعة لأن التداخل يضاعف الشفافية).
- **الاسم أبيض والرتبة ملاصقة**: اسم المرسل داخل الفقاعة وفي بطاقات الأعضاء أصبح أبيض 0xFFFFFFFF والرتبة بين قوسين تُرسم مباشرة بعد نهاية الاسم بفاصل ui(2). السبب الجذري للمسافة القديمة: draw() يرجع إحداثي نهاية مطلق والكود كان يضيف بداية السطر عليه (القسم ⑤-35) — نفس الخطأ أُصلح في هيدر الدردشة (أيقونة النوع والعدد بجانب اسم الفريق) وفي رقاقة ColorName.
- **وجه السكن داخل الإطار**: الوجه يُرسم منزاحاً للداخل (inset ≥ 0.30×radius + نصف سماكة الإطار) فلا يتجاوز أي بكسل زوايا الإطار المقوسة، والإطار ملاصق للوجه بسماكة مربوطة بالـ scale وأخف قليلاً (1.0 بدل 1.2).
- **عداد رسائل لكل عضو لكل فريق**: سطر إحصائيات بطاقة العضو أصبح `playtime - jumps - msgs` بجانب عداد القفزات. يُحفظ داخل بيانات الفريق (messageCounts في teams.json) — يبقى بعد الخروج من العالم/السيرفر، مستقل لكل فريق يدخله اللاعب، ويستعاد عند العودة لفريق قديم (يُحذف فقط بحذف الفريق نفسه). يزيد لحظياً عند بث الرسالة عند كل العملاء + البروفايل يعرض "N messages in this team".
- **إعداد Minecraft Font في البروفايل**: مفتاح Pill يبدل خط كل قوائم المود بين Inter الناعم وخط ماينكرافت الكلاسيكي بنفس الحجم البصري (مقياس size/9.5 على baseline مطابق) — محفوظ في config/EliteTeams/client_options.json (كلاس ClientOptions الجديد، يُحمل من EliteTeamsClient) ويُطبق فوراً بالتبديل مع رسالة حالة. العربية (والأسطر المختلطة بها) تبقى بالنظام الناعم المشكّل لأن الخط الفانيلا لا يشكّل الحروف المتصلة.
- **تحذير الخروج ديناميكي كالدردشة بالضبط**: دالة EliteScreen.applyScale(scale) جديدة (init أصبح يستخدمها) — ConfirmLeaveScreen يتبنى مقياس شاشة الدردشة الأم فيبقى بنفس النسبة من لوحة الدردشة في أي حجم نافذة، والدردشة خلفه تُرسم بمقياسها الصحيح (تعيين ModernTheme.setScale حول رسم الأم).
- **outline القوائم مربوط بالتحجيم الديناميكي**: سماكة حد كل لوحة أصبحت ui(1.5) بدل 1.5 ثابت — الوزن البصري للحد ثابت بالنسبة للقائمة في كل الأحجام (كان يبدو أثخن في النوافذ الكبيرة وأضعف في الصغيرة).
- **دروس جديدة**: القسم ⑤ البنود 35-37.

### v1.5.0 — المهمة السابعة (فقاعات المراسلة + إصلاحات جوهرية + خيار منع إنشاء الفرق)
- **فقاعات رسائل بأسلوب تيليجرام**: وجه المرسل المؤطر يساراً + ذيل مائل من الفقاعة نحو الوجه + الاسم والرتبة بين قوسين داخل الفقاعة أعلى اليسار بخط أصغر قليلاً من الرسالة + خلفية المالك بلمسة ذهبية.
- **خيار ColorName بدون مستطيل**: أيقونة لوحة + نص ColorName + رقاقة صغيرة حول اسم اللون المختار فقط (تعبئة 20% + حد بلون اللون + الاسم بلونه). القائمة المنسدلة أُصلحت كلياً: كل قياساتها بـ scale، ولا نقر يمر خلفها (حاجز في الشاشتين + Esc يغلقها).
- **أزرار السويتش**: التفعيل بالنقر على شكل السويتش فقط (لا على اسم الخيار) + حجم أصغر (31×17 بمقبض 11.5).
- **وجه السكن أُصلح جذرياً**: رسم بـ blit الفانيلا (منطقة 8,8 + القبعة 40,8) — معتدل وسليم دائماً.
- **عداد وقت اللعب لا يُفقد أبداً**: جلسات static مستقلة عن ترتيب الأحداث (السبب الجذري: دخول اللاعب قبل حدث بدء السيرفر في العالم الفردي كان يفقد تسجيل الجلسة كلها) + طي الجلسات عند كل حفظ + حفظ كل 30 ثانية وعند فتح أي قائمة + القفزات تنشئ المدخل الناقص.
- **تحذير الخروج عائم فوق الدردشة**: صغير (340×180) فوق شاشة الدردشة المرئية خلف تعتيم متدرج، بأنميشن تكبير وتلاشٍ سلس عند الظهور والاختفاء (التنفيذ بعد اكتمال الأنميشن عبر tick).
- **القائمة الرئيسية فوق الانفنتوري**: زر Teams من الانفنتوري يفتح القائمة العائمة نفسها فوق الانفنتوري المرئي خلف التعتيم (TeamScreen(parent)) وEsc يعود للانفنتوري — بقية القوائم كما هي. البطاقتان أصغر (148×66 بفراغ 14).
- **تمييز القسمين في الدردشة**: خلفية قسم الأعضاء أفتح (SIDEBAR_BG) وخلفية قسم الدردشة أغمق قليلاً (CHAT_AREA_BG).
- **service_config.json: خيار allowTeamCreation** (افتراضي true): عند تعطيله يمنع الإنشاء من الواجهة والأوامر (رسالة مناسبة لكل مسار) والبطاقة تصبح رمادية غير قابلة للنقر. المفتاح يُضاف تلقائياً للملفات القديمة.
- **دروس جديدة**: القسم ⑤ البنود 30-34.

### v1.4.1 — المهمة السادسة (إعادة الثيم القديم + تصغير بطاقتي القائمة الرئيسية)
- **إعادة الثيم الكلاسيكي بالكامل**: بعد تجربة الزوايا الحادة في v1.4.0 رفضها صاحب المشروع — أُعيدت الألوان والتقوس الكلاسيكي نفسه لكل القوائم: RADIUS_PANEL=14 / CARD=10 / BUTTON=9 / FIELD=8 / SMALL=6 (تقوس ناعم في اللوحة الرئيسية لكل قائمة والبطاقات والأزرار والحقول). كل المميزات الجديدة بقيت كما هي.
- **البطاقتان أصغر أكثر**: CreateTeam وJoinTeam صغيرتان أكثر (160×72 بفراغ 16 بدل 175×90) والقائمة العائمة بدون خلفية كما هي (تعتيم الشاشة فقط) — كل أنميشنات hover واللمعة المقصوصة داخل الإطار باقية.

### v1.4.0 — المهمة الخامسة (إصلاحات الواجهة الشاملة + خيارات الفريق الجديدة + الإحصائيات الحية)
- **القائمة الرئيسية بدون خلفية**: القائمة العائمة على تعتيم الشاشة فقط، بطاقتا CreateTeam/JoinTeam صغيرتان (160×72 بفراغ 16) مع بقاء كل أنميشنات hover (تكبير سلس + إطار برتقالي/سمائي + تعبئة 20% + لمعان).
- **إصلاح اللمعان**: قصّ دقيق داخل حدود البطاقة (ceil/floor للـ scissor) — الأطراف لا تخرج خارج إطار الزر أبداً حتى أثناء التكبير.
- **الثيم**: الألوان والتقوس الكلاسيكي في كل القوائم (انظر v1.4.1).
- **ترتيب قائمة الإنشاء الجديد**: حقل الاسم أولاً (بعرض كامل) ← خيار **ColorName** (سطر يفتح قائمة منسدلة بـ 20 لوناً ويعرض اللون المختار بالاسم وبنص ملوّن بلونه) ← **Public Team** ← **Disable PVP** (مفعل افتراضياً: يمنع الضرر بين أعضاء نفس الفريق — سيفاً وقذائف) ← **Lock Requests** (معطل افتراضياً: يمنع اللاعبين من إرسال طلبات الانضمام، الدعوات تبقى للأونر) + **أيقونة احترافية لكل خيار** (PENCIL/PALETTE/GLOBE/SHIELD/LOCK جديدة).
- **شاشة الإعدادات** (للأونر): نفس الخيارات (ColorName + Public + PVP + Lock).
- **قسم الأعضاء المعاد تصميمه**: خلفية القسم داخل خط الفاصل تماماً + **بطاقة خاصة لكل عضو** + وجه السكن **ضعف الحجم** (36) + الاسم مع الرتبة بين قوسين بالسطر الأول + الساعات والقفزات مباشرة تحت الاسم + **شريط تنقل سفلي جديد بثلاثة أزرار مضغوطة** (Profile بوجه اللاعب / Settings ترس / Invite لاعب+) لا يتخطى خط القسم، مع التعتيم للعضو العادي في Settings وInvite.
- **شاشة Invite جديدة**: قائمة اللاعبين المتصلين (بدون الفريق نفسه) بالنقر تُرسل دعوة قابلة للنقر (التحقق كله في الخادم: مالك فقط/غير داخل فريق/الفريق ممتلئ).
- **اسم الفريق أعلى اليسار** مع النوع وعدد الأعضاء + عنواني MEMBERS وTEAM CHAT للأقسام.
- **إحصائيات حية**: عداد الساعات يتقدم لحظياً في الواجهة (بدل التجميد بين الـ snapshots) لكل عضو متصل + لللاعب نفسه، **إحصائيات اللاعب تعمل حتى بدون فريق** (تُعرض في القائمة الرئيسية وشاشة البروفايل) — snapshot يحمل دائماً selfPlaytime/selfJumps، وتحديث فوري عند دخول/خروج أي عضو.
- **الوجه المقلوب أُصلح**: عكس مدى V في رسم نسيج السكن (منطقة الوجه والقبعة) — الوجه الآن معتدل تماماً.
- **الفرق المقفلة** تظهر بشارة "Locked" في قائمة الانضمام (غير قابلة للنقر) مثل "Full".
- **حماية PVP بين الأعضاء**: LivingIncomingDamageEvent — يُلغى الضرر بين أعضاء نفس الفريق (مباشر أو مالك القذيفة) عندما يكون Disable PVP مفعلاً.

### v1.3.0 — المهمة الرابعة (الأحجام الديناميكية + الدردشة المطورة + العربية + الإحصائيات)
- **أحجام ديناميكية لكل القوائم**: القائمة تتكيف مع حجم النافذة ومقياس GUI (كبير = أكبر قليلاً، صغير = أصغر بحيث لا تُقص أبداً) + النصوص والأيقونات تتكيف معها.
- **القائمة الرئيسية عريضة (840×420)**: بطاقتا CreateTeam/JoinTeam **بصف واحد**.
- **أنميشنات البطاقات**: تكبير سلس عند التأشير + إطار برتقالي (Create) / سمائي (Join) + تعبئة شفافة 20% تحت النص + **لمعان قطري (كالوتر) يجتاح البطاقة ويكرر**.
- **دعم العربية كامل في الواجهة**: خط Noto Sans Arabic مضمّن + تشكيل الحروف المتصلة + اتجاه RTL للأسطر العربية (نفس نظام ModernUI: layoutGlyphVector + تقسيم مقاطع) — الرسائل العربية في الكروب تظهر صحيحة.
- **قسم الأعضاء الجانبي**: وجه مربع مؤطر + نقطة متصل أخضر/غير متصل رمادي + الاسم والرتبة (المالك أولاً) + **ساعات اللعب الكلية** + **عدد القفزات الكلي** + تمرير + شريط تنقل (Profile بوجه اللاعب / Settings ترس للمالك فقط).
- **شاشة إعدادات المالك**: تغيير اسم الفريق واللون والنوع عام/خاص (تحقق من الصلاحية في السيرفر).
- **شاشة بروفايل أولية** (تخصيص مستقبلي).
- **تحذير الخروج GUI**: مالك مع أعضاء → إعلام بنقل الملكية لاسم الأكثر ساعات؛ مالك وحيد → تحذير حذف الفريق نهائياً.
- **قواعد الخروج الجديدة**: نقل الملكية تلقائياً للعضب الأكثر ساعات لعب عند خروج المالك؛ حذف الفريق بالكامل (حتى رسائله) لو خرج آخر عضو.
- **إحصائيات اللاعبين**: نظام خفيف (ساعات اللعب من وقت الدخول + عدّاد قفزات) بحفظ دوري كل 5 دقائق + عند الخروج/الإيقاف في player_stats.json.
- **تخزين منظم**: teams.json نظيف pretty + ملف رسائل منفصل teams_messages.json بمعرفات رقمية وحد 50 رسالة لكل فريق (تحذف الأقدم) + ترحيل تلقائي للرسائل القديمة.
- **config/EliteTeams/service_config.json**: حد أعضاء الفريق maxTeamMembers (افتراضي 4) مفروض في كل مسارات الانضمام/الدعوة/القبول + عرض n/max وشارة Full للفرق الممتلئة.
- **إصلاحات الدردشة**: خلفية الرسالة تتطابق مع طولها (سطر واحد = بطاقة صغيرة، متعدد الأسطر = بطاقة أعرض/أطول مع لف كامل)، إصلاح وجه السكن (مربع + إطار + تقريب صحيح بدل المجهر)، إصلاح خروج النص الطويل من مربع الكتابة (قص + تمرير).
- **المشاكل وحلولها**: القسم ⑤ البنود 20-24.

### v1.2.0 — المهمة الثالثة (نظام الواجهة الحديث + نظام الفرق الكامل)
- تكبير القائمة، بطاقتا الإجراءات، شاشة إنشاء فريق (20 لوناً + Public)، دردشة جماعية بوجوه، قائمة JoinTeam، طلبات انضمام للمالك، نظام ModernUI كاملاً (SDF + خط Inter)، snapshots شبكية.

### v1.1.0 — المهمة الثانية (ملاحظات صاحب المشروع)
- اقتراحات invite بأسماء المتصلين فقط، إصلاح فتح القائمة، تغيير بادئة الأوامر إلى EliteTeams.

### v1.0.0 — المهمة الأولى
- الهيكل الكامل: أوامر أساسية، قائمة أولية، دعوات قابلة للنقر، زر Teams في الإنفنتوري، حفظ JSON، بناء سحابي.

---

## ⑦ ملاحظات المستخدم التطويرية (خارطة طريق قابلة للتوسيع)

> هذه ملاحظات صاحب المشروع نفسه — النظام الحالي **خطوة بدائية جداً وسنطوره مهمة بعد مهمة**. أي مهمة قادمة تبني على هذه القائمة:

1. **النظام الحالي أساس قابل للتوسيع**: نظام الفرق (رتب/ألوان/نوع/دردشة/طلبات/إحصائيات) مصمم ليُطوَّر تدريجياً.
2. **الرتب نُفّذت في v1.6.5** (11 رتبة بصلاحيات كاملة + 6 رتب شكلية) + **أيتماتها ومفتاح Show rank item في v1.6.6** (والأيتم صار داخل الأقواس في v1.6.7) — توسيعها لاحقاً: مميزات إضافية للرتب الشكلية إن طُلب. **صوت القوائم التجريبي قيد التقييم — منذ v1.6.7 هناك عشرة مؤثرات معاينة في البروفايل الشخصي (الأول هو الصوت الحالي) لتختار الأفضل، وبعدها تُحذف القائمة كلها ويبقى المختار (خطوات الحذف في بند v1.6.7).**
3. **نظام الواجهة الحديث يجب أن يُستخدم في كل شاشة مستقبلية** (القسم ④-ثانياً هو المرجع).
4. **البروفايل**: صار فيه ثلاثة منتقيات تجريبية — إطارات الأفاتار (v1.6.5) + **عشرة مؤثرات صوتية مؤقتة (v1.6.7) لاختيار الأفضل قبل حذف القائمة** + **ثيمات الدردشة الأربعة (v1.6.7: Aurora/Carbon/Royal + Modern الحالي) — بعد التقييم سيثبت الأفضل أو يعود الحالي ويحذف المنتقي** — سيخصصها كل عضو بنفسه مستقبلاً.
5. **إعدادات الفريق**: تم تنفيذ الأساس (اسم/لون/عام-خاص للمالك) — سنطورها أكثر.
6. **دعم اللغة العربية للمود مستقبلاً**: نظام خط العربي جاهز الآن في الواجهة (الرسائل تعمل)؛ ترجمة محتوى المود كاملاً للعربية إن طُلبت لاحقاً.
7. نقاط محتملة قادمة (تُضاف عند الطلب): ترقية رتب، إشعارات رسائل عند إغلاق الشاشة، إعدادات إضافية في service_config.json، طرد أعضاء، سجل نشاط الفريق.

---

## ⑧ ملاحظة اللغة والردود

- شرح هذا الملف بالعربية بالكامل، والردود على صاحب المشروع بالعربية دائماً.
- محتوى المود (رسائل، أسماء أزرار، تشانجلوج الإصدارات) بالإنجليزية الكاملة كما هو مطلوب.

---

## ⑨ اختصارات المستخدم في الطلبات

> كلمات إذا كتبها صاحب المشروع في طلبه فالمقصود بها الجزء التالي من الواجهة (أُضيفت بطلبه في مهمة v1.6.4):

1. **قائمه دردشه / قسم دردشه / قسم كبير** → تعديل في **قائمة الدردشة** (قسم الدردشة الكبير فقط في يسار/يمين شاشة الفريق — الرسائل، مربع الكتابة، شريط الرد، اقتراحات الأوامر).
2. **قائمه ليست بلاير / قسم صغير / قسم اعضاء / قائمه اعضاء** → تعديل في **قسم قائمة اللاعبين** الذي يظهر فيه أعضاء الفريق (القسم الجانبي في شاشة الفريق: بطاقات الأعضاء وترويسته وشريط التنقل من تحت).
3. **بروفايل شخصي** → تعديل في **البروفايل الشخصي** — زر Profile الموجود في شريط التنقل أسفل قسم قائمة اللاعبين.
4. **بروفايل العضو / بروفايل الاعب** → تعديل في **بروفايل اللاعب** — الشاشة التي تظهر بعد الضغط على Profile في درج خيارات العضو (بعد الضغط على صورة بروفايل العضو في قائمة اللاعبين فتظهر أزرار kick والميوت وتعديل صلاحيات العضو وProfile).
5. **قائمه درج / درج** → تعديل في **درج خيارات العضو** — الدرج الذي ينزلق عند الضغط على صورة بروفايل العضو في قائمة اللاعبين وفيه أزرار kick والميوت وتعديل صلاحيات العضو وProfile وغيرها.
