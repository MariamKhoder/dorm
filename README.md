# Dorm - Student Housing API

<div dir="rtl">

المشروع ده بنعمل فيه API لسكن الطلبة بـ Spring Boot و PostgreSQL. فيه **مباني**، وكل مبنى فيه **أوض**، وكل أوضة فيها **طلبة**.

المشروع تابع لكورس Java Spring مع المهندس محمد شهاب، وإحنا فريق من 3 أعضاء.

## الفكرة ببساطة

الطلب بيعدي على 4 خطوات، زي طلب في مطعم:

</div>

<div dir="ltr">

```
Client (Postman) -> Controller -> Service -> Repository -> Database
```

</div>

<div dir="rtl">

| في المطعم | في المشروع | بيعمل إيه |
|---|---|---|
| الجرسون | Controller | بياخد الطلب ويرجّع الرد |
| الشيف | Service | هو اللي بيقرر "ينفع ولا لأ" (القواعد و 404 و 409) |
| أمين المخزن | Repository | بيجيب ويحط في الداتابيز |
| كارت وصف الجدول | Entity | الجدول بس مكتوب بالجافا |
| الطبق اللي بيتقدم | DTO | اللي بنبعته للعميل بدل الـ Entity |

## إزاي تشغّل المشروع على جهازك

بتعملها مرة واحدة بس:

1. نزّل PostgreSQL (فيه pgAdmin معاه).
2. افتح pgAdmin وافتح Query Tool على داتابيز `postgres`، ونفّذ السطرين **واحد واحد** (F5 بعد كل سطر):

</div>

<div dir="ltr">

```sql
CREATE USER dorm WITH PASSWORD 'dorm';
CREATE DATABASE dorm OWNER dorm;
```

</div>

<div dir="rtl">

3. اعمل اتصال جديد في pgAdmin بالبيانات دي:
   Host: `localhost` / Port: `5432` / Database: `dorm` / Username: `dorm` / Password: `dorm`
4. افتح Query Tool على داتابيز `dorm` **من الاتصال ده**، والصق محتوى `schema.sql` (من فولدر `05-dorm` في ريبو المهندس محمد شهاب)، ونفّذه.
5. اعمل `git clone` للريبو وافتحه في IntelliJ.
6. شغّل `DormApplication`. لو ظهر `Started DormApplication` من غير أخطاء يبقى جهازك جاهز.

لو بورت `8080` مشغول عندك، غيّره من إعدادات التشغيل في IntelliJ (VM options: `-Dserver.port=8081`). **متعدّلش** في `application.properties` عشان ميتأثرش حد.

## المراحل اللي ماشيين عليها

| المرحلة | الاسم | بنعمل فيها إيه |
|---|---|---|
| 0 | التجهيز | المشروع والداتابيز والريبو والـ README والأخطاء المشتركة |
| 1 | Mapping | Entity و Repository لكل جدول، وأي عمود آخره `_id` بنعمله `@ManyToOne`. والتطبيق لازم يقوم بـ `ddl-auto=validate` |
| 2 | CRUD | لكل Entity: DTOs و Service و Controller (GET all, GET by id, POST, PUT, DELETE) مع الـ validation |
| 3 | القواعد | قواعد الـ 409 والـ endpoints الخاصة بكل Entity |
| 4 | التسليم | Postman collection فيها كل الـ endpoints وحالة لكل error، ومراجعة الـ commits |

## مين بيعمل إيه

### العضو 1: Building

- **مرحلة 0:** المشروع والريبو والـ README والأخطاء المشتركة.
- **مرحلة 1:** `Building` و `BuildingRepository`.
- **مرحلة 2:** CRUD للمباني. الاسم مطلوب، وعدد الأدوار من 1 لـ 20.
- **مرحلة 3:** مسح مبنى فيه أوض يرجع 409.
- **مرحلة 4:** Postman collection و README.

### العضو 2: Room

- **مرحلة 1:** `Room` و `RoomRepository` (فيه `existsByBuildingId` و `findByBuildingId`).
- **مرحلة 2:** CRUD للأوض. رقم الأوضة مطلوب، والسراير من 1 لـ 6، و `buildingId` لازم يكون موجود وإلا 404.
- **مرحلة 3:**
  - رقم الأوضة ميتكررش (409).
  - متقللش السراير لأقل من عدد الساكنين (409).
  - `GET /api/rooms?free=true`
  - `GET /api/buildings/{id}/rooms`
  - عدد السراير الفاضية يظهر في الـ response.
  - مسح أوضة فيها طلبة يرجع 409.
- **مرحلة 4:** تجربة كل الـ endpoints.

### العضو 3: Student

- **مرحلة 1:** `Student` و `StudentRepository` (فيه `countByRoomId` و `existsByRoomId`).
- **مرحلة 2:** CRUD للطلبة. الاسم والكلية مطلوبين، والرقم الجامعي 8 أرقام، و `roomId` لازم يكون موجود وإلا 404.
- **مرحلة 3:**
  - الرقم الجامعي ميتكررش (409).
  - الأوضة متاخدش طلبة أكتر من سرايرها (409).
  - `PUT /api/students/{id}/room` لنقل طالب (نفس الأوضة 409، أوضة ممتلئة 409).
  - `GET /api/rooms/{id}/students`
- **مرحلة 4:** مراجعة الـ commits والتسليم.

## إزاي بنشتغل على Git

- محدش يكتب على `main` مباشرة.
- كل واحد بيعمل branch لكل مرحلة، مثلًا: `feature/room` أو `feature/student-crud`.
- كل واحد يشتغل في ملفاته بس. الملفات المشتركة (`pom.xml` و `application.properties` والأخطاء المشتركة) نقول للباقي قبل ما نغيّر فيها.
- كل خطوة commit لوحدها، والرسالة تقول عملنا إيه، مثلًا: `Add Room entity`.
- قبل ما تبدأ مرحلة جديدة: ارجع لـ `main` واعمل `git pull`.
- لما تخلص: ارفع الـ branch وافتح Pull Request على `main` وعمل Merge.

</div>

<div dir="ltr">

```bash
git checkout main
git pull
git checkout -b feature/room-crud
git add .
git commit -m "Add RoomService"
git push -u origin feature/room-crud
```

</div>

<div dir="rtl">

## قواعد الـ API

- POST يرجع **201**، و DELETE يرجع **204**.
- id مش موجود يرجع **404**.
- بيانات غلط في الـ request ترجع **400** ومعاها أسماء الـ fields الغلط.
- مسح حاجة فيه حاجات تانية بتشاور عليها يرجع **409** برسالة مفهومة.
- مبنرجّعش الـ Entity للعميل، بنستخدم DTO.

## Postman

عملنا Collection اسمها `Dorm API` فيها 3 فولدرات: `Buildings` و `Rooms` و `Students`. كل واحد فينا بيحط طلباته في فولدره، والعنوان بنكتبه دايمًا بالشكل ده:

</div>

<div dir="ltr">

```
{{baseUrl}}/api/buildings
```

</div>

<div dir="rtl">

المتغير `baseUrl` قيمته `http://localhost:8080`. لو بورتك مختلف، اعمل Environment خاص بيك في Postman وحط فيه `baseUrl` بالبورت بتاعك.

</div>