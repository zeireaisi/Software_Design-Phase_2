package org.example.service.api;
import org.example.model.User;
/** Operations required by order processing; independent of user storage details. */
public interface UserAccess { User findById(String id); }
