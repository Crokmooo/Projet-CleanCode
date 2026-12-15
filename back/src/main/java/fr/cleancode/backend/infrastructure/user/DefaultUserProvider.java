package fr.cleancode.backend.infrastructure.user;

import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.domain.user.OwnerId;

public class DefaultUserProvider implements CurrentUserProvider {

    static final OwnerId DEFAULT_USER = new OwnerId("default-user");

    @Override
    public OwnerId currentUser() {
        return DEFAULT_USER;
    }
}
