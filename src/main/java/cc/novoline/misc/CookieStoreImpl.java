/*
 * Decompiled with CFR 0.152.
 */
package cc.novoline.misc;

import java.net.CookieStore;
import java.net.HttpCookie;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class CookieStoreImpl
implements CookieStore {
    private ReentrantLock reentrantLock = null;
    private List<HttpCookie> list = new ArrayList<HttpCookie>();
    private Map<String, List<HttpCookie>> map = new HashMap<String, List<HttpCookie>>();
    private Map<URI, List<HttpCookie>> map2 = new HashMap<URI, List<HttpCookie>>();

    @Override
    public List<HttpCookie> getCookies() {
        List<HttpCookie> list;
        this.reentrantLock.lock();
        int n = 80;
        try {
            Iterator<HttpCookie> iterator = this.list.iterator();
            while (iterator.hasNext()) {
                if (!iterator.next().hasExpired()) continue;
                iterator.remove();
            }
        }
        finally {
            list = Collections.unmodifiableList(this.list);
            this.reentrantLock.unlock();
        }
        return list;
    }

    private void handleList(List<HttpCookie> list, Map<String, List<HttpCookie>> map, String string, boolean bl) {
        ArrayList<HttpCookie> arrayList = new ArrayList<HttpCookie>();
        for (Map.Entry<String, List<HttpCookie>> entry : map.entrySet()) {
            String key = entry.getKey();
            List<HttpCookie> list2 = entry.getValue();
            for (HttpCookie httpCookie : list2) {
                if ((httpCookie.getVersion() != 0 || !this.checkText(key, string)) && (httpCookie.getVersion() != 1 || !HttpCookie.domainMatches(key, string))) continue;
                if (this.list.indexOf(httpCookie) != -1) {
                    if (!httpCookie.hasExpired()) {
                        if (!bl && httpCookie.getSecure() || list.contains(httpCookie)) continue;
                        list.add(httpCookie);
                        continue;
                    }
                    arrayList.add(httpCookie);
                    continue;
                }
                arrayList.add(httpCookie);
            }
            for (HttpCookie httpCookie : arrayList) {
                list2.remove(httpCookie);
                this.list.remove(httpCookie);
            }
            arrayList.clear();
        }
    }

    private URI computeURI(URI uRI) {
        URI uRI2;
        try {
            uRI2 = new URI("http", uRI.getHost(), null, null, null);
        }
        catch (URISyntaxException uRISyntaxException) {
            uRI2 = uRI;
        }
        return uRI2;
    }

    private <T> void handleMap(Map<T, List<HttpCookie>> map, T t, HttpCookie httpCookie) {
        if (t != null) {
            List<HttpCookie> list = map.get(t);
            if (list != null) {
                list.remove(httpCookie);
                list.add(httpCookie);
            } else {
                list = new ArrayList<HttpCookie>();
                list.add(httpCookie);
                map.put(t, list);
            }
        }
    }

    public CookieStoreImpl() {
        this.reentrantLock = new ReentrantLock(false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public boolean remove(URI uRI, HttpCookie httpCookie) {
        boolean bl;
        if (httpCookie == null) {
            throw new NullPointerException("cookie is null");
        }
        this.reentrantLock.lock();
        try {
            bl = this.list.remove(httpCookie);
        }
        finally {
            this.reentrantLock.unlock();
        }
        return bl;
    }

    @Override
    public void add(URI uRI, HttpCookie httpCookie) {
        if (httpCookie == null) {
            throw new NullPointerException("cookie is null");
        }
        this.reentrantLock.lock();
        try {
            this.list.remove(httpCookie);
            if (httpCookie.getMaxAge() != 0L) {
                this.list.add(httpCookie);
                if (httpCookie.getDomain() != null) {
                    this.handleMap(this.map, httpCookie.getDomain(), httpCookie);
                }
                if (uRI != null) {
                    this.handleMap(this.map2, this.computeURI(uRI), httpCookie);
                }
            }
        }
        finally {
            this.reentrantLock.unlock();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public List<URI> getURIs() {
        ArrayList<URI> arrayList = new ArrayList<URI>();
        this.reentrantLock.lock();
        boolean bl = false;
        try {
            Iterator<URI> iterator = this.map2.keySet().iterator();
            while (iterator.hasNext()) {
                URI uRI = iterator.next();
                List<HttpCookie> list = this.map2.get(uRI);
                if (list != null && list.size() != 0) continue;
                iterator.remove();
            }
        }
        finally {
            arrayList.addAll(this.map2.keySet());
            this.reentrantLock.unlock();
        }
        return arrayList;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public List<HttpCookie> get(URI uRI) {
        if (uRI == null) {
            throw new NullPointerException("uri is null");
        }
        ArrayList<HttpCookie> arrayList = new ArrayList<HttpCookie>();
        boolean bl = "https".equalsIgnoreCase(uRI.getScheme());
        this.reentrantLock.lock();
        try {
            this.handleList(arrayList, this.map, uRI.getHost(), bl);
            this.handleList(arrayList, this.map2, this.computeURI(uRI), bl);
        }
        finally {
            this.reentrantLock.unlock();
        }
        return arrayList;
    }

    private <T> void handleList(List<HttpCookie> list, Map<T, List<HttpCookie>> map, Comparable<T> comparable, boolean bl) {
        for (T t : map.keySet()) {
            List<HttpCookie> list2;
            if (comparable.compareTo(t) != 0 || (list2 = map.get(t)) == null) continue;
            Iterator<HttpCookie> iterator = list2.iterator();
            while (iterator.hasNext()) {
                HttpCookie httpCookie = iterator.next();
                if (this.list.indexOf(httpCookie) != -1) {
                    if (!httpCookie.hasExpired()) {
                        if (!bl && httpCookie.getSecure() || list.contains(httpCookie)) continue;
                        list.add(httpCookie);
                        continue;
                    }
                    iterator.remove();
                    this.list.remove(httpCookie);
                    continue;
                }
                iterator.remove();
            }
        }
    }

    private boolean checkText(String string, String string2) {
        if (string == null || string2 == null) {
            return false;
        }
        boolean bl = ".local".equalsIgnoreCase(string);
        int n = string.indexOf(46);
        if (n == 0) {
            n = string.indexOf(46, 1);
        }
        if (!bl && n == string.length() - 1) {
            return false;
        }
        int n2 = string2.indexOf(46);
        if (n2 == -1 && bl) {
            return true;
        }
        int n3 = string.length();
        int n4 = string2.length() - n3;
        if (n4 == 0) {
            return string2.equalsIgnoreCase(string);
        }
        if (n4 > 0) {
            String string3 = string2.substring(0, n4);
            String string4 = string2.substring(n4);
            return string4.equalsIgnoreCase(string);
        }
        if (n4 == -1) {
            return string.charAt(0) == '.' && string2.equalsIgnoreCase(string.substring(1));
        }
        return false;
    }

    @Override
    public boolean removeAll() {
        this.reentrantLock.lock();
        int n = 80;
        try {
            if (this.list.isEmpty()) {
                boolean bl = false;
                return bl;
            }
            this.list.clear();
            this.map.clear();
            this.map2.clear();
        }
        finally {
            this.reentrantLock.unlock();
        }
        return true;
    }
}

