package fr.cleancode.backend.application.port;

import fr.cleancode.backend.domain.user.OwnerId;

public interface CurrentUserProvider {

    OwnerId currentUser();
}
