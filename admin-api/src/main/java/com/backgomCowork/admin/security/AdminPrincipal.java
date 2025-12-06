package com.backgomCowork.admin.security;

import java.util.UUID;

public record AdminPrincipal(UUID id, String email) {}