package com.hybrid;

import java.util.Map;

import io.quarkus.test.junit.QuarkusTestProfile;

public class DevDataTestProfile implements QuarkusTestProfile {

    @Override
    public Map<String, String> getConfigOverrides() {
        return Map.of(
                "quarkus.hibernate-orm.schema-management.strategy", "drop-and-create",
                "quarkus.hibernate-orm.sql-load-script", "import-dev.sql");
    }
}