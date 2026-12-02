package com.kuvalda.awgpult;

import android.app.Activity;
import android.os.Bundle;

public class UpActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Toggler.send(this, true, false);
        finish();
        overridePendingTransition(0, 0);
    }
}
