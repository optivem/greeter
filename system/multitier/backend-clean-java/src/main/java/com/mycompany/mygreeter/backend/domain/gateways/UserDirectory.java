package com.mycompany.mygreeter.backend.domain.gateways;

import com.mycompany.mygreeter.backend.domain.values.UserId;
import com.mycompany.mygreeter.backend.domain.values.UserName;
import java.util.Optional;

/** The port to the directory of users the greeting looks the name up in. */
public interface UserDirectory {

    /** The user's name, or empty when the directory has no such user. */
    Optional<UserName> findName(UserId userId);
}
