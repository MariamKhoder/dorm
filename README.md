# Dorm - Student Housing API

<div dir="rtl">

API مبني بـ Spring Boot و PostgreSQL لإدارة سكن الطلبة: **مباني** فيها **أوض** فيها **طلبة**.

## فكرة المشروع

الطلب بيمشي زي طلب في مطعم:

</div>

<div dir="ltr">

```
Client (Postman) -> Controller -> Service -> Repository -> Database
```

</div>

<div dir="rtl">

| في المطعم | في المشروع | بيعمل إيه |
|---|---|---|
| الجرسون | Controller | بيستقبل الطلب ويرجّع الرد |
| الشيف | Service | بيقرر "ينفع ولا لأ" (القواعد و404 و409) |
| أمين المخزن | Repository | بيجيب ويحط في الداتابيز |
| كارت وصف الجدول | Entity | شكل الجدول في الجافا |
| الطبق اللي بيتقدم | DTO | الشكل اللي بنبعته للعميل بدل الـ Entity |

## تجهيز الجهاز

بيتعمل مرة واحدة عند كل عضو:

1. تثبيت PostgreSQL (مع pgAdmin).
2. في pgAdmin، افتح Query Tool على داتابيز `postgres`، ونفّذ السطرين **واحد واحد** (F5 بعد كل واحد):

</div>

<div dir="ltr">

```sql
CREATE USER dorm WITH PASSWORD 'dorm';
CREATE DATABASE dorm OWNER dorm;
```

</div>

<div dir="rtl">

3. اعمل اتصال جديد باسم `dorm-local`، وبياناته:
   Host: `localhost` / Port: `5432` / Database: `dorm` / Username: `dorm` / Password: `dorm`
4. افتح Query Tool على داتابيز `dorm` من الاتصال ده، والصق محتوى `schema.sql` (فولدر `05-dorm` في ريبو الدكتور)، ونفّذه.
5. اعمل `git clone` للريبو وافتحه في IntelliJ.
6. شغّل `DormApplication`. لو ظهر `Started DormApplication` من غير أخطاء، الجهاز جاهز.

## المراحل

| المرحلة | الاسم | المطلوب |
|---|---|---|
| 0 | التجهيز | المشروع والداتابيز والريبو والـ README والأخطاء المشتركة |
| 1 | Mapping | Entity و Repository لكل جدول، بـ `@ManyToOne` لأي عمود آخره `_id`، والتطبيق يقوم بـ `ddl-auto=validate` |
| 2 | CRUD | لكل entity: DTOs و Service و Controller (GET all, GET by id, POST, PUT, DELETE) مع الـ validation |
| 3 | القواعد | قواعد الـ 409 والـ endpoints الخاصة بكل entity |
| 4 | التسليم | Postman collection فيها كل endpoint وحالة لكل error، ومراجعة الـ commits |

## تقسيم الشغل

### العضو 1: Building

- **مرحلة 0:** المشروع والريبو والـ README والأخطاء المشتركة.
- **مرحلة 1:** `Building` entity و `BuildingRepository`.
- **مرحلة 2:** CRUD للمباني. الاسم مطلوب، وعدد الأدوار من 1 لـ 20.
- **مرحلة 3:** مسح مبنى فيه أوض يرجع 409.
- **مرحلة 4:** Postman collection و README.

### العضو 2: Room

- **مرحلة 1:** `Room` entity و `RoomRepository` (مع `existsByBuildingId` و `findByBuildingId`).
- **مرحلة 2:** CRUD للأوض. رقم الأوضة مطلوب، والسراير من 1 لـ 6، و`buildingId` لازم يكون موجود وإلا 404.
- **مرحلة 3:**
    - رقم الأوضة ميتكررش (409).
    - متقللش السراير لأقل من عدد الساكنين (409).
    - `GET /api/rooms?free=true`
    - `GET /api/buildings/{id}/rooms`
    - عدد السراير الفاضية في الـ response.
    - مسح أوضة فيها طلبة يرجع 409.
- **مرحلة 4:** تجربة كل الـ endpoints.

### العضو 3: Student

- **مرحلة 1:** `Student` entity و `StudentRepository` (مع `countByRoomId` و `existsByRoomId`).
- **مرحلة 2:** CRUD للطلبة. الاسم والكلية مطلوبين، والرقم الجامعي 8 أرقام، و`roomId` لازم يكون موجود وإلا 404.
- **مرحلة 3:**
    - الرقم الجامعي ميتكررش (409).
    - الأوضة متخدش طلبة أكتر من سرايرها (409).
    - `PUT /api/students/{id}/room` لنقل طالب (نفس الأوضة 409، أوضة ممتلئة 409).
    - `GET /api/rooms/{id}/students`
- **مرحلة 4:** مراجعة الـ commits والتسليم.

## قواعد الـ Git

- محدش يكتب على `main` مباشرة.
- كل عضو له branch: `feature/building` أو `feature/room` أو `feature/student`.
- كل عضو يعدّل في ملفاته بس. الملفات المشتركة (`pom.xml` و `application.properties` والأخطاء المشتركة) نقول للباقي قبل تغييرها.
- كل خطوة commit لوحدها برسالة تقول عملنا إيه، مثلًا: `Add Room entity`.
- قبل ما تبدأ: `git pull origin main`.
- بعد ما تخلص: ارفع الـ branch وافتح Pull Request على `main`.

</div>

<div dir="ltr">

```bash
git checkout -b feature/room
git add .
git commit -m "Add Room entity"
git push -u origin feature/room
```

</div>

<div dir="rtl">

## قواعد الـ API

- POST يرجع **201**، و DELETE يرجع **204**.
- id مش موجود يرجع **404**.
- بيانات غلط في الـ request ترجع **400** ومعاها أسماء الـ fields.
- مسح حاجة فيه حاجات تانية بتشاور عليها يرجع **409** برسالة مفهومة.
- ممنوع نرجّع الـ Entity للعميل، نستخدم DTO.

</div>