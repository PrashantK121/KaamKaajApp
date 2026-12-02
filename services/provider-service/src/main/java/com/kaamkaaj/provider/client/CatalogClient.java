package com.kaamkaaj.provider.client;

import java.util.List;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/**
 * Example of a synchronous service-to-service call: a Spring HTTP interface client on a load-balanced RestClient
 * (base URL lb://catalog-service -> Spring Cloud LoadBalancer picks a catalog-service pod).
 * Used to validate category ids when a provider profile is submitted.
 */
@HttpExchange("/v1/categories")
public interface CatalogClient {

    record CategoryDto(String id, String nameEn, String nameHi, String iconKey) {}

    @GetExchange
    List<CategoryDto> listCategories();
}
