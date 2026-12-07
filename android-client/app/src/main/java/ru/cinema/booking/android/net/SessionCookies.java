package ru.cinema.booking.android.net;

import java.util.ArrayList;
import java.util.List;
import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.HttpUrl;

public class SessionCookies implements CookieJar {
    private final List<Cookie> cookies = new ArrayList<>();

    @Override public synchronized void saveFromResponse(HttpUrl url, List<Cookie> received) {
        for (Cookie cookie : received) {
            cookies.removeIf(old -> old.name().equals(cookie.name()) && old.path().equals(cookie.path()));
            cookies.add(cookie);
        }
    }

    @Override public synchronized List<Cookie> loadForRequest(HttpUrl url) {
        cookies.removeIf(cookie -> cookie.expiresAt() < System.currentTimeMillis());
        List<Cookie> matching = new ArrayList<>();
        for (Cookie cookie : cookies) if (cookie.matches(url)) matching.add(cookie);
        return matching;
    }

    public synchronized String csrfToken() {
        for (Cookie cookie : cookies) if (cookie.name().equals("XSRF-TOKEN")) return cookie.value();
        return null;
    }

    public synchronized void clear() { cookies.clear(); }
}
