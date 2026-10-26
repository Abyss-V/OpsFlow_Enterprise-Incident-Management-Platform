package com.opsflow.backend.incident;

import java.util.List;

public record IncidentPage(List<Incident>items,String nextCursor){}