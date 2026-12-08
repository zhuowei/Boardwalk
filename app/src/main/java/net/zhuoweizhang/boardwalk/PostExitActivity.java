package net.zhuoweizhang.boardwalk;

import android.app.Activity;
import android.os.Bundle;

/** Legacy post-exit activity retained for compatibility; advertising has been removed. */
public class PostExitActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        finish();
    }
}
