/*
 * Decompiled with CFR 0.152.
 */
package cc.novoline.auth.minecraft.auth;

import cc.novoline.auth.minecraft.auth.GameProfile;
import cc.novoline.auth.minecraft.auth.UUIDTypeAdapter;
import cc.novoline.auth.minecraft.auth.User;
import cc.novoline.auth.minecraft.auth.UserProperty;
import cc.novoline.auth.minecraft.user.MicrosoftOAuthToken;
import cc.novoline.auth.minecraft.user.mcsauth.MinecraftServicesToken;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;

public class Account {
    private String username;
    private String userID;
    private String displayName;
    private String password;
    private String accessToken;
    private MicrosoftOAuthToken microsoftOAuthToken;
    private MinecraftServicesToken minecraftServicesToken;
    private String uuid;
    private List userProperties;
    private boolean premiumAccount;
    private GameProfile[] profiles;
    private GameProfile selectedProfile;
    private User user;

    public Account() {
    }

    public Account(String username) {
        this();
        this.setUsername(username);
    }

    public Account(Map map) {
        this();
        this.fillFromMap(map);
    }

    public String getUsername() {
        return this.username;
    }

    public boolean hasUsername() {
        return this.username != null;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserID() {
        return this.userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getDisplayName() {
        return this.displayName == null ? this.username : this.displayName;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAccessToken() {
        return Objects.nonNull(this.minecraftServicesToken) ? this.minecraftServicesToken.getAccessToken() : this.accessToken;
    }

    public void setAccessToken(String accessToken) {
        if ("null".equals(accessToken)) {
            accessToken = null;
        }
        this.accessToken = accessToken;
    }

    public String getUUID() {
        return this.uuid;
    }

    public void setUUID(String uuid) {
        this.uuid = uuid;
    }

    public GameProfile[] getProfiles() {
        return this.profiles;
    }

    public void setProfiles(GameProfile[] p) {
        this.profiles = p;
    }

    public GameProfile getProfile() {
        return this.selectedProfile != null ? this.selectedProfile : GameProfile.DEFAULT_PROFILE;
    }

    public void setProfile(GameProfile p) {
        this.selectedProfile = p;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Map getProperties() {
        HashMap map = new HashMap();
        ArrayList<UserProperty> list = new ArrayList<UserProperty>();
        if (this.userProperties != null) {
            for (Map properties : (Iterable<Map>) (this.userProperties)) {
                list.add(new UserProperty((String)properties.get("name"), (String)properties.get("value")));
            }
        }
        if (this.user != null && this.user.getProperties() != null) {
            for (Map properties : (Iterable<Map>) (this.user.getProperties())) {
                list.add(new UserProperty((String)properties.get("name"), (String)properties.get("value")));
            }
        }
        for (UserProperty property : list) {
            ArrayList<String> values = new ArrayList<String>();
            values.add(property.getValue());
            map.put(property.getKey(), values);
        }
        return map;
    }

    void setProperties(List properties) {
        this.userProperties = properties;
    }

    public boolean isFree() {
        return false;
    }

    Map createMap() {
        HashMap<String, Object> r = new HashMap<String, Object>();
        r.put("username", this.username);
        r.put("userid", this.userID);
        r.put("uuid", UUIDTypeAdapter.toUUID(this.uuid));
        r.put("displayName", this.displayName);
        if (!this.isFree()) {
            r.put("accessToken", this.accessToken);
        }
        if (this.userProperties != null) {
            r.put("userProperties", this.userProperties);
        }
        return r;
    }

    void fillFromMap(Map map) {
        if (map.containsKey("username")) {
            this.setUsername(map.get("username").toString());
        }
        this.setUserID(map.containsKey("userid") ? map.get("userid").toString() : this.getUsername());
        this.setDisplayName(map.containsKey("displayName") ? map.get("displayName").toString() : this.getUsername());
        this.setProperties(map.containsKey("userProperties") ? (List)map.get("userProperties") : null);
        this.setUUID(map.containsKey("uuid") ? UUIDTypeAdapter.toUUID(map.get("uuid").toString()) : null);
        boolean hasAccessToken = map.containsKey("accessToken");
        if (hasAccessToken) {
            this.setAccessToken(map.get("accessToken").toString());
        }
    }

    public static Account createFreeAccountByUsername(String username) {
        Account account = new Account();
        account.setUUID(UUIDTypeAdapter.toUUID(UUID.randomUUID().toString()));
        account.setUsername(username);
        account.setUserID(account.getUsername());
        account.setDisplayName(account.getUsername());
        return account;
    }

    public String toString() {
        return this.toDebugString();
    }

    public String toDebugString() {
        Map map = this.createMap();
        if (map.containsKey("accessToken")) {
            map.remove("accessToken");
            map.put("accessToken", "(not null)");
        }
        return "Account" + map;
    }

    public static Account randomAccount() {
        return new Account("empty_manage " + new Random().nextLong());
    }

    public boolean isPremiumAccount() {
        return this.premiumAccount;
    }

    public void setPremiumAccount(boolean premiumAccount) {
        this.premiumAccount = premiumAccount;
    }

    public MicrosoftOAuthToken getMicrosoftOAuthToken() {
        return this.microsoftOAuthToken;
    }

    public void setMicrosoftOAuthToken(MicrosoftOAuthToken microsoftOAuthToken) {
        this.microsoftOAuthToken = microsoftOAuthToken;
    }

    public MinecraftServicesToken getMinecraftServicesToken() {
        return this.minecraftServicesToken;
    }

    public void setMinecraftServicesToken(MinecraftServicesToken minecraftServicesToken) {
        this.minecraftServicesToken = minecraftServicesToken;
    }

    public String getShortUUID() {
        return UUIDTypeAdapter.toUUID(this.uuid);
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Account)) {
            return false;
        }
        Account other = (Account)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$username = this.getUsername();
        String other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) {
            return false;
        }
        String this$userID = this.getUserID();
        String other$userID = other.getUserID();
        if (this$userID == null ? other$userID != null : !this$userID.equals(other$userID)) {
            return false;
        }
        String this$displayName = this.getDisplayName();
        String other$displayName = other.getDisplayName();
        if (this$displayName == null ? other$displayName != null : !this$displayName.equals(other$displayName)) {
            return false;
        }
        String this$password = this.getPassword();
        String other$password = other.getPassword();
        if (!(this$password == null ? other$password == null : this$password.equals(other$password))) {
            return false;
        }
        String this$accessToken = this.getAccessToken();
        String other$accessToken = other.getAccessToken();
        if (!(this$accessToken == null ? other$accessToken == null : this$accessToken.equals(other$accessToken))) {
            return false;
        }
        MicrosoftOAuthToken this$microsoftOAuthToken = this.getMicrosoftOAuthToken();
        MicrosoftOAuthToken other$microsoftOAuthToken = other.getMicrosoftOAuthToken();
        if (this$microsoftOAuthToken == null ? other$microsoftOAuthToken != null : !((Object)this$microsoftOAuthToken).equals(other$microsoftOAuthToken)) {
            return false;
        }
        MinecraftServicesToken this$minecraftServicesToken = this.getMinecraftServicesToken();
        MinecraftServicesToken other$minecraftServicesToken = other.getMinecraftServicesToken();
        if (!(this$minecraftServicesToken == null ? other$minecraftServicesToken == null : ((Object)this$minecraftServicesToken).equals(other$minecraftServicesToken))) {
            return false;
        }
        String this$uuid = this.getUUID();
        String other$uuid = other.getUUID();
        if (!(this$uuid == null ? other$uuid == null : this$uuid.equals(other$uuid))) {
            return false;
        }
        List this$userProperties = this.userProperties;
        List other$userProperties = other.userProperties;
        if (this$userProperties == null ? other$userProperties != null : !((Object)this$userProperties).equals(other$userProperties)) {
            return false;
        }
        return false;
    }

    protected boolean canEqual(Object other) {
        return other instanceof Account;
    }

    public int hashCode() {
        return 1;
    }
}

