package com.example.invoice;

import org.jsoup.Connection;

import java.io.IOException;

public interface ConnectionProvider {
    Connection connect(String url);
}
