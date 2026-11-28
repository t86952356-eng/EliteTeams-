# EliteTeams — ملف حالة المشروع (خاص بالـ AI)

> هذا الملف مخصص للـ AI المساعد لفهم حالة المشروع والاستمرار من حيث انتهينا في أي محادثة جديدة. هو ليس دليل مستخدمين ولا دليل مطورين عادي. الشرح كله بالعربية.

---

## ① معلومات عامة للمود

- **اسم المود**: EliteTeams
- **إصدار اللعبة**: Minecraft 1.21.1 (مع وضع خطة مستقبلية لدعم أكثر من إصدار لاحقاً)
- **نظام التحميل**: NeoForge (إصدار 21.1.x)
- **المطور**: EliteTaha
- **لغة محتوى المود**: الإنجليزية بالكامل (الرسائل، القوائم، الأزرار)
- **الفكرة**: نظام فرق منافس لمود FTB Teams الشهير — إنشاء الفرق عبر واجهة حديثة غير بكسلية أو الأوامر، فرق عامة (دخول مباشر) وخاصة (طلبات انضمام أو دعوات)، ودردشة خاصة داخل الفريق كأنها مجموعة دردشة.
- **الأوامر الحالية** (الاسم يبدأ بـ EliteTeams بحرفين كبيرين — حساس لحالة الأحرف):
  - `/EliteTeams` — يفتح الواجهة المناسبة تلقائياً (لا فريق → القائمة الرئيسية، له فريق → شاشة دردشة الفريق)
  - `/EliteTeams menu` — نفس السابق
  - `/EliteTeams create <name> [color 0-19] [public|private]` — إنشاء فريق بالأوامر (الوسائط الاختيارية: رقم اللون ثم النوع؛ الافتراضي color=3 وprivate)
  - `/EliteTeams invite <player>` — دعوة لاعب (المالك فقط) — الاقتراحات تعرض أسماء المتصلين فقط بدون @a و@s و@p و@e
  - `/EliteTeams join` — الانضمام لآخر دعوة مستلمة (يُستخدم عبر زر النقر في الشات)
  - `/EliteTeams leave` — الخروج من الفريق (الخروج كمالك يحل الفريق)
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
12. **ثيم الواجهة الحديث (ModernUI) أصبح هو النظام المعتمد** لكل قوائم المود الحالية والمستقبلية (تم تنفيذه في v1.2.0). لا بكسل إطلاقاً: خلفيات بتقوس ناعم + خط Inter حديث. **أي شاشة GUI جديدة للمود يجب أن تُبنى بهذا النظام حصراً** — الدليل الكامل في القسم ④-ثانياً.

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
1. يعمل تلقائياً عند رفع tag يبدأ بـ `v` (مثال: `v1.2.0`).
2. ينفذ نفس خطوات البناء، يحذف jars الإضافية، ينشئ zip للسورس عبر `git archive`، وينشئ GitHub Release عبر `softprops/action-gh-release` يرفق الجار + السورس + نص التشانجلوج من ملف `release_notes.md`.

**لعمل إصدار جديد**: حدّث `mod_version` في `gradle.properties` + حدّث `release_notes.md`، ثم: `git tag vX.Y.Z && git push origin vX.Y.Z`.

---

## ④ معلومات برمجية حول المشروع

### أولاً: البنية العامة

- **التقنيات**: Java 21، NeoForge 21.1.267، ModDevGradle 2.0.148، Gradle 9.2.1 (wrapper)، Parchment mappings 2024.11.17، Gson (مضمن في اللعبة)، خط Inter (ترخيص OFL مرفق في `assets/eliteteams/font/OFL-LICENSE.txt`).
- **بنية الحزم** (`src/main/java/com/elitaha/eliteteams/`):
  - `EliteTeams.java` — المدخل الرئيسي (@Mod): تسجيل payloads الثلاثة، أحداث السيرفر (بدء/إيقاف/دخول لاعبين)، ومخزن مرجع السيرفر عبر `getServer()`.
  - `command/EliteTeamsCommand.java` — شجرة أوامر Brigadier.
  - `team/Team.java` — كيان الفريق: اللون (colorIndex 0-19)، النوع (open: عام/خاص)، الأعضاء، طلبات الانضمام (JoinRequest)، سجل الدردشة (ChatMessage بحد 100 رسالة محفوظة) + JSON.
  - `team/TeamInvite.java` — سجل دعوة (نظام الدعوات في الشات).
  - `team/TeamManager.java` — المدير: الفهرسة والحفظ/التحميل + حد أعضاء MAX_MEMBERS=50.
  - `team/TeamColors.java` — جدول الـ 20 لوناً (ARGB) مشترك بين الخادم والعميل (الخادم يخزن index فقط).
  - `team/TeamActions.java` — كل منطق الخادم: handleAction لموجّه أفعال الواجهة، بناء snapshots، بث البيانات، الدردشة، الطلبات، الإنشاء، الانضمام، الخروج، + نظام الدعوات للأوامر.
  - `network/TeamActionPayload.java` — C2S مظروف أفعال عام: (action, s1, s2, i1, b1) + دوال ترميز مساعدة (readSmallUtf/writeSmallUtf/readVarInt/writeVarInt/readUuid/writeUuid) — **ByteBuf الخام لا يملك readUtf/readVarInt في Netty لذا الترميز يدوي مضمّن هنا**.
  - `network/TeamDataPayload.java` — S2C snapshot كامل: (openScreen, status, hasTeam + بيانات الفريق [اسم/لون/نوع/هل مالك/أعضاء/رسائل/طلبات] أو قائمة كل الفرق [اسم/لون/نوع/عدد أعضاء]).
  - `network/TeamChatPayload.java` — S2C رسالة دردشة جديدة تُبث لكل الأعضاء المتصلين.
  - `client/ClientPayloadHandlers.java` — معالجات payloads على العميل: تحديث ClientTeamState + فتح/تحديث الشاشات.
  - `client/EliteTeamsClient.java` — زر "Teams" في الإنفنتوري (يرسل طلب menu للسيرفر فيرد الـ snapshot).
  - `client/gui/EliteScreen.java` — القاعدة: لوحة دائرية داكنة + dim + سطر حالة يتلاشى + drawTitle/drawFooter + isPauseScreen=false.
  - `client/gui/TeamScreen.java` — القائمة الرئيسية 280×420: بطاقتا CreateTeam وJoinTeam الكبيرتان في المنتصف (لمن لا يملك فريقاً).
  - `client/gui/CreateTeamScreen.java` — 280×420: حقل الاسم + شبكة 20 لوناً (5×4) + مفتاح Public/Pill Switch + زر Create + Back.
  - `client/gui/TeamChatScreen.java` — 340×420: شاشة الفريق الرئيسية (الدردشة): وجوه دائرية من سكنات اللاعبين + الاسم + (Owner ذهبي/Member رمادي) + نص الرسالة بلف سطرين + تمثيل تمرير + مربع كتابة + Send + زر Requests للمالك مع شارة عدد حمراء + زر Leave.
  - `client/gui/JoinTeamScreen.java` — 280×420: قائمة كل الفرق (اسم بلون الفريق + Public/Private + عدد الأعضاء) مع تمرير وقص؛ عام = انضمام فوري، خاص = إرسال طلب.
  - `client/gui/JoinRequestsScreen.java` — 280×420 (للمالك): كل طلب مع زر Accept أخضر وReject أحمر.
  - `client/gui/ClientTeamState.java` — كاش ثابت client-side لآخر snapshot + الرسائل الحية؛ كل الشاشات تقرأ منه كل إطار.
- **التخزين**: `world/eliteteams/teams.json` — يشمل الآن اللون والنوع والطلبات وسجل الدردشة.
- **آلية البيانات (Snapshot)**: أي فعل في الواجهة يرسل TeamActionPayload → الخادم ينفذ ويرد بـ TeamDataPayload كامل (مع openScreen يحدد الشاشة: 1=رئيسية 2=إنشاء 3=دردشة 4=انضمام؛ 0=مجرد تحديث) + بث الرسائل الجديدة عبر TeamChatPayload لكل الأعضاء المتصلين. الردود الخاطئة تصل كـ status داخل الـ snapshot وتظهر كسطر حالة في الشاشة نفسها (بدون الشات).
- **قرارات تصميم حالية**:
  - الخروج كمالك يحل الفريق (حالياً لا يوجد نقل ملكية).
  - الرتب حالياً رتبتان فقط: Owner (ذهبي) وMember (رمادي) — حسب طلب صاحب المشروع.
  - حد الأعضاء 50 لكل فريق (حماية أساسية).
  - رسائل الدردشة حتى 256 حرفاً، ويعرض منها لف حتى سطرين داخل البطاقة.
  - الأحرف غير المدعومة بخط Inter (مثل العربية) تُرسم بخط اللعبة الافتراضي كـ fallback تلقائي.

### ثانياً: دليل نظام GUI الحديث (ModernUI) — كيفية استخدامه في أي شاشة جديدة

> **هذا القسم هو المرجع الكامل لاستخدام نظام الواجهة الحديث. أي AI في محادثة مستقبلية يجب أن يقرأ هذا القسم أولاً قبل كتابة أي GUI للمود، ويجب أن يستخدم هذا النظام حصراً ولا يرجع أبداً لأزرار/رسم فانيلا البكسلي.**

**الفكرة المُستخلصة من ModernUI** (https://github.com/BloCamLimb/ModernUI-MC، ترخيص LGPL-3.0 — شيدراتنا منقولة منه مع تكييف الإشارة في التعليقات):
1. **رسم الأشكال عبر SDF (Signed Distance Field) داخل شيدرات GLSL**: كل fragment يحسب مسافته من حدود الشكل ثم تُنعَّم الحافة تحليلياً عبر مشتقات الشاشة `dFdx/dFdy` (دالة aastep). النتيجة: تقوس ناعم 100% بكسل-واحد عند أي GUI Scale وأي دقة شاشة — بلا أي بكسلة، تماماً كواجهات المواقع.
2. **خط TTF حقيقي (Inter)** يُرندر عبر Java2D بحجم جهاز دقيق (حجم GUI × GUI Scale) ويُرسم 1:1 مع بكسلات الجهاز عبر atlas بترشيح GL_LINEAR — نص ناعم كلياً بلا بكسلة، ولا يغير خط اللعبة الأصلي.

**ملفات النظام (لا تعدلها إلا لفهم أو توسعة مقصودة)**:
- `assets/eliteteams/shaders/core/modern_round_fill.{json,vsh,fsh}` — ملء مستطيل بتقوس: uniform `InnerRect` (vec4: المستطيل الداخلي = الشكل مقلصاً بنصف قطر الزاوية) + `Radius` (نصف قطر التقوس).
- `assets/eliteteams/shaders/core/modern_round_stroke.*` — حدود بتقوس: نفسه + `StrokeRadius` (نصف سماكة الحد).
- `assets/eliteteams/shaders/core/modern_line_fill.*` — كبسولة بين نقطتين (للأيقونات الخطية): uniform `LinePoints` (vec4: x1,y1,x2,y2) + `Radius` (نصف السماكة).
- `assets/eliteteams/shaders/core/modern_round_tex.*` — نسيج مقصوص بتقوس (للوجوه الدائرية): `InnerRect` + `Radius` + `UVMin`/`UVMax` (vec4) والـ UV يُشتق من موضع الـ fragment داخل الشكل.
- الـ vertex format لكل الشيدرات: **POSITION_TEX_COLOR** حيث TEX0 يمرر **الإحداثيات المحلية غير المحوّلة** (يُستخدم في معادلة SDF) بينما Position يمرر بالإحداثيات المحوّلة بالمصفوفة (ModelViewMat/ProjMat من النظام يطبقان الإسقاط). الـ vsh بسيط ويمرر f_Position = UV0 وf_Color = Color.

**واجهة الرسم في الجافا** (`client/modern/ModernGraphics.java`) — كلها تأخذ GuiGraphics وإحداثيات GUI عادية:
```java
ModernGraphics.fillRoundRect(graphics, x, y, w, h, radius, argbColor);        // ملء بتقوس ناعم
ModernGraphics.strokeRoundRect(graphics, x, y, w, h, radius, thickness, c);  // حدود بتقوس ناعم
ModernGraphics.fillLine(graphics, x1, y1, x2, y2, thickness, color);          // كبسولة (خط بأطراف دائرية)
ModernGraphics.fillCircle(graphics, cx, cy, radius, color);                    // دائرة
ModernGraphics.drawTexRoundRect(graphics, texLoc, x, y, w, h, radius, u0, v0, u1, v1, color, linearFilter); // نسيج مقصوص (مثال: وجه اللاعب)
```
- الشيدرات تُحمَّل lazily عند أول رسم عبر `ensureShaders()` باستخدام `new ShaderInstance(minecraft.getResourceManager(), "eliteteams:modern_round_fill", DefaultVertexFormat.POSITION_TEX_COLOR)`.
- تُضبط الـ uniforms عبر `shader.safeGetUniform("InnerRect").set(...)` بعد `shader.apply()` مباشرة قبل `BufferUploader.drawWithShader(...)` (نفس نمط vanilla في renderChunkLayer).
- الرسم: `Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR)` + رؤوس عبر `addVertex(matrix, x, y, 0).setUv(localX, localY).setColor(argb)`.

**الخط الحديث** (`client/modern/ModernFont.java`) — singleton عبر `ModernFont.get()` (thread الرسم فقط):
```java
ModernFont font = ModernFont.get();
float w = font.width("text", size);                  // قياس
float endX = font.draw(g, "text", x, baselineY, size, argb);  // رسم عند baseline (يرجع نهاية X)
font.drawTop(g, "text", x, topY, size, color);        // رسم من أعلى السطر
font.drawCentered(g, "text", centerX, baselineY, size, color);
float asc = font.ascent(size);  float desc = font.descent(size);   // قياسات
List<String> lines = font.splitLines(text, maxWidth, size);        // لف أسطر كلمات
font.supports(codepoint);  // هل الحرف مدعوم في Inter؟ (وإلا fallback لخط اللعبة تلقائياً داخل draw)
```
- الأحجام القياسية: FONT_SMALL=9، FONT_TEXT=10، FONT_SUB=12، FONT_TITLE=15، FONT_BIG=18 (من ModernTheme).
- آلية النعومة: كل glyph يُرندر بحجم `size × guiScale` بكسل جهاز ويُرسم بمقاس 1:1 (subpixel accumulation للـ advance) — لهذا الخط يبقى ناعماً في أي GUI Scale، وإذا غيّر اللاعب الـ GUI Scale يُعاد توليد الـ atlas تلقائياً (syncScale).
- الملف: `assets/eliteteams/font/inter-medium.otf` (خط Inter من ModernUI Fonts، ترخيص SIL OFL مرفق).

**الأيقونات الخطية** (`client/modern/Icons.java`) — مرسومة كلها بالكبسولة (نفس أسلوب ModernUI):
```java
Icons.draw(graphics, Icons.Type.PLUS, cx, cy, size, color, thickness); // size = عرض/ارتفاع صندوق الأيقونة
```
الأنواع المتاحة: PLUS, ARROW_RIGHT, ARROW_LEFT, ENTER, SEND, CHECK, CROSS, PERSON, PERSON_PLUS, LOCK, GLOBE, EXIT, CHAT, CROWN. لإضافة أيقونة جديدة: أضف enum + حالة switch ترسم كبسولات (fillLine) — لا صور ولا أطلس.

**الثيم والألوان** (`client/modern/ModernTheme.java`): كل ألوان النظام ثابتة هناك (PANEL_BG, CARD_BG, BUTTON_BG/HOVER/PRESSED, ACCENT ذهبي, ACCENT_BLUE, GREEN/RED, TEXT/TEXT_DIM/TEXT_HINT, RANK_OWNER ذهبي 0xFFF0B429, RANK_MEMBER رمادي 0xFF9AA0A6, أنصاف أقطار الزوايا RADIUS_PANEL=14/CARD=10/BUTTON=9/FIELD=8/SMALL=6). استخدم هذه الثوابت دائماً بدل أرقام سحرية.

**الويجتس الحديثة الجاهزة** (`client/widget/`):
- `ModernButton` — زر دائري hover متحرك سلس + أيقونة اختيارية: `new ModernButton(x, y, w, h, Component.literal("Text"), btn -> action()).accent()/.blue()/.icon(Icons.Type.X).fontSize(n)`. البانية `.accent()` تعطيه الذهبي الممتلئ، `.colors(bg, hover, pressed)` مخصص.
- `ModernToggleButton` — مفتاح Pill Switch (مثل مواقع حديثة) مع label.
- `ModernEditBox` — حقل إدخال حديث: `.hint(...).maxLength(n).onChange(runnable).setValue(s).value()`؛ يدعم كتابة/أسهم/Backspace/Delete/نسخ/لصق/نقر لتحريك المؤشر.
- `ColorSwatch` — خانة لون للشبكة (تُستخدم في شاشة الإنشاء).
- `TeamCardButton` — بطاقة إجراء كبيرة (أيقونة بدائرة + عنوان + وصف) للقائمة الرئيسية.
- `TeamListEntry` — صف فريق في قائمة JoinTeam (يدعم الرسم اليدوي مع التمرير: `.draw(g, mx, my, dt)` و `.hovered()` و `.press()` و `.position(x, y)`).

**كيف تبني شاشة جديدة بالنظام (الوصفة القياسية)**:
1. اعمل كلاساً يرث `EliteScreen` وحدد الأبعاد في constructor: `super(Component.literal("Title"), WIDTH, HEIGHT)`.
2. `layout()`: أنشئ الويجتس عبر addRenderableWidget (تُستدعى تلقائياً في init وعند rebuild).
3. `renderContent(GuiGraphics g, int mx, int my, float dt)`: ارسم النصوص/الرسومات الثابتة عبر ModernFont/ModernGraphics وdrawTitle/drawFooter — ترسم قبل الويجتس.
4. أرسل أفعالاً للخادم عبر `PacketDistributor.sendToServer(TeamActionPayload...)` والخادم يرد بـ snapshot يفتح/يحدث الشاشات (openScreen 1-4). أضف شاشة جديدة؟ أضف ثابت OPEN_X جديد في TeamDataPayload + حالة في ClientPayloadHandlers.handleTeamData.
5. بيانات حية: اقرأها من `ClientTeamState` كل إطار (تُحدَّث تلقائياً)؛ لو وصل snapshot والشاشة نفسها مفتوحة تُستدعى `onDataUpdated()` → override فيها `rebuild()` عند الحاجة.
6. القوائم الطويلة: ارسمها يدوياً في renderContent داخل `graphics.enableScissor(x1, y1, x2, y2)/disableScissor()` مع scrollOffset + `mouseScrolled` (انظر JoinTeamScreen كنموذج) — لا تضع widgets كثيرة خارج إطار اللوحة أبداً.
7. **ممنوع نهائياً**: استخدام Button/EditBox/رسم vanilla في شاشات المود (بكسلي)، أو `graphics.drawCenteredString(this.font, ...)` — دائماً ModernFont.

**نقاط تقنية مهمة اكتشفناها بالتجربة (مهم جداً عند التوسع)**:
- 1.21.1: DynamicTexture في `net.minecraft.client.renderer.texture` (ليس client.texture)، وترتيب `setPixelRGBA` هو نفس ترتيب ARGB في BufferedImage.getRGB مباشرة.
- Netty ByteBuf الخام لا يملك readUtf/readVarInt — استخدم دوال الترميز اليدوية الموجودة في TeamActionPayload.
- `graphics.enableScissor` يقص بحدود مستطيلة فقط — القص الدائري يتم عبر شيدر modern_round_tex.
- وجوه السكن: من `PlayerInfo.getSkin().texture()` ثم الرسم من منطقة الوجه (8,8)-(16,16) + طبقة القبعة (40,8)-(48,8) مع ترشيح NEAREST (سكنات اللعبة بكسلية بطبيعتها وهذا مقبول ومقصود للوجوه).
- uniforms الشيدر تُرفع عبر safeGetUniform().set() قبل drawWithShader — النمط الفانيلا المضمون.

---

## ⑤ المشاكل وحلولها

مشاكل واجهت أثناء التطوير وحلولها:

1. **مسار خاطئ لكلاس Tooltip**: الصحيح `net.minecraft.client.gui.components.Tooltip`.
2. **`player.server` غير موجود**: الصحيح `player.getServer().getPlayerList()`.
3. **فشل فك ترجمة Minecraft محلياً بسبب قلة الذاكرة**: كل البناء سحابياً على GitHub Actions (16GB هناك).
4. **خطأ مسار MenuProvider**: الصحيح `net.minecraft.world.MenuProvider`.
5. **خطأ Generics في ItemLore**: بناء القائمة بحلقة for مع `List<Component>` صراحة.
6. **درس مهم**: التحقق النهائي للملفات برمجياً وليس نصياً (الترويسات قد تظهر مشوهة في الطرفية).
7. **القائمة القديمة (AbstractContainerMenu) لم تكن تفتح**: استبدلت بشاشة Screen خالصة تُفتح عبر payload شبكي — لا حاجة لـ MenuType إطلاقاً.
8. **حساسية الأحرف في Brigadier**: literal("EliteTeams") يعمل فقط عند الكتابة بالضبط — وهذا المطلوب.
9. **@a/@s/@p/@e في اقتراحات invite**: الحل StringArgumentType.word() + suggest مخصص بأسماء المتصلين.
10. **إرسال payload من السيرفر**: عبر `PacketDistributor.sendToPlayer` وليس player.connection.send.
11. **استيراد منسي عند إعادة كتابة ملف كامل**: قارن الاستيرادات القديمة بالجديدة قبل الرفع.
12. **(المهمة الثالثة) `net.minecraft.client.texture.DynamicTexture` غير موجود في 1.21.1**: المسار الصحيح `net.minecraft.client.renderer.texture.DynamicTexture` (تغير بعد 1.21.2 إلى client.texture — انتبه عند دعم إصدارات أحدث).
13. **(المهمة الثالثة) تعارض اسم Font**: `java.awt.Font` و`net.minecraft.client.gui.Font` لا يمكن استيرادهما معاً — الحل: استيراد AWT Font (الأكثر استخداماً في ModernFont) وMC Font بالاسم الكامل في موضعه النادر، والعكس في باقي الملفات.
14. **(المهمة الثالثة) `UUID` غير مستورد في TeamActionPayload**: أخطاء "cannot find symbol" المتسلسلة في كل الملفات التابعة كانت سببها هذا الاستيراد المنسي في ملف واحد فقط — الدرس: خطأ cannot find symbol في ملفات كثيرة غالباً سببه ملف واحد فاشل في التبعية.
15. **(المهمة الثالثة) ByteBuf الخام لا يملك readVarInt/writeVarInt/readUtf/writeUtf**: هذه دوال FriendlyByteBuf من Minecraft وليست Netty — الحل: دوال ترميز VarInt وUTF-8 يدوية مضمّنة في TeamActionPayload (متوافقة مع ترميز Minecraft تماماً).
16. **(المهمة الثالثة) `NativeImage.setPixelABGR` غير موجودة في 1.21.1**: الصحيح `setPixelRGBA` وقيمتها بنفس ترتيب ARGB في BufferedImage.getRGB مباشرة (بلا تحويل قنوات).
17. **(المهمة الثالثة) lambda تشير لمتغير قبل اكتمال تهيئته**: `new ModernEditBox(...).onChange(() -> v = nameEdit.value())` ممنوع — افصل: عرّف المتغير أولاً ثم استدعِ onChange بعده.
18. **(المهمة الثالثة) استدعاء private من كلاس آخر يظهر كـ "cannot be applied to given types"**: رسالة مضللة — السبب الحقيقي private access؛ اجعل الدالة public إذا استُدعيت من command/كلاس آخر.
19. **(المهمة الثالثة) تسريب BufferBuilder عند دمج نص حديث مع fallback فانيلا**: عند رسم نص يحوي أحرفاً غير مدعومة يجب فتح/إغلاق الـ buffer lazily (افتحه فقط عند أول glyph حقيقي وأغلقه قبل fallback) وإلا بقيت حالة begin نشطة وأفسدت الرسم التالي.
20. *(تُضاف أي مشاكل جديدة هنا في المهام القادمة)*

---

## ⑥ التحديثات

### v1.2.0 — المهمة الثالثة (نظام الواجهة الحديث + نظام الفرق الكامل)
- **تكبير القائمة الرئيسية**: الطول ضُوعف (210→420) والعرض وسّع قليلاً (240→280).
- **نظام أزرار القائمة الرئيسية الجديد**: لاعب بلا فريق يرى بطاقتين كبيرتين بالمنتصف: CreateTeam (ذهبية بأيقونة +) وJoinTeam (زرقاء بأيقونة دخول) مع أيقونات وأوصاف — مصممة كلها بالثيم الجديد.
- **شاشة إنشاء فريق**: اسم الفريق + اختيار من **20 لوناً** + خيار **Public** (مفتاح Pill Switch، معطل افتراضياً = خاص) + زر إنشاء. العام يدخل بأي لاعب مباشرة عبر JoinTeam، والخاص يحتاج طلباً أو دعوة.
- **شاشة الفريق الرئيسية = دردشة جماعية خاصة**: كل رسالة في بطاقة تحوي وجهاً دائرياً من سكن المرسل + اسم المرسل + رتبته بين قوسين (Owner ذهبي / Member رمادي) + نص الرسالة، مع تمرير سلس ومتابعة تلقائية للأسفل وإرسال بزرر أو Enter.
- **شاشة JoinTeam**: كل الفرق المنشأة (اسم بلون الفريق + Public/Private + عدد الأعضاء) — العام انضمام فوري، الخاص يرسل طلب انضمام وينتظر موافقة المالك.
- **طلبات الانضمام**: زر Requests يظهر للمالك في دردشة الفريق مع شارة حمراء بعدد الطلبات؛ شاشة قبول/رفض لكل طلب.
- **نظام الواجهة الحديث (ModernUI)**: نقل نظام رسم Modern UI (SDF + AA تحليلي عبر dFdx/dFdy) — خلفيات بتقوس ناعم بلا بكسل إطلاقاً عند أي إعداد عرض + خط Inter حديث للقوائم فقط (لا يغير خط اللعبة) مع رندرة بحجم الجهاز لنعومة كاملة + أيقونات خطية ناعمة + أزرار/حقول/مفاتيح حديثة كلها مرسومة برمجياً. (الشيدرات منقولة من ModernUI بترخيص LGPL مع تكييف بنية MC، والخط Inter بترخيص OFL والترخيصان مرفقان).
- **شبكة بيانات كاملة**: snapshots شاملة، بث رسائل فوري لكل الأعضاء، سجل دردشة محفوظ (100 رسالة)، طلبات محفوظة، وردود حالة داخل الواجهة (بلا الحاجة للشات).
- **أوامر**: `/EliteTeams create` أصبح يقبل اختيارياً رقم اللون والنوع (public/private)، و`/EliteTeams info` تعرض النوع أيضاً.
- **المشاكل وحلولها**: انظر القسم ⑤ البنود 12-19.

### v1.1.0 — المهمة الثانية (ملاحظات صاحب المشروع)
- اقتراحات invite بأسماء المتصلين فقط، إصلاح فتح القائمة + تصميم أسود بحدود، تغيير بادئة الأوامر إلى EliteTeams.

### v1.0.0 — المهمة الأولى
- الهيكل الكامل: أوامر أساسية، قائمة أولية، دعوات قابلة للنقر، زر Teams في الإنفنتوري، حفظ JSON، بناء سحابي.

---

## ⑦ ملاحظات المستخدم التطويرية (خارطة طريق قابلة للتوسيع)

> هذه ملاحظات صاحب المشروع نفسه — النظام الحالي **خطوة بدائية جداً وسنطوره مهمة بعد مهمة**. أي مهمة قادمة تبني على هذه القائمة:

1. **النظام الحالي أساس قابل للتوسيع**: نظام الفرق (رتب/ألوان/نوع/دردشة/طلبات) مصمم ليُطوَّر تدريجياً — صاحب المشروع سيطلب التطوير مهمة بعد مهمة.
2. **رتب مستقبلية**: حالياً رتبتان فقط (Owner/Member) حسب طلبه الصريح؛ رتب وصلاحيات أكثر لاحقاً بالطلب.
3. **نظام الواجهة الحديث يجب أن يُستخدم في كل شاشة مستقبلية للمود** (القسم ④-ثانياً هو المرجع).
4. **ثيم GUI حديث تم**: الانتقال من ستايل بكسل ماينكرافت إلى ستايل حديث تم إنجازه في v1.2.0 (كان مؤجلاً من المهمة الثانية).
5. نقاط محتملة للطلبات القادمة (غير مؤكدة، تُضاف هنا عند الطلب): نقل ملكية الفريق بدل حله عند خروج المالك، ترقية رتب، إشعارات رسائل عند إغلاق الشاشة، إعدادات قابلة للتخصيص، حدود أعضاء قابلة للضبط.

---

## ⑧ ملاحظة اللغة والردود

- شرح هذا الملف بالعربية بالكامل، والردود على صاحب المشروع بالعربية دائماً.
- محتوى المود (رسائل، أسماء أزرار، تشانجلوج الإصدارات) بالإنجليزية الكاملة كما هو مطلوب.
