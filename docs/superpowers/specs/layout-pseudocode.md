# 关键页面布局伪代码

> 所有尺寸使用 `@dimen/*` 令牌，颜色使用 `@color/*` 令牌，样式使用 `@style/*` 令牌。

---

## 1. activity_login.xml — 登录/启动页

```
ConstraintLayout (match_parent × match_parent)
│  bg: @drawable/bg_login_gradient
│
├── ImageView (运动插画, id: iv_sport_illustration)
│   w: 280dp, h: 220dp
│   center horizontally, top margin: 80dp
│   src: @drawable/ic_sports_illustration
│
├── TextView (App名称, id: tv_app_name)
│   text: "体育场馆预约", style: @style/Text.Display
│   textColor: white, below illustration, margin 24dp
│
├── TextView (Slogan, id: tv_slogan)
│   text: "找到你的运动搭子", style: @style/Text.Subtitle
│   textColor: #B3AAFF, below app_name, margin 8dp
│
├── CardView (登录卡片区, id: cv_login_form)
│   w: match_parent(-32dp), padding: 24dp
│   bg: @color/glass_bg, radius: 24dp, elevation: 4dp
│   center vertically
│   │
│   ├── TextInputLayout (账号, style: @style/Widget.InputLayout)
│   │   startIcon: @drawable/ic_person
│   │   hint: "请输入账号"
│   │
│   ├── TextInputLayout (密码, style: @style/Widget.InputLayout)
│   │   startIcon: @drawable/ic_lock
│   │   hint: "请输入密码", passwordToggle: true
│   │   marginTop: 16dp
│   │
│   ├── LinearLayout (记住密码/自动登录 Row)
│   │   ├── CheckBox (记住密码, id: cb_remember)
│   │   └── CheckBox (自动登录, id: cb_auto)
│   │
│   └── Button (登录, id: btn_login)
│       style: @style/Button.Primary
│       text: "登 录", marginTop: 24dp
│
└── TextView (版本号)
    text: "v1.0.0", style: @style/Text.Caption
    textColor: #80FFFFFF, bottom: 32dp, center
```

**关键年轻化设计：**
- 全屏渐变代替传统的白色/纯色背景
- 半透明白色登录卡片（毛玻璃效果）
- 运动插画居中，营造品牌氛围
- 按钮胶囊形，按压缩放动画

---

## 2. activity_venue_list.xml — 场馆列表（首页）

```
LinearLayout (vertical, match_parent × match_parent)
│
├── RelativeLayout (顶部搜索区)
│   bg: @drawable/bg_glassmorphism
│   padding: 16dp
│   │
│   ├── ImageView (搜索图标, 左侧)
│   │   w/h: 24dp, src: @drawable/ic_search
│   │
│   ├── EditText (搜索框, id: et_search)
│   │   bg: @drawable/bg_search_bar, hint: "搜索场馆"
│   │   h: 48dp, radius: 30dp, paddingLeft: 48dp
│   │
│   └── ImageView (定位图标, 右侧)
│       w/h: 24dp, src: @drawable/ic_location
│
├── RecyclerView (分类筛选, id: rv_type_filter)
│   orientation: horizontal
│   layoutManager: FlexboxLayoutManager
│   padding: 12dp 16dp
│   Item: Chip (style: @style/Chip.Filter)
│   │   选中→ bgGradient 蓝紫, textColor 白色
│   │   未选→ bg 浅灰, textColor 灰紫
│   │   项目: [全部, 篮球, 足球, 羽毛球, 网球, 游泳, 乒乓球]
│
├── SwipeRefreshLayout (id: srl_refresh)
│   │
│   └── RecyclerView (场馆卡片, id: rv_venues)
│       layoutManager: StaggeredGridLayoutManager(2, VERTICAL)
│       padding: 8dp
│       │
│       └── Item: item_venue_card.xml
│           CardView (style: @style/Card.Venue, w: 160dp)
│           │
│           ├── ImageView (场馆图片)
│           │   h: 150dp, scaleType: centerCrop
│           │   corners: topLeft=20dp, topRight=20dp
│           │   gradient overlay: bottom black→transparent
│           │
│           ├── TextView (价格浮层, id: tv_price)
│           │   bg: @color/colorAccent, radius: 12dp
│           │   text: "¥30起", textColor: white, bold
│           │   position: bottom-right of image
│           │
│           ├── LinearLayout (信息区, padding: 12dp)
│           │   ├── TextView (场馆名, 16sp, bold, maxLines:1)
│           │   ├── LinearLayout (评分+距离 Row)
│           │   │   ├── RatingBar (星星, 12sp)
│           │   │   ├── TextView (评分 4.8)
│           │   │   └── TextView (距离 1.2km)
│           │   └── FlexboxLayout (设施标签 Row)
│           │       ├── Chip ("室内")
│           │       ├── Chip ("空调")
│           │       └── Chip ("停车")
│           │
│           └── tag ("补贴"角标, 左上)
│               bg: @color/tag_hot_bg, radius: 6dp
│               text: "补贴", textColor: white, 10sp
│
└── FrameLayout (骨架屏占位, id: skeleton)
    visibility: gone (加载时 Visible)
    ═══ 加载完成后 gone, srl_refresh visible ═══
```

**关键年轻化设计：**
- 双列瀑布流（得物/小红书风格）
- 大图占比高+渐变遮罩
- 价格/评分/距离一目了然
- "补贴"角标使用暖橙色吸睛
- 毛玻璃背景的搜索栏+胶囊形

---

## 3. activity_venue_detail.xml — 场馆详情

```
CoordinatorLayout (match_parent × match_parent)
│
├── AppBarLayout (可折叠头部)
│   │
│   ├── CollapsingToolbarLayout
│   │   contentScrim: @color/colorPrimary
│   │   │
│   │   ├── ViewPager2 (图片轮播, id: vp_images)
│   │   │   h: 220dp, 圆角底部 24dp
│   │   │   indicator: 圆点 (LinearLayout动态添加)
│   │   │
│   │   └── Toolbar (返回箭头 + 分享, 透明→渐变)
│   │
│   └── CardView (毛玻璃悬浮价格条, id: cv_price_bar)
│       bg: @drawable/bg_glassmorphism
│       position: bottom of banner, margin: 16dp
│       │
│       ├── TextView (日期+时段)
│       │   text: "今日 14:00-15:30"
│       │
│       └── TextView (价格)
│           style: @style/Text.Price.Large
│           text: "¥40"
│
├── NestedScrollView (主体内容)
│   │
│   ├── LinearLayout (padding: 16dp)
│   │   │
│   │   ├── [场馆名称 + 类型标签 + 评分]
│   │   │   TextView (名称, 22sp bold)
│   │   │   Chip ("篮球", 圆角12dp)
│   │   │   RatingBar + "(4.8分·120条评价)"
│   │   │
│   │   ├── [地址电话 Row]
│   │   │   ic_location + TextView (地址)
│   │   │   ic_phone + TextView (电话)
│   │   │
│   │   ├── [设施标签]
│   │   │   RecyclerView horizontal: Chip×4
│   │   │   ("更衣室" "淋浴" "停车场" "免费WiFi")
│   │   │
│   │   ├── [场馆描述]
│   │   │   TextView (14sp, textColor: secondary)
│   │   │
│   │   ├── [日期选择器]  ← 周视图横向滚动
│   │   │   RecyclerView (horizontal)
│   │   │   │
│   │   │   └── Item: date_selector_item.xml
│   │   │       LinearLayout (w:56dp, h:72dp, 垂直排列)
│   │   │       │
│   │   │       ├── TextView (星期: "周一")
│   │   │       │   11sp, textColor: secondary
│   │   │       │
│   │   │       └── TextView (日期: "23")
│   │   │           18sp bold, bg: 胶囊形
│   │   │           选中→ bg_selected_gradient, textColor: white
│   │   │           今日→ 蓝紫圆点指示
│   │   │
│   │   └── [场次网格]  ← 2列Grid
│   │       RecyclerView (GridLayoutManager 2列)
│   │       │
│   │       └── Item: item_session_grid.xml
│   │           CardView (w: match, h: 72dp, radius: 20dp)
│   │           │
│   │           ├── TextView (时间: "14:00-15:30", 16sp bold)
│   │           ├── LinearLayout
│   │           │   ├── TextView (价格: "¥40", accent 16sp bold)
│   │           │   └── TextView (剩余: "余3/4", caption)
│   │           │
│   │           └── 状态：
│   │               可用→ bg_normal, border 蓝紫1dp
│   │               选中→ bg_selected_gradient, text white, scale 1.03
│   │               已满→ bg_full, text gray, 不可点击
│   │
│   └── [推荐场馆 section]
│       TextView ("看了又看", 18sp bold)
│       RecyclerView horizontal: 3个小卡片
│
└── FrameLayout (底部固定栏)
    bg: @color/card_bg, elevation: 8dp
    │
    ├── Button (立即预约, id: btn_book)
    │   style: @style/Button.Primary
    │   w: match_parent(-32dp), h: 48dp
    │   margin: 16dp
    │   text: "立即预约 ¥40"
    │   android:foreground: ?attr/selectableItemBackground
    │   android:hapticFeedbackEnabled: true  ← 震动反馈
    └── (满场/过期时: btn_book enabled=false,
         text="已约满" / "已过期", bg disabled灰色)
```

**关键年轻化设计：**
- 可折叠头部 + 图片沉浸式轮播
- 毛玻璃悬浮价格条（Apple Music风格）
- 日期胶囊形选择器（类似电影选座）
- 场次2列网格 + 选中缩放动画
- 预约按钮震动反馈（Haptic）

---

## 4. activity_order_list.xml — 订单列表

```
LinearLayout (vertical)
│
├── TabLayout (id: tl_order_status)
│   tabIndicatorColor: @color/navbar_indicator
│   tabIndicatorHeight: 3dp
│   tabTextColor normal: secondary / selected: primary
│   mode: scrollable
│   tabs: [全部, 待支付, 已确认, 已使用, 已取消]
│
├── SwipeRefreshLayout
│   │
│   └── RecyclerView (id: rv_orders)
│       layoutManager: LinearLayoutManager
│       padding: 12dp 16dp
│       │
│       └── Item: item_order_card.xml
│           CardView (style: @style/Card.Order)
│           marginTop: 12dp, radius: 16dp
│           │
│           ├── LinearLayout (horizontal)
│           │   │
│           │   ├── ImageView (场馆缩略图)
│           │   │   w:80dp, h:80dp, radius: 12dp
│           │   │   src: @drawable/bg_venue_xxx
│           │   │
│           │   ├── LinearLayout (信息区, weight:1)
│           │   │   ├── TextView (场馆名, 16sp bold)
│           │   │   ├── TextView (日期时间, 14sp secondary)
│           │   │   │   "2026-05-23 14:00-15:30"
│           │   │   └── Chip (状态标签, 12sp)
│           │   │       待支付→ bg_orange, text white
│           │   │       已确认→ bg_green, text white
│           │   │       已使用→ bg_gray, text white
│           │   │       已取消→ bg_lightGray, text gray + 删除线
│           │   │
│           │   └── LinearLayout (价格+操作, gravity:right)
│           │       ├── TextView (价格, style: Text.Price)
│           │       │   "¥40"
│           │       └── LinearLayout (操作按钮 Row)
│           │           ├── [待支付]: btn_small "支付" + "取消"
│           │           ├── [已确认]: btn_small "退款" + "确认使用"
│           │           └── [其他]: 无按钮 或 "查看详情"
│           │
│           └── (左滑操作支持: ItemTouchHelper)
│               待支付→ 左滑显示 红色"取消"按钮
│               已确认→ 左滑显示 橙色"退款"按钮
│
└── TextView (空状态, id: tv_empty)
    visibility: gone (有数据时)
    text: "还没有订单\n去逛逛场馆吧 🏃"
    drawableTop: @drawable/ic_empty_order
    center in parent
```

**关键年轻化设计：**
- 左侧缩略图（Instagram/Pinterest风格）
- 状态标签颜色语义化
- 左滑操作（微信/支付宝习惯）
- 空状态插图+俏皮文案

---

## 5. activity_profile.xml — 个人中心

```
ScrollView
│
├── LinearLayout (vertical)
│   │
│   ├── RelativeLayout (顶部渐变背景区)
│   │   bg: @drawable/bg_profile_header, h: 180dp
│   │   │
│   │   ├── ImageView (设置按钮, 右上)
│   │   │   w/h: 32dp, src: @drawable/ic_settings
│   │   │   tint: white
│   │   │
│   │   ├── FrameLayout (头像 + 彩虹边框)
│   │   │   bg: @drawable/bg_avatar_rainbow
│   │   │   w/h: 80dp, center horizontally
│   │   │   padding: 4dp
│   │   │   └── ImageView (头像)
│   │   │       w/h: 72dp, circleCrop
│   │   │
│   │   ├── TextView (用户名, 18sp bold, white)
│   │   │   below avatar, center
│   │   │
│   │   ├── Chip (等级: "运动新秀 Lv.3")
│   │   │   bg: @drawable/bg_glassmorphism
│   │   │   textColor: white
│   │   │
│   │   └── LinearLayout (运动数据Row)
│   │       │
│   │       ├── [运动次数]  ──  数字(24sp bold white)
│   │       │   ├── TextView "28次"    描述(12sp 80%white)
│   │       │   └── TextView "运动次数"
│   │       ├── [累计时长]
│   │       │   ├── TextView "56h"
│   │       │   └── TextView "累计时长"
│   │       └── [消耗卡路里]
│   │           ├── TextView "12.8k"
│   │           └── TextView "消耗(cal)"
│   │
│   ├── CardView (菜单分组1: 我的服务)
│   │   style: @style/Card.Venue, margin: 16dp
│   │   │
│   │   ├── [我的预约] ic_calendar + "我的预约" + arrow + badge
│   │   ├── [收藏场馆] ic_heart + "收藏场馆" + arrow
│   │   └── [优惠券]    ic_coupon + "我的优惠券" + "3张" badge
│   │
│   ├── CardView (菜单分组2: 运动生活)
│   │   style: @style/Card.Venue
│   │   │
│   │   ├── [运动报告] ic_chart + "运动报告" + NEW tag
│   │   └── [运动日记] ic_book + "运动日记" + arrow
│   │
│   ├── CardView (菜单分组3: 设置)
│   │   style: @style/Card.Venue
│   │   │
│   │   ├── [联系客服] ic_headset + "联系客服" + arrow
│   │   └── [关于我们] ic_info + "关于我们" + arrow
│   │
│   └── Button / TextView (退出登录)
│       text: "退出登录"
│       textColor: @color/colorError, center
│       no bg, padding: 24dp
```

**关键年轻化设计：**
- 顶部弧形渐变背景（Apple健康风格）
- 彩虹边框头像（社交感）
- 运动数据卡片三列展示（Nike Run Club风格）
- 白色卡片分组菜单（iOS设置风格）
- "NEW"标签用荧光绿吸引眼球

---

## 通用 XML 模式

### 渐变背景容器
```xml
<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_login_gradient"
    android:orientation="vertical">
```

### 毛玻璃模拟
```xml
<androidx.cardview.widget.CardView
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:cardCornerRadius="24dp"
    app:cardElevation="4dp"
    app:cardBackgroundColor="@color/glass_bg"
    android:alpha="0.95">
    <!-- content -->
</androidx.cardview.widget.CardView>
```

### 胶囊按钮 + 按压动画
```xml
<Button
    style="@style/Button.Primary"
    android:text="立即预约"
    android:stateListAnimator="@animator/button_press_scale"
    android:hapticFeedbackEnabled="true"/>
```

### 场次选中动画（代码层面）
```java
// View.OnClickListener
v.animate()
    .scaleX(1.03f).scaleY(1.03f)
    .setDuration(150)
    .withEndAction(() ->
        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
    );
```
