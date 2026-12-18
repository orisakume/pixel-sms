package com.pixelsms.app;

import android.app.Activity;
import android.app.KeyguardManager;
import android.os.Bundle;
import android.widget.Toast;

public final class NotificationActionActivity extends Activity {
    private boolean handled;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setDimAmount(0);
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (!focused || handled) return;
        handled = true;
        String code = getIntent().getStringExtra(SmsNotifications.OTP);
        String sender = getIntent().getStringExtra(SmsNotifications.ADDRESS);
        if (sender != null && !PrivateSenders.contains(this, sender) &&
            code != null && code.matches("[0-9]{4,8}") &&
            !getSystemService(KeyguardManager.class).isDeviceLocked() &&
            !getSharedPreferences("pixel", MODE_PRIVATE).getBoolean("lock", false)) {
            SmsNotifications.copy(this, code, true);
            SmsNotifications.cancel(this, sender);
            Toast.makeText(this, "OTP copied", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
