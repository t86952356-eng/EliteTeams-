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

**لعمل إصدار جديد**: حدّث `mod_version` في `gradle.properties` + حدّث `release_notes.md`، ثم: `git tag vX.Y.Z && git push origin vX.Y.Z`.

---

## ④ معلومات برمجية حول المشروع

### أولاً: البنية العامة

- **التقنيات**: Java 21، NeoForge 21.1.267، ModDevGradle 2.0.148، Gradle 9.2.1 (wrapper)، Parchment mappings 2024.11.17، Gson (مضمن في اللعبة)، خط Inter (OFL) + خط Noto Sans Arabic (OFL) — الرخصتان مرفقتان في `assets/eliteteams/font/`.
- **بنية الحزم** (`src/main/java/com/elitaha/eliteteams/`):
  - `EliteTeams.java` — المدخل الرئيسي (@Mod): تسجيل payloads، أحداث السيرفر (بدء/إيقاف/دخول/خروج لاعبين/قفز/تيك الحفظ الدوري)، ومخازن المرجع (teamManager/teamMessages/playerStats) عبر getters.
  - `command/EliteTeamsCommand.java` — شجرة أوامر Brigadier.
  - `team/Team.java` — كيان الفريق: اللون (colorIndex 0-19)، النوع (open: عام/خاص)، المالك (قابل للتغيير لنقل الملكية)، الاسم (قابل للتغيير)، الأعضاء، طلبات الانضمام + JSON (بدون رسائل — انتقلت لملفها).
  - `team/TeamInvite.java` — سجل دعوة (نظام الدعوات في الشات).
  - `team/TeamManager.java` — المدير: الفهرسة والحفظ/التحميل (pretty JSON) + ترحيل تلقائي للرسائل القديمة من teams.json إلى ملف الرسائل + transferOwnership + renameTeam.
  - `team/TeamMessages.java` — مخزن رسائل الدردشة المنفصل (teams_messages.json): لكل فريق قائمة رسائل بمعرف رقمي id متزايد + sender + name + owner (الرتبة وقت الإرسال) + time + text، **حد 50 رسالة لكل فريق** (عند التجاوز تُحذف الأقدم).
  - `team/TeamColors.java` — جدول الـ 20 لوناً (ARGB) مشترك بين الخادم والعميل.
  - `team/TeamActions.java` — كل منطق الخادم: handleAction، snapshots (بترتيب: المالك أولاً ثم الأعضاء)، الدردشة عبر المخزن المنفصل، الطلبات، الإنشاء، الانضمام، الخروج (نقل ملكية/حذف)، إعدادات المالك (updateTeam)، + نظام الدعوات للأوامر. كل حدود الأعضاء من EliteTeamsConfig.
  - `team/PlayerStatsManager.java` — إحصائيات اللاعبين الكلية (player_stats.json): ساعات اللعب (تُحسب من وقت الدخول + إجمالي مخزن؛ تُطوى عند الخروج/الإيقاف) وعدد القفزات (LivingJumpEvent) + الحفظ الدوري كل 5 دقائق + findMostActive لنقل الملكية.
  - `team/EliteTeamsConfig.java` — إعدادات السيرفر الشاملة من config/EliteTeams/service_config.json: حالياً maxTeamMembers (افتراضي 4، حد صلب 100). يُنشأ الملف تلقائياً عند أول تشغيل.
  - `network/TeamActionPayload.java` — C2S مظروف أفعال عام: (action, s1, s2, i1, b1) + دوال ترميز يدوية (readSmallUtf/writeSmallUtf/readVarInt/writeVarInt/readUuid/writeUuid/readVarLong/writeVarLong).
  - `network/TeamDataPayload.java` — S2C snapshot كامل + maxMembers + MemberEntry به playtimeMillis/jumps.
  - `network/TeamChatPayload.java` — S2C رسالة دردشة جديدة تُبث لكل الأعضاء المتصلين.
  - `client/ClientPayloadHandlers.java` — معالجات payloads على العميل.
  - `client/EliteTeamsClient.java` — زر "Teams" في الإنفنتوري.
  - `client/gui/EliteScreen.java` — القاعدة: **الحجم الديناميكي** (design size → uiScale حسب النافذة، ModernTheme.setScale) + لوحة مقوسة داكنة (أو وضع عائم بلا لوحة panelless مثل القائمة الرئيسية) + dim + سطر حالة + drawTitle/drawFooter + ui() helper.
  - `client/gui/TeamScreen.java` — القائمة الرئيسية **العائمة بدون خلفية** (440×260 تصميمي): بطاقتا CreateTeam وJoinTeam صغيرتين (160×72) بفراغ 16 بأنميشنات hover + سطر إحصائيات اللاعب الحية.
  - `client/gui/CreateTeamScreen.java` — 640×440: حقل الاسم (أولاً) + خيار ColorName (قائمة منسدلة) + Public + Disable PVP (مفعل افتراضياً) + Lock Requests (معطل افتراضياً) + زر الإنشاء.
  - `client/gui/TeamChatScreen.java` — شاشة الفريق الرئيسية العريضة (860×440): اسم الفريق ونوعه وعدد الأعضاء **أعلى اليسار** + **قسم أعضاء يسار** (بطاقة لكل عضو: وجه 36px + نقطة اتصال + الاسم والرتبة بين قوسين + الساعات والقفزات تحته مباشرة + تمرير) + شريط تنقل سفلي ثلاثي (**Profile بوجه اللاعب / Settings / Invite** — Settings وInvite معتّمان للعضو العادي) + **دردشة يمين** ببطاقات رسائل ديناميكية الحجم (خلفية بحسب طول الرسالة والتفاف كامل) + مربع كتابة + زر Requests للمالك مع شارة + زر Leave يفتح تأكيداً.
  - `client/gui/JoinTeamScreen.java` — 640×420: قائمة الفرق (اسم بلون + نوع + n/max) مع تمييز الفرق الممتلئة "Full" والمقفلة "Locked" وغير القابلة للنقر.
  - `client/gui/JoinRequestsScreen.java` — 560×420 (للمالك): قبول/رفض.
  - `client/gui/TeamSettingsScreen.java` — 640×440 (للمالك فقط): تغيير الاسم + ColorName + النوع العام/الخاص + Disable PVP + Lock Requests + حفظ (ACTION_UPDATE).
  - `client/gui/ConfirmLeaveScreen.java` — 420×240: تحذير الخروج (نقل ملكية/حذف الفريق حسب الحالة) مع اسم العضو الأكثر نشاطاً.
  - `client/gui/ProfileScreen.java` — 480×360: بروفايل عضو فارغ حالياً (وجه + اسم + "coming soon") — سيتطور مستقبلاً.
  - `client/gui/InviteScreen.java` — شاشة الدعوات (560×380): المتصلون القابلون للدعوة بالنقر.
  - `client/gui/FaceRenderer.java` — رسم وجه السكن **مربعاً مؤطراً** بتقوس بسيط (يصلح مشكلة المجهر) + نقطة الاتصال.
  - `client/gui/ClientTeamState.java` — كاش client-side (أعضاء بساعات وقفزات + maxMembers + حد 50 رسالة).
  - `client/modern/ModernFont.java` — **نظام الخط المزدوج**: Inter للاتيني + Noto Sans Arabic للعربي مع تشكيل (shaping) عبر layoutGlyphVector وRTL — انظر القسم ④-ثانياً.
  - `client/modern/ModernGraphics.java`, `ModernTheme.java` (اللوان + scale + fs()), `Icons.java` (+GEAR ترس).
  - `client/widget/ModernButton.java` (أحجام fs + سماكة أيقونة) — `ModernEditBox.java` (قص scissor + تمرير المؤشر) — `ModernToggleButton.java` (+أيقونة اختيارية) — `ColorSwatch.java` — `ColorNameOption.java` (خيار ColorName مع قائمة منسدلة 5×4) — `TeamCardButton.java` (أنميشن hover + قص لمعان دقيق) — `NavButton.java` (زر تنقل: وجه اللاعب أو أيقونة + عنوان) — `TeamListEntry.java` (n/max + شارة Full/Locked).
- **التخزين** (مجلد `world/eliteteams/` + مجلد `config/EliteTeams/`):
  - `teams.json` — الفرق فقط (منظمة pretty JSON): id/name/owner/createdAt/colorIndex/open/disablePvp/requestsLocked/members/requests.
  - `teams_messages.json` — رسائل كل فريق: {"teams": {teamId: {lastId, messages: [{id, sender, name, owner, time, text}]}}} بحد 50.
  - `player_stats.json` — إحصائيات اللاعبين: {players: [{uuid, name, playtimeMillis, jumps}]}.
  - `config/EliteTeams/service_config.json` — إعدادات السيرفر: {maxTeamMembers: 4}.
- **آلية البيانات (Snapshot)**: أي فعل يرسل TeamActionPayload → الخادم يرد بـ TeamDataPayload كامل (openScreen 0=تحديث 1=رئيسية 2=إنشاء 3=دردشة 4=قائمة انضمام) + بث الرسائل عبر TeamChatPayload.
- **قرارات تصميم حالية**:
  - الخروج كمالك مع وجود أعضاء: **نقل ملكية** للعضو الأكثر ساعات لعب (PlayerStatsManager.findMostActive). بدون أعضاء: **حذف الفريق بالكامل** حتى من الملفات (بما فيها رسائله).
  - الخروج من GUI يمر بنافذة تحذير (ConfirmLeaveScreen)؛ أمر /leave مباشر.
  - الرتب: رتبتان فقط Owner (ذهبي)/Member (رمادي)؛ المالك يظهر أولاً في قائمة الأعضاء.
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

**الثيم** (`ModernTheme`): PANEL_BG/CARD_BG(+HOVER)/INPUT_BG/BUTTON_BG(+HOVER/PRESSED)/ACCENT(ذهبي)/ACCENT_BLUE/ACCENT_ORANGE(0xFFF97316)/ACCENT_SKY(0xFF38BDF8)/GREEN/RED/TEXT/TEXT_DIM/TEXT_HINT/RANK_OWNER(ذهبي)/RANK_MEMBER(رمادي)/ONLINE/OFFLINE/FACE_FRAME/STROKE/SCROLL_TRACK/SCROLL_THUMB + أنصاف الأقطار التقوسية الكلاسيكية (RADIUS_PANEL=14 / CARD=10 / BUTTON=9 / FIELD=8 / SMALL=6 — تقوس ناعم في كل القوائم والأزرار والحقول والبطاقات) + أحجام الخطوط التصميمية (FONT_SMALL=9/TEXT=10/SUB=12/TITLE=15/BIG=18) + scale()/fs().

**الويجتس الجاهزة** (`client/widget/`):
- `ModernButton` — زر دائري hover سلس: `.accent()/.blue()/.colors(bg,hover,pressed).icon(Type).fontSize(n).iconThickness(f).cornerRadius(f).textColor(c)` (أحجام الخط تُحجّم داخلياً بـ fs).
- `ModernToggleButton` — مفتاح Pill مع label.
- `ModernEditBox` — حقل إدخال بعرض نص مقصوص (scissor) + تمرير يتبع المؤشر + نسخ/لصق: `.hint().maxLength(n).onChange(runnable).setValue(s).value()` — يدعم كتابة العربية.
- `ColorSwatch` — خانة لون.
- `TeamCardButton` — بطاقة أفقية كبيرة (أيقونة بدائرة + عنوان + وصف) بأنميشنات hover كاملة (تكبير سلس + إطار accent + fill 20% + لمعان قطري متكرر) — استخدمها لأي بطاقة إجراء مستقبلية.
- `TeamListEntry` — صف فريق مع n/max + شارة Full + `.draw()/.hovered()/.press()/.position()`.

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
30. *(تُضاف أي مشاكل جديدة هنا في المهام القادمة)*

---

## ⑥ التحديثات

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
2. **رتب مستقبلية**: حالياً رتبتان فقط (Owner/Member)؛ رتب وصلاحيات أكثر لاحقاً بالطلب (الترتيب في قائمة الأعضاء لاحقاً حسب قوة الرتبة).
3. **نظام الواجهة الحديث يجب أن يُستخدم في كل شاشة مستقبلية** (القسم ④-ثانياً هو المرجع).
4. **البروفايل**: شاشة Profile حالياً فارغة — في المستقبل سيخصصها كل عضو بنفسه.
5. **إعدادات الفريق**: تم تنفيذ الأساس (اسم/لون/عام-خاص للمالك) — سنطورها أكثر.
6. **دعم اللغة العربية للمود مستقبلاً**: نظام خط العربي جاهز الآن في الواجهة (الرسائل تعمل)؛ ترجمة محتوى المود كاملاً للعربية إن طُلبت لاحقاً.
7. نقاط محتملة قادمة (تُضاف عند الطلب): ترقية رتب، إشعارات رسائل عند إغلاق الشاشة، إعدادات إضافية في service_config.json، طرد أعضاء، سجل نشاط الفريق.

---

## ⑧ ملاحظة اللغة والردود

- شرح هذا الملف بالعربية بالكامل، والردود على صاحب المشروع بالعربية دائماً.
- محتوى المود (رسائل، أسماء أزرار، تشانجلوج الإصدارات) بالإنجليزية الكاملة كما هو مطلوب.
