package com.kuvalda.awgpult;

import android.app.Activity;
import android.os.Bundle;

public class DownActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Toggler.send(this, false, false);
        finish();
        overridePendingTransition(0, 0);
    }
}
