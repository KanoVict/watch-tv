package com.fongmi.android.tv.setting;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.bean.Class;
import com.fongmi.android.tv.bean.Vod;
import com.github.catvod.utils.Prefers;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CategorySetting {

    private static final String PREFIX = "category_setting_";

    public static class Config {

        @SerializedName("order")
        public List<String> order;
        @SerializedName("hidden")
        public List<String> hidden;
        @SerializedName("hidden_names")
        public List<String> hiddenNames;
    }

    public static String id(Class item) {
        return item.getTypeId().isEmpty() ? item.getTypeName() : item.getTypeId();
    }

    public static Config getConfig(String key) {
        String json = Prefers.getString(PREFIX + key);
        if (json.isEmpty()) return null;
        try {
            return App.gson().fromJson(json, Config.class);
        } catch (Exception e) {
            return null;
        }
    }

    public static void save(String key, List<String> order, List<String> hidden, List<String> hiddenNames) {
        Config config = new Config();
        config.order = new ArrayList<>(order);
        config.hidden = new ArrayList<>(hidden);
        config.hiddenNames = new ArrayList<>(hiddenNames);
        Prefers.put(PREFIX + key, App.gson().toJson(config));
    }

    public static List<Vod> filterSearch(String key, List<Vod> list) {
        if (list == null || list.isEmpty()) return list;
        Config config = getConfig(key);
        if (config == null || config.hiddenNames == null || config.hiddenNames.isEmpty()) return list;
        Set<String> names = new HashSet<>();
        for (String name : config.hiddenNames) if (name != null && !name.trim().isEmpty()) names.add(name.trim());
        if (names.isEmpty()) return list;
        List<Vod> result = new ArrayList<>();
        for (Vod vod : list) if (!names.contains(vod.getTypeName())) result.add(vod);
        return result;
    }

    public static List<Class> filter(String key, List<Class> types) {
        if (types == null || types.isEmpty()) return types;
        if (getConfig(key) == null) return types;
        List<Class> result = arrange(key, types, false);
        return result.isEmpty() ? types : result;
    }

    public static List<Class> arrange(String key, List<Class> types) {
        return arrange(key, types, true);
    }

    private static List<Class> arrange(String key, List<Class> types, boolean includeHidden) {
        List<Class> result = new ArrayList<>();
        if (types == null || types.isEmpty()) return result;
        Config config = getConfig(key);
        List<String> order = config == null || config.order == null ? Collections.emptyList() : config.order;
        Set<String> hidden = config == null || config.hidden == null ? Collections.emptySet() : new HashSet<>(config.hidden);
        boolean[] used = new boolean[types.size()];
        for (String id : order) {
            for (int i = 0; i < types.size(); i++) {
                if (used[i] || !id.equals(id(types.get(i)))) continue;
                used[i] = true;
                if (includeHidden || !hidden.contains(id)) result.add(types.get(i));
                break;
            }
        }
        for (int i = 0; i < types.size(); i++) {
            if (used[i]) continue;
            Class item = types.get(i);
            if (includeHidden || !hidden.contains(id(item))) result.add(item);
        }
        return result;
    }
}
