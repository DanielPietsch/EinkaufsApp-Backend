package Webtech.EinkaufsApp;

// Was das Frontend zurückbekommt: Name und Token für die nächsten Aufrufe
public record AuthResponse(String username, String token) {}
