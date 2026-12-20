package com.oatime.app;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Models {

    public static class Profile {
        public String name = "", puskesmas = "", startDate = "", nextControl = "";
        public int age, months = 6;

        public JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("name", name);
            o.put("puskesmas", puskesmas);
            o.put("startDate", startDate);
            o.put("nextControl", nextControl);
            o.put("age", age);
            o.put("months", months);
            return o;
        }

        public static Profile fromJson(JSONObject o) {
            Profile p = new Profile();
            p.name = o.optString("name");
            p.puskesmas = o.optString("puskesmas");
            p.startDate = o.optString("startDate");
            p.nextControl = o.optString("nextControl");
            p.age = o.optInt("age");
            p.months = o.optInt("months", 6);
            return p;
        }
    }

    public static class Schedule {
        public int id, hour, minute;
        public String drug = "", dose = "", note = "";
        public boolean active = true;

        public JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("hour", hour);
            o.put("minute", minute);
            o.put("drug", drug);
            o.put("dose", dose);
            o.put("note", note);
            o.put("active", active);
            return o;
        }

        public static Schedule fromJson(JSONObject o) {
            Schedule s = new Schedule();
            s.id = o.optInt("id");
            s.hour = o.optInt("hour");
            s.minute = o.optInt("minute");
            s.drug = o.optString("drug");
            s.dose = o.optString("dose");
            s.note = o.optString("note");
            s.active = o.optBoolean("active", true);
            return s;
        }
    }

    public static class Intake {
        public static final String TAKEN = "DIMINUM";
        public static final String MISSED = "BELUM";
        public String date = "", status = "", at = "";
        public int scheduleId;

        public JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("date", date);
            o.put("status", status);
            o.put("at", at);
            o.put("scheduleId", scheduleId);
            return o;
        }

        public static Intake fromJson(JSONObject o) {
            Intake i = new Intake();
            i.date = o.optString("date");
            i.status = o.optString("status");
            i.at = o.optString("at");
            i.scheduleId = o.optInt("scheduleId");
            return i;
        }
    }

    public static class Complaint {
        public String id = "", when = "", severity = "", note = "", status = "Terkirim";
        public List<String> symptoms = new ArrayList<>();

        public JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("when", when);
            o.put("severity", severity);
            o.put("note", note);
            o.put("status", status);
            JSONArray a = new JSONArray();
            for (String s : symptoms) a.put(s);
            o.put("symptoms", a);
            return o;
        }

        public static Complaint fromJson(JSONObject o) {
            Complaint c = new Complaint();
            c.id = o.optString("id");
            c.when = o.optString("when");
            c.severity = o.optString("severity");
            c.note = o.optString("note");
            c.status = o.optString("status", "Terkirim");
            JSONArray a = o.optJSONArray("symptoms");
            if (a != null) for (int i = 0; i < a.length(); i++) c.symptoms.add(a.optString(i));
            return c;
        }
    }

    public static class Prescription {
        public String id = "", date = "", drug = "", dose = "", source = "", note = "";
        public int days;

        public JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("date", date);
            o.put("drug", drug);
            o.put("dose", dose);
            o.put("source", source);
            o.put("note", note);
            o.put("days", days);
            return o;
        }

        public static Prescription fromJson(JSONObject o) {
            Prescription p = new Prescription();
            p.id = o.optString("id");
            p.date = o.optString("date");
            p.drug = o.optString("drug");
            p.dose = o.optString("dose");
            p.source = o.optString("source");
            p.note = o.optString("note");
            p.days = o.optInt("days");
            return p;
        }
    }
}
