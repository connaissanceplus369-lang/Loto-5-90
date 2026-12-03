package com.loto590.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import org.json.JSONObject;

public class MainActivity extends Activity {
    private static final int CODE_IMAGE = 4021;
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#0A3F33"));
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.addJavascriptInterface(new Pont(), "Android");
        web.setWebViewClient(new WebViewClient());
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    private class Pont {
        @JavascriptInterface
        public void pickImage() {
            runOnUiThread(() -> {
                Intent choix = new Intent(Intent.ACTION_GET_CONTENT);
                choix.setType("image/*");
                startActivityForResult(Intent.createChooser(choix, "Choisir une capture"), CODE_IMAGE);
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != CODE_IMAGE || resultCode != RESULT_OK || data == null) {
            return;
        }
        Uri uri = data.getData();
        if (uri == null) {
            return;
        }
        try {
            InputImage image = InputImage.fromFilePath(this, uri);
            TextRecognizer lecteur = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
            lecteur.process(image)
                    .addOnSuccessListener(resultat -> web.evaluateJavascript(
                            "lireTexte(" + JSONObject.quote(resultat.getText()) + ")", null))
                    .addOnFailureListener(e -> web.evaluateJavascript("lireErreur()", null));
        } catch (Exception e) {
            web.evaluateJavascript("lireErreur()", null);
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
