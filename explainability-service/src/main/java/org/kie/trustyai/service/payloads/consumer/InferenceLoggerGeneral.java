package org.kie.trustyai.service.payloads.consumer;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * KServe v2 {@code inputs} payload, as logged by the payload logger.
 * <p/>
 * Unknown fields must be ignored: MLServer appends its own top-level members to the request
 * body (for example {@code "parameters": {"content_type": "pd"}} for SKLearn models served
 * through the pandas codec). Rejecting them made every such request fail to log, so no drift
 * metrics were ever computed for those models. See RHAI-109177.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class InferenceLoggerGeneral {

    @JsonProperty("inputs")
    private List<InferenceLoggerInputV2> inputs;

    @JsonProperty("parameters")
    private Map<String, Object> parameters;

    public InferenceLoggerGeneral(List<InferenceLoggerInputV2> inputs) {
        this.inputs = inputs;
    }

    public List<InferenceLoggerInputV2> getInputs() {
        return inputs;
    }

    public void setInputs(List<InferenceLoggerInputV2> inputs) {
        this.inputs = inputs;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }

    public InferenceLoggerGeneral() {
    }
}
