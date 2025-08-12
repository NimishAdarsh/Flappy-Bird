package com.flappybird.game;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class CoinManager {
    private static final String PREFS_NAME = "FlappyBirdCoins";
    private static final String COINS_KEY = "coins";
    private static final String PURCHASED_SKINS_KEY = "purchased_skins";
    private static final String SELECTED_SKIN_KEY = "selected_skin";

    private SharedPreferences prefs;
    private int coins;
    private Set<BirdSkin> purchasedSkins;
    private BirdSkin selectedSkin;

    public CoinManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadData();
    }

    private void loadData() {
        // Load coins
        coins = prefs.getInt(COINS_KEY, 0);

        // Load purchased skins
        purchasedSkins = new HashSet<>();
        Set<String> purchasedSkinsStr = prefs.getStringSet(PURCHASED_SKINS_KEY, new HashSet<>());
        for (String skinName : purchasedSkinsStr) {
            try {
                purchasedSkins.add(BirdSkin.valueOf(skinName));
            } catch (IllegalArgumentException e) {
                // Skip invalid skin names
            }
        }

        // Always add free skins
        for (BirdSkin skin : BirdSkin.values()) {
            if (skin.isFree()) {
                purchasedSkins.add(skin);
            }
        }

        // Load selected skin
        String selectedSkinStr = prefs.getString(SELECTED_SKIN_KEY, BirdSkin.YELLOW.name());
        try {
            selectedSkin = BirdSkin.valueOf(selectedSkinStr);
        } catch (IllegalArgumentException e) {
            selectedSkin = BirdSkin.YELLOW; // Default fallback
        }

        // Ensure selected skin is purchased
        if (!purchasedSkins.contains(selectedSkin)) {
            selectedSkin = BirdSkin.YELLOW;
        }
    }

    private void saveData() {
        SharedPreferences.Editor editor = prefs.edit();

        // Save coins
        editor.putInt(COINS_KEY, coins);

        // Save purchased skins
        Set<String> purchasedSkinsStr = new HashSet<>();
        for (BirdSkin skin : purchasedSkins) {
            purchasedSkinsStr.add(skin.name());
        }
        editor.putStringSet(PURCHASED_SKINS_KEY, purchasedSkinsStr);

        // Save selected skin
        editor.putString(SELECTED_SKIN_KEY, selectedSkin.name());

        editor.apply();
    }

    public void addCoins(int amount) {
        coins += amount;
        saveData();
    }

    public boolean spendCoins(int amount) {
        if (coins >= amount) {
            coins -= amount;
            saveData();
            return true;
        }
        return false;
    }

    public int getCoins() {
        return coins;
    }

    public boolean purchaseSkin(BirdSkin skin) {
        if (skin.isFree() || purchasedSkins.contains(skin)) {
            return true; // Already owned
        }

        if (spendCoins(skin.getPrice())) {
            purchasedSkins.add(skin);
            saveData();
            return true;
        }
        return false;
    }

    public boolean isSkinPurchased(BirdSkin skin) {
        return purchasedSkins.contains(skin);
    }

    public void selectSkin(BirdSkin skin) {
        if (purchasedSkins.contains(skin)) {
            selectedSkin = skin;
            saveData();
        }
    }

    public BirdSkin getSelectedSkin() {
        return selectedSkin;
    }

    public Set<BirdSkin> getPurchasedSkins() {
        return new HashSet<>(purchasedSkins);
    }
}
