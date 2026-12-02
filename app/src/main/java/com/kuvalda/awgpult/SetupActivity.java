package com.kuvalda.awgpult;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class SetupActivity extends Activity {
    private static final int REQ_PERM = 101;
    private TextView statusText;
    private EditText tunnelInput;

    private int dp(int v) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private GradientDrawable roundedBg(int fillColor, int strokeColor, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) {
            gd.setStroke(dp(1), strokeColor);
        }
        return gd;
    }

    private Button makeButton(String text, int bgColor) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(roundedBg(bgColor, 0, 12));
        b.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        b.setLayoutParams(lp);
        return b;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.parseColor("#0F172A"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, dp(28), pad, pad);

        TextView title = new TextView(this);
        title.setText("AWG Пульт");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Фоновое управление AmneziaWG для Сценариев Samsung (без GPS и расхода батареи)");
        subtitle.setTextColor(Color.parseColor("#94A3B8"));
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(4);
        subLp.bottomMargin = dp(16);
        subtitle.setLayoutParams(subLp);
        root.addView(subtitle);

        statusText = new TextView(this);
        statusText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        statusText.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.bottomMargin = dp(16);
        statusText.setLayoutParams(stLp);
        root.addView(statusText);

        // Шаг 1
        LinearLayout card1 = new LinearLayout(this);
        card1.setOrientation(LinearLayout.VERTICAL);
        card1.setBackground(roundedBg(Color.parseColor("#1E293B"), Color.parseColor("#334155"), 14));
        card1.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams c1Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        c1Lp.bottomMargin = dp(14);
        card1.setLayoutParams(c1Lp);

        TextView step1Title = new TextView(this);
        step1Title.setText("Шаг 1. Доступ к AmneziaWG");
        step1Title.setTextColor(Color.WHITE);
        step1Title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        step1Title.setTypeface(Typeface.DEFAULT_BOLD);
        card1.addView(step1Title);

        TextView step1Hint = new TextView(this);
        step1Hint.setText("1) В самом AmneziaWG откройте Настройки (шестерёнка) и включите «Разрешить управление внешними приложениями».\n2) Нажмите кнопку ниже, чтобы выдать системное разрешение.");
        step1Hint.setTextColor(Color.parseColor("#CBD5E1"));
        step1Hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        step1Hint.setPadding(0, dp(6), 0, dp(4));
        card1.addView(step1Hint);

        Button openAwgBtn = makeButton("Открыть AmneziaWG", Color.parseColor("#334155"));
        openAwgBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent launch = getPackageManager().getLaunchIntentForPackage(Toggler.AWG_PKG);
                if (launch != null) {
                    startActivity(launch);
                } else {
                    Toast.makeText(SetupActivity.this, "Приложение AmneziaWG не найдено", Toast.LENGTH_SHORT).show();
                }
            }
        });
        card1.addView(openAwgBtn);

        Button permBtn = makeButton("Выдать разрешение на управление", Color.parseColor("#2563EB"));
        permBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Toggler.hasControlPermission(SetupActivity.this)) {
                    Toast.makeText(SetupActivity.this, "Разрешение уже выдано!", Toast.LENGTH_SHORT).show();
                    refreshStatus();
                } else {
                    requestPermissions(new String[]{Toggler.AWG_PERMISSION}, REQ_PERM);
                }
            }
        });
        card1.addView(permBtn);
        root.addView(card1);

        // Шаг 2
        LinearLayout card2 = new LinearLayout(this);
        card2.setOrientation(LinearLayout.VERTICAL);
        card2.setBackground(roundedBg(Color.parseColor("#1E293B"), Color.parseColor("#334155"), 14));
        card2.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams c2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        c2Lp.bottomMargin = dp(14);
        card2.setLayoutParams(c2Lp);

        TextView step2Title = new TextView(this);
        step2Title.setText("Шаг 2. Точное имя туннеля");
        step2Title.setTextColor(Color.WHITE);
        step2Title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        step2Title.setTypeface(Typeface.DEFAULT_BOLD);
        card2.addView(step2Title);

        TextView step2Hint = new TextView(this);
        step2Hint.setText("Введите название профиля точь-в-точь как в списке AmneziaWG (с учётом заглавных букв):");
        step2Hint.setTextColor(Color.parseColor("#CBD5E1"));
        step2Hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        step2Hint.setPadding(0, dp(6), 0, dp(10));
        card2.addView(step2Hint);

        tunnelInput = new EditText(this);
        tunnelInput.setHint("Например: Moscow или wg0");
        tunnelInput.setHintTextColor(Color.parseColor("#64748B"));
        tunnelInput.setTextColor(Color.WHITE);
        tunnelInput.setSingleLine(true);
        tunnelInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        tunnelInput.setText(Toggler.getTunnelName(this));
        tunnelInput.setBackground(roundedBg(Color.parseColor("#0F172A"), Color.parseColor("#475569"), 10));
        tunnelInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        card2.addView(tunnelInput);

        Button saveBtn = makeButton("Сохранить имя туннеля", Color.parseColor("#D97706"));
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String val = tunnelInput.getText().toString().trim();
                tunnelInput.setText(val);
                Toggler.saveTunnelName(SetupActivity.this, val);
                refreshStatus();
                Toast.makeText(SetupActivity.this,
                        val.isEmpty() ? "Имя очищено" : "Сохранено: " + val,
                        Toast.LENGTH_SHORT).show();
            }
        });
        card2.addView(saveBtn);
        root.addView(card2);

        // Шаг 3
        LinearLayout card3 = new LinearLayout(this);
        card3.setOrientation(LinearLayout.VERTICAL);
        card3.setBackground(roundedBg(Color.parseColor("#1E293B"), Color.parseColor("#334155"), 14));
        card3.setPadding(dp(16), dp(16), dp(16), dp(16));

        TextView step3Title = new TextView(this);
        step3Title.setText("Шаг 3. Проверка и Сценарии Samsung");
        step3Title.setTextColor(Color.WHITE);
        step3Title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        step3Title.setTypeface(Typeface.DEFAULT_BOLD);
        card3.addView(step3Title);

        TextView step3Hint = new TextView(this);
        step3Hint.setText("Проверьте кнопки ниже. Затем в Сценариях Samsung выберите: Приложения → Открыть приложение или выполнить действие в приложении → «AWG: Выключить VPN» (дома) и «AWG: Включить VPN» (вне дома).");
        step3Hint.setTextColor(Color.parseColor("#CBD5E1"));
        step3Hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        step3Hint.setPadding(0, dp(6), 0, dp(6));
        card3.addView(step3Hint);

        Button testOnBtn = makeButton("Проверить: ВКЛЮЧИТЬ VPN", Color.parseColor("#059669"));
        testOnBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toggler.saveTunnelName(SetupActivity.this, tunnelInput.getText().toString().trim());
                refreshStatus();
                Toggler.send(SetupActivity.this, true, true);
            }
        });
        card3.addView(testOnBtn);

        Button testOffBtn = makeButton("Проверить: ВЫКЛЮЧИТЬ VPN", Color.parseColor("#DC2626"));
        testOffBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toggler.saveTunnelName(SetupActivity.this, tunnelInput.getText().toString().trim());
                refreshStatus();
                Toggler.send(SetupActivity.this, false, true);
            }
        });
        card3.addView(testOffBtn);
        root.addView(card3);

        scroll.addView(root);
        setContentView(scroll);
        refreshStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private void refreshStatus() {
        boolean awgOk = Toggler.isAwgInstalled(this);
        boolean permOk = Toggler.hasControlPermission(this);
        String tun = Toggler.getTunnelName(this);

        StringBuilder sb = new StringBuilder();
        sb.append(awgOk ? "✅ AmneziaWG установлен\n" : "❌ AmneziaWG не найден\n");
        sb.append(permOk ? "✅ Разрешение на управление выдано\n" : "⚠️ Разрешение ещё не выдано (см. Шаг 1)\n");
        sb.append(!tun.isEmpty() ? "✅ Активный профиль: " + tun : "⚠️ Имя туннеля не задано (см. Шаг 2)");

        statusText.setText(sb.toString());
        if (awgOk && permOk && !tun.isEmpty()) {
            statusText.setTextColor(Color.parseColor("#A7F3D0"));
            statusText.setBackground(roundedBg(Color.parseColor("#064E3B"), Color.parseColor("#10B981"), 12));
        } else {
            statusText.setTextColor(Color.parseColor("#FDE68A"));
            statusText.setBackground(roundedBg(Color.parseColor("#451A03"), Color.parseColor("#F59E0B"), 12));
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        refreshStatus();
        if (requestCode == REQ_PERM) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Отлично! Разрешение получено.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Разрешите «Управление туннелями AmneziaWG» в настройках приложения", Toast.LENGTH_LONG).show();
                Intent settings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", getPackageName(), null));
                startActivity(settings);
            }
        }
    }
}
