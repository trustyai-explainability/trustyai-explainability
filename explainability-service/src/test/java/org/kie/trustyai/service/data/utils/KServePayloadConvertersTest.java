package org.kie.trustyai.service.data.utils;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.kie.trustyai.service.payloads.consumer.partial.KServeInputPayload;
import org.kie.trustyai.service.payloads.data.upload.ModelInferRequestPayload;
import org.kie.trustyai.service.payloads.data.upload.TensorPayload;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class KServePayloadConvertersTest {

    private static KServeInputPayload inputPayload(String data) {
        KServeInputPayload payload = new KServeInputPayload();
        payload.setId("test-id");
        payload.setModelId("test-model");
        payload.setData(data);
        return payload;
    }

    /**
     * MLServer's pandas codec sends one input per column with a flat data array and appends a
     * top-level "parameters" block carrying the content type. TrustyAI used to reject the
     * "parameters" member and lose the whole request. See RHAI-109177.
     */
    @Test
    void testPandasCodedPayloadWithParameters() throws Exception {
        String request = "{" +
                "\"inputs\": [" +
                "{\"name\": \"sepal_length\", \"shape\": [2, 1], \"datatype\": \"FP64\", \"data\": [5.1, 4.9]}," +
                "{\"name\": \"sepal_width\", \"shape\": [2, 1], \"datatype\": \"FP64\", \"data\": [3.5, 3.0]}" +
                "]," +
                "\"parameters\": {\"content_type\": \"pd\"}" +
                "}";

        ModelInferRequestPayload converted = KServePayloadConverters.toRequestPayload(inputPayload(request));

        TensorPayload[] tensors = converted.getTensorPayloads();
        assertNotNull(tensors);
        assertEquals(2, tensors.length);
        assertEquals("sepal_length", tensors[0].getName());
        assertEquals("FP64", tensors[0].getDatatype());
        assertArrayEquals(new Number[] { 2, 1 }, tensors[0].getShape());
        assertArrayEquals(new Object[] { 5.1, 4.9 }, tensors[0].getData());
        assertEquals("sepal_width", tensors[1].getName());
        assertArrayEquals(new Object[] { 3.5, 3.0 }, tensors[1].getData());
    }

    /**
     * Runtimes may add members to the legacy "instances" format as well; those must not break
     * payload logging either.
     */
    @Test
    void testInstancesPayloadWithUnknownField() throws Exception {
        String request = "{\"instances\": [[40.0, 3.5, 0.5, 0.0]], \"parameters\": {\"content_type\": \"pd\"}}";

        ModelInferRequestPayload converted = KServePayloadConverters.toRequestPayload(inputPayload(request));

        TensorPayload[] tensors = converted.getTensorPayloads();
        assertNotNull(tensors);
        assertEquals(1, tensors.length);
        assertEquals(Stream.of(40.0, 3.5, 0.5, 0.0).collect(Collectors.toList()),
                Stream.of(tensors[0].getData()).collect(Collectors.toList()));
    }
}
