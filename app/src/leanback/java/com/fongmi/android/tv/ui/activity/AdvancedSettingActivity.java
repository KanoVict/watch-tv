package com.fongmi.android.tv.ui.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.databinding.ActivityAdvancedSettingBinding;
import com.fongmi.android.tv.setting.MinorMode;
import com.fongmi.android.tv.ui.base.BaseActivity;
import com.fongmi.android.tv.ui.dialog.MinorModeDialog;

public class AdvancedSettingActivity extends BaseActivity {

    private ActivityAdvancedSettingBinding mBinding;

    public static void start(Activity activity) {
        activity.startActivity(new Intent(activity, AdvancedSettingActivity.class));
    }

    @Override
    protected ViewBinding getBinding() {
        return mBinding = ActivityAdvancedSettingBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void initView(Bundle savedInstanceState) {
        mBinding.minorMode.requestFocus();
        refresh();
    }

    @Override
    protected void initEvent() {
        mBinding.minorMode.setOnClickListener(v -> MinorModeDialog.show(this, this::refresh));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mBinding != null) refresh();
    }

    private void refresh() {
        mBinding.minorModeText.setText(MinorMode.isEnabled() ? R.string.minor_mode_on : R.string.minor_mode_off);
    }
}
