# 体育场馆预约 Android App 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 开发一款类似"群体通"的体育场馆预约 Android App，支持用户浏览场馆、预约场次、模拟支付、订单管理，以及场馆管理员和超级后台功能。

**Architecture:** MVP + Repository 三层架构。View 层负责 UI 展示，Presenter 层处理业务逻辑，Repository 层封装本地 JSON 数据访问。订单状态机管理预约生命周期，SharedPreferences 管理登录态和数据持久化。

**Tech Stack:** Java 8+, Android SDK 24-34, XML Layouts, Material Design, Gson, Glide, ViewPager2, RecyclerView, FlexboxLayout

---

## 文件结构总览

```
app/
├── build.gradle
├── src/main/
│   ├── AndroidManifest.xml
│   ├── res/
│   │   ├── values/
│   │   │   ├── colors.xml
│   │   │   ├── strings.xml
│   │   │   ├── themes.xml
│   │   │   └── styles.xml
│   │   ├── drawable/
│   │   │   ├── bg_venue_basketball.xml
│   │   │   ├── bg_venue_football.xml
│   │   │   ├── bg_venue_badminton.xml
│   │   │   ├── bg_venue_swimming.xml
│   │   │   ├── bg_venue_tennis.xml
│   │   │   ├── bg_venue_tabletennis.xml
│   │   │   ├── ic_person.xml
│   │   │   ├── bg_button_primary.xml
│   │   │   ├── bg_card_venue.xml
│   │   │   └── indicator_selected.xml / indicator_unselected.xml
│   │   ├── layout/
│   │   │   ├── activity_login.xml
│   │   │   ├── activity_main.xml
│   │   │   ├── activity_venue_list.xml
│   │   │   ├── item_venue_card.xml
│   │   │   ├── activity_venue_detail.xml
│   │   │   ├── item_session_grid.xml
│   │   │   ├── dialog_booking_confirm.xml
│   │   │   ├── dialog_payment.xml
│   │   │   ├── activity_order_list.xml
│   │   │   ├── item_order_card.xml
│   │   │   ├── activity_profile.xml
│   │   │   ├── activity_admin_venue.xml
│   │   │   ├── activity_admin_order.xml
│   │   │   └── activity_super_admin.xml
│   │   └── raw/
│   │       ├── users.json
│   │       ├── venues.json
│   │       ├── sessions.json
│   │       └── orders.json
│   └── java/com/example/sportsvenuebooking/
│       ├── AppApplication.java
│       ├── model/   (8 files)
│       ├── utils/   (6 files)
│       ├── data/    (1 file)
│       ├── repository/ (6 files)
│       ├── contract/ (6 files)
│       ├── view/    (12 files)
│       └── presenter/ (7 files)
├── build.gradle (root)
└── settings.gradle
```

---

## Phase 1: 项目搭建 & 工程配置

### Task 1: 创建 Gradle 项目骨架

**Files:**
- Create: `settings.gradle`
- Create: `build.gradle` (root)
- Create: `app/build.gradle`
- Create: `gradle.properties`

- [ ] **Step 1: Write settings.gradle**

```groovy
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolution {
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "SportsVenueBooking"
include ':app'
```

- [ ] **Step 2: Write root build.gradle**

```groovy
plugins {
    id 'com.android.application' version '8.2.0' apply false
}
```

- [ ] **Step 3: Write app/build.gradle**

```groovy
plugins {
    id 'com.android.application'
}

android {
    namespace 'com.example.sportsvenuebooking'
    compileSdk 34

    defaultConfig {
        applicationId "com.example.sportsvenuebooking"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0"
    }

    buildTypes {
        release {
            minifyEnabled false
        }
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'androidx.viewpager2:viewpager2:1.0.0'
    implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'
    implementation 'androidx.cardview:cardview:1.0.0'
    implementation 'com.github.bumptech.glide:glide:4.16.0'
    annotationProcessor 'com.github.bumptech.glide:compiler:4.16.0'
    implementation 'com.google.code.gson:gson:2.10.1'
    implementation 'com.google.android.flexbox:flexbox:3.0.0'
}
```

- [ ] **Step 4: Write gradle.properties**

```properties
android.useAndroidX=true
android.enableJetifier=true
org.gradle.jvmargs=-Xmx2048m
```

---

### Task 2: 创建 AndroidManifest.xml

**Files:**
- Create: `app/src/main/AndroidManifest.xml`

- [ ] **Step 1: Write AndroidManifest.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:name=".AppApplication"
        android:allowBackup="true"
        android:label="@string/app_name"
        android:theme="@style/Theme.SportsVenueBooking">
        <activity
            android:name=".view.login.LoginActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        <activity android:name=".view.MainActivity" />
        <activity android:name=".view.venue.VenueListActivity" />
        <activity android:name=".view.venue.VenueDetailActivity" />
        <activity android:name=".view.booking.BookingActivity" />
        <activity android:name=".view.order.OrderListActivity" />
        <activity android:name=".view.profile.ProfileActivity" />
        <activity android:name=".view.admin.AdminVenueActivity" />
        <activity android:name=".view.admin.AdminOrderActivity" />
        <activity android:name=".view.admin.SuperAdminActivity" />
    </application>
</manifest>
```

---

## Phase 2: 资源文件 (Resources)

### Task 3: 创建 colors.xml, strings.xml, themes.xml, styles.xml

- [ ] **Step 1: Write colors.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="primary">#1565C0</color>
    <color name="primary_dark">#0D47A1</color>
    <color name="secondary">#00897B</color>
    <color name="secondary_dark">#00695C</color>
    <color name="background">#F5F7FA</color>
    <color name="card_white">#FFFFFF</color>
    <color name="text_primary">#212121</color>
    <color name="text_secondary">#757575</color>
    <color name="divider">#E0E0E0</color>
    <color name="warning_red">#D32F2F</color>
    <color name="success_green">#43A047</color>
    <color name="session_available">#E8F5E9</color>
    <color name="session_full">#FFEBEE</color>
</resources>
```

- [ ] **Step 2: Write strings.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">体育场馆预约</string>
    <string name="login_title">体育场馆预约平台</string>
    <string name="phone_hint">请输入账号</string>
    <string name="password_hint">请输入密码</string>
    <string name="login_btn">登 录</string>
    <string name="remember_password">记住密码</string>
    <string name="auto_login">自动登录</string>
    <string name="tab_venues">场馆</string>
    <string name="tab_orders">订单</string>
    <string name="tab_profile">我的</string>
    <string name="search_hint">搜索场馆名称</string>
    <string name="all_types">全部</string>
    <string name="booking_confirm">确认预约</string>
    <string name="pay_now">立即支付</string>
    <string name="cancel_order">取消订单</string>
    <string name="apply_refund">申请退款</string>
    <string name="confirm_use">确认使用</string>
    <string name="logout">退出登录</string>
    <string name="switch_account">切换账号</string>
    <string name="venue_detail">场馆详情</string>
    <string name="my_orders">我的订单</string>
    <string name="sessions">可预约场次</string>
</resources>
```

- [ ] **Step 3: Write themes.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.SportsVenueBooking" parent="Theme.MaterialComponents.Light.NoActionBar">
        <item name="colorPrimary">@color/primary</item>
        <item name="colorPrimaryDark">@color/primary_dark</item>
        <item name="colorAccent">@color/secondary</item>
        <item name="android:windowBackground">@color/background</item>
    </style>
</resources>
```

- [ ] **Step 4: Write styles.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="CardView.Venue">
        <item name="cardCornerRadius">12dp</item>
        <item name="cardElevation">4dp</item>
        <item name="cardBackgroundColor">@color/card_white</item>
    </style>
    <style name="Button.Primary" parent="Widget.MaterialComponents.Button">
        <item name="backgroundTint">@color/primary</item>
        <item name="android:textColor">@android:color/white</item>
        <item name="cornerRadius">8dp</item>
    </style>
    <style name="Button.Danger" parent="Widget.MaterialComponents.Button">
        <item name="backgroundTint">@color/warning_red</item>
        <item name="android:textColor">@android:color/white</item>
        <item name="cornerRadius">8dp</item>
    </style>
    <style name="Button.Secondary" parent="Widget.MaterialComponents.Button">
        <item name="backgroundTint">@color/secondary</item>
        <item name="android:textColor">@android:color/white</item>
        <item name="cornerRadius">8dp</item>
    </style>
</resources>
```

---

### Task 4: 创建 Drawable 资源

**Files:** `app/src/main/res/drawable/` 下 11 个文件

- [ ] **Step 1-6: 创建 6 个场馆背景渐变 drawable**

每个文件格式如下(以篮球为例):
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient android:startColor="#FF6F00" android:endColor="#FF8F00" android:angle="45"/>
    <corners android:radius="12dp"/>
</shape>
```

6个文件及渐变色:
| 文件 | startColor | endColor |
|------|-----------|----------|
| bg_venue_basketball.xml | #FF6F00 | #FF8F00 |
| bg_venue_football.xml | #2E7D32 | #43A047 |
| bg_venue_badminton.xml | #00695C | #00897B |
| bg_venue_swimming.xml | #01579B | #0288D1 |
| bg_venue_tennis.xml | #558B2F | #827717 |
| bg_venue_tabletennis.xml | #4A148C | #7B1FA2 |

- [ ] **Step 7: bg_button_primary.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/primary"/>
    <corners android:radius="8dp"/>
</shape>
```

- [ ] **Step 8: bg_date_selected.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/primary"/>
    <corners android:radius="8dp"/>
</shape>
```

- [ ] **Step 9: indicator_selected.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/primary"/>
    <size android:width="8dp" android:height="8dp"/>
</shape>
```

- [ ] **Step 10: indicator_unselected.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="@color/divider"/>
    <size android:width="8dp" android:height="8dp"/>
</shape>
```

- [ ] **Step 11: ic_person.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#757575"
        android:pathData="M12,12c2.21,0 4,-1.79 4,-4s-1.79,-4 -4,-4 -4,1.79 -4,4 1.79,4 4,4zM12,14c-2.67,0 -8,1.34 -8,4v2h16v-2c0,-2.66 -5.33,-4 -8,-4z"/>
</vector>
```

---

### Task 5: 创建 Mock JSON 数据

- [ ] **Step 1: res/raw/users.json**
```json
[
  {"id":"u001","name":"张三","phone":"user1","password":"123456","role":"USER","avatar":""},
  {"id":"u002","name":"李四","phone":"user2","password":"123456","role":"USER","avatar":""},
  {"id":"u003","name":"王馆长","phone":"admin1","password":"123456","role":"VENUE_ADMIN","venueId":"v001","avatar":""},
  {"id":"u004","name":"陈经理","phone":"admin2","password":"123456","role":"VENUE_ADMIN","venueId":"v004","avatar":""},
  {"id":"u005","name":"系统管理员","phone":"super","password":"admin888","role":"SUPER_ADMIN","avatar":""}
]
```

- [ ] **Step 2: res/raw/venues.json**
```json
[
  {"id":"v001","name":"天河体育中心篮球馆","type":"BASKETBALL","address":"广州市天河区体育西路299号","phone":"020-12345678","images":["bg_venue_basketball"],"facilities":["更衣室","淋浴","停车场","免费WiFi"],"latitude":23.1291,"longitude":113.3192,"description":"国际标准木地板球场，4块全场"},
  {"id":"v002","name":"奥体中心羽毛球场","type":"BADMINTON","address":"广州市黄埔区奥体路818号","phone":"020-87654321","images":["bg_venue_badminton"],"facilities":["更衣室","淋浴","器材租赁","停车场"],"latitude":23.1400,"longitude":113.4100,"description":"专业塑胶场地，8块场"},
  {"id":"v003","name":"越秀山游泳馆","type":"SWIMMING","address":"广州市越秀区解放北路960号","phone":"020-33335555","images":["bg_venue_swimming"],"facilities":["更衣室","淋浴","储物柜","停车场"],"latitude":23.1410,"longitude":113.2660,"description":"50米标准恒温泳池，3条泳道"},
  {"id":"v004","name":"大学城足球场","type":"FOOTBALL","address":"广州市番禺区大学城外环西路100号","phone":"020-22224444","images":["bg_venue_football"],"facilities":["更衣室","淋浴","停车场"],"latitude":23.0500,"longitude":113.3800,"description":"FIFA标准天然草皮，2块全场"},
  {"id":"v005","name":"市体育馆网球场","type":"TENNIS","address":"广州市天河区体育西路50号","phone":"020-11112222","images":["bg_venue_tennis"],"facilities":["更衣室","淋浴","器材租赁","灯光"],"latitude":23.1310,"longitude":113.3180,"description":"专业硬地场，夜间灯光，6块场"},
  {"id":"v006","name":"珠江新城乒乓馆","type":"TABLE_TENNIS","address":"广州市天河区花城大道88号","phone":"020-99998888","images":["bg_venue_tabletennis"],"facilities":["更衣室","器材租赁","空调"],"latitude":23.1200,"longitude":113.3250,"description":"专业比赛级球桌，10张台"}
]
```

- [ ] **Step 3: res/raw/orders.json** (初始空数组)
```json
[]
```

- [ ] **Step 4: res/raw/sessions.json** (示例数据，实际批量生成逻辑见 Task 14)
```json
[
  {"id":"s001","venueId":"v001","date":"2026-05-23","startTime":"08:00","endTime":"09:30","price":30,"totalCount":4,"bookedCount":1,"status":"AVAILABLE"},
  {"id":"s002","venueId":"v001","date":"2026-05-23","startTime":"09:30","endTime":"11:00","price":30,"totalCount":4,"bookedCount":0,"status":"AVAILABLE"},
  {"id":"s003","venueId":"v001","date":"2026-05-23","startTime":"11:00","endTime":"12:30","price":30,"totalCount":4,"bookedCount":4,"status":"FULL"}
]
```
> 完整 252 条记录在 Repository 初始化时通过 generateSessions() 方法动态补全。

## Phase 3: Model 层 (POJOs and Enums)

### Task 6: 数据模型类 (8 files)

**Directory:** app/src/main/java/com/example/sportsvenuebooking/model/

创建以下8个文件：UserRole.java, VenueType.java, OrderStatus.java, PaymentMethod.java, User.java, Venue.java, Session.java, Order.java

所有 POJO 包含完整的 Getters/Setters, 字段定义见设计规格书 Section 4。

关键代码：


## Phase 3: Model 层 (POJOs & Enums)

### Task 6: 创建数据模型类 (8 files)

**Directory:** `app/src/main/java/com/example/sportsvenuebooking/model/`

- [ ] **Step 1: UserRole.java**
```java
package com.example.sportsvenuebooking.model;
public enum UserRole { USER, VENUE_ADMIN, SUPER_ADMIN }
```

- [ ] **Step 2: VenueType.java**
```java
package com.example.sportsvenuebooking.model;

public enum VenueType {
    BASKETBALL("篮球"), FOOTBALL("足球"), BADMINTON("羽毛球"),
    TABLE_TENNIS("乒乓球"), TENNIS("网球"), SWIMMING("游泳"), GYM("健身房");

    private final String displayName;
    VenueType(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
```

- [ ] **Step 3: OrderStatus.java**
```java
package com.example.sportsvenuebooking.model;

public enum OrderStatus {
    PENDING("待支付"), CONFIRMED("已确认"), USED("已使用"),
    CANCELLED("已取消"), REFUNDING("退款中"), REFUNDED("已退款");

    private final String displayName;
    OrderStatus(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
```

- [ ] **Step 4: PaymentMethod.java**
```java
package com.example.sportsvenuebooking.model;

public enum PaymentMethod {
    WECHAT("微信支付"), ALIPAY("支付宝");
    private final String displayName;
    PaymentMethod(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
```

- [ ] **Step 5: User.java** - 字段: id, name, phone, password, role(UserRole), venueId, avatar。含完整 getters/setters，无参构造函数，全参构造函数。

- [ ] **Step 6: Venue.java** - 字段: id, name, type(VenueType), address, phone, images(List\<String\>), facilities(List\<String\>), latitude, longitude, description。完整 getters/setters。

- [ ] **Step 7: Session.java** - 字段: id, venueId, date, startTime, endTime, price(double), totalCount(int), bookedCount(int), status(String)。方法: `isFull()` 返回 `bookedCount >= totalCount`，`isAvailable()` 返回 `status=="AVAILABLE" && !isFull()`。

- [ ] **Step 8: Order.java** - 字段: id, userId, sessionId, venueId, venueName, venueType, date, startTime, endTime, amount(double), status(OrderStatus), paymentMethod(PaymentMethod), createTime, payTime。完整 getters/setters。

---

## Phase 4: Utils 工具层

### Task 7: 创建工具类 (6 files)

**Directory:** `app/src/main/java/com/example/sportsvenuebooking/utils/`

- [ ] **Step 1: Constants.java** — SP keys (SP_NAME, KEY_USER_JSON, KEY_ORDERS_JSON, KEY_REMEMBER_PWD, KEY_AUTO_LOGIN, KEY_SAVED_ACCOUNT, KEY_SAVED_PASSWORD)，时段数组 TIME_SLOTS/START_TIMES/END_TIMES（6个时段: 08:00-09:30, 09:30-11:00, 11:00-12:30, 14:00-15:30, 15:30-17:00, 18:00-19:30）。

- [ ] **Step 2: DateUtils.java**
```java
package com.example.sportsvenuebooking.utils;

import java.text.SimpleDateFormat;
import java.util.*;

public class DateUtils {
    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);
    private static final SimpleDateFormat DATETIME_FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);

    public static List<String> getNext7Days() {
        List<String> days = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 7; i++) {
            days.add(DATE_FMT.format(cal.getTime()));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return days;
    }

    public static String getToday() { return DATE_FMT.format(new Date()); }
    public static String getNow() { return DATETIME_FMT.format(new Date()); }

    public static String formatDate(String dateStr) {
        try {
            Date date = DATE_FMT.parse(dateStr);
            SimpleDateFormat fmt = new SimpleDateFormat("MM月dd日 EEEE", Locale.CHINA);
            return fmt.format(date);
        } catch (Exception e) { return dateStr; }
    }

    public static boolean isBeforeNow(String date, String time) {
        String now = DATETIME_FMT.format(new Date());
        String target = date + " " + time + ":00";
        return target.compareTo(now) < 0;
    }
}
```

- [ ] **Step 3: IdGenerator.java**
```java
package com.example.sportsvenuebooking.utils;
import java.util.UUID;

public class IdGenerator {
    public static String generateOrderId() { return "ORD" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(); }
    public static String generateSessionId() { return "SES" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(); }
}
```

- [ ] **Step 4: JsonUtils.java**
```java
package com.example.sportsvenuebooking.utils;

import android.content.Context;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.util.List;
import java.util.stream.Collectors;

public class JsonUtils {
    private static final Gson gson = new Gson();

    public static String readRawJson(Context context, int rawResId) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(context.getResources().openRawResource(rawResId)))) {
            return reader.lines().collect(Collectors.joining("\n"));
        } catch (Exception e) { return ""; }
    }

    public static <T> List<T> parseList(String json, Class<T> clazz) {
        Type listType = TypeToken.getParameterized(List.class, clazz).getType();
        return gson.fromJson(json, listType);
    }

    public static String toJson(Object obj) { return gson.toJson(obj); }
    public static <T> T fromJson(String json, Class<T> clazz) { return gson.fromJson(json, clazz); }
}
```

- [ ] **Step 5: SessionConflictChecker.java** — 核心冲突检测。方法 `check(Session target, List<Order> userOrders)` 返回 null（通过）或错误信息字符串。检查项: (1) `session.isFull()` → "该场次已约满" (2) `status=="FULL"` → "该场次已满" (3) `isBeforeNow(date, startTime)` → "该场次已过期" (4) 遍历用户有效订单检测时间重叠 → "该时段与您已有预约冲突"。时间重叠判定: `s1 < e2 && s2 < e1`。

- [ ] **Step 6: OrderStateMachine.java** — 状态机：`canTransition(order, action)` 校验合法性，`transition(order, action)` 执行转移。Action 枚举: PAY, CANCEL, REQUEST_REFUND, APPROVE_REFUND, CONFIRM_USE。合法转移: PAY(CONFIRMED→仅从PENDING), CANCEL(CANCELLED→仅从PENDING), REQUEST_REFUND(REFUNDING→仅从CONFIRMED且未过期), APPROVE_REFUND(REFUNDED→仅从REFUNDING), CONFIRM_USE(USED→仅从CONFIRMED)。

---

## Phase 5: Data & Repository 层

### Task 8: SessionManager

**File:** `app/src/main/java/com/example/sportsvenuebooking/data/SessionManager.java`

封装 SharedPreferences 操作。方法: saveUser/clearUser/getCurrentUser/isLoggedIn（用户会话），saveRememberPassword/getSavedAccount/getSavedPassword/isRememberPassword（记住密码），setAutoLogin/isAutoLogin，saveOrdersJson/getOrdersJson（订单伪持久化），clearAll。

### Task 9: Repository 层 (5 files)

**Directory:** `app/src/main/java/com/example/sportsvenuebooking/repository/`

- [ ] **Step 1: LocalJsonDataSource.java** — 核心数据源单例。构造时从 `res/raw/` 读取 users.json, venues.json, sessions.json 并缓存。若 sessions 为空则调用 `generateAllSessions()` 动态生成 6场馆×7天×6时段=252条场次。提供 `simulateDelay(Runnable)` 200-500ms 模拟延迟。提供 getUsers/getVenues/getSessions 返回缓存列表。订单通过 SessionManager 的 SP 实现伪持久化。

- [ ] **Step 2: UserRepository.java** — `authenticate(account, password, callback)` 遍历 users 验证账号密码，回调 AuthCallback (onSuccess/onError)。`getUserById(id, callback)`。

- [ ] **Step 3: VenueRepository.java** — `getAllVenues(callback)`, `getVenuesByType(type, callback)`, `searchVenues(keyword, callback)`, `getVenueById(id, callback)`。

- [ ] **Step 4: SessionRepository.java** — `getSessionsByVenueAndDate(venueId, date, callback)`, `getSessionById(id, callback)`, `bookSession(sessionId)` bookedCount+1, `releaseSession(sessionId)` bookedCount-1。

- [ ] **Step 5: OrderRepository.java** — `getUserOrders(userId, callback)`, `getOrdersByVenue(venueId, callback)`, `getAllOrders(callback)`, `createOrder(order)` 生成ID+时间戳+状态PENDING+持久化, `updateOrderStatus(orderId, newStatus)`。

---

## Phase 6: Contract 接口 & Base 类

### Task 10: MVP Contract 接口 (6 files)

**Directory:** `app/src/main/java/com/example/sportsvenuebooking/contract/`

每个 Contract 定义 View 接口(继承 BaseView)和 Presenter 接口:

| Contract | View 方法 | Presenter 方法 |
|----------|----------|---------------|
| LoginContract | onLoginSuccess(User), onLoginError(String), fillSavedCredentials(account,pwd,remember) | login(account,pwd,remember), checkAutoLogin() |
| VenueListContract | showVenues(List), showError(String) | loadVenues(), filterByType(type), search(keyword), onVenueClick(venue) |
| VenueDetailContract | showVenueDetail(Venue), showSessions(List), showDates(List), onBookingSuccess(orderId), showBookingError(String) | loadVenueDetail(id), loadSessions(venueId,date), onDateSelected(date), onSessionSelected(session) |
| BookingContract | showBookingConfirm(Venue,Session), showPaymentDialog(amount), onPaymentSuccess(orderId), onPaymentError(String) | confirmBooking(), pay(method), checkConflict() |
| OrderContract | showOrders(List), onActionSuccess(String), onActionError(String) | loadOrders(userId), filterByStatus(status), payOrder(id), cancelOrder(id), requestRefund(id), confirmUse(id) |
| ProfileContract | showUserInfo(User), onLogout() | loadUserInfo(), logout() |

- [ ] **Step 1: BaseView.java**
```java
package com.example.sportsvenuebooking.contract;
public interface BaseView {
    void showLoading();
    void hideLoading();
    void showToast(String message);
}
```

### Task 11: Base 类

- [ ] **Step 1: BasePresenter.java**
```java
package com.example.sportsvenuebooking.presenter;

import com.example.sportsvenuebooking.contract.BaseView;

public abstract class BasePresenter<V extends BaseView> {
    protected V view;
    public void attachView(V view) { this.view = view; }
    public void detachView() { this.view = null; }
    protected boolean isViewAttached() { return view != null; }
}
```

- [ ] **Step 2: BaseActivity.java** — 继承 AppCompatActivity, 实现 BaseView。泛型 `<P>` 持有 Presenter。抽象方法: `createPresenter()`, `getLayoutResId()`, `initViews()`, `initData()`。showLoading/hideLoading 用 ProgressDialog，showToast 用 Toast。

---

## Phase 7: View & Presenter 实现 (按模块)

### Task 12: Login 模块

- [ ] **Step 1: activity_login.xml** — ConstraintLayout 垂直居中。Logo 区域(TextView 大字"体育场馆预约")，账号输入框(TextInputLayout+TextInputEditText, hint="请输入账号", 左侧 ic_person)，密码输入框(hint="请输入密码", 左侧 ic_lock, inputType=textPassword)，记住密码/自动登录 Row(水平 CheckBox×2)，登录按钮(style=Button.Primary, 蓝色全宽)，底部版本信息。

- [ ] **Step 2: LoginActivity.java** — extends BaseActivity\<LoginContract.Presenter\>, implements LoginContract.View。在 initViews 中绑定控件，读取 SP 填充已保存账号密码。登录按钮点击时调用 `presenter.login(account, password, rememberPwd.isChecked())`。onLoginSuccess 后根据 role 跳转: USER→MainActivity, VENUE_ADMIN→AdminVenueActivity, SUPER_ADMIN→SuperAdminActivity。

- [ ] **Step 3: LoginPresenter.java** — implements LoginContract.Presenter。构造器接收 UserRepository, SessionManager。login() 调用 userRepo.authenticate()，成功后 sessionManager.saveUser()，处理记住密码。checkAutoLogin() 检查 SP 中 isAutoLogin 和 savedAccount。

### Task 13: MainActivity (用户端首页)

- [ ] **Step 1: activity_main.xml** — 底部导航: BottomNavigationView(3个Tab: 场馆/订单/我的，图标用 Material Icons)。FrameLayout 作为 Fragment/Activity 容器。由于使用 Activity 切换而非 Fragment，实际用 ViewPager2 + BottomNavigationView 联动。

- [ ] **Step 2: MainActivity.java** — extends BaseActivity。使用 ViewPager2 + Fragment 承载三个Tab: VenueListFragment, OrderListFragment, ProfileFragment。或简化为直接切换 Fragment 方式。

### Task 14: 场次数据补全

- [ ] **Step 1:** 在 LocalJsonDataSource 中确保 `generateAllSessions()` 方法为每个场馆的 7 天、每天 6 个时段生成完整 Session 对象，price 根据类型和时段差异化(30-60元)，bookedCount 随机 0-3。

### Task 15: 场馆列表模块

- [ ] **Step 1: activity_venue_list.xml** — Toolbar(含搜索 EditText + 搜索图标)，运动类型筛选 RecyclerView(横向，FlexboxLayoutManager，Chip 样式，含"全部"选项)，SwipeRefreshLayout 包裹 RecyclerView(场馆卡片列表)。

- [ ] **Step 2: item_venue_card.xml** — CardView(cardCornerRadius=12dp, cardElevation=4dp, margin=12dp 8dp)。内容: ImageView(宽高 100dp×100dp, scaleType=centerCrop, 左侧圆角)，右侧 LinearLayout 含: 场馆名称(TextView 16sp bold)，类型标签(TextView 12sp, 白色字, 圆角背景 Chip)，地址(TextView 14sp, text_secondary 单行省略)，价格(TextView 16sp, secondary 色, bold)。

- [ ] **Step 3: VenueAdapter.java** — RecyclerView.Adapter，onBindViewHolder 中用 Glide 加载 `R.drawable.xxx` 通过 `getIdentifier` 按名称获取资源 ID。点击事件通过接口回调。

- [ ] **Step 4: VenueListActivity.java** — 或 VenueListFragment(嵌入 MainActivity)。implements VenueListContract.View。初始化时 `presenter.loadVenues()`。搜索框输入监听→`presenter.search(keyword)`。类型 Chip 点击→`presenter.filterByType(type)`。

- [ ] **Step 5: VenueListPresenter.java** — implements VenueListContract.Presenter。全部数据从 VenueRepository 获取。filterByType 时若为 null 则加载全部，否则调用 repo.getVenuesByType()。search 调用 repo.searchVenues()。

### Task 16: 场馆详情模块

- [ ] **Step 1: activity_venue_detail.xml** — ScrollView 内含: ViewPager2(图片轮播, 高度 220dp) + 圆点指示器(LinearLayout 动态添加 ImageView)，场馆名称+类型标签，地址/电话 Row，设施 RecyclerView(横向 Flexbox)，描述文本，日期选择器(RecyclerView 横向，7天，选中蓝底白字)，场次网格(RecyclerView + GridLayoutManager 2列)，底部"立即预约"按钮(固定于底部，style=Button.Secondary 绿色)。

- [ ] **Step 2: item_session_grid.xml** — CardView(圆角8dp, elevation 2dp, margin 6dp)。内容: 时间 Text(16sp bold)，价格 Text(secondary 色)，剩余数量 Text(12sp, "余3/4"), 满场时整体灰色+不可点击。

- [ ] **Step 3: VenueDetailActivity.java** — implements VenueDetailContract.View。接收 Intent 中的 venueId。图片轮播用 ViewPager2 + 动态圆点指示器。日期选择默认选中今天，点击切换日期→presenter.onDateSelected(date)。场次网格点击→presenter.onSessionSelected(session) → 弹出 BottomSheetDialog。

- [ ] **Step 4: VenueDetailPresenter.java** — implements VenueDetailContract.Presenter。loadVenueDetail→VenueRepository.getVenueById。loadSessions→SessionRepository.getSessionsByVenueAndDate。

### Task 17: 预约下单模块

- [ ] **Step 1: dialog_booking_confirm.xml (BottomSheet)** — 场馆名称+日期+时段(Text 18sp bold)，价格(secondary 色 20sp)，数量选择器(NumberPicker 1-4)，合计金额(动态计算)，"确认预约"按钮。

- [ ] **Step 2: dialog_payment.xml (AlertDialog)** — 标题"选择支付方式"，RadioGroup(微信支付/支付宝，带图标)，取消+确认按钮。

- [ ] **Step 3: BookingPresenter.java** — 核心预约逻辑:
  1. checkConflict() → SessionConflictChecker.check() 检测场次和用户已有订单
  2. confirmBooking() → 创建 Order 对象, OrderRepository.createOrder(), SessionRepository.bookSession()
  3. pay(method) → OrderStateMachine.transition(order, PAY), OrderRepository.updateOrderStatus()
  4. 模拟支付: 弹出支付 Dialog，选择方式后延迟 1.5s 模拟支付成功

### Task 18: 订单管理模块

- [ ] **Step 1: activity_order_list.xml** — TabLayout(全部/待支付/已确认/已完成/已取消)，SwipeRefreshLayout+RecyclerView。

- [ ] **Step 2: item_order_card.xml** — CardView 内含: 场馆名称+状态标签(右上角，不同状态不同颜色)，日期时间 Text，金额 Text(bold secondary)，操作按钮 Row(PENDING时: 支付+取消; CONFIRMED时: 申请退款+确认使用)。

- [ ] **Step 3: OrderAdapter.java** — onBindViewHolder 根据 order.status 显示不同按钮组合和标签颜色。

- [ ] **Step 4: OrderListActivity.java** — implements OrderContract.View。Tab 切换过滤列表，下拉刷新重新加载。订单操作按钮调用对应 Presenter 方法。

- [ ] **Step 5: OrderPresenter.java** — 操作通过 OrderStateMachine 校验: payOrder→transition(order, PAY)，cancelOrder→session release+CANCELLED，requestRefund→REFUNDING，confirmUse→USED。

### Task 19: 个人中心模块

- [ ] **Step 1: activity_profile.xml** — ScrollView 内含: 头像区域(ImageView圆形 + 用户名+手机号)，菜单列表(我的订单>箭头、切换账号、退出登录)，使用 CardView+LinearLayout 分组。

- [ ] **Step 2: ProfileActivity.java** — implements ProfileContract.View。点击"我的订单"→跳转 OrderListActivity。点击"切换账号"→清除登录态→跳转 LoginActivity。点击"退出登录"→sessionManager.clearAll()→跳转 LoginActivity。

- [ ] **Step 3: ProfilePresenter.java** — loadUserInfo 从 SessionManager 读取当前用户，logout 清除 SessionManager 数据。

### Task 20: 管理员端模块

- [ ] **Step 1: AdminVenueActivity.java + activity_admin_venue.xml** — 场馆管理员首页。显示自己负责的场馆信息(从 User.venueId 关联)，可编辑基本信息(名称/地址/描述)，预设未来7天场次(开关控制某时段是否开放)，设置每个时段价格。

- [ ] **Step 2: AdminOrderActivity.java + activity_admin_order.xml** — 查看自己场馆的预约列表(通过 OrderRepository.getOrdersByVenue)，可手动确认用户到场(transition order to USED)，查看当日统计(预约数+收入)。

### Task 21: 超级后台模块

- [ ] **Step 1: SuperAdminActivity.java** — 查看全部场馆列表，查看全部订单，管理员账号管理(列表查看，新增/删除管理员)。

---

## Phase 8: 最终集成

### Task 22: AppApplication & 最终串联

- [ ] **Step 1: AppApplication.java**
```java
package com.example.sportsvenuebooking;

import android.app.Application;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.repository.LocalJsonDataSource;

public class AppApplication extends Application {
    private static AppApplication instance;
    private LocalJsonDataSource dataSource;
    private SessionManager sessionManager;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        sessionManager = new SessionManager(this);
        dataSource = new LocalJsonDataSource(this);
    }

    public static AppApplication getInstance() { return instance; }
    public LocalJsonDataSource getDataSource() { return dataSource; }
    public SessionManager getSessionManager() { return sessionManager; }
}
```

- [ ] **Step 2: 全局验证** — 确保所有 Activity 在 AndroidManifest 注册，所有 Presenter 通过 AppApplication.getInstance().getDataSource() 获取数据源，所有 Activity 正确实现 BaseActivity 模式。

- [ ] **Step 3: 在 Android Studio 中 Build → Run，验证所有页面流转和核心功能。**

---

## 实现顺序总结

| 顺序 | Phase | 任务数 | 预计时间 |
|------|-------|--------|---------|
| 1 | Phase 1: Gradle 工程 | Task 1-2 | 15 min |
| 2 | Phase 2: 资源文件 | Task 3-5 | 30 min |
| 3 | Phase 3: Model POJOs | Task 6 | 15 min |
| 4 | Phase 4: Utils 工具 | Task 7 | 25 min |
| 5 | Phase 5: Data+Repository | Task 8-9 | 20 min |
| 6 | Phase 6: Contract+Base | Task 10-11 | 15 min |
| 7 | Phase 7a: Login | Task 12 | 15 min |
| 8 | Phase 7b: Main+Venue List | Task 13-15 | 30 min |
| 9 | Phase 7c: Venue Detail | Task 16 | 25 min |
| 10 | Phase 7d: Booking | Task 17 | 20 min |
| 11 | Phase 7e: Order | Task 18 | 20 min |
| 12 | Phase 7f: Profile | Task 19 | 15 min |
| 13 | Phase 7g: Admin | Task 20-21 | 25 min |
| 14 | Phase 8: Integration | Task 22 | 10 min |
| **Total** | | **22 Tasks** | **~4.5 hours** |
