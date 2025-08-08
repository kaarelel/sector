package com.sector.backend.service.impl;

import java.util.Map; import java.util.concurrent.ConcurrentHashMap;

/** Why: minimal session → submission mapping without DB change. */
public final class SessionStore {
    private static final Map<String, Long> MAP = new ConcurrentHashMap<>();
    private SessionStore() {}
    public static void put(String sessionId, Long submissionId) { MAP.put(sessionId, submissionId); }
    public static boolean has(String sessionId) { return MAP.containsKey(sessionId); }
    public static Long get(String sessionId) { return MAP.get(sessionId); }
}