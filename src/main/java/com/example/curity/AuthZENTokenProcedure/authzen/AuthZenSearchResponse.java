package com.example.curity.AuthZENTokenProcedure.authzen;

import java.util.List;

public record AuthZenSearchResponse(List<AuthZenResource> resources) implements AuthZenPdpResponse {}
