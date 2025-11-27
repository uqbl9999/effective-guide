package com.example.invoice;

import org.jsoup.Jsoup;
import org.jsoup.Connection;

public class JsoupConnectionProvider implements ConnectionProvider {
    @Override
    public Connection connect(String url) {
        return Jsoup.connect(url);
    }
}
