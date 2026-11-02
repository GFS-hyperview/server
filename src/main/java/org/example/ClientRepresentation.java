package org.example;

public enum ClientRepresentation {
    WEB("text/html"),
    HYPERVIEW("application/vnd.hyperview+xml"),
    HYPERVIEW_FRAGMENT("application/vnd.hyperview_fragment+xml");

    public static final String CONTEXT_KEY = "clientRepresentation";
    private final String mediaType;

    ClientRepresentation(String mediaType) {
        this.mediaType = mediaType;
    }

    public String mediaType() {
        return mediaType;
    }

    public boolean isHyperview() {
        return this != WEB;
    }

    public static ClientRepresentation fromAccept(String accept) {
        if (accept == null || accept.isBlank()) {
            return WEB;
        }
        // Wildcards alone are also sent by browsers and must not select the app.
        double hyperviewQuality = quality(accept, HYPERVIEW.mediaType, false);
        double fragmentQuality = quality(accept, HYPERVIEW_FRAGMENT.mediaType, false);
        double webQuality = quality(accept, WEB.mediaType, true);
        if (fragmentQuality > 0 && fragmentQuality >= hyperviewQuality && fragmentQuality >= webQuality) {
            return HYPERVIEW_FRAGMENT;
        }
        return hyperviewQuality > 0 && hyperviewQuality >= webQuality
                ? HYPERVIEW : WEB;
    }

    private static double quality(String accept, String mediaType, boolean allowWildcards) {
        int bestSpecificity = -1;
        double bestQuality = 0;
        for (String range : accept.split(",")) {
            String[] parts = range.trim().split(";", -1);
            String type = parts[0].trim();
            int specificity;
            if (mediaType.equalsIgnoreCase(type)) {
                specificity = 2;
            } else if (allowWildcards && "text/*".equalsIgnoreCase(type)) {
                specificity = 1;
            } else if (allowWildcards && "*/*".equals(type)) {
                specificity = 0;
            } else {
                continue;
            }

            double q = 1;
            for (int i = 1; i < parts.length; i++) {
                String[] parameter = parts[i].trim().split("=", 2);
                if (parameter[0].trim().equalsIgnoreCase("q")) {
                    try {
                        q = parameter.length == 2 ? Double.parseDouble(parameter[1].trim()) : 0;
                        if (!Double.isFinite(q) || q < 0 || q > 1) {
                            q = 0;
                        }
                    } catch (NumberFormatException ignored) {
                        q = 0;
                    }
                }
            }
            if (specificity > bestSpecificity) {
                bestSpecificity = specificity;
                bestQuality = q;
            } else if (specificity == bestSpecificity) {
                bestQuality = Math.max(bestQuality, q);
            }
        }
        return bestQuality;
    }
}
