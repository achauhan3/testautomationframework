package com.org.taf.unit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.taf.api.models.UserRequest;
import com.org.taf.api.models.UserResponse;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Offline unit tests verifying Jackson serialization and deserialization of user API models.
 */
public class UserModelTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    public void shouldSerializeUserRequestWithNameBeforeJob() throws Exception {
        UserRequest request = new UserRequest("morpheus", "leader");
        String json = objectMapper.writeValueAsString(request);

        Assert.assertEquals(json, "{\"name\":\"morpheus\",\"job\":\"leader\"}");
        Assert.assertTrue(json.indexOf("\"name\"") < json.indexOf("\"job\""));
    }

    @Test
    public void shouldDeserializeUserRequestAndHonorEqualityContract() throws Exception {
        String json = "{\"name\":\"neo\",\"job\":\"the one\"}";
        UserRequest deserialized = objectMapper.readValue(json, UserRequest.class);
        UserRequest expected = new UserRequest("neo", "the one");

        Assert.assertEquals(deserialized, expected);
        Assert.assertEquals(deserialized.hashCode(), expected.hashCode());
        Assert.assertEquals(deserialized.getName(), "neo");
        Assert.assertEquals(deserialized.getJob(), "the one");
        Assert.assertTrue(deserialized.toString().contains("neo"));
    }

    @Test
    public void shouldDeserializeUserResponseIgnoringUnknownFields() throws Exception {
        String json = "{"
                + "\"id\":\"101\","
                + "\"name\":\"trinity\","
                + "\"job\":\"operator\","
                + "\"createdAt\":\"2026-12-27T12:00:00.000Z\","
                + "\"support\":{\"url\":\"https://reqres.in/#support-heading\",\"text\":\"Support text\"},"
                + "\"_meta\":{\"powered_by\":\"reqres\"}"
                + "}";

        UserResponse response = objectMapper.readValue(json, UserResponse.class);

        Assert.assertEquals(response.getId(), "101");
        Assert.assertEquals(response.getName(), "trinity");
        Assert.assertEquals(response.getJob(), "operator");
        Assert.assertEquals(response.getCreatedAt(), "2026-12-27T12:00:00.000Z");
        Assert.assertTrue(response.toString().contains("trinity"));
    }
}
