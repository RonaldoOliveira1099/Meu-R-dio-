package br.com.infotec.musicradio;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    private LinearLayout layout;
    private TextView status;
    private EditText radioUrl;
    private final int GOLD = 0xFFD4AF37;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF101010);
        scroll.setFitsSystemWindows(true);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 60, 32, 40);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        scroll.addView(layout);
        setContentView(scroll);

        TextView logo = text("♫", 76);
        layout.addView(logo);

        TextView title = text("INFOTEC", 34);
        title.setTypeface(null, Typeface.BOLD);
        layout.addView(title);

        layout.addView(text("MUSIC RÁDIO PRO", 21));
        layout.addView(text("Música sem fronteiras", 15));

        status = text("Pronto para reproduzir", 18);
        layout.addView(status);

        radioUrl = new EditText(this);
        radioUrl.setHint("Cole o link HTTPS da rádio");
        radioUrl.setTextColor(Color.WHITE);
        radioUrl.setHintTextColor(0xFFAAAAAA);
        radioUrl.setSingleLine(true);
        radioUrl.setInputType(17);
        layout.addView(radioUrl, -1, -2);

        button("▶ OUVIR RÁDIO", () -> {
            String url = radioUrl.getText()
                .toString().trim();

            if (!url.startsWith("https://")) {
                Toast.makeText(this,
                    "Informe um link HTTPS válido",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            play(url, "Rádio online");
        });

        button("♫ MÚSICAS DO CELULAR", () -> {
            Intent intent = new Intent(
                Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("audio/*");
            intent.addCategory(
                Intent.CATEGORY_OPENABLE);
            startActivityForResult(intent, 100);
        });

        button("■ PARAR REPRODUÇÃO", () -> {
            stopService(new Intent(
                this, PlayerService.class));
            status.setText("Reprodução encerrada");
        });

        layout.addView(text("INFOTEC • PREMIUM", 14));
        layout.addView(text("Versão 1.0", 12));

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{
                "android.permission.POST_NOTIFICATIONS"
            }, 200);
        }
    }

    private TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(GOLD);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, 15, 0, 15);
        return t;
    }

    private void button(String name, Runnable action) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextColor(Color.BLACK);
        b.setTypeface(null, Typeface.BOLD);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(GOLD);
        bg.setCornerRadius(24);
        b.setBackground(bg);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, 16, 0, 16);
        layout.addView(b, p);

        b.setOnClickListener(v -> action.run());
    }

    private void play(String url, String title) {
        Intent i = new Intent(this, PlayerService.class);
        i.putExtra("url", url);
        i.putExtra("title", title);
        startForegroundService(i);
        status.setText("Carregando: " + title);
    }

    @Override
    protected void onActivityResult(
        int request, int result, Intent data) {

        super.onActivityResult(request, result, data);

        if (request == 100 && result == RESULT_OK
            && data != null && data.getData() != null) {

            play(data.getData().toString(),
                "Música do celular");
        }
    }
}
