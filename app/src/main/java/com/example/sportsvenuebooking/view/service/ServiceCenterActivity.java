package com.example.sportsvenuebooking.view.service;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.model.VenueType;
import com.example.sportsvenuebooking.repository.LocalJsonDataSource;
import com.example.sportsvenuebooking.view.BaseActivity;
import com.example.sportsvenuebooking.view.booking.BookingActivity;
import com.example.sportsvenuebooking.view.venue.VenueDetailActivity;
import com.example.sportsvenuebooking.view.venue.VenueListActivity;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ServiceCenterActivity extends BaseActivity<Object> {

    public static final String EXTRA_FOCUS = "focus";
    private static final String BODY_TEST_VENUE_KEYWORD = "体测设备";
    private static final String BODY_TEST_FALLBACK_NAME = "珠江新城综合健身房";

    private GridLayout gridQuickActions;
    private LinearLayout llFeatureList;
    private LinearLayout llNoticeList;
    private LinearLayout llFocusActions;
    private LinearLayout llEventSection;
    private LinearLayout llEventList;
    private TextView tvTitle;
    private TextView tvSubtitle;
    private TextView tvBannerTitle;
    private TextView tvBannerDesc;
    private TextView tvBannerStat;
    private TextView tvFocusBadge;

    private String focus;
    private LocalJsonDataSource dataSource;
    private SessionManager sessionManager;
    private final List<String> claimedCoupons = new ArrayList<>();

    @Override
    protected Object createPresenter() {
        return new Object();
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_service_center;
    }

    @Override
    protected void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        gridQuickActions = findViewById(R.id.grid_quick_actions);
        llFeatureList = findViewById(R.id.ll_feature_list);
        llNoticeList = findViewById(R.id.ll_notice_list);
        llFocusActions = findViewById(R.id.ll_focus_actions);
        llEventSection = findViewById(R.id.ll_event_section);
        llEventList = findViewById(R.id.ll_event_list);
        tvTitle = findViewById(R.id.tv_title);
        tvSubtitle = findViewById(R.id.tv_subtitle);
        tvBannerTitle = findViewById(R.id.tv_banner_title);
        tvBannerDesc = findViewById(R.id.tv_banner_desc);
        tvBannerStat = findViewById(R.id.tv_banner_stat);
        tvFocusBadge = findViewById(R.id.tv_focus_badge);

        if (ivBack != null) {
            ivBack.setOnClickListener(v -> finish());
        }
    }

    @Override
    protected void initData() {
        dataSource = AppApplication.getInstance().getDataSource();
        sessionManager = AppApplication.getInstance().getSessionManager();
        focus = getIntent().getStringExtra(EXTRA_FOCUS);
        if (focus == null || focus.trim().isEmpty()) {
            focus = "全民健身服务";
        }

        readClaimedCoupons();
        bindFocusHeader();
        renderQuickActions();
        renderFocusActions();
        renderEventActivities();
        renderFeatures();
        renderNotices();
    }

    private void bindFocusHeader() {
        setText(tvTitle, focusTitle(focus));
        setText(tvSubtitle, focusSubtitle(focus));
        setText(tvBannerTitle, focusCardTitle(focus));
        setText(tvBannerDesc, focusCardDesc(focus));
        setText(tvBannerStat, focusCardStat(focus));
        setText(tvFocusBadge, focusBadge(focus));
    }

    private void renderQuickActions() {
        gridQuickActions.removeAllViews();
        addQuickAction("赛事报名", "企业赛、社区赛、亲子运动会", () -> openFocus("赛事活动"));
        addQuickAction("培训课程", "教练课、公益课、青少年课程", () -> openFocus("培训课程"));
        addQuickAction("惠民券包", "免费券、满减券、低峰时段券", this::showCouponCenter);
        addQuickAction("体测体检", "体测预约、健康档案、报告解读", this::showBodyTestCenter);
    }

    private void renderFocusActions() {
        llFocusActions.removeAllViews();

        if (isEventFocus()) {
            addFocusAction("查看热门赛事", "按项目、区域和组织方式筛选本周赛事", () -> openBestVenueForSport("BASKETBALL"));
            addFocusAction("创建报名表", "一键进入场馆预约流程，完成赛事席位预留", () -> openBestVenueForSport("BASKETBALL"));
        } else if (isTrainingFocus()) {
            addFocusAction("查看课程列表", "按教练课、公益课和青少年课程继续预约", this::openTrainingVenue);
            addFocusAction("预约试听", "先选一个真实场馆，再进入可用场次", this::openTrainingVenue);
        } else if (isCouponFocus()) {
            addFocusAction("领取优惠券", "免费券、满减券、低峰时段券统一展示", this::showCouponCenter);
            addFocusAction("查看使用规则", "优惠信息、核销说明和有效期一并说明", this::showCouponRules);
        } else if (isBodyTestFocus()) {
            addFocusAction("预约体测", "选择最近时段，进入体测预约流程", this::openBodyTestVenue);
            addFocusAction("查看体测报告", "展示评估结果、建议和历史记录入口", this::openBodyTestVenue);
        } else if ("运动打卡".equals(focus)) {
            addFocusAction("开始今日打卡", "记录今天的运动完成情况并生成积分", () -> showToast("运动打卡入口已打开"));
            addFocusAction("查看排行", "查看连续打卡和周排行情况", () -> showToast("排行榜功能已打开"));
        } else if ("客服中心".equals(focus)) {
            addFocusAction("提交反馈", "投诉建议、场馆公告、热线支持统一入口", () -> showToast("客服反馈入口已打开"));
            addFocusAction("查看公告", "查看平台公告和最新提示", this::renderNotices);
        } else {
            addFocusAction("查看全部服务", "赛事、培训、优惠券和体测服务统一入口", () -> showToast("已打开全部服务"));
            addFocusAction("联系人工客服", "有问题可以先看公告或联系支持", () -> showToast("客服入口已打开"));
        }
    }

    private void renderFeatures() {
        llFeatureList.removeAllViews();
        if (isEventFocus()) {
            addFeature("赛事报名通道", "开放中", "支持个人、组队和企业报名，报名后可生成参赛凭证和签到记录。");
            addFeature("赛程安排提醒", "已同步", "展示开赛时间、签到时段和候补规则，方便队伍提前准备。");
            addFeature("分组与抽签", "可查看", "按项目、年龄组和组织方式快速筛选活动，减少人工沟通。");
            addFeature("现场保障说明", "已准备", "提供裁判、器材、饮水和应急联络说明，适合赛事落地。");
            return;
        }
        addFeature("赛事活动报名", "开放报名", "支持按项目、区域和企业组织筛选活动，报名后可生成参赛记录。");
        addFeature("体育培训课程", "可预约", "提供教练课、公益课和青少年课程，后续可扩展课程表与签到核销。");
        addFeature("惠民优惠券", "可领取", "免费券、定额券和低峰时段券可本地记录领取状态。");
        addFeature("国民体质体测", "可排期", "保留体测预约、报告查看和运动建议入口，便于扩展健康档案。");
    }

    private void renderNotices() {
        llNoticeList.removeAllViews();
        if (isEventFocus()) {
            addNotice("5 月 31 日 19:00 天河篮球中心企业三人赛开放报名，8 队上限");
            addNotice("6 月 1 日 08:30 海珠体育公园社区羽毛球公开赛，支持现场签到");
            addNotice("周末上午亲子运动嘉年华已开放家庭组候补名额，先到先得");
            return;
        }
        addNotice("本周 19:00 天河篮球中心企业三人赛开放报名");
        addNotice("工作日 14:00-17:00 低峰惠民券可在支付前抵扣");
        addNotice("珠江新城综合健身房提供体测设备，可作为体测预约入口");
    }

    private void renderEventActivities() {
        if (llEventSection == null || llEventList == null) {
            return;
        }
        llEventList.removeAllViews();
        llEventSection.setVisibility(isEventFocus() ? android.view.View.VISIBLE : android.view.View.GONE);
        if (!isEventFocus()) {
            return;
        }

        addEventCard(
                "天河周末三人篮球挑战赛",
                "5 月 31 日 19:00 - 21:00",
                "天河篮球中心 · 1 号馆",
                "报名中",
                "企业赛 · 三人制 · 8 队上限",
                "适合公司组队或老朋友组队参赛，赛前 30 分钟统一签到，现场可领取号码布。",
                "去查看报名入口",
                () -> openBestVenueForSport("BASKETBALL"));

        addEventCard(
                "海珠社区羽毛球公开赛",
                "6 月 1 日 08:30 - 12:00",
                "海珠体育公园 · 羽毛球馆",
                "即将开赛",
                "社区赛 · 双打 · 男女混合组",
                "覆盖晨间场和上午场，支持个人报名后自动匹配队友，适合附近居民参与。",
                "查看场馆详情",
                () -> openBestVenueForSport("BADMINTON"));

        addEventCard(
                "亲子运动嘉年华",
                "6 月 2 日 09:00 - 11:30",
                "珠江新城综合健身房 · 多功能区",
                "名额紧张",
                "亲子组 · 趣味闯关 · 体验赛",
                "围绕跑跳投和协作闯关设计，家长和孩子一起完成关卡后可领取纪念奖牌。",
                "进入活动场地",
                this::openVenueList);
    }

    private void addQuickAction(String title, String desc, Runnable action) {
        LinearLayout card = createCard();
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = GridLayout.LayoutParams.WRAP_CONTENT;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.setMargins(0, 0, dp(8), dp(8));
        card.setLayoutParams(params);

        TextView titleView = makeText(title, 16, "#222222");
        titleView.setTypeface(titleView.getTypeface(), android.graphics.Typeface.BOLD);
        TextView descView = makeText(desc, 12, "#666666");
        descView.setPadding(0, dp(6), 0, 0);
        card.addView(titleView);
        card.addView(descView);
        card.setOnClickListener(v -> action.run());
        gridQuickActions.addView(card);
    }

    private void addFocusAction(String title, String desc, Runnable action) {
        LinearLayout card = createCard();
        card.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        card.setBackgroundColor(Color.parseColor("#F6F8FF"));

        TextView titleView = makeText(title, 16, "#222222");
        titleView.setTypeface(titleView.getTypeface(), android.graphics.Typeface.BOLD);
        TextView descView = makeText(desc, 13, "#666666");
        descView.setPadding(0, dp(6), 0, 0);

        card.addView(titleView);
        card.addView(descView);
        card.setOnClickListener(v -> action.run());
        llFocusActions.addView(card);
    }

    private void addEventCard(String title, String time, String venue, String status, String tags, String desc, String actionLabel, Runnable action) {
        LinearLayout card = createCard();
        card.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        card.setBackgroundColor(Color.parseColor("#FFFFFF"));
        card.setPadding(dp(16), dp(16), dp(16), dp(16));

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = makeText(title, 17, "#222222");
        titleView.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        titleView.setTypeface(titleView.getTypeface(), android.graphics.Typeface.BOLD);

        TextView statusView = makeText(status, 11, "#FFFFFF");
        statusView.setBackgroundResource(R.drawable.bg_venue_feature_pill);
        statusView.setPadding(dp(10), dp(4), dp(10), dp(4));
        statusView.setGravity(Gravity.CENTER);

        headerRow.addView(titleView);
        headerRow.addView(statusView);
        card.addView(headerRow);

        TextView timeView = makeText("时间：" + time, 13, "#555555");
        timeView.setPadding(0, dp(8), 0, 0);
        card.addView(timeView);

        TextView venueView = makeText("场地：" + venue, 13, "#555555");
        venueView.setPadding(0, dp(4), 0, 0);
        card.addView(venueView);

        TextView tagsView = makeText("标签：" + tags, 12, "#4A4A68");
        tagsView.setBackgroundResource(R.drawable.bg_glass_chip);
        tagsView.setPadding(dp(12), dp(8), dp(12), dp(8));
        LinearLayout.LayoutParams tagsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        tagsParams.setMargins(0, dp(10), 0, 0);
        tagsView.setLayoutParams(tagsParams);
        card.addView(tagsView);

        TextView descView = makeText(desc, 13, "#666666");
        descView.setPadding(0, dp(10), 0, 0);
        card.addView(descView);

        TextView actionView = makeText(actionLabel + "  →", 13, "#3F3D9E");
        actionView.setTypeface(actionView.getTypeface(), android.graphics.Typeface.BOLD);
        actionView.setPadding(0, dp(12), 0, 0);
        card.addView(actionView);

        card.setOnClickListener(v -> action.run());
        llEventList.addView(card);
    }

    private void addFeature(String title, String status, String desc) {
        LinearLayout card = createCard();
        card.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = makeText(title, 17, "#222222");
        titleView.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        titleView.setTypeface(titleView.getTypeface(), android.graphics.Typeface.BOLD);

        TextView statusView = makeText(status, 12, "#008A61");
        statusView.setBackgroundResource(R.drawable.bg_service_status);
        statusView.setGravity(Gravity.CENTER);
        statusView.setPadding(dp(10), dp(3), dp(10), dp(3));

        row.addView(titleView);
        row.addView(statusView);
        card.addView(row);

        TextView descView = makeText(desc, 14, "#666666");
        descView.setPadding(0, dp(8), 0, 0);
        card.addView(descView);

        llFeatureList.addView(card);
    }

    private void addNotice(String text) {
        TextView notice = makeText(text, 14, "#444444");
        notice.setBackgroundColor(Color.WHITE);
        notice.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(8));
        notice.setLayoutParams(params);
        llNoticeList.addView(notice);
    }

    private LinearLayout createCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.WHITE);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(8));
        card.setLayoutParams(params);
        return card;
    }

    private TextView makeText(String text, int sp, String color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setTextColor(Color.parseColor(color));
        tv.setLineSpacing(dp(2), 1.0f);
        return tv;
    }

    private void setText(TextView view, String text) {
        if (view != null) {
            view.setText(text);
        }
    }

    private boolean isEventFocus() {
        return "赛事报名".equals(focus) || "赛事活动".equals(focus);
    }

    private boolean isTrainingFocus() {
        return "培训课程".equals(focus);
    }

    private boolean isCouponFocus() {
        return "惠民券包".equals(focus) || "惠民礼包".equals(focus);
    }

    private boolean isBodyTestFocus() {
        return "体测预约".equals(focus) || "体测体检".equals(focus);
    }

    private String focusTitle(String focusValue) {
        if ("赛事活动".equals(focusValue)) return "赛事活动中心";
        if ("培训课程".equals(focusValue)) return "培训课程中心";
        if ("惠民礼包".equals(focusValue)) return "惠民礼包中心";
        if ("体测预约".equals(focusValue)) return "体测预约中心";
        if ("运动打卡".equals(focusValue)) return "运动打卡中心";
        if ("客服中心".equals(focusValue)) return "客服中心";
        return "全民健身服务";
    }

    private String focusSubtitle(String focusValue) {
        if ("赛事活动".equals(focusValue)) return "赛事报名、企业赛、社区赛、亲子运动会都可以在这里继续处理。";
        if ("培训课程".equals(focusValue)) return "教练课、公益课、青少年课程与试听预约在这里统一管理。";
        if ("惠民礼包".equals(focusValue)) return "优惠券领取、核销规则和低峰补贴入口都在这里。";
        if ("体测预约".equals(focusValue)) return "体测预约、报告查看和运动建议入口已准备好。";
        if ("运动打卡".equals(focusValue)) return "记录今日运动、查看连续打卡和积分排行。";
        if ("客服中心".equals(focusValue)) return "投诉建议、平台公告和热线支持统一处理。";
        return "活动报名、培训课程、体测预约、惠民券和运动打卡都在这里。";
    }

    private String focusCardTitle(String focusValue) {
        if ("赛事活动".equals(focusValue)) return "赛事报名";
        if ("培训课程".equals(focusValue)) return "课程预约";
        if ("惠民礼包".equals(focusValue)) return "优惠券领取";
        if ("体测预约".equals(focusValue)) return "体测预约";
        if ("运动打卡".equals(focusValue)) return "今日打卡";
        if ("客服中心".equals(focusValue)) return "客服支持";
        return "服务总览";
    }

    private String focusCardDesc(String focusValue) {
        if ("赛事活动".equals(focusValue)) return "直接进入场馆预约链路，适合赛事报名与团队预留。";
        if ("培训课程".equals(focusValue)) return "选择课程时段后可直接预约，体验更接近真实课程报名。";
        if ("惠民礼包".equals(focusValue)) return "领取后会保存状态，后续还能在个人中心查看。";
        if ("体测预约".equals(focusValue)) return "基于具备体测设备的真实场馆，支持继续推进预约。";
        if ("运动打卡".equals(focusValue)) return "用轻量状态记录今日运动完成情况。";
        if ("客服中心".equals(focusValue)) return "快速查看公告、反馈和平台支持入口。";
        return "覆盖赛事、培训、券包和体测四类服务。";
    }

    private String focusCardStat(String focusValue) {
        if ("赛事活动".equals(focusValue)) return "本周推荐 3 项";
        if ("培训课程".equals(focusValue)) return "可预约课程 4 类";
        if ("惠民礼包".equals(focusValue)) return "可领券 3 类";
        if ("体测预约".equals(focusValue)) return "可预约场馆 1 个";
        if ("运动打卡".equals(focusValue)) return "连续打卡可累计积分";
        if ("客服中心".equals(focusValue)) return "公告与反馈统一处理";
        return "四类服务已接入";
    }

    private String focusBadge(String focusValue) {
        if ("赛事活动".equals(focusValue)) return "赛事";
        if ("培训课程".equals(focusValue)) return "培训";
        if ("惠民礼包".equals(focusValue)) return "券包";
        if ("体测预约".equals(focusValue)) return "体测";
        if ("运动打卡".equals(focusValue)) return "打卡";
        if ("客服中心".equals(focusValue)) return "客服";
        return "服务中心";
    }

    private void openFocus(String focusValue) {
        Intent intent = new Intent(this, ServiceCenterActivity.class);
        intent.putExtra(EXTRA_FOCUS, focusValue);
        startActivity(intent);
    }

    private void openBestVenueForSport(String sportKeyword) {
        Venue target = findVenueByType(sportKeyword);
        if (target == null) {
            openVenueList();
            return;
        }
        openVenueDetail(target);
    }

    private void openTrainingVenue() {
        Venue target = findFirstVenueByKeywords(new String[]{"羽毛球", "瑜伽", "健身", "游泳"});
        if (target == null) {
            openVenueList();
            return;
        }
        openVenueDetail(target);
    }

    private void openBodyTestVenue() {
        Venue target = findVenueByFacility(BODY_TEST_VENUE_KEYWORD);
        if (target == null) {
            target = findVenueByName(BODY_TEST_FALLBACK_NAME);
        }
        if (target == null) {
            openVenueList();
            return;
        }
        openVenueDetail(target);
    }

    private void openVenueList() {
        startActivity(new Intent(this, VenueListActivity.class));
    }

    private void openVenueDetail(Venue venue) {
        if (venue == null) {
            openVenueList();
            return;
        }

        Intent intent = new Intent(this, VenueDetailActivity.class);
        intent.putExtra("venueId", venue.getId());
        startActivity(intent);
    }

    private Venue findVenueByType(String typeName) {
        List<Venue> venues = dataSource != null ? dataSource.getVenues() : null;
        if (venues == null) {
            return null;
        }
        for (Venue venue : venues) {
            if (venue == null || venue.getType() == null) {
                continue;
            }
            if (typeName != null && typeName.equals(venue.getType().name())) {
                return venue;
            }
        }
        return null;
    }

    private Venue findVenueByFacility(String keyword) {
        List<Venue> venues = dataSource != null ? dataSource.getVenues() : null;
        if (venues == null) {
            return null;
        }
        for (Venue venue : venues) {
            if (venue == null || venue.getFacilities() == null) {
                continue;
            }
            for (String facility : venue.getFacilities()) {
                if (facility != null && facility.contains(keyword)) {
                    return venue;
                }
            }
        }
        return null;
    }

    private Venue findVenueByName(String name) {
        List<Venue> venues = dataSource != null ? dataSource.getVenues() : null;
        if (venues == null) {
            return null;
        }
        for (Venue venue : venues) {
            if (venue != null && name.equals(venue.getName())) {
                return venue;
            }
        }
        return null;
    }

    private Venue findFirstVenueByKeywords(String[] keywords) {
        List<Venue> venues = dataSource != null ? dataSource.getVenues() : null;
        if (venues == null) {
            return null;
        }
        for (String keyword : keywords) {
            for (Venue venue : venues) {
                if (venue != null && venue.getName() != null && venue.getName().contains(keyword)) {
                    return venue;
                }
            }
        }
        return null;
    }

    private void showBodyTestCenter() {
        openBodyTestVenue();
    }

    private void showCouponRules() {
        new AlertDialog.Builder(this)
                .setTitle("惠民礼包规则")
                .setMessage("1. 每张券仅限本地示意领取和保存\n2. 可在个人中心继续查看领取状态\n3. 低峰券适合工作日下午使用\n4. 后续可继续扩展为真实核销逻辑")
                .setPositiveButton("知道了", null)
                .show();
    }

    private void showCouponCenter() {
        readClaimedCoupons();
        String[] coupons = new String[]{
                "免费券 · 运动体验",
                "满减券 · 20 元抵扣",
                "低峰券 · 工作日下午可用"
        };
        boolean[] claimed = new boolean[coupons.length];
        for (int i = 0; i < coupons.length; i++) {
            claimed[i] = claimedCoupons.contains(coupons[i]);
        }
        new AlertDialog.Builder(this)
                .setTitle("惠民礼包")
                .setMultiChoiceItems(coupons, claimed, (dialog, which, isChecked) -> {
                    String coupon = coupons[which];
                    if (isChecked) {
                        if (!claimedCoupons.contains(coupon)) {
                            claimedCoupons.add(coupon);
                        }
                    } else {
                        claimedCoupons.remove(coupon);
                    }
                    persistClaimedCoupons();
                })
                .setPositiveButton("完成", null)
                .show();
    }

    private void readClaimedCoupons() {
        claimedCoupons.clear();
        if (sessionManager == null) {
            return;
        }
        try {
            JSONArray array = new JSONArray(sessionManager.getClaimedCouponsJson());
            for (int i = 0; i < array.length(); i++) {
                String value = array.optString(i, null);
                if (value != null && !value.trim().isEmpty()) {
                    claimedCoupons.add(value);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void persistClaimedCoupons() {
        if (sessionManager == null) {
            return;
        }
        JSONArray array = new JSONArray();
        for (String coupon : claimedCoupons) {
            array.put(coupon);
        }
        sessionManager.saveClaimedCouponsJson(array.toString());
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
