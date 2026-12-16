package com.tvcleanzer.launcher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashSet;
import java.util.List;

/** Launcher settings: everything the phone app sets, also from the remote (TVs without developer
 *  mode never meet the phone app), plus the TV screens that do what ADB does elsewhere. */
public class SettingsActivity extends Activity {
    private Prefs prefs;
    private LinearLayout root;
    private LinearLayout list;
    private int focusIndex;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = new Prefs(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        setContentView(root);
        // Use the system compositor when available, otherwise blur our own home view.
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            try {
                if (getWindowManager().isCrossWindowBlurEnabled()) {
                    int w = getResources().getDisplayMetrics().widthPixels;
                    getWindow().setLayout(Math.round(w * 0.44f), ViewGroup.LayoutParams.MATCH_PARENT);
                    getWindow().setGravity(Gravity.END);
                    blur = true;
                }
            } catch (Throwable ignored) {}
        }
        build();
    }

    private boolean blur;
    private android.graphics.Bitmap backdrop;

    private void blurRadius(int dp) {
        if (!blur || android.os.Build.VERSION.SDK_INT < 31) return;
        try { getWindow().setBackgroundBlurRadius(Ui.dp(this, dp)); } catch (Throwable ignored) {}
    }

    /** 1.94: a panel on the right over the live home screen (the home redraws under it as the
     *  values change); the sections first, OK opens one, Back returns. The same sections, in the
     *  same order, as in the phone app. */
    static volatile boolean showing;
    private static final String[] SECTIONS = {"look", "home", "top", "bg", "remote", "power", "mem", "tv"};
    private String section;       // null: the list of sections
    private int sectionFocus;
    private boolean peek, peekClose;
    private View panel;
    private String pendingHint;   // a line under the name of the next row


    @Override
    protected void onStart() {
        super.onStart();
        showing = true;
    }

    @Override
    protected void onStop() {
        showing = false;
        backdrop = null;
        super.onStop();
    }

    @Override
    public void onBackPressed() {
        if (section != null) {
            section = null;
            build();
            return;
        }
        super.onBackPressed();
    }

    /** «Показать экран целиком»: the panel steps aside, any key brings it back. */
    private void setPeek(boolean on) {
        peek = on;
        peekClose = false;
        if (on) {
            if (panel != null) panel.setVisibility(View.INVISIBLE);
            blurRadius(0);
            backdrop = null;
            Toast.makeText(this, T.t("Любая кнопка пульта вернёт настройки"), Toast.LENGTH_SHORT).show();
        } else {
            build();
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (peek) {
            if (e.getAction() == KeyEvent.ACTION_DOWN) peekClose = true;
            else if (e.getAction() == KeyEvent.ACTION_UP && peekClose) setPeek(false);
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    private void build() {
        Skin skin = prefs.skin();
        root.removeAllViews();
        root.setBackground(null);
        int margin = Ui.dp(this, 12);
        root.setPadding(0, margin, margin, margin);
        if (!blur) root.addView(new View(this), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.56f));
        blurRadius(36);

        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setClipChildren(false);
        p.setClipToPadding(false);
        p.setPadding(margin, Ui.dp(this, 16), margin, margin);
        int transparency = Math.max(1, Math.min(3, prefs.glassTransparency()));
        LiquidGlass glass = new LiquidGlass(null, Ui.dp(this, 26), Math.max(1, Ui.dp(this, 1)), transparency);
        p.setBackground(glass);
        if (!blur) {
            p.addOnLayoutChangeListener((v, l, t, r, b, oldL, oldT, oldR, oldB) -> {
                if (r <= l || b <= t) return;
                if (backdrop == null || backdrop.getWidth() != (r - l) / Frost.SCALE
                        || backdrop.getHeight() != (b - t) / Frost.SCALE) {
                    backdrop = Frost.panelBlur(HomeActivity.settingsBackdrop(), v);
                }
                glass.setBackdrop(backdrop);
            });
        }
        panel = p;
        root.addView(p, blur
                ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.44f));

        TextView crumb = Ui.text(this, 12, 0xB8FFFFFF, "sans-serif-medium");
        crumb.setLetterSpacing(0.12f);
        crumb.setText((section == null ? T.t("Лаунчер") : T.t("Настройки")).toUpperCase(java.util.Locale.getDefault()));
        TextView title = Ui.text(this, 26, 0xFFFFFFFF, "sans-serif-medium");
        title.setText(section == null ? T.t("Настройки") : sectionName(section));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 3);
        tlp.leftMargin = Ui.dp(this, 12);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = Ui.dp(this, 12);
        p.addView(crumb, clp);
        p.addView(title, tlp);

        ScrollView sv = new ScrollView(this);
        sv.setClipChildren(false);
        sv.setClipToPadding(false);
        sv.setVerticalScrollBarEnabled(false);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setClipChildren(false);
        list.setPadding(Ui.dp(this, 12), Ui.dp(this, 4), Ui.dp(this, 12), Ui.dp(this, 4));
        sv.addView(list);
        LinearLayout.LayoutParams svlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        svlp.topMargin = Ui.dp(this, 12);
        p.addView(sv, svlp);

        TextView summary = Ui.text(this, 13, 0xE6FFFFFF, "sans-serif");
        if (section == null) {
            for (int i = 0; i < SECTIONS.length; i += 2) {
                LinearLayout pair = new LinearLayout(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                if (i > 0) lp.topMargin = Ui.dp(this, 8);
                list.addView(pair, lp);
                addSection(pair, i, summary);
                if (i + 1 < SECTIONS.length) addSection(pair, i + 1, summary);
            }
            summary.setPadding(margin, Ui.dp(this, 6), margin, 0);
            summary.setMaxLines(2);
            summary.setMinLines(2);
            summary.setEllipsize(android.text.TextUtils.TruncateAt.END);
            summary.setText(sectionSummary(SECTIONS[sectionFocus]));
            p.addView(summary);
        } else {
            rows(skin, section);
        }
        pendingHint = null;

        TextView foot = Ui.text(this, 12, 0xB8FFFFFF, "sans-serif");
        foot.setSingleLine(false);
        foot.setText(section == null
                ? T.t("ОК — открыть раздел · ◀ — показать экран целиком · Назад — закрыть")
                : T.t("ОК и ◀ ▶ меняют значение · Назад — к разделам"));
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = Ui.dp(this, 10);
        flp.leftMargin = Ui.dp(this, 12);
        p.addView(foot, flp);

        if (section == null) {
            LinearLayout pair = (LinearLayout) list.getChildAt(sectionFocus / 2);
            pair.getChildAt(sectionFocus % 2).requestFocus();
            return;
        }
        int fi = Math.max(0, Math.min(focusIndex, list.getChildCount() - 1));
        while (fi < list.getChildCount() - 1 && !list.getChildAt(fi).isFocusable()) fi++;
        View v = list.getChildAt(fi);
        if (v != null) v.requestFocus();
    }

    private void addSection(LinearLayout pair, int index, TextView summary) {
        String id = SECTIONS[index];
        String detail = sectionSummary(id);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setGravity(Gravity.CENTER);
        int gap = Ui.dp(this, 8);
        row.setPadding(gap, gap, gap, gap);
        row.setMinimumHeight(Ui.dp(this, 70));
        row.setFocusable(true);
        if (android.os.Build.VERSION.SDK_INT >= 26) row.setDefaultFocusHighlightEnabled(false);
        android.widget.ImageView icon = new android.widget.ImageView(this);
        icon.setImageResource(getResources().getIdentifier("set_" + id, "drawable", getPackageName()));
        icon.setColorFilter(0xFFE1E9FF);
        int size = Ui.dp(this, 25);
        row.addView(icon, size, size);
        TextView name = Ui.text(this, 14, 0xFFFFFFFF, "sans-serif-medium");
        name.setText(sectionName(id));
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, Ui.dp(this, 4), 0, 0);
        row.addView(name);
        GlassMenu.style(row, false);
        LinearLayout.LayoutParams cell = new LinearLayout.LayoutParams(0, -1, 1f);
        if (index % 2 != 0) cell.setMarginStart(gap);
        pair.addView(row, cell);
        row.setOnFocusChangeListener((v, focused) -> {
            GlassMenu.style(v, focused);
            icon.setColorFilter(focused ? 0xFF151820 : 0xFFE1E9FF);
            name.setTextColor(focused ? 0xFF151820 : 0xFFFFFFFF);
            if (focused) summary.setText(detail);
        });
        row.setOnClickListener(v -> {
            sectionFocus = index;
            focusIndex = 0;
            section = id;
            build();
        });
        row.setOnKeyListener((v, code, e) -> {
            if (index % 2 != 0 || e.getAction() != KeyEvent.ACTION_DOWN
                    || code != KeyEvent.KEYCODE_DPAD_LEFT) return false;
            sectionFocus = index;
            setPeek(true);
            return true;
        });
    }

    private static String sectionName(String id) {
        switch (id) {
            case "look": return T.t("Внешний вид");
            case "home": return T.t("Главный экран");
            case "top": return T.t("Верхняя строка");
            case "bg": return T.t("Фон и фоторамка");
            case "remote": return T.t("Пульт и кнопки");
            case "power": return T.t("Включение и сон");
            case "mem": return T.t("Память и дети");
            default: return T.t("Телевизор");
        }
    }

    /** What the section is set to now, in a line under its name. */
    private String sectionSummary(String id) {
        switch (id) {
            case "look":
                return T.t("Витрина");
            case "home":
                return T.t("Размер плиток") + ": " + pick(new String[]{T.t("Мелкие"), T.t("Обычные"), T.t("Крупные")}, prefs.tileSize())
                        + " · " + T.t("Источники (ТВ, HDMI)") + ": " + (prefs.inputsPos() == Prefs.INPUTS_HIDDEN ? T.t("Скрыты") : T.t("Вверху"));
            case "top":
                return T.t("Часы вверху") + ": " + pick(new String[]{T.t("Крупные"), T.t("Средние"), T.t("Мелкие")}, prefs.barClock())
                        + " · " + T.t("Погода") + ": " + (prefs.hasWeather() ? prefs.weatherCity() : T.t("Выключена"));
            case "bg": {
                int n = Photos.count(this);
                return T.t("Обои") + ": " + (Wallpaper.exists(this) ? T.t("Своё фото") : T.t("Стандартный фон"))
                        + (n > 0 ? " · " + T.f("Фото: {0}", n) : "");
            }
            case "remote":
                return T.t("Громкость при зажатии") + ": "
                        + (HomeKeyService.volumeFiltered(this, prefs) ? T.t("Шагами") : T.t("Плавно"));
            case "power":
                return autostartName() + " · " + T.t("Ночной режим") + ": "
                        + pick(new String[]{T.t("Выключен"), T.t("Всегда"), T.t("По расписанию")}, prefs.nightMode());
            case "mem":
                return T.t("Освобождать память по «Домой»") + ": " + (prefs.freeOnHome() ? T.t("Включено") : T.t("Выключено"));
            default:
                return "TV-Cleaner Launcher " + version();
        }
    }

    private static String pick(String[] labels, int i) {
        return labels[Math.max(0, Math.min(i, labels.length - 1))];
    }

    private void rows(Skin skin, String id) {
        switch (id) {
            case "look": rowsLook(skin); break;
            case "home": rowsHome(skin); break;
            case "top": rowsTop(skin); break;
            case "bg": rowsBg(skin); break;
            case "remote": rowsRemote(skin); break;
            case "power": rowsPower(skin); break;
            case "mem": rowsMem(skin); break;
            default: rowsTv(skin); break;
        }
    }

    private void rowsLook(Skin skin) {
        addChoice(skin, T.t("Анимации"), new String[]{T.t("Полные"), T.t("Мягкие"), T.t("Выключены")},
                prefs.anim(), prefs::setAnim);
        addToggle(skin, T.t("Живой фон"), prefs.ambient(), T.t("Включён"), T.t("Выключен"), prefs::setAmbient);
        final int[] speeds = {0, 8, 30, 90};
        addChoice(skin, T.t("Скорость живого фона"),
                new String[]{T.t("Авто"), T.t("Быстро"), T.t("Медленно"), T.t("Очень медленно")},
                indexOf(speeds, prefs.ambientSec()), i -> prefs.setAmbientSec(speeds[i]));
        addChoice(skin, T.t("Подсветка выбора"),
                new String[]{T.t("Белая"), T.t("Серебристая"), T.t("Без рамки"), T.t("Свечение"), T.t("Точка")},
                prefs.ringDot() ? 4 : prefs.ringGlow() ? 3 : prefs.ringOff() ? 2 : prefs.ringAccent() ? 1 : 0, v -> {
                    prefs.setRingDot(v == 4);
                    prefs.setRingGlow(v == 3);
                    prefs.setRingOff(v == 2);
                    if (v < 2) prefs.setRingAccent(v == 1);
                });
        // Fork: boot indicator appearance. It shows real progress, without text or percentages.
        addChoice(skin, "Liquid Glass", new String[]{T.t("Светлое"), T.t("Тёмное")},
                prefs.lightGlass() ? 0 : 1, i -> prefs.setShelf(i == 0 ? Prefs.SHELF_GLASS : Prefs.SHELF_DARK));
        addChoice(skin, T.t("Прозрачность"), new String[]{"0%", "20%", "40%", "60%", "80%"},
                prefs.glassTransparency(), prefs::setGlassTransparency);
    }

    private void rowsHome(Skin skin) {
        int hidden = prefs.hidden().size();
        addChoice(skin, T.t("Размер плиток"), new String[]{T.t("Мелкие"), T.t("Обычные"), T.t("Крупные")},
                prefs.tileSize(), prefs::setTileSize);
        addChoice(skin, T.t("Иконки приложений"),
                new String[]{T.t("Авто"), T.t("Иконки"), T.t("ТВ-баннеры"), T.t("Маленькие значки")},
                prefs.icons(), prefs::setIcons);
        if (prefs.icons() != Prefs.ICONS_BANNERS) {
            addChoice(skin, T.t("Форма значков"), new String[]{T.t("Скруглённые"), T.t("Круглые")},
                    prefs.iconShape(), prefs::setIconShape);
        }
        addChoice(skin, T.t("Размер названия"), new String[]{"14", "17", "20"},
                prefs.titleSize(), prefs::setTitleSize);
        addChoice(skin, T.t("Шрифт избранного"), Prefs.CLOCK_FONT_NAMES,
                prefs.favoriteFont(), prefs::setFavoriteFont);
        addToggle(skin, T.t("Источники (ТВ, HDMI)"), prefs.inputsPos() != Prefs.INPUTS_HIDDEN,
                T.t("Вверху"), T.t("Скрыты"), enabled -> prefs.setInputsPos(enabled ? Prefs.INPUTS_TOP : Prefs.INPUTS_HIDDEN));
        addRow(skin, T.t("Скрытые приложения"), hidden == 0 ? T.t("Нет") : T.f("Скрыто: {0}", hidden), this::pickHidden);
        addRow(skin, T.t("Избранное"), T.t("Сбросить"), () -> {
            prefs.resetFavorites();
            Toast.makeText(this, T.t("Избранное сброшено"), Toast.LENGTH_SHORT).show();
        });
        addToggle(skin, T.t("Названия разделов"), prefs.sectionTitles(), T.t("Показывать"), T.t("Скрыто"), prefs::setSectionTitles);
        if (prefs.style() == Prefs.STYLE_CLOCK) {
            addToggle(skin, T.t("Значки ⚙ и ⋯ в доке"), prefs.dockButtons(), T.t("Показывать"),
                    T.t("Скрыты — они в правом верхнем углу"), prefs::setDockButtons);
        }
    }

    private void rowsTop(Skin skin) {
        addToggle(skin, T.t("Часы, дата и погода"), prefs.showClock(), T.t("Показывать"), T.t("Скрыто"), prefs::setShowClock);
        addToggle(skin, T.t("Часы"), prefs.clock24(), T.t("24 часа"), T.t("12 часов"), prefs::setClock24);
        addChoice(skin, T.t("Часы: шрифт"), Prefs.CLOCK_FONT_NAMES, prefs.clockFont(), prefs::setClockFont);
        final int[] sizes = {60, 80, 100, 120, 140, 160, 180};
        String[] sizeNames = new String[sizes.length];
        for (int i = 0; i < sizes.length; i++) sizeNames[i] = sizes[i] + "%";
        addChoice(skin, T.t("Часы: размер"), sizeNames, indexOf(sizes, prefs.clockSize()), i -> prefs.setClockSize(sizes[i]));
        if (prefs.style() == Prefs.STYLE_CLOCK) {
            addChoice(skin, T.t("Часы: положение"), new String[]{T.t("Слева"), T.t("По центру")},
                    prefs.clockPos() == Prefs.CLOCK_CENTER ? 1 : 0,
                    i -> prefs.setClockPos(i == 1 ? Prefs.CLOCK_CENTER : Prefs.CLOCK_LEFT));
        }
        String w = T.t("Выключена");
        if (prefs.hasWeather()) {
            String now = Weather.line(prefs);
            w = !prefs.weatherError().isEmpty() && prefs.weatherTs() == 0
                    ? T.f("{0}: нет связи ({1})", prefs.weatherCity(), prefs.weatherError())
                    : now != null ? now : T.f("{0}: загружается…", prefs.weatherCity());
        }
        addRow(skin, T.t("Погода"), w, this::weatherCity);
        addToggle(skin, T.t("Приветствие"), prefs.greeting(), T.t("Показывать"), T.t("Скрыто"), prefs::setGreeting);
        addChoice(skin, T.t("Часы вверху"), new String[]{T.t("Крупные"), T.t("Средние"), T.t("Мелкие")},
                prefs.barClock(), prefs::setBarClock);
        if (prefs.hasWeather()) {
            addToggle(skin, T.t("Название города"), prefs.showCity(), T.t("Показывать"), T.t("Скрыто"), prefs::setShowCity);
        }
        addToggle(skin, T.t("Шрифт даты"), prefs.dateBold(), T.t("Жирный"), T.t("Тонкий"), prefs::setDateBold);
        addToggle(skin, T.t("Стекло под часами"), prefs.clockGlass(), T.t("Включено"), T.t("Выключено"), prefs::setClockGlass);
        pendingHint = T.t("Убирает значки сети и «Настройки ТВ», остаётся одна шестерёнка.");
        addToggle(skin, T.t("Только шестерёнка вверху"), prefs.cleanBar(), T.t("Включено"), T.t("Выключено"), prefs::setCleanBar);
        // 1.69: the gear can go (Alexander: «только настройки ТВ»); the launcher's settings are
        // then a hold of OK on «Настройки ТВ»
        if (!prefs.cleanBar()) addToggle(skin, T.t("Шестерёнка лаунчера вверху"), prefs.gearTop(), T.t("Показывать"), T.t("Скрыто"), v -> {
            prefs.setGearTop(v);
            if (!v) Toast.makeText(this, T.t("Настройки лаунчера: удерживайте ОК на «Настройки ТВ»"), Toast.LENGTH_LONG).show();
        });
        addToggle(skin, T.t("Память на главном экране"), prefs.memPill(), T.t("Показывать"), T.t("Скрыто"), prefs::setMemPill);
        if (prefs.memPill() && !prefs.cleanBar()) {
            addToggle(skin, T.t("Цифры памяти при наведении"), prefs.memLabel(), T.t("Показывать"), T.t("Скрыто"), prefs::setMemLabel);
        }
        if (!prefs.cleanBar() && Bt.adapter(this) != null) {
            addToggle(skin, T.t("Bluetooth на главном экране"), prefs.btPill(), T.t("Показывать"), T.t("Скрыто"), prefs::setBtPill);
        }
        if (!Vpn.apps(this).isEmpty()) {
            addRow(skin, T.t("Значок VPN открывает"), Vpn.chosenName(this), () -> Vpn.choose(this, this::build));
        }
        addToggle(skin, T.t("Кнопка питания вверху"), prefs.powerIcon(), T.t("Показывать"), T.t("Скрыто"), prefs::setPowerIcon);
        // 1.67: a remote that never tells its charge (IR, most boxes' remotes): said so, not silence
        // (BlatikShin: «функция включается, но ничего не происходит»)
        boolean noLevel = prefs.btBattery() && Bt.battery(this) < 0;
        pendingHint = T.t("Только для Bluetooth-пультов, которые сообщают заряд.");
        addToggle(skin, T.t("Заряд пульта у значка Bluetooth"), prefs.btBattery(),
                noLevel ? T.t("Пульт не сообщает заряд") : T.t("Показывать"), T.t("Скрыто"), v -> {
            prefs.setBtBattery(v);
            if (v && Bt.battery(this) < 0) {
                Bt.refreshLegacy(this, null);
                getWindow().getDecorView().postDelayed(() -> {
                    if (isFinishing()) return;
                    if (Bt.battery(this) < 0) Toast.makeText(this, T.t("Пульт не сообщает заряд по Bluetooth — показать его не получится. Так бывает у ИК-пультов и у многих пультов приставок."), Toast.LENGTH_LONG).show();
                    build();
                }, 6000);
            }
        });
    }

    private void rowsBg(Skin skin) {
        boolean hasWall = Wallpaper.exists(this);
        addRow(skin, T.t("Обои"), hasWall ? T.t("Своё фото") : T.t("Стандартный фон"), () -> startActivity(
                new Intent(this, FilesActivity.class).putExtra(FilesActivity.MODE, FilesActivity.WALLPAPER)));
        if (hasWall) {
            final int[] dims = {0, 20, 40, 60, 80};
            String[] dimNames = new String[dims.length];
            for (int i = 0; i < dims.length; i++) dimNames[i] = dims[i] + "%";
            addChoice(skin, T.t("Затемнение фото"), dimNames, indexOf(dims, prefs.wallDim()), i -> prefs.setWallDim(dims[i]));
            addRow(skin, T.t("Убрать обои"), "", () -> {
                Wallpaper.delete(this);
                prefs.bumpWallpaper();
                Toast.makeText(this, T.t("Обои убраны"), Toast.LENGTH_SHORT).show();
            });
        }
        if (LiveWall.exists(this)) {
            // «Живые обои» come from the phone (TV-Cleaner → Лаунчер → Обои)
            pendingHint = T.t("Видео вместо фона. На слабых телевизорах может тормозить.");
            addToggle(skin, T.t("Живые обои"), prefs.liveWallOn(), T.t("Включены"), T.t("Выключены"), v -> {
                prefs.setLiveWallOn(v);
                prefs.bumpWallpaper();
            });
            addToggle(skin, T.t("Звук живых обоев"), prefs.liveSound(), T.t("Включено"), T.t("Выключено"), prefs::setLiveSound);
            addRow(skin, T.t("Убрать живые обои"), "", () -> {
                LiveWall.delete(this);
                prefs.bumpWallpaper();
                Toast.makeText(this, T.t("Живые обои убраны"), Toast.LENGTH_SHORT).show();
            });
        }
        int nPhotos = Photos.count(this);
        addRow(skin, T.t("Фоторамка"), nPhotos == 0 ? T.t("Добавить фото") : T.f("Фото: {0}", nPhotos), () -> startActivity(
                new Intent(this, FilesActivity.class).putExtra(FilesActivity.MODE, FilesActivity.PHOTOS)));
        if (nPhotos > 0) {
            addToggle(skin, T.t("Фон главного экрана"), prefs.homePhotos(), T.t("Меняется по фото"), T.t("Одно фото"),
                    prefs::setHomePhotos);
            final int[] secs = {10, 30, 60, 300};
            String[] secNames = {T.f("{0} с", 10), T.f("{0} с", 30), T.f("{0} мин", 1), T.f("{0} мин", 5)};
            addChoice(skin, T.t("Смена фото"), secNames, indexOf(secs, prefs.photoSec()), i -> prefs.setPhotoSec(secs[i]));
            addRow(skin, T.t("Убрать все фото"), "", () -> {
                Photos.clear(this);
                prefs.bumpPhotos();
                Toast.makeText(this, T.t("Фото убраны"), Toast.LENGTH_SHORT).show();
            });
        }
        if (Music.count(this) > 0) {
            addToggle(skin, T.t("Музыка в фоторамке"), prefs.frameMusic(), T.t("Играет"), T.t("Без музыки"),
                    prefs::setFrameMusic);
            addRow(skin, T.t("Убрать музыку"), "", () -> {
                Music.clear(this);
                Toast.makeText(this, T.t("Музыка убрана"), Toast.LENGTH_SHORT).show();
            });
        }
        pendingHint = T.t("Обложка и кнопки ⏮ ⏯ ⏭ на главном экране. Доступ даётся с телефона.");
        addToggle(skin, T.t("Сейчас играет"), prefs.nowPlaying(), T.t("Показывать"), T.t("Скрыто"), v -> {
            prefs.setNowPlaying(v);
            if (v && !NowPlaying.allowed(this)) {
                Toast.makeText(this, T.t("Включите «Сейчас играет» в TV-Cleaner на телефоне (Лаунчер → Дополнительно): телефон даст лаунчеру доступ к плееру."),
                        Toast.LENGTH_LONG).show();
            }
        });
        addToggle(skin, T.t("Погода на обоях"), prefs.weatherFx(), T.t("Включена"), T.t("Выключена"), prefs::setWeatherFx);
    }

    private void rowsRemote(Skin skin) {
        addRow(skin, T.t("Кнопки пульта"), "›", () -> startActivity(new Intent(this, KeyMapActivity.class)));
        // The Home-key service's key filter costs key repeat: held Volume moves one step (many
        // Xiaomi owners). Off = smooth volume; Home then relies on the HOME setting.
        // The owner's choice is kept apart from the phone's keyFilter (volSmooth): Google TV models
        // with their home switched off kept the filter whatever was chosen here (Xiaomi MSSP owners).
        // 1.85: named for what it really switches — catching keys is all or nothing on Android
        // 1.87: the row says what really happens — with mapped keys the filter stays on and the
        // volume steps whatever is chosen (a MiTV-MOEU1 with 7 mapped keys: the row read «как у
        // телевизора», the volume went a step a press)
        pendingHint = T.t("«Плавно» — как у телевизора. «Шагами» — лаунчер ловит кнопки пульта: работают «Источник», ⚙ и двойное «Домой».");
        addToggle(skin, T.t("Громкость при зажатии"), !HomeKeyService.volumeFiltered(this, prefs),
                prefs.keyMap().isEmpty() ? T.t("Плавно") : T.t("Шагами: кнопки"),
                T.t("Шагами"), v -> {
            prefs.setVolSmooth(v);
            if (!v) prefs.setKeyFilter(true);
            else prefs.setKeyFilter(false);
            prefs.setKeysHintShown();
            HomeKeyService s = HomeKeyService.running;
            if (s != null) s.updateKeyFilter();
            // 1.85: mapped keys keep the filter on whatever is chosen (MiTV-MOEU1, Android 14:
            // «в обоих вариантах только на одно деление», the log said «as the TV does», filter true)
            if (v && !prefs.keyMap().isEmpty()) {
                Toast.makeText(this, T.t("Громкость шагами, пока назначены кнопки пульта. Уберите их строкой выше, в «Кнопки пульта»"),
                        Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(this, v
                    ? T.t("Громкость плавная. «Источник», ⚙ и двойное «Домой» на нашем экране могут не работать. Если «Домой» перестанет открывать лаунчер, верните «Шагами»")
                    : T.t("Лаунчер ловит кнопки пульта: работают «Источник», ⚙ и двойное «Домой». Громкость при зажатии идёт шагами"),
                    Toast.LENGTH_LONG).show();
        });
        addToggle(skin, T.t("Пульт с телефона по Wi-Fi"), prefs.lanRemote(), T.t("Включён"), T.t("Выключен"), v -> {
            prefs.setLanRemote(v);
            LanRemote.ensure(this);
        });
        if (LanRemote.pairedCount(this) > 0) {
            addRow(skin, T.t("Подключённые телефоны"), T.t("Забыть все"), () -> {
                LanRemote.forgetAll(this);
                Toast.makeText(this, T.t("Телефоны забыты: для пульта по Wi-Fi их нужно подключить заново"), Toast.LENGTH_LONG).show();
            });
        }
        pendingHint = T.t("Служба специальных возможностей. Нужна, если телевизор возвращает свой главный экран.");
        addRow(skin, T.t("Кнопка «Домой» всегда сюда"), HomeKeyService.running != null ? T.t("Включено") : T.t("Включить"),
                () -> {
                    if (HomeKeyService.running == null) {
                        Toast.makeText(this, T.t("Включите «TV-Cleaner Launcher» в списке служб"), Toast.LENGTH_LONG).show();
                    }
                    openSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                });
        if (android.os.Build.VERSION.SDK_INT >= 22) {
            addRow(skin, T.t("Экран «Запущенные»"), HomeKeyService.usageAccess(this) ? T.t("Есть доступ") : T.t("Дать доступ"),
                    () -> openSettings(Settings.ACTION_USAGE_ACCESS_SETTINGS));
        }
    }

    private void rowsPower(Skin skin) {
        addRow(skin, T.t("При включении ТВ"), autostartName(), this::chooseAutostart);
        addChoice(skin, T.t("Ночной режим"), new String[]{T.t("Выключен"), T.t("Всегда"), T.t("По расписанию")},
                prefs.nightMode(), i -> { prefs.setNightMode(i); night(); });
        if (prefs.nightMode() != Prefs.NIGHT_OFF) {
            addChoice(skin, T.t("Сила"), new String[]{"1", "2", "3", "4", "5"}, prefs.nightLevel() - 1,
                    i -> { prefs.setNightLevel(i + 1); night(); });
        }
        if (prefs.nightMode() == Prefs.NIGHT_SCHEDULE) {
            final int[] froms = {18 * 60, 19 * 60, 20 * 60, 21 * 60, 22 * 60, 23 * 60};
            final int[] tos = {5 * 60, 6 * 60, 7 * 60, 8 * 60, 9 * 60};
            addChoice(skin, T.t("Включать в"), hhmm(froms), indexOf(froms, prefs.nightFrom()),
                    i -> { prefs.setNightFrom(froms[i]); night(); });
            addChoice(skin, T.t("Выключать в"), hhmm(tos), indexOf(tos, prefs.nightTo()),
                    i -> { prefs.setNightTo(tos[i]); night(); });
        }
        if (prefs.nightMode() != Prefs.NIGHT_OFF && (HomeKeyService.running == null || android.os.Build.VERSION.SDK_INT < 22)) {
            addRow(skin, T.t("Ночному режиму нужна служба «Домой»"), T.t("Включить"),
                    () -> openSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        }
        // «Экран гаснет без пульта» (0.59): the TV's own screen timeout, right here. With no
        // screensaver the TV goes to sleep then — mid-film in IPTV players and browsers
        // («после чистки телек сам отрубается», many owners). The phone app lets us write it
        // (appops WRITE_SETTINGS at «Сделать главным»).
        java.util.List<Integer> offs = new java.util.ArrayList<>(java.util.Arrays.asList(10, 30, 60, 120, 240, -1));
        final int curOff = screenOffMin();
        if (curOff > 0 && !offs.contains(curOff)) {
            int at = 0;
            while (at < offs.size() - 1 && offs.get(at) < curOff) at++;
            offs.add(at, curOff);
        }
        final String[] offNames = new String[offs.size()];
        for (int i = 0; i < offs.size(); i++) offNames[i] = offLabel(offs.get(i));
        final java.util.List<Integer> offList = offs;
        pendingHint = T.t("Через сколько телевизор уснёт, если не трогать пульт. «Никогда» — не уснёт посреди фильма.");
        addChoice(skin, T.t("Экран гаснет без пульта"), offNames, Math.max(0, offs.indexOf(curOff)), i -> {
            if (!setScreenOff(offList.get(i))) {
                Toast.makeText(this, T.t("Нет разрешения. На телефоне в TV-Cleaner: вкладка «Лаунчер» → «Сделать главным ещё раз»."),
                        Toast.LENGTH_LONG).show();
            }
        });
        addRow(skin, T.t("Заставка ТВ"), T.t("Открыть"), () -> openSettings(Settings.ACTION_DREAM_SETTINGS));
    }

    private void rowsMem(Skin skin) {
        // 1.88: for TVs with little memory (an owner's wish: «очистка всего, кроме рабочего приложения»)
        pendingHint = T.t("Закрывает фоновые приложения, когда вы выходите домой. Для телевизоров с малой памятью.");
        addToggle(skin, T.t("Освобождать память по «Домой»"), prefs.freeOnHome(), T.t("Включено"), T.t("Выключено"), v -> {
            prefs.setFreeOnHome(v);
            if (v) Toast.makeText(this, T.t("По кнопке «Домой» лаунчер закроет фоновые приложения, кроме того, из которого вы вышли. Для телевизоров, где мало памяти"),
                    Toast.LENGTH_LONG).show();
        });
        pendingHint = T.t("Остаются только выбранные приложения, выход по PIN. Это не настоящая блокировка.");
        addRow(skin, T.t("Детский режим"), prefs.kids() ? T.t("Включён") : (prefs.hasPin() ? T.t("Выключен") : T.t("Настроить")),
                this::kidsMode);
        if (prefs.hasPin()) addRow(skin, T.t("PIN детского режима"), T.t("Сменить"), this::changePin);
    }

    private void rowsTv(Skin skin) {
        if (prefs.stockOff()) {
            // Google TV Home was switched off to keep this launcher: removing the launcher in the
            // TV's own settings would leave a black screen (a Philips owner did exactly that).
            TextView warn = Ui.text(this, 14, 0xFFFFB547, "sans-serif-medium");
            warn.setSingleLine(false);
            warn.setText(T.t("Родной экран Google TV выключен, чтобы этот лаунчер оставался главным.\n"
                    + "Удаляйте лаунчер только в приложении TV-Cleaner на телефоне\n"
                    + "(«Вернуть стандартный лаунчер»), не в настройках телевизора."));
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.bottomMargin = Ui.dp(this, 10);
            list.addView(warn, wlp);
        }
        addRow(skin, T.t("Главный экран"), isDefaultHome() ? T.t("Этот лаунчер") : T.t("Выбрать этот лаунчер"),
                () -> openSettings(Settings.ACTION_HOME_SETTINGS));
        addRow(skin, T.t("Настройки телевизора"), T.t("Открыть"), () -> openSettings(Settings.ACTION_SETTINGS));
        addHeader(skin, "TV-Cleaner Launcher " + version());
    }

    private static String offLabel(int m) {
        return m < 0 ? T.t("Никогда") : m < 60 || m % 60 != 0 ? T.f("{0} мин", m) : T.f("{0} ч", m / 60);
    }

    /** The screen timeout in minutes: -1 never, 0 unknown. */
    private int screenOffMin() {
        try {
            int ms = Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT);
            return ms >= Integer.MAX_VALUE / 2 ? -1 : Math.max(1, Math.round(ms / 60000f));
        } catch (Throwable t) {
            return 0;
        }
    }

    private boolean setScreenOff(int minutes) {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 23 && !Settings.System.canWrite(this)) return false;
            Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT,
                    minutes < 0 ? Integer.MAX_VALUE : minutes * 60000);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    // ── Kids mode ─────────────────────────────────────────────────────────

    private void kidsMode() {
        if (prefs.kids()) {
            Pin.ask(this, T.t("PIN, чтобы выключить детский режим"), pin -> {
                if (prefs.checkPin(pin)) { prefs.setKids(false); build(); }
                else Toast.makeText(this, T.t("Неверный PIN"), Toast.LENGTH_SHORT).show();
            });
        } else if (!prefs.hasPin()) {
            Pin.ask(this, T.t("Придумайте PIN (4–8 цифр)"), pin -> {
                if (!Pin.valid(pin)) {
                    Toast.makeText(this, T.t("Нужно от 4 до 8 цифр"), Toast.LENGTH_SHORT).show();
                    return;
                }
                prefs.setPin(pin);
                chooseKidsApps();
            });
        } else {
            Pin.ask(this, T.t("Введите PIN"), pin -> {
                if (prefs.checkPin(pin)) chooseKidsApps();
                else Toast.makeText(this, T.t("Неверный PIN"), Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void chooseKidsApps() {
        final java.util.List<AppEntry> all = AppEntry.loadAll(this);
        final java.util.Set<String> chosen = prefs.kidsApps();
        String[] names = new String[all.size()];
        boolean[] checked = new boolean[all.size()];
        for (int i = 0; i < all.size(); i++) {
            names[i] = all.get(i).label;
            checked[i] = chosen.contains(all.get(i).pkg);
        }
        new android.app.AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(T.t("Что можно детям"))
                .setMultiChoiceItems(names, checked, (d, which, on) -> {
                    if (on) chosen.add(all.get(which).pkg); else chosen.remove(all.get(which).pkg);
                })
                .setPositiveButton(T.t("Включить детский режим"), (d, w) -> {
                    prefs.setKidsApps(chosen);
                    prefs.setKids(true);
                    finish(); // straight to the kids home screen
                })
                .setNegativeButton(T.t("Отмена"), null)
                .show();
    }

    private void changePin() {
        Pin.ask(this, T.t("Текущий PIN"), old -> {
            if (!prefs.checkPin(old)) {
                Toast.makeText(this, T.t("Неверный PIN"), Toast.LENGTH_SHORT).show();
                return;
            }
            Pin.ask(this, T.t("Новый PIN (4–8 цифр)"), pin -> {
                if (Pin.valid(pin)) {
                    prefs.setPin(pin);
                    Toast.makeText(this, T.t("PIN изменён"), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, T.t("Нужно от 4 до 8 цифр"), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private String version() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    private String autostartName() {
        String pkg = prefs.autostart();
        if (pkg.isEmpty()) return T.t("Главный экран");
        if (pkg.startsWith("input:")) {
            String id = pkg.substring(6);
            for (Inputs.Item it : Inputs.load(this)) if (it.id.equals(id)) return T.f("Открыть {0}", it.label);
            return T.t("Источник");
        }
        try {
            return T.f("Открыть {0}", getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg, 0)));
        } catch (Exception e) {
            return pkg;
        }
    }

    private View addRow(Skin skin, String name, String value, Runnable action) {
        final int index = list.getChildCount();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int ph = Ui.dp(this, 16), pv = Ui.dp(this, 12);
        row.setPadding(ph, pv, ph, pv);
        row.setFocusable(true);
        if (android.os.Build.VERSION.SDK_INT >= 26) row.setDefaultFocusHighlightEnabled(false);
        row.setClickable(true);
        GlassMenu.style(row, false);


        TextView n = Ui.text(this, 17, 0xFFFFFFFF, "sans-serif-medium");
        n.setText(name);
        n.setSingleLine(false);
        n.setMaxLines(2);
        // 1.94: a line of explanation under the name (set in pendingHint just before the row)
        final TextView hint = pendingHint == null ? null : Ui.text(this, 13, 0xB8FFFFFF, "sans-serif");
        LinearLayout names = new LinearLayout(this);
        names.setOrientation(LinearLayout.VERTICAL);
        names.addView(n);
        if (hint != null) {
            hint.setSingleLine(false);
            hint.setMaxLines(4);
            hint.setText(pendingHint);
            hint.setPadding(0, Ui.dp(this, 3), 0, 0);
            names.addView(hint);
        }
        pendingHint = null;
        TextView val = Ui.text(this, 15, 0x99FFFFFF, "sans-serif");
        val.setText(value);
        // a long value no longer squeezes the name into «Заставка…» (seen on an owner's video)
        val.setSingleLine(true);
        val.setEllipsize(android.text.TextUtils.TruncateAt.END);
        val.setMaxWidth(Math.round(getResources().getDisplayMetrics().widthPixels * 0.15f));
        val.setPadding(Ui.dp(this, 12), 0, 0, 0);
        row.addView(names, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(val);

        row.setOnFocusChangeListener((v, has) -> {
            GlassMenu.style(v, has);
            n.setTextColor(has ? 0xFF111111 : 0xFFFFFFFF);
            val.setTextColor(has ? 0xFF333333 : 0x99FFFFFF);
            if (hint != null) hint.setTextColor(has ? 0xFF444444 : 0xB8FFFFFF);

        });
        if (action != null) {
            row.setOnClickListener(v -> {
                focusIndex = index;
                action.run();
                build(); // show new values (and new theme colours)
            });
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = index == 0 ? 0 : Ui.dp(this, 8);
        list.addView(row, lp);
        return row;
    }

    /** A setting with a few values (java.util.function is not on Android 5–6). */
    interface Pick { void set(int i); }
    interface Flip { void set(boolean v); }

    private static String[] hhmm(int[] minutes) {
        String[] out = new String[minutes.length];
        for (int i = 0; i < minutes.length; i++) out[i] = String.format(java.util.Locale.US, "%02d:%02d", minutes[i] / 60, minutes[i] % 60);
        return out;
    }

    /** The night veil follows the new settings at once. */
    private static void night() {
        HomeKeyService s = HomeKeyService.running;
        if (s != null) s.updateNight();
    }

    private static int indexOf(int[] values, int v) {
        for (int i = 0; i < values.length; i++) if (values[i] == v) return i;
        return 0;
    }

    /** OK: the list of values; ◀ ▶: previous / next value right on the row. */
    private void addChoice(Skin skin, String name, String[] labels, int cur, Pick pick) {
        final int c = Math.max(0, Math.min(cur, labels.length - 1));
        View row = addRow(skin, name, "‹ " + labels[c] + " ›", () -> choose(name, labels, c, pick));
        row.setOnKeyListener((v, code, e) -> {
            if (e.getAction() != KeyEvent.ACTION_DOWN) return false;
            if (code != KeyEvent.KEYCODE_DPAD_LEFT && code != KeyEvent.KEYCODE_DPAD_RIGHT) return false;
            focusIndex = list.indexOfChild(v);
            int d = code == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1;
            pick.set((c + d + labels.length) % labels.length);
            build();
            return true;
        });
    }

    private void addToggle(Skin skin, String name, boolean on, String onName, String offName, Flip flip) {
        addChoice(skin, name, new String[]{offName, onName}, on ? 1 : 0, i -> flip.set(i == 1));
    }

    private void choose(String title, String[] labels, int cur, Pick pick) {
        if (labels.length == 2) { // a switch: OK just flips it
            pick.set(1 - cur);
            return;
        }
        new GlassMenu(this).setTitle(title)
                .choices(labels, cur, (d, which) -> {
                    pick.set(which);
                    build();
                })
                .cancelButton()
                .show();
    }

    /** 1.19: a list of the hidden apps, ticked ones come back (an owner: «показать все» brought back
     *  every one of them, and the rest had to be hidden again one by one). */
    private void pickHidden() {
        final java.util.List<String> keys = new java.util.ArrayList<>(prefs.hidden());
        if (keys.isEmpty()) return;
        final android.content.pm.PackageManager pm = getPackageManager();
        final java.util.Map<String, String> label = new java.util.HashMap<>();
        for (String k : keys) {
            String pkg = k.contains("/") ? k.substring(0, k.indexOf('/')) : k;
            String n = pkg;
            try { n = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString(); } catch (Throwable ignored) {}
            label.put(k, n);
        }
        java.util.Collections.sort(keys, (a, b) -> label.get(a).compareToIgnoreCase(label.get(b)));
        final String[] names = new String[keys.size()];
        for (int i = 0; i < names.length; i++) names[i] = label.get(keys.get(i));
        final boolean[] on = new boolean[names.length];
        new android.app.AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(T.t("Вернуть на главный экран"))
                .setMultiChoiceItems(names, on, (d, which, checked) -> on[which] = checked)
                .setPositiveButton(T.t("Показать выбранные"), (d, w) -> {
                    java.util.Set<String> h = prefs.hidden();
                    int n = 0;
                    for (int i = 0; i < on.length; i++) if (on[i] && h.remove(keys.get(i))) n++;
                    if (n == 0) return;
                    prefs.setHidden(h);
                    Toast.makeText(this, T.f("Вернули на главный экран: {0}", n), Toast.LENGTH_SHORT).show();
                    build();
                })
                .setNeutralButton(T.t("Показать все"), (d, w) -> {
                    prefs.setHidden(new HashSet<String>());
                    Toast.makeText(this, T.t("Все приложения снова на главном экране"), Toast.LENGTH_SHORT).show();
                    build();
                })
                .setNegativeButton(T.t("Отмена"), null)
                .show();
    }

    private void addHeader(Skin skin, String text) {
        TextView h = Ui.text(this, 15, skin.accent, "sans-serif-medium");
        h.setText(text.toUpperCase(java.util.Locale.getDefault()));
        h.setLetterSpacing(0.08f);
        h.setFocusable(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = list.getChildCount() == 0 ? 0 : Ui.dp(this, 26);
        lp.leftMargin = Ui.dp(this, 8);
        list.addView(h, lp);
    }

    /** A TV settings screen; some firmwares have no such screen. */
    private void openSettings(String action) {
        try {
            startActivity(new Intent(action));
        } catch (Exception e) {
            Toast.makeText(this, T.t("На этом телевизоре нет такого раздела настроек"), Toast.LENGTH_LONG).show();
        }
    }

    private boolean isDefaultHome() {
        try {
            android.content.pm.ResolveInfo ri = getPackageManager().resolveActivity(
                    new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
                    android.content.pm.PackageManager.MATCH_DEFAULT_ONLY);
            return ri != null && ri.activityInfo != null && getPackageName().equals(ri.activityInfo.packageName);
        } catch (Exception e) {
            return false;
        }
    }

    // ── Weather city, typed on the TV ─────────────────────────────────────

    private void weatherCity() {
        final android.widget.EditText in = new android.widget.EditText(this);
        in.setSingleLine(true);
        in.setHint(T.t("Город, например Москва"));
        in.setText(prefs.weatherCity());
        int p = Ui.dp(this, 20);
        android.widget.FrameLayout box = new android.widget.FrameLayout(this);
        box.setPadding(p, p / 2, p, 0);
        box.addView(in);
        android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(T.t("Погода"))
                .setView(box)
                .setPositiveButton(T.t("Найти"), (d, x) -> searchCity(in.getText().toString().trim()))
                .setNegativeButton(T.t("Отмена"), null);
        if (prefs.hasWeather()) {
            b.setNeutralButton(T.t("Выключить"), (d, x) -> {
                prefs.setWeatherPlace("", 0, 0);
                build();
            });
        }
        b.show();
    }

    private void searchCity(String name) {
        if (name.isEmpty()) return;
        Toast.makeText(this, T.t("Ищем город…"), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final List<Weather.Place> found = Weather.search(name);
            runOnUiThread(() -> {
                if (isFinishing()) return;
                if (found == null) {
                    Toast.makeText(this, T.t("Нет связи с интернетом"), Toast.LENGTH_LONG).show();
                } else if (found.isEmpty()) {
                    Toast.makeText(this, T.t("Город не найден"), Toast.LENGTH_LONG).show();
                } else {
                    String[] names = new String[found.size()];
                    for (int i = 0; i < names.length; i++) names[i] = found.get(i).label;
                    new GlassMenu(this)
                            .setTitle(T.t("Какой город?"))
                            .setItems(names, (d, which) -> {
                                Weather.Place pl = found.get(which);
                                prefs.setWeatherPlace(pl.city, pl.lat, pl.lon);
                                build();
                                new Thread(() -> {
                                    Weather.refreshIfStale(prefs);
                                    runOnUiThread(() -> { if (!isFinishing()) build(); });
                                }).start();
                            })
                            .cancelButton()
                            .show();
                }
            });
        }).start();
    }

    // ── What opens when the TV turns on ───────────────────────────────────

    private void chooseAutostart() {
        final List<String> keys = new java.util.ArrayList<>();
        final List<String> names = new java.util.ArrayList<>();
        keys.add("");
        names.add(T.t("Главный экран"));
        for (String pkg : prefs.favorites()) {
            keys.add(pkg);
            names.add(nameOf(pkg));
        }
        int cur = Math.max(0, keys.indexOf(prefs.autostart()));
        if (keys.size() == 1) {
            Toast.makeText(this, T.t("Сначала добавьте приложения в избранное"), Toast.LENGTH_LONG).show();
            return;
        }
        new android.app.AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(T.t("При включении ТВ"))
                .setSingleChoiceItems(names.toArray(new String[0]), cur, (d, which) -> {
                    d.dismiss();
                    prefs.setAutostart(keys.get(which));
                    build();
                })
                .setNegativeButton(T.t("Отмена"), null)
                .show();
    }

    private String nameOf(String pkg) {
        if (pkg.startsWith("input:")) {
            String id = pkg.substring(6);
            for (Inputs.Item it : Inputs.load(this)) if (it.id.equals(id)) return it.label;
            return T.t("Источник");
        }
        try {
            return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg, 0)).toString();
        } catch (Exception e) {
            return pkg;
        }
    }
}
