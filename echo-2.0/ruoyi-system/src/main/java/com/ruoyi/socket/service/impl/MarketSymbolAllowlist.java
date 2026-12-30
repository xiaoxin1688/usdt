package com.ruoyi.socket.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class MarketSymbolAllowlist {
    private final Set<String> symbols;
    private final boolean unrestricted;

    public MarketSymbolAllowlist(@Value("${MARKET_TRADESWITCHER_SYMBOLS:}") String allowedSymbols) {
        unrestricted = allowedSymbols.trim().isEmpty();
        symbols = unrestricted ? Collections.emptySet() :
                Arrays.stream(allowedSymbols.split(","))
                        .map(symbol -> symbol.trim().toUpperCase(Locale.ROOT))
                        .filter(symbol -> !symbol.isEmpty())
                        .collect(Collectors.toSet());
    }

    public boolean allows(String symbol) {
        return unrestricted || symbols.contains(symbol.toUpperCase(Locale.ROOT));
    }
}
