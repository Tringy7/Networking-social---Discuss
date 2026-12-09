package com.discuss.discuss.integration.security;

import com.discuss.discuss.enums.UserRole;
import com.discuss.discuss.support.AbstractApiIntegrationTest;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import java.net.URI;
import java.util.stream.Stream;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Enumerates actual controller registrations so newly protected endpoints join the policy regression. */
class EndpointAuthorizationIT extends AbstractApiIntegrationTest {
    @Autowired RequestMappingHandlerMapping handlers;
    record Endpoint(String method, String path) {}
    Stream<Endpoint> endpoints() {
        return handlers.getHandlerMethods().entrySet().stream()
                .filter(entry -> entry.getValue().getBeanType().getPackageName().startsWith("com.discuss.discuss.controller"))
                .flatMap(entry -> entry.getKey().getPatternValues().stream().flatMap(path ->
                        entry.getKey().getMethodsCondition().getMethods().stream().map(method ->
                                new Endpoint(method.name(), path.replaceAll("\\{[^}]+}", "1")))))
                .distinct();
    }
    boolean publicEndpoint(Endpoint endpoint) {
        String path = endpoint.path();
        if (path.startsWith("/auth/")) return !path.startsWith("/auth/sessions") && !path.startsWith("/auth/change-password");
        if (path.matches("/users/[^/]+/(?:follow-status|followers|following)")) {
            return endpoint.method().equals(RequestMethod.GET.name());
        }
        if (!endpoint.method().equals(RequestMethod.GET.name())) return false;
        return path.equals("/explore") || path.startsWith("/explore/") || path.equals("/categories")
                || path.equals("/communities") || path.equals("/communities/default-rules")
                || path.matches("/communities/[^/]+(?:/(?:members|posts))?")
                || path.matches("/categories/[^/]+/communities") || path.equals("/posts")
                || path.matches("/posts/[^/]+(?:/comments)?") || path.matches("/users/[^/]+/posts")
                || path.matches("/users/[^/]+/(?:follow-status|followers|following)");
    }
    @TestFactory Stream<DynamicTest> shouldRejectAnonymousRequestsToEveryProtectedControllerRoute() {
        return endpoints().filter(endpoint -> !publicEndpoint(endpoint)).map(endpoint ->
                DynamicTest.dynamicTest("anonymous denied: " + endpoint.method() + " " + endpoint.path(), () ->
                        mvc.perform(request(HttpMethod.valueOf(endpoint.method()), URI.create(endpoint.path())))
                                .andExpect(status().isUnauthorized())));
    }
    @TestFactory Stream<DynamicTest> shouldDenyOrdinaryUsersAtEveryAdminControllerRoute() {
        var member = user(UserRole.USER);
        return endpoints().filter(endpoint -> endpoint.path().startsWith("/admin/")).map(endpoint ->
                DynamicTest.dynamicTest("member denied: " + endpoint.method() + " " + endpoint.path(), () ->
                        mvc.perform(request(HttpMethod.valueOf(endpoint.method()), URI.create(endpoint.path())).with(as(member)))
                                .andExpect(status().isForbidden())));
    }
}
