package fr.herve.torche;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.*;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

public final class TorchActivity extends Activity {
    private DevicePolicyManager policy;
    private ComponentName admin;
    private FrameLayout stage;
    private Power power;
    private TextView option;
    private boolean lit, dim;

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        policy = getSystemService(DevicePolicyManager.class);
        admin = new ComponentName(this, LockAdmin.class);
        stage = new FrameLayout(this);
        power = new Power();
        stage.addView(power, new FrameLayout.LayoutParams(dp(124), dp(124), Gravity.CENTER));
        option = new TextView(this);
        option.setGravity(Gravity.CENTER);
        option.setTextSize(15);
        option.setTextColor(0xffc2cad2);
        option.setPadding(dp(16),dp(14),dp(16),dp(14));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);
        params.bottomMargin = dp(32);
        stage.addView(option, params);
        setContentView(stage);
        option.setOnClickListener(v -> configureLock());
        power.setOnClickListener(v -> render(true, false));
        stage.setOnClickListener(v -> {
            if (!lit) return;
            render(false, true);
            if (active()) {
                try { policy.lockNow(); }
                catch (SecurityException e) { unavailable(); }
            }
        });
        render(state != null && state.getBoolean("lit"), state != null && state.getBoolean("dim"));
        if (getIntent().getBooleanExtra("auto", false)) render(true, false);
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent.getBooleanExtra("auto", false)) render(true, false);
    }

    private boolean active() {
        return policy != null && policy.isAdminActive(admin);
    }

    private void unavailable() {
        Toast.makeText(this, "Verrouillage indisponible sur cet appareil", Toast.LENGTH_LONG).show();
    }

    private void configureLock() {
        try {
            if (active()) {
                policy.removeActiveAdmin(admin);
                option.setText("Désactivation en cours…");
                option.postDelayed(this::updateOption, 1000);
            } else {
                startActivity(new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                    .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
                    .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                        "Permet à Torche de verrouiller le téléphone et d’éteindre l’écran au second appui."));
            }
        } catch (ActivityNotFoundException | SecurityException e) { unavailable(); }
    }

    private void updateOption() {
        option.setText(active() ? "Désactiver le verrouillage à l’extinction"
                                : "Activer le verrouillage à l’extinction");
    }

    @Override protected void onResume() {
        super.onResume();
        updateOption();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putBoolean("lit", lit);
        out.putBoolean("dim", dim);
        super.onSaveInstanceState(out);
    }

    @Override protected void onStop() {
        if (!isChangingConfigurations()) render(false, false);
        super.onStop();
    }

    private void render(boolean on, boolean dark) {
        lit = on;
        dim = dark;
        Window window = getWindow();
        WindowManager.LayoutParams attrs = window.getAttributes();
        attrs.screenBrightness = on ? 1f : dark ? 0f : -1f;
        window.setAttributes(attrs);
        if (on) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        stage.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        stage.setClickable(on);
        stage.setFocusable(on);
        stage.setContentDescription(on ? "Éteindre la torche" : null);
        power.setVisibility(on ? View.GONE : View.VISIBLE);
        stage.setBackgroundColor(on ? Color.WHITE : Color.BLACK);
        option.setVisibility(on || dark ? View.GONE : View.VISIBLE);
        power.setContentDescription("Allumer la torche");
        power.invalidate();
    }

    private final class Power extends View {
        final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
        Power() {
            super(TorchActivity.this);
            setFocusable(true);
            pen.setStyle(Paint.Style.STROKE);
            pen.setStrokeCap(Paint.Cap.ROUND);
        }
        @Override public CharSequence getAccessibilityClassName() { return Button.class.getName(); }
        @Override protected void drawableStateChanged() { super.drawableStateChanged(); invalidate(); }
        @Override protected void onDraw(Canvas canvas) {
            float r = getWidth()/2f;
            canvas.translate(r,r);
            canvas.scale(r/62,r/62);
            pen.setColor(dim ? 0x88ffffff : 0xffffcf74);
            pen.setStrokeWidth(isPressed() || isFocused() ? 3 : 1.5f);
            canvas.drawCircle(0,0,59,pen);
            pen.setStrokeWidth(4);
            canvas.drawArc(-21,-19,21,23,-54,288,false,pen);
            canvas.drawLine(0,-25,0,-2,pen);
        }
    }
}
