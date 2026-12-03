package ua.edu.duit.passwordvault.password;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class PasswordRepository {
    private static final String PREFS = "encrypted_vault";
    private static final String KEY_ITEMS = "items";
    private final SharedPreferences preferences;
    private final CryptoManager cryptoManager = new CryptoManager();

    public PasswordRepository(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public List<PasswordItem> load() throws GeneralSecurityException, JSONException {
        JSONArray array = new JSONArray(preferences.getString(KEY_ITEMS, "[]"));
        List<PasswordItem> items = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject stored = array.getJSONObject(i);
            String id = stored.getString("id");
            JSONObject data = new JSONObject(cryptoManager.decrypt(
                    stored.getString("iv"), stored.getString("ciphertext")));
            items.add(new PasswordItem(id,
                    data.getString("service"),
                    data.getString("username"),
                    data.getString("password"),
                    data.optString("note", "")));
        }
        return items;
    }

    public String save(String id, String service, String username, String password, String note)
            throws GeneralSecurityException, JSONException {
        String itemId = id == null ? UUID.randomUUID().toString() : id;
        JSONObject data = new JSONObject();
        data.put("service", service);
        data.put("username", username);
        data.put("password", password);
        data.put("note", note);
        CryptoManager.EncryptedValue encrypted = cryptoManager.encrypt(data.toString());

        JSONArray updated = new JSONArray();
        JSONArray current = new JSONArray(preferences.getString(KEY_ITEMS, "[]"));
        boolean replaced = false;
        for (int i = 0; i < current.length(); i++) {
            JSONObject entry = current.getJSONObject(i);
            if (itemId.equals(entry.optString("id"))) {
                updated.put(storedEntry(itemId, encrypted));
                replaced = true;
            } else {
                updated.put(entry);
            }
        }
        if (!replaced) {
            updated.put(storedEntry(itemId, encrypted));
        }
        if (!preferences.edit().putString(KEY_ITEMS, updated.toString()).commit()) {
            throw new IllegalStateException("Не вдалося зберегти зашифрований запис.");
        }
        return itemId;
    }

    public void delete(String id) throws JSONException {
        JSONArray current = new JSONArray(preferences.getString(KEY_ITEMS, "[]"));
        JSONArray updated = new JSONArray();
        for (int i = 0; i < current.length(); i++) {
            JSONObject entry = current.getJSONObject(i);
            if (!id.equals(entry.optString("id"))) {
                updated.put(entry);
            }
        }
        if (!preferences.edit().putString(KEY_ITEMS, updated.toString()).commit()) {
            throw new IllegalStateException("Не вдалося видалити запис.");
        }
    }

    public void clear() {
        if (!preferences.edit().clear().commit()) {
            throw new IllegalStateException("Не вдалося очистити сховище.");
        }
    }

    private JSONObject storedEntry(String id, CryptoManager.EncryptedValue value) throws JSONException {
        JSONObject entry = new JSONObject();
        entry.put("id", id);
        entry.put("iv", value.getIv());
        entry.put("ciphertext", value.getCiphertext());
        return entry;
    }
}
