package com.vantiq.ecommerce.shared.response;

import java.util.List;

public record ItemsResponse<T>(List<T> items) {
}

