package com.mycompany.mygreeter.backend.core.dtos;

/**
 * The caller the services act for. There is no sign-in: every request is made by {@link #PUBLIC}, one shared
 * public caller that may see and manage everything.
 */
public record CurrentUser(String subject, String username, boolean admin, String email, String givenName, String familyName,
        String country) {

    /** The one caller of a public system: it owns the orders and the profile, and sees all of them. */
    public static final CurrentUser PUBLIC = new CurrentUser("public", "public", true);

    public CurrentUser(String subject, String username, boolean admin) {
        this(subject, username, admin, null, null, null, null);
    }

    public CurrentUser(String subject, String username, boolean admin, String email, String givenName, String familyName) {
        this(subject, username, admin, email, givenName, familyName, null);
    }
}
