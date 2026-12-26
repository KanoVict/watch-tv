package com.fongmi.android.tv.ui.dialog;

import android.app.Activity;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.appcompat.app.AlertDialog;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.bean.Class;
import com.fongmi.android.tv.event.RefreshEvent;
import com.fongmi.android.tv.setting.CategorySetting;
import com.fongmi.android.tv.utils.Notify;
import com.fongmi.android.tv.utils.ResUtil;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CategorySettingDialog {

    public static void show(Activity activity, String siteKey, String siteName, List<Class> types) {
        List<Class> items = CategorySetting.arrange(siteKey, types);
        if (items.isEmpty()) {
            Notify.show(R.string.category_empty);
            return;
        }
        CategorySetting.Config config = CategorySetting.getConfig(siteKey);
        Set<String> hidden = new HashSet<>();
        if (config != null && config.hidden != null) hidden.addAll(config.hidden);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = ResUtil.dp2px(16);
        container.setPadding(padding, ResUtil.dp2px(8), padding, ResUtil.dp2px(8));
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(container);
        List<ViewGroup> rows = new ArrayList<>();
        render(activity, container, items, hidden, rows);

        String title = activity.getString(R.string.category_title);
        if (!TextUtils.isEmpty(siteName)) title = title + " - " + siteName;
        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(title)
                .setView(scroll)
                .setPositiveButton(R.string.category_save, null)
                .setNegativeButton(R.string.dialog_negative, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> {
            List<String> order = new ArrayList<>();
            List<String> hiddenIds = new ArrayList<>();
            List<String> hiddenNames = new ArrayList<>();
            for (Class item : items) {
                String id = CategorySetting.id(item);
                order.add(id);
                if (hidden.contains(id)) {
                    hiddenIds.add(id);
                    String name = item.getTypeName().trim();
                    if (!TextUtils.isEmpty(name)) hiddenNames.add(name);
                }
            }
            if (hiddenIds.size() >= items.size()) {
                Notify.show(R.string.category_keep_one);
                return;
            }
            CategorySetting.save(siteKey, order, hiddenIds, hiddenNames);
            Notify.show(R.string.category_saved);
            RefreshEvent.home();
            dialog.dismiss();
        }));
        dialog.show();
    }

    private static void render(Activity activity, LinearLayout container, List<Class> items, Set<String> hidden, List<ViewGroup> rows) {
        container.removeAllViews();
        rows.clear();
        for (int i = 0; i < items.size(); i++) {
            Class item = items.get(i);
            String id = CategorySetting.id(item);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, ResUtil.dp2px(4), 0, ResUtil.dp2px(4));

            CheckBox check = new CheckBox(activity);
            check.setText(TextUtils.isEmpty(item.getTypeName()) ? id : item.getTypeName());
            check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            check.setChecked(!hidden.contains(id));
            check.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) hidden.remove(id);
                else hidden.add(id);
            });
            row.addView(check, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            int index = i;
            Button up = new Button(activity);
            up.setText(R.string.category_move_up);
            up.setEnabled(index > 0);
            up.setMinimumWidth(0);
            up.setPadding(ResUtil.dp2px(8), 0, ResUtil.dp2px(8), 0);
            up.setOnClickListener(v -> move(activity, container, items, hidden, rows, index, -1));
            row.addView(up);

            Button down = new Button(activity);
            down.setText(R.string.category_move_down);
            down.setEnabled(index < items.size() - 1);
            down.setMinimumWidth(0);
            down.setPadding(ResUtil.dp2px(8), 0, ResUtil.dp2px(8), 0);
            down.setOnClickListener(v -> move(activity, container, items, hidden, rows, index, 1));
            row.addView(down);

            container.addView(row);
            rows.add(row);
        }
    }

    private static void move(Activity activity, LinearLayout container, List<Class> items, Set<String> hidden, List<ViewGroup> rows, int index, int delta) {
        int target = index + delta;
        if (target < 0 || target >= items.size()) return;
        items.add(target, items.remove(index));
        render(activity, container, items, hidden, rows);
        if (target < rows.size()) rows.get(target).getChildAt(0).requestFocus();
    }
}
