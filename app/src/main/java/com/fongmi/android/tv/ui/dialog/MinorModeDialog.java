package com.fongmi.android.tv.ui.dialog;

import android.app.Activity;
import android.content.DialogInterface;
import android.text.InputFilter;
import android.text.InputType;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.appcompat.app.AlertDialog;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.setting.MinorMode;
import com.fongmi.android.tv.utils.Notify;
import com.fongmi.android.tv.utils.ResUtil;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class MinorModeDialog {

    public static void show(Activity activity, Runnable onChanged) {
        boolean enabled = MinorMode.isEnabled();
        EditText edit = new EditText(activity);
        edit.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        edit.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        edit.setHint(R.string.minor_pin_hint);
        edit.setSingleLine(true);
        int padding = ResUtil.dp2px(24);
        FrameLayout container = new FrameLayout(activity);
        container.setPadding(padding, ResUtil.dp2px(8), padding, 0);
        container.addView(edit);
        // step: 0 = set pin, 1 = confirm pin, 2 = verify pin
        final int[] step = {enabled ? 2 : 0};
        final String[] first = {""};
        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(enabled ? R.string.minor_disable_title : R.string.minor_enable_title)
                .setMessage(enabled ? R.string.minor_disable_message : R.string.minor_enable_message)
                .setView(container)
                .setPositiveButton(R.string.dialog_positive, null)
                .setNegativeButton(R.string.dialog_negative, null)
                .create();
        dialog.setOnShowListener(d -> {
            edit.requestFocus();
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> {
                String pin = edit.getText().toString().trim();
                if (pin.length() != 4) {
                    Notify.show(R.string.minor_pin_invalid);
                    return;
                }
                if (step[0] == 0) {
                    first[0] = pin;
                    step[0] = 1;
                    edit.setText("");
                    dialog.setTitle(R.string.minor_confirm_title);
                    dialog.setMessage(activity.getString(R.string.minor_confirm_message));
                } else if (step[0] == 1) {
                    if (!pin.equals(first[0])) {
                        Notify.show(R.string.minor_pin_mismatch);
                        first[0] = "";
                        step[0] = 0;
                        edit.setText("");
                        dialog.setTitle(R.string.minor_enable_title);
                        dialog.setMessage(activity.getString(R.string.minor_enable_message));
                        return;
                    }
                    MinorMode.enable(pin);
                    Notify.show(R.string.minor_enabled);
                    dialog.dismiss();
                    if (onChanged != null) onChanged.run();
                } else {
                    if (!MinorMode.verify(pin)) {
                        Notify.show(R.string.minor_pin_wrong);
                        edit.setText("");
                        return;
                    }
                    MinorMode.disable();
                    Notify.show(R.string.minor_disabled);
                    dialog.dismiss();
                    if (onChanged != null) onChanged.run();
                }
            });
        });
        dialog.show();
    }
}
