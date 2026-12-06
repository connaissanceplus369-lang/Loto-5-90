package com.loto590.app;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** Petits outils pour construire les écrans. */
final class Ui {

    static final int INK = 0xFF14213D;
    static final int VERT = 0xFF0F5C4A;
    static final int VERT_F = 0xFF0A3F33;
    static final int MENTHE = 0xFFE6F0EB;
    static final int OR = 0xFFF2B705;
    static final int TRAIT = 0xFFCBD9D1;
    static final int FOND = 0xFFF5F8F6;
    static final int GRIS = 0xFF4D6A5F;
    static final int ROUGE = 0xFF9A3412;
    static final int BLANC = 0xFFFFFFFF;

    private Ui() { }

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static int largeur(Context c) {
        return c.getResources().getDisplayMetrics().widthPixels;
    }

    static GradientDrawable forme(Context c, int fond, float rayonDp, int trait, float traitDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fond);
        g.setCornerRadius(dp(c, rayonDp));
        if (trait != 0) {
            g.setStroke(Math.max(1, dp(c, traitDp)), trait);
        }
        return g;
    }

    static GradientDrawable rond(Context c, int fond, int trait, float traitDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(fond);
        if (trait != 0) {
            g.setStroke(Math.max(1, dp(c, traitDp)), trait);
        }
        return g;
    }

    static LinearLayout colonne(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static LinearLayout ligne(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    static LinearLayout.LayoutParams lp(int l, int h, int g, int t, int d, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(l, h);
        p.setMargins(g, t, d, b);
        return p;
    }

    static LinearLayout.LayoutParams pleine(Context c, float hautDp, float basDp) {
        return lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
                0, dp(c, hautDp), 0, dp(c, basDp));
    }

    static TextView txt(Context c, String s, float sp, int couleur, boolean gras) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(couleur);
        if (gras) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return t;
    }

    static TextView serif(Context c, String s, float sp, int couleur) {
        TextView t = txt(c, s, sp, couleur, false);
        t.setTypeface(Typeface.SERIF, Typeface.BOLD);
        return t;
    }

    /** Titre de section, ajouté avec ses marges. */
    static TextView titre(Context c, String s) {
        TextView t = serif(c, s, 18, INK);
        t.setLayoutParams(pleine(c, 22, 6));
        return t;
    }

    static TextView note(Context c, String s) {
        TextView t = txt(c, s, 13.5f, GRIS, false);
        t.setLayoutParams(pleine(c, 4, 8));
        return t;
    }

    static TextView bouton(Context c, String s, int fond, int couleur, View.OnClickListener l) {
        TextView t = txt(c, s, 16, couleur, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 12), dp(c, 14), dp(c, 12), dp(c, 14));
        t.setBackground(forme(c, fond, 10, 0, 0));
        t.setClickable(true);
        t.setOnClickListener(l);
        t.setLayoutParams(pleine(c, 10, 0));
        return t;
    }

    static TextView lien(Context c, String s, int couleur, View.OnClickListener l) {
        TextView t = txt(c, s, 12.5f, couleur, true);
        t.setPadding(dp(c, 6), dp(c, 8), dp(c, 6), dp(c, 8));
        t.setClickable(true);
        t.setOnClickListener(l);
        return t;
    }

    /** Une boule de loto. */
    static TextView boule(Context c, int n, int tailleDp, float sp) {
        TextView t = serif(c, String.valueOf(n), sp, BLANC);
        t.setGravity(Gravity.CENTER);
        t.setBackground(rond(c, VERT, 0, 0));
        int px = dp(c, tailleDp);
        t.setLayoutParams(lp(px, px, 0, 0, dp(c, 4), dp(c, 4)));
        return t;
    }

    /** Des boules sur plusieurs lignes si besoin. */
    static LinearLayout boules(Context c, List<Integer> l, int tailleDp, float sp) {
        LinearLayout col = colonne(c);
        int dispo = largeur(c) - dp(c, 32);
        int par = Math.max(1, dispo / (dp(c, tailleDp) + dp(c, 4)));
        LinearLayout cur = null;
        for (int i = 0; i < l.size(); i++) {
            if (i % par == 0) {
                cur = ligne(c);
                col.addView(cur);
            }
            cur.addView(boule(c, l.get(i), tailleDp, sp));
        }
        col.setLayoutParams(pleine(c, 4, 4));
        return col;
    }

    /** Centre les lignes de boules. */
    static LinearLayout centrer(LinearLayout col) {
        for (int i = 0; i < col.getChildCount(); i++) {
            View v = col.getChildAt(i);
            if (v instanceof LinearLayout) {
                ((LinearLayout) v).setGravity(Gravity.CENTER);
            }
        }
        return col;
    }

    /** Une rangée de boules sur une seule ligne (tableau de numéros). */
    static LinearLayout rangeeBoules(Context c, int[] n, int tailleDp, float sp) {
        LinearLayout r = ligne(c);
        for (int x : n) {
            r.addView(boule(c, x, tailleDp, sp));
        }
        return r;
    }

    /** Une carte : un trait de séparation puis le contenu. */
    static LinearLayout carte(Context c) {
        LinearLayout k = colonne(c);
        View trait = new View(c);
        trait.setBackgroundColor(TRAIT);
        k.addView(trait, lp(LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 1)), 0, 0, 0, dp(c, 6)));
        k.setLayoutParams(pleine(c, 14, 0));
        return k;
    }
}
