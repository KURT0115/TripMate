package com.example.test3;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

final class TripPages {
    private static final int TEXT = 0xfff7f5ff, MUTED = 0xffe0e2f2, ACCENT = 0xffa7e4ea;
    private static final int ACTION = 0xff263d64, WHITE = Color.WHITE;
    private static final String[] CITIES = {"Tokyo", "Seoul", "Singapore"};
    private static final String[] COUNTRIES = {"Japan", "South Korea", "Singapore"};
    private static final int[] PHOTOS = {R.drawable.jpn, R.drawable.sk, R.drawable.sg};
    private static final String[][] STOPS = {
        {"Tokyo Tower", "Sensō-ji", "Shinjuku Gyoen"},
        {"Lotte World Tower", "Gyeongbokgung Palace", "Bukchon Hanok Village"},
        {"Merlion Park", "Gardens by the Bay", "Marina Bay waterfront"}
    };
    private static final String[] NOTES = {
        "Start at the tower for city views, then leave time for a temple walk and a garden stop.",
        "Pair a skyline stop with a palace visit and a walk through the old neighbourhood.",
        "Follow the waterfront from the Merlion, then spend an evening in the gardens."
    };
    private static final String[] DAYS = {"Apr 15", "Apr 16", "Apr 17", "Apr 18", "Apr 19", "Apr 20"};

    final MainActivity activity;
    final FirebaseUser user;
    final SharedPreferences prefs;
    final Runnable loggedOut;
    final LinearLayout body;
    final ScrollView scroll;
    int day;
    String current = "Home";

    TripPages(MainActivity activity, FirebaseUser user, Runnable loggedOut) {
        this.activity = activity;
        this.user = user;
        this.loggedOut = loggedOut;
        prefs = activity.getSharedPreferences("trip_planner_" + user.getUid(), 0);
        body = activity.findViewById(R.id.pageBody);
        scroll = activity.findViewById(R.id.pageScroll);
    }

    void open(String name) {
        current = name;
        boolean home = name.equals("Home");
        activity.findViewById(R.id.dashboardScroll).setVisibility(home ? View.VISIBLE : View.GONE);
        scroll.setVisibility(home ? View.GONE : View.VISIBLE);
        body.removeAllViews();
        if (home) {
            String nameOnAccount = user.getDisplayName();
            ((TextView) activity.findViewById(R.id.homeGreeting)).setText(nameOnAccount == null
                    || nameOnAccount.trim().isEmpty() ? "Welcome back" : "Welcome, " + nameOnAccount.trim());
            return;
        }
        int width = activity.getResources().getConfiguration().screenWidthDp;
        int inset = dp(Math.max(20, (width - 680) / 2));
        body.setPadding(inset, dp(20), inset, dp(24));
        boolean trips = name.equals("Trips");
        scroll.setBackgroundColor(trips ? 0x44221d3b : Color.TRANSPARENT);
        if (trips) {
            trips();
            scroll.scrollTo(0, 0);
            return;
        }
        text(body, name.equals("Explore") || name.equals("Profile") ? "TRIPMATE" : "TRIP PLANNER", 12, WHITE, true);
        text(body, name, 34, WHITE, true);
        switch (name) {
            case "Notifications": notifications(); break;
            case "Explore": explore(); break;
            case "Places": places(); break;
            case "Itinerary": itinerary(); break;
            case "Budget": budget(); break;
            case "Checklist": checklist(); break;
            case "Profile": profile(); break;
        }
        scroll.scrollTo(0, 0);
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    private LinearLayout card() {
        return card(body);
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0x99392d50, 0x99192947});
        shape.setStroke(dp(1), 0x36e4ddff);
        shape.setCornerRadius(dp(20));
        box.setBackground(shape);
        box.setClipToOutline(true);
        int pad = dp(16);
        box.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(14);
        if (parent != body) {
            lp.width = 0;
            lp.weight = 1;
            lp.setMarginEnd(dp(6));
            lp.setMarginStart(dp(6));
        }
        parent.addView(box, lp);
        return box;
    }

    private TextView text(LinearLayout parent, String value, int sp, int color, boolean bold) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setPadding(0, dp(2), 0, dp(4));
        parent.addView(view);
        return view;
    }

    private void button(LinearLayout parent, String label, Runnable action) {
        Button button = new Button(activity);
        button.setAllCaps(false);
        button.setText(label);
        button.setTextColor(WHITE);
        button.setMinHeight(dp(48));
        button.setBackgroundTintList(ColorStateList.valueOf(ACTION));
        parent.addView(button);
        button.setOnClickListener(v -> action.run());
    }

    private void photo(LinearLayout parent, int i) {
        ImageView image = new ImageView(activity);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setImageResource(PHOTOS[i]);
        image.setContentDescription(CITIES[i] + " skyline");
        parent.addView(image, -1, dp(activity.getResources().getConfiguration().screenHeightDp < 500 ? 140 : 184));
    }

    private void notifications() {
        reminder(R.drawable.ic_flight, "Japan Adventure", "Tokyo to Osaka · April 15–20, 2027",
                () -> ((com.google.android.material.bottomnavigation.BottomNavigationView)
                        activity.findViewById(R.id.bottomNav)).setSelectedItemId(R.id.nav_trips));
        int count = rows("Itinerary").length();
        reminder(R.drawable.ic_calendar, "Itinerary", count == 0 ? "Add your first activity."
                : count + (count == 1 ? " activity" : " activities") + " across your six-day trip.",
                () -> open("Itinerary"));
        long limit = prefs.getLong("limit", 0);
        reminder(R.drawable.ic_coins, "Travel budget", limit > 0 ? "Review your " + money(limit) + " trip budget."
                : "Set a spending limit before you leave.", () -> open("Budget"));
    }

    private void reminder(int icon, String title, String detail, Runnable action) {
        LinearLayout box = card();
        LinearLayout line = row(box);
        ImageView symbol = new ImageView(activity);
        symbol.setImageResource(icon);
        symbol.setColorFilter(ACCENT);
        line.addView(symbol, dp(26), dp(26));
        LinearLayout copy = new LinearLayout(activity);
        copy.setPadding(dp(14), 0, dp(8), 0);
        copy.setOrientation(LinearLayout.VERTICAL);
        line.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        text(copy, title, 19, TEXT, true);
        text(copy, detail, 15, MUTED, false);
        text(line, "›", 24, ACCENT, false);
        android.util.TypedValue ripple = new android.util.TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)
                && ripple.resourceId != 0) box.setForeground(activity.getDrawable(ripple.resourceId));
        box.setFocusable(true);
        box.setContentDescription(title + ". " + detail);
        box.setOnClickListener(v -> action.run());
    }

    private void explore() {
        boolean wide = activity.getResources().getConfiguration().screenWidthDp >= 680;
        LinearLayout parent = body;
        for (int i = 0; i < CITIES.length; i++) {
            if (wide && i % 2 == 0 && i + 1 < CITIES.length) parent = row(body);
            else if (wide && i % 2 == 0) parent = body;
            final int city = i;
            LinearLayout box = card(parent);
            photo(box, i);
            text(box, COUNTRIES[i].toUpperCase(Locale.ROOT), 12, MUTED, true);
            text(box, CITIES[i], 26, TEXT, true);
            text(box, NOTES[i], 16, MUTED, false);
            button(box, "Explore " + CITIES[i], () -> guide(city));
        }
    }

    void guide(int city) {
        new AlertDialog.Builder(activity).setTitle(CITIES[city] + " places")
            .setItems(STOPS[city], (d, which) -> {
                String stop = STOPS[city][which];
                new AlertDialog.Builder(activity).setTitle(stop).setMessage(CITIES[city] + ", " + COUNTRIES[city])
                    .setPositiveButton("Save place", (dialog, b) -> {
                        JSONArray saved = rows("Places");
                        for (int n = 0; n < saved.length(); n++) {
                            if (stop.equals(saved.optJSONObject(n).optString("title"))) { toast("Already in Places"); return; }
                        }
                        saved.put(entry(stop, city, false));
                        save("Places", saved);
                        if (current.equals("Places")) refresh();
                        toast("Saved to Places");
                    }).setNegativeButton("Close", null).show();
            }).setNegativeButton("Close", null).show();
    }

    private void places() {
        LinearLayout links = card();
        text(links, "Find a place", 22, TEXT, true);
        for (int i = 0; i < CITIES.length; i++) {
            final int city = i;
            button(links, CITIES[i], () -> guide(city));
        }
        JSONArray list = rows("Places");
        LinearLayout saved = card();
        text(saved, "Saved places", 22, TEXT, true);
        if (list.length() == 0) text(saved, "Choose a city above to save your first stop.", 16, MUTED, false);
        for (int n = 0; n < list.length(); n++) {
            JSONObject item = list.optJSONObject(n);
            removable(saved, item.optString("title") + " · " + CITIES[item.optInt("value")], n);
        }
    }

    private void itinerary() {
        JSONArray list = rows("Itinerary");
        LinearLayout header = card();
        text(header, "Japan Adventure", 24, TEXT, true);
        text(header, "April 15–20, 2027  ·  Tokyo to Osaka", 16, MUTED, false);
        for (int day = 0; day < DAYS.length; day++) {
            final int selected = day;
            LinearLayout box = card();
            text(box, "DAY " + (day + 1) + "   /   " + DAYS[day], 15, ACCENT, true);
            for (int n = 0; n < list.length(); n++) {
                JSONObject item = list.optJSONObject(n);
                if (item.optInt("value") == day) removable(box, item.optString("title"), n);
            }
            button(box, "Add activity", () -> prompt("Activity on " + DAYS[selected], "Activity name", false, value -> {
                append(entry(value, selected, false)); return true;
            }));
        }
    }

    private void budget() {
        JSONArray list = rows("Budget");
        long spent = 0;
        for (int n = 0; n < list.length(); n++) spent += list.optJSONObject(n).optLong("value");
        long limit = prefs.getLong("limit", 0);
        LinearLayout summary = card();
        text(summary, "TOTAL SPENT", 12, ACCENT, true);
        text(summary, money(spent), 32, TEXT, true);
        if (limit > 0) {
            text(summary, money(Math.abs(limit - spent)) + (spent > limit ? " over budget" : " remaining") + " of " + money(limit), 16, MUTED, false);
        }
        button(summary, limit == 0 ? "Set budget" : "Change budget", () -> amount("Trip budget", cents -> {
            prefs.edit().putLong("limit", cents).apply(); refresh();
        }));
        LinearLayout expenses = card();
        text(expenses, "Expenses", 22, TEXT, true);
        button(expenses, "Add expense", () -> prompt("New expense", "What did you pay for?", false, label -> {
            amount("Amount for " + label, cents -> append(entry(label, cents, false))); return true;
        }));
        if (list.length() == 0) text(expenses, "Your expenses will appear here.", 16, MUTED, false);
        for (int n = 0; n < list.length(); n++) {
            JSONObject item = list.optJSONObject(n);
            removable(expenses, item.optString("title") + " · " + money(item.optLong("value")), n);
        }
    }

    private String money(long cents) {
        return "₱" + NumberFormat.getNumberInstance(Locale.US).format(BigDecimal.valueOf(cents, 2));
    }

    private interface AmountHandler { void accept(long cents); }
    private void amount(String title, AmountHandler handler) {
        prompt(title, "Amount in PHP", true, value -> {
            try {
                long cents = new BigDecimal(value).movePointRight(2).longValueExact();
                if (cents <= 0 || cents > 99999999999L) return false;
                handler.accept(cents);
                return true;
            } catch (ArithmeticException | NumberFormatException e) { return false; }
        });
    }

    private void checklist() {
        JSONArray list = rows("Checklist");
        int packed = 0;
        for (int n = 0; n < list.length(); n++) if (list.optJSONObject(n).optBoolean("done")) packed++;
        LinearLayout head = card();
        text(head, "Packing list", 24, TEXT, true);
        text(head, packed + " of " + list.length() + " packed", 16, MUTED, false);
        ProgressBar bar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        bar.setProgressTintList(ColorStateList.valueOf(ACCENT));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(0xff69748b));
        bar.setMax(Math.max(1, list.length()));
        bar.setProgress(packed);
        head.addView(bar, -1, dp(8));
        button(head, "Add item", () -> prompt("Packing item", "Item name", false, value -> {
            append(entry(value, 0, false)); return true;
        }));
        LinearLayout box = card();
        for (int n = 0; n < list.length(); n++) {
            JSONObject item = list.optJSONObject(n);
            final int index = n;
            LinearLayout line = row(box);
            CheckBox check = new CheckBox(activity);
            check.setText(item.optString("title"));
            check.setTextColor(TEXT);
            check.setButtonTintList(ColorStateList.valueOf(ACCENT));
            check.setMinHeight(dp(48));
            check.setChecked(item.optBoolean("done"));
            line.addView(check, new LinearLayout.LayoutParams(0, -2, 1));
            check.setOnCheckedChangeListener((v, checked) -> {
                try { item.put("done", checked); } catch (JSONException e) { throw new IllegalStateException(e); }
                save("Checklist", list);
                refresh();
            });
            removeButton(line, index, item.optString("title"));
        }
    }

    private void trips() {
        text(body, "April 15–20, 2027", 16, MUTED, true);
        TextView route = text(body, "Tokyo to Osaka", 38, TEXT, false);
        route.setTypeface(Typeface.create("serif", Typeface.NORMAL));
        route.setPadding(0, 0, 0, dp(12));
        photo(body, 0);

        TextView heading = text(body, "Day by day", 25, TEXT, true);
        heading.setPadding(0, dp(20), 0, dp(8));
        HorizontalScrollView dates = new HorizontalScrollView(activity);
        dates.setHorizontalScrollBarEnabled(false);
        body.addView(dates);
        LinearLayout strip = new LinearLayout(activity);
        dates.addView(strip);
        LinearLayout schedule = new LinearLayout(activity);
        schedule.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < DAYS.length; i++) {
            final int index = i;
            Button date = new Button(activity);
            date.setText(DAYS[i]);
            date.setAllCaps(false);
            date.setMinHeight(dp(48));
            strip.addView(date);
            date.setOnClickListener(v -> {
                day = index;
                showDay(strip, schedule);
            });
        }
        body.addView(schedule);
        showDay(strip, schedule);
        dates.post(() -> dates.scrollTo(strip.getChildAt(day).getLeft() - dp(12), 0));
        tripLink("Edit itinerary", () -> open("Itinerary"));

        TextView prep = text(body, "Before you go", 25, TEXT, true);
        prep.setPadding(0, dp(18), 0, dp(6));
        JSONArray expenses = rows("Budget");
        long spent = 0;
        for (int i = 0; i < expenses.length(); i++) spent += expenses.optJSONObject(i).optLong("value");
        long limit = prefs.getLong("limit", 0);
        tripLink("Budget   ·   " + money(spent) + " spent" + (limit > 0 ? " of " + money(limit) : ""), () -> open("Budget"));
        JSONArray items = rows("Checklist");
        int packed = 0;
        for (int i = 0; i < items.length(); i++) if (items.optJSONObject(i).optBoolean("done")) packed++;
        tripLink("Packing list   ·   " + packed + " of " + items.length() + " packed", () -> open("Checklist"));
    }

    private void showDay(LinearLayout strip, LinearLayout schedule) {
        for (int i = 0; i < strip.getChildCount(); i++) {
            Button date = (Button) strip.getChildAt(i);
            date.setSelected(i == day);
            date.setTextColor(i == day ? ACTION : TEXT);
            date.setBackgroundTintList(ColorStateList.valueOf(i == day ? ACCENT : ACTION));
        }
        schedule.removeAllViews();
        JSONArray plan = rows("Itinerary");
        for (int i = 0; i < plan.length(); i++) {
            JSONObject stop = plan.optJSONObject(i);
            if (stop.optInt("value") == day) {
                TextView line = text(schedule, stop.optString("title"), 19, TEXT, false);
                line.setPadding(dp(8), dp(9), dp(8), dp(9));
            }
        }
        if (schedule.getChildCount() == 0) text(schedule, "No activities planned for this day.", 16, MUTED, false);
    }

    private void tripLink(String label, Runnable action) {
        View divider = new View(activity);
        divider.setBackgroundColor(0x55e4ddff);
        body.addView(divider, -1, dp(1));
        LinearLayout line = row(body);
        line.setMinimumHeight(dp(54));
        TextView title = text(line, label, 16, TEXT, true);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        text(line, "›", 25, ACCENT, false);
        line.setFocusable(true);
        line.setContentDescription(label);
        line.setOnClickListener(v -> action.run());
    }

    private void profile() {
        LinearLayout box = card();
        String name = user.getDisplayName();
        ImageView avatar = new ImageView(activity);
        avatar.setImageResource(R.drawable.ic_person);
        avatar.setPadding(dp(14), dp(14), dp(14), dp(14));
        avatar.setBackgroundResource(R.drawable.bg_circle_navy);
        avatar.setColorFilter(WHITE);
        box.addView(avatar, dp(56), dp(56));
        text(box, "TRAVELER PROFILE", 12, ACCENT, true);
        text(box, name == null || name.trim().isEmpty() ? "Add your name" : name, 28, TEXT, true);
        text(box, "Email address", 14, MUTED, true);
        text(box, user.getEmail(), 18, TEXT, false);
        button(box, "Edit name", () -> prompt("Your name", "Full name", false, value -> {
            user.updateProfile(new UserProfileChangeRequest.Builder().setDisplayName(value).build())
                .addOnCompleteListener(activity, task -> {
                    if (!task.isSuccessful()) { toast("Could not save your name. Please try again."); return; }
                    if (current.equals("Profile") || current.equals("Home")) refresh();
                });
            return true;
        }));
        button(box, "Log out", () -> new AlertDialog.Builder(activity).setTitle("Log out of TripMate?")
            .setPositiveButton("Log out", (d, b) -> { FirebaseAuth.getInstance().signOut(); loggedOut.run(); })
            .setNegativeButton("Stay signed in", null).show());
    }

    private LinearLayout row(LinearLayout parent) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(row, -1, -2);
        return row;
    }

    private void removable(LinearLayout parent, String label, int index) {
        LinearLayout line = row(parent);
        TextView title = text(line, label, 16, TEXT, false);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        removeButton(line, index, label);
    }

    private void removeButton(LinearLayout line, int index, String title) {
        TextView remove = text(line, "×", 25, MUTED, false);
        remove.setGravity(Gravity.CENTER);
        remove.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        remove.setContentDescription("Remove " + title);
        remove.setFocusable(true);
        remove.setOnClickListener(v -> new AlertDialog.Builder(activity).setTitle("Remove " + title + "?")
            .setNegativeButton("Cancel", null).setPositiveButton("Remove", (dlg, b) -> {
                JSONArray list = rows(current);
                list.remove(index);
                save(current, list);
                refresh();
            }).show());
    }

    private interface InputHandler { boolean accept(String value); }
    private void prompt(String title, String hint, boolean number, InputHandler handler) {
        EditText input = new EditText(activity);
        input.setSingleLine();
        input.setInputType(number ? InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL
                : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(number ? 14 : 90)});
        input.setHint(hint);
        FrameLayout wrap = new FrameLayout(activity);
        wrap.setPadding(dp(24), dp(8), dp(24), 0);
        wrap.addView(input);
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle(title).setView(wrap)
            .setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String value = input.getText().toString().trim();
            if (!value.isEmpty() && handler.accept(value)) dialog.dismiss();
            else input.setError(number ? "Enter a positive PHP amount with up to two decimal places." : "Enter a name.");
        });
    }

    private JSONObject entry(String title, long value, boolean done) {
        try { return new JSONObject().put("title", title).put("value", value).put("done", done); }
        catch (JSONException e) { throw new IllegalStateException(e); }
    }

    private JSONArray rows(String key) {
        String stored = prefs.getString(key, null);
        if (stored != null) {
            try { return new JSONArray(stored); } catch (JSONException e) { throw new IllegalStateException(e); }
        }
        JSONArray initial = new JSONArray();
        if (key.equals("Checklist")) {
            for (String item : new String[]{"Passport", "Flight tickets", "Hotel reservation", "Travel adapter"})
                initial.put(entry(item, 0, false));
        }
        if (key.equals("Itinerary")) {
            String[] plan = {"Arrival in Tokyo", "Explore Tokyo", "Visit Tokyo Tower", "Travel to Osaka", "Osaka food walk", "Departure"};
            for (int day = 0; day < plan.length; day++) initial.put(entry(plan[day], day, false));
        }
        return initial;
    }

    private void append(JSONObject item) {
        JSONArray list = rows(current);
        list.put(item);
        save(current, list);
        refresh();
    }

    private void save(String key, JSONArray list) {
        prefs.edit().putString(key, list.toString()).apply();
    }

    private void refresh() {
        int y = scroll.getScrollY();
        open(current);
        scroll.post(() -> scroll.scrollTo(0, y));
    }

    private void toast(String message) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
    }
}
