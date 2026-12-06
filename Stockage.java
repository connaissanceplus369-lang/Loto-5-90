package com.loto590.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Enregistrement des tirages et des analyses dans le téléphone. */
public final class Stockage {

    /** Un tirage enregistré. */
    public static final class Tirage {
        public String date = "";   // aaaa-mm-jj, ou vide
        public int[] n;            // numéros triés
        public int[] o;            // ordre de sortie, peut être null
    }

    /** Une ligne analysée : tirage 1 ou Gagnants (k = 0), tirage 2 ou Machine (k = 1). */
    public static final class Partie {
        public int k;
        public int[] n;
        public List<Integer> r;    // numéros à jouer, null si la lecture est incomplète
    }

    /** Une analyse enregistrée. */
    public static final class Analyse {
        public long t;
        public String nom = "";
        public final List<Partie> a = new ArrayList<>();
    }

    private final SharedPreferences sp;

    public Stockage(Context c) {
        sp = c.getSharedPreferences("chargeur", Context.MODE_PRIVATE);
    }

    private static int[] tab(JSONArray a) throws Exception {
        int[] r = new int[a.length()];
        for (int i = 0; i < r.length; i++) {
            r[i] = a.getInt(i);
        }
        return r;
    }

    private static JSONArray json(int[] n) {
        JSONArray a = new JSONArray();
        for (int x : n) {
            a.put(x);
        }
        return a;
    }

    public List<Tirage> tirages() {
        List<Tirage> l = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(sp.getString("tirages", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Tirage t = new Tirage();
                t.date = o.optString("d", "");
                t.n = tab(o.getJSONArray("n"));
                JSONArray oo = o.optJSONArray("o");
                t.o = oo == null ? null : tab(oo);
                l.add(t);
            }
        } catch (Exception e) {
            l.clear();
        }
        return l;
    }

    public void sauverTirages(List<Tirage> l) {
        try {
            JSONArray a = new JSONArray();
            for (Tirage t : l) {
                JSONObject o = new JSONObject();
                o.put("d", t.date);
                o.put("n", json(t.n));
                if (t.o != null) {
                    o.put("o", json(t.o));
                }
                a.put(o);
            }
            sp.edit().putString("tirages", a.toString()).apply();
        } catch (Exception e) {
            // rien à faire : l'enregistrement sera retenté à la prochaine action
        }
    }

    public List<Analyse> analyses() {
        List<Analyse> l = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(sp.getString("analyses", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Analyse e = new Analyse();
                e.t = o.getLong("t");
                e.nom = o.optString("nom", "");
                JSONArray pa = o.getJSONArray("a");
                for (int j = 0; j < pa.length(); j++) {
                    JSONObject po = pa.getJSONObject(j);
                    Partie p = new Partie();
                    p.k = po.getInt("k");
                    p.n = tab(po.getJSONArray("n"));
                    p.r = new ArrayList<>();
                    JSONArray ra = po.getJSONArray("r");
                    for (int z = 0; z < ra.length(); z++) {
                        p.r.add(ra.getInt(z));
                    }
                    e.a.add(p);
                }
                l.add(e);
            }
        } catch (Exception e) {
            l.clear();
        }
        return l;
    }

    public void sauverAnalyses(List<Analyse> l) {
        try {
            JSONArray a = new JSONArray();
            for (Analyse e : l) {
                JSONObject o = new JSONObject();
                o.put("t", e.t);
                o.put("nom", e.nom);
                JSONArray pa = new JSONArray();
                for (Partie p : e.a) {
                    if (p.r == null) {
                        continue;
                    }
                    JSONObject po = new JSONObject();
                    po.put("k", p.k);
                    po.put("n", json(p.n));
                    JSONArray ra = new JSONArray();
                    for (int x : p.r) {
                        ra.put(x);
                    }
                    po.put("r", ra);
                    pa.put(po);
                }
                o.put("a", pa);
                a.put(o);
            }
            sp.edit().putString("analyses", a.toString()).apply();
        } catch (Exception e) {
            // rien à faire : l'enregistrement sera retenté à la prochaine action
        }
    }
}
