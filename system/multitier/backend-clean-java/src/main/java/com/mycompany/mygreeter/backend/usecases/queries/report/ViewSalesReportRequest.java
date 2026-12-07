package com.mycompany.mygreeter.backend.usecases.queries.report;

// A null topSkuLimit means "use the default"; anything else must be 1..100.
public record ViewSalesReportRequest(Integer topSkuLimit) { }
