package com.opsflow.backend.incident;

import java.util.List;

public record IncidentPageResponse(List<IncidentResponse>items,String nextCursor){}