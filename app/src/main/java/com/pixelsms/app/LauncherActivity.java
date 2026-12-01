package com.pixelsms.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

public final class LauncherActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        // Keep the running inbox in a separate task when its launcher alias changes.
        Intent inbox = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(inbox);
        finish();
    }
}
