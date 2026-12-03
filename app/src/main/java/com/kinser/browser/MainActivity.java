package com.kinser.browser;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.*;

public class MainActivity extends AppCompatActivity {
    private WebView web;
    private EditText address, prompt;
    private TextView answer;
    private SharedPreferences prefs;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @SuppressLint("SetJavaScriptEnabled")
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("kinser", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        LinearLayout bar = new LinearLayout(this);
        bar.setPadding(12, 8, 12, 8);
        address = new EditText(this);
        address.setSingleLine();
        address.setHint("Pesquisar ou digitar endereço");
        address.setText("https://www.google.com");
        Button go = new Button(this); go.setText("Ir");
        Button ai = new Button(this); ai.setText("IA");
        bar.addView(address, new LinearLayout.LayoutParams(0, 58, 1));
        bar.addView(go, new LinearLayout.LayoutParams(62, 58));
        bar.addView(ai, new LinearLayout.LayoutParams(62, 58));
        root.addView(bar);
        web = new WebView(this);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setSupportZoom(true);
        web.addJavascriptInterface(new PageBridge(), "Kinser");
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        go.setOnClickListener(v -> loadAddress());
        ai.setOnClickListener(v -> showAssistant());
        web.loadUrl(address.getText().toString());
        if (!prefs.contains("api_url")) showApiSetup();
    }

    private void loadAddress() {
        String s = address.getText().toString().trim();
        if (!s.startsWith("http")) s = "https://www.google.com/search?q=" + s.replace(" ", "+");
        address.setText(s); web.loadUrl(s);
    }

    private void showApiSetup() {
        LinearLayout box = new LinearLayout(this); box.setPadding(20, 4, 20, 4); box.setOrientation(LinearLayout.VERTICAL);
        EditText u = new EditText(this); u.setHint("Endpoint OpenAI-compatible"); u.setText("https://api.openai.com/v1/chat/completions");
        EditText k = new EditText(this); k.setHint("API key"); k.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        EditText m = new EditText(this); m.setHint("Modelo"); m.setText("gpt-4o-mini");
        box.addView(u); box.addView(k); box.addView(m);
        new AlertDialog.Builder(this).setTitle("Bem-vindo ao Kinser Browser")
            .setMessage("Configure o provedor do assistente. Você poderá alterar tudo nas configurações.")
            .setView(box).setPositiveButton("Salvar", (d,w) -> prefs.edit().putString("api_url", u.getText().toString()).putString("api_key", k.getText().toString()).putString("model", m.getText().toString()).apply())
            .setNegativeButton("Agora não", null).show();
    }

    private void showAssistant() {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(20, 0, 20, 0);
        prompt = new EditText(this); prompt.setHint("Pergunte sobre a página ou peça uma ação");
        answer = new TextView(this); answer.setPadding(0, 16, 0, 8);
        box.addView(prompt); box.addView(answer);
        new AlertDialog.Builder(this).setTitle("Assistente Kinser").setView(box)
            .setNeutralButton("Configurar API", (d,w) -> showApiSetup())
            .setNegativeButton("Fechar", null).setPositiveButton("Enviar", (d,w) -> askAgent()).show();
    }

    private void askAgent() {
        if (prompt == null) return;
        web.evaluateJavascript("(function(){return document.body.innerText.slice(0,12000)})()", value -> {
            String q = prompt.getText().toString(); String page = value.replace("\\n", " ");
            io.execute(() -> { String r = callApi(q, page); runOnUiThread(() -> { if (answer != null) answer.setText(r); }); });
        });
    }

    private String callApi(String q, String page) {
        try {
            String endpoint = prefs.getString("api_url", ""); String key = prefs.getString("api_key", ""); String model = prefs.getString("model", "gpt-4o-mini");
            if (endpoint.isEmpty() || key.isEmpty()) return "Configure a API primeiro.";
            JSONObject body = new JSONObject().put("model", model).put("messages", new JSONArray()
                .put(new JSONObject().put("role", "system").put("content", "Você é o assistente do Kinser Browser. Seja claro. Nunca execute uma ação sensível sem confirmação explícita."))
                .put(new JSONObject().put("role", "user").put("content", "Página atual:\n" + page + "\n\nPedido:\n" + q)));
            HttpURLConnection c = (HttpURLConnection) new URL(endpoint).openConnection(); c.setRequestMethod("POST"); c.setRequestProperty("Authorization", "Bearer " + key); c.setRequestProperty("Content-Type", "application/json"); c.setDoOutput(true);
            try (OutputStream o = c.getOutputStream()) { o.write(body.toString().getBytes(StandardCharsets.UTF_8)); }
            BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream())); StringBuilder s = new StringBuilder(), line; while ((line = r.readLine()) != null) s.append(line);
            return new JSONObject(s.toString()).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
        } catch (Exception e) { return "Erro ao consultar o provedor: " + e.getMessage(); }
    }

    class PageBridge {
        @JavascriptInterface public void requestAction(String action) {
            runOnUiThread(() -> new AlertDialog.Builder(MainActivity.this).setTitle("Confirmação necessária").setMessage("O assistente solicitou: " + action).setNegativeButton("Cancelar", null).setPositiveButton("Permitir", (d,w) -> {}).show());
        }
    }
    @Override protected void onDestroy() { io.shutdownNow(); super.onDestroy(); }
}
