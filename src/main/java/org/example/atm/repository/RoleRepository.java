package org.example.atm.repository;

import java.util.Set;
import org.example.atm.model.Role;

public interface RoleRepository {
    Set<Role> findRolesForAccount(long accountId);
}
